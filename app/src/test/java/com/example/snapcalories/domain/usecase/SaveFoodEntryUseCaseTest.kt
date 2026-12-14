package com.example.snapcalories.domain.usecase

import com.example.snapcalories.domain.model.FoodEntry
import com.example.snapcalories.fake.FakeFoodEntryRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Unit tests for SaveFoodEntryUseCase — plain JVM, uses the fake repository (no Room, no emulator).
 *
 * Key trick: `Clock.fixed(instant, zone)` = a clock frozen at one moment in one timezone.
 * The use case asks THIS clock for "now", so we control time completely.
 * `runTest` = runs the test's coroutines (our `suspend` invoke) instantly.
 */
class SaveFoodEntryUseCaseTest {

    private val manila = ZoneId.of("Asia/Manila") // UTC+8, no daylight saving

    private fun fixedClock(hour: Int, minute: Int, day: Int = 30, month: Int = 9): Clock {
        val now = ZonedDateTime.of(2026, month, day, hour, minute, 0, 0, manila).toInstant()
        return Clock.fixed(now, manila)
    }

    @Test
    fun `saves with clock instant and local epochDay`() = runTest {
        // ARRANGE
        val clock = fixedClock(12, 0)
        val repository = FakeFoodEntryRepository()
        val saveFoodEntry = SaveFoodEntryUseCase(repository, clock)

        // ACT — `operator fun invoke` lets us call the object like a function.
        saveFoodEntry("Adobo", 650)

        // ASSERT — compare the whole entry at once (data class equality checks every field).
        val expected = FoodEntry(
            id = 1,
            foodName = "Adobo",
            calories = 650,
            createdAt = clock.instant(),
            epochDay = LocalDate.of(2026, 9, 30).toEpochDay(),
        )
        assertEquals(listOf(expected), repository.savedEntries)
    }

    // Day-boundary edge cases — the reason the Clock is injected.
    // (Backtick test names can't contain ':' on the JVM → "23_59".)
    @Test
    fun `entry at 23_59 local is that day not next`() = runTest {
        val repository = FakeFoodEntryRepository()

        SaveFoodEntryUseCase(repository, fixedClock(23, 59))("Late snack", 200)

        assertEquals(LocalDate.of(2026, 9, 30).toEpochDay(), repository.savedEntries.single().epochDay)
    }

    // Manila is UTC+8, so 00:30 on Oct 1 in Manila is still 16:30 on Sep 30 in UTC.
    // This test FAILS if the code computes the day in UTC instead of the user's zone
    // (the 23:59 test above can't catch that: 23:59 Manila is 15:59 UTC, the same date).
    @Test
    fun `entry just after local midnight is the new local day`() = runTest {
        val repository = FakeFoodEntryRepository()

        SaveFoodEntryUseCase(repository, fixedClock(0, 30, day = 1, month = 10))("Midnight noodles", 400)

        assertEquals(LocalDate.of(2026, 10, 1).toEpochDay(), repository.savedEntries.single().epochDay)
    }
}
