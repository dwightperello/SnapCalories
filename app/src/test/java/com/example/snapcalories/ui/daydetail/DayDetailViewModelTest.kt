package com.example.snapcalories.ui.daydetail

import androidx.lifecycle.SavedStateHandle
import com.example.snapcalories.domain.usecase.DeleteFoodEntryUseCase
import com.example.snapcalories.domain.usecase.ObserveEntriesForDayUseCase
import com.example.snapcalories.fake.FakeFoodEntryRepository
import com.example.snapcalories.ui.daydetail.DayDetailContract.Event
import com.example.snapcalories.ui.navigation.DayDetailRoute
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.orbitmvi.orbit.test.testWithInternalState
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Unit tests for DayDetailViewModel — plain JVM, fake repository, frozen clock.
 *
 * Which day to show comes from the navigation route, so we build the SavedStateHandle by hand:
 * the key is the route's property name (`epochDay`), the value its type (Long) — exactly what the
 * NavHost puts in the real handle when it opens `DayDetailRoute(epochDay)`.
 */
class DayDetailViewModelTest {

    private val manila = ZoneId.of("Asia/Manila")
    private val now: Instant = ZonedDateTime.of(2026, 9, 30, 12, 0, 0, 0, manila).toInstant()
    private val clock = Clock.fixed(now, manila)

    private val repository = FakeFoodEntryRepository()

    // The day under test: 2 days ago. "Today" entries are saved too, to prove they are NOT shown.
    private val targetDate: LocalDate = LocalDate.of(2026, 9, 28)

    private fun createViewModel(epochDay: Long = targetDate.toEpochDay()) = DayDetailViewModel(
        savedStateHandle = SavedStateHandle(mapOf(EPOCH_DAY_KEY to epochDay)),
        observeEntriesForDay = ObserveEntriesForDayUseCase(repository, clock),
        deleteFoodEntry = DeleteFoodEntryUseCase(repository),
    )

    // Saves an entry on a given local day (at noon). Direct repository.save: SaveFoodEntryUseCase
    // always stamps "now", but these entries must be on other days.
    private suspend fun saveOn(date: LocalDate, name: String, calories: Int) {
        val createdAt = date.atTime(12, 0).atZone(manila).toInstant()
        repository.save(name, calories, createdAt, date.toEpochDay())
    }

    @Test
    fun `loads entries for route epochDay`() = runTest {
        // ARRANGE: ids are 1, 2, 3 in saving order. Only 2 and 3 are on the target day.
        saveOn(LocalDate.of(2026, 9, 30), "Today's snack", 999) // different day → must not show
        saveOn(targetDate, "Rice", 100)
        saveOn(targetDate, "Adobo", 200)

        createViewModel().testWithInternalState(this) {
            runOnCreate()

            val loaded = awaitInternalState()
            assertEquals(targetDate, loaded.date)
            assertEquals(setOf("Rice", "Adobo"), loaded.entries.map { it.foodName }.toSet())
            assertEquals(300, loaded.totalCalories)
            assertFalse(loaded.isLoading)

            // The Flow keeps listening, so end the test explicitly.
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `DeleteEntry deletes`() = runTest {
        saveOn(LocalDate.of(2026, 9, 30), "Today's snack", 999) // id 1
        saveOn(targetDate, "Rice", 100) // id 2
        saveOn(targetDate, "Adobo", 200) // id 3

        createViewModel().testWithInternalState(this) {
            runOnCreate()
            awaitInternalState() // first emission: Rice + Adobo

            // ACT: user deletes Rice (id 2).
            containerHost.onEvent(Event.DeleteEntry(id = 2))

            // ASSERT: the repository got the delete, and the Flow re-emitted without it.
            val afterDelete = awaitInternalState()
            assertEquals(listOf(2L), repository.deletedIds)
            assertEquals(listOf("Adobo"), afterDelete.entries.map { it.foodName })
            assertEquals(200, afterDelete.totalCalories)

            cancelAndIgnoreRemainingItems()
        }
    }

    // Guard for the string key: the ViewModel reads "epochDay" by name, so renaming the route's property
    // must fail HERE (on the JVM), not as a crash on the phone.
    @Test
    fun `key matches the route property name`() {
        assertEquals(EPOCH_DAY_KEY, DayDetailRoute.serializer().descriptor.getElementName(0))
    }
}
