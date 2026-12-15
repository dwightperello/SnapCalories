package com.example.snapcalories.ui.today

import com.example.snapcalories.domain.usecase.DeleteFoodEntryUseCase
import com.example.snapcalories.domain.usecase.ObserveEntriesForDayUseCase
import com.example.snapcalories.domain.usecase.SaveFoodEntryUseCase
import com.example.snapcalories.fake.FakeFoodEntryRepository
import com.example.snapcalories.ui.today.TodayContract.Effect
import com.example.snapcalories.ui.today.TodayContract.Event
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.orbitmvi.orbit.test.testWithInternalState
import java.time.Clock
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Unit tests for TodayViewModel — plain JVM (app/src/test), no phone or emulator needed.
 * Pattern: runTest { viewModel.testWithInternalState(this) { ACT → ASSERT } }
 *
 * orbit-test records every State/Effect the ViewModel emits; each expect…/await… call consumes the NEXT one,
 * in order. Anything left unconsumed at the end fails the test (catches unexpected extra emissions).
 *
 * The ViewModel gets the FAKE repository (in-memory list) and a frozen Clock → "today" is always
 * 30 Sep 2026 (Manila), so the tests never depend on the real date.
 */
class TodayViewModelTest {

    private val manila = ZoneId.of("Asia/Manila")
    private val clock = Clock.fixed(ZonedDateTime.of(2026, 9, 30, 12, 0, 0, 0, manila).toInstant(), manila)

    private val repository = FakeFoodEntryRepository()

    // Build the ViewModel by hand, the way Hilt does in the real app: same use cases, fake storage.
    private fun createViewModel() = TodayViewModel(
        observeEntriesForDay = ObserveEntriesForDayUseCase(repository, clock),
        deleteFoodEntry = DeleteFoodEntryUseCase(repository),
        saveFoodEntry = SaveFoodEntryUseCase(repository, clock),
    )

    // Saves through the real SaveFoodEntryUseCase, so the entry lands on "today" as the clock sees it.
    private suspend fun saveToday(name: String, calories: Int) =
        SaveFoodEntryUseCase(repository, clock)(name, calories)

    @Test
    fun `emits entries from repository`() = runTest {
        // ARRANGE: two entries already in the "database" before the screen opens.
        saveToday("Rice", 100)
        saveToday("Adobo", 200)

        createViewModel().testWithInternalState(this) {
            // ACT: run the start-up work (OrbitViewModel.onCreate). Not automatic in tests.
            runOnCreate()

            // ASSERT: awaitInternalState() = "give me the next state" so we can assert on it ourselves.
            val loaded = awaitInternalState()
            assertEquals(2, loaded.entries.size)
            assertEquals(300, loaded.totalCalories)
            assertFalse(loaded.isLoading)

            // The repository Flow never completes (it keeps listening), so end the test explicitly.
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `empty repository still finishes loading`() = runTest {
        createViewModel().testWithInternalState(this) {
            runOnCreate()

            val loaded = awaitInternalState()
            assertTrue(loaded.entries.isEmpty())
            assertEquals(0, loaded.totalCalories)
            assertFalse(loaded.isLoading)

            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `HistoryClicked posts NavigateToHistory`() = runTest {
        createViewModel().testWithInternalState(this) {
            // ACT: do what the UI does when the user taps History.
            containerHost.onEvent(Event.HistoryClicked)
            // ASSERT: the ViewModel doesn't navigate itself — it posts a one-time Effect for the Screen.
            expectSideEffect(Effect.NavigateToHistory)
        }
    }

    @Test
    fun `DeleteEntry calls delete and the list updates`() = runTest {
        saveToday("Rice", 100)
        saveToday("Adobo", 200)

        createViewModel().testWithInternalState(this) {
            runOnCreate()
            awaitInternalState() // first emission: both entries (id 1 and id 2)

            // ACT: user deletes entry 1.
            containerHost.onEvent(Event.DeleteEntry(id = 1))

            // ASSERT 1: the fake recorded the delete call.
            // ASSERT 2: the Flow re-emitted → State now has only "Adobo", total recalculated.
            val afterDelete = awaitInternalState()
            assertEquals(listOf(1L), repository.deletedIds)
            assertEquals(listOf("Adobo"), afterDelete.entries.map { it.foodName })
            assertEquals(200, afterDelete.totalCalories)

            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `AddTestEntry saves a test entry and it shows up`() = runTest {
        createViewModel().testWithInternalState(this) {
            runOnCreate()
            awaitInternalState() // empty list

            containerHost.onEvent(Event.AddTestEntry)

            val afterAdd = awaitInternalState()
            assertEquals(listOf("Test food"), afterAdd.entries.map { it.foodName })
            assertEquals(250, afterAdd.totalCalories)

            cancelAndIgnoreRemainingItems()
        }
    }
}
