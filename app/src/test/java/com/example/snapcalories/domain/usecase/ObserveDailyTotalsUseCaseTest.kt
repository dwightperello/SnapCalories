package com.example.snapcalories.domain.usecase

import com.example.snapcalories.domain.model.DailyTotal
import com.example.snapcalories.fake.FakeFoodEntryRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Unit tests for ObserveDailyTotalsUseCase — plain JVM, fake repository, frozen clock.
 *
 * The rule under test: History shows only the last 30 days, i.e. `since = now - 30 days`.
 * (The same 30 days after which the cleanup job deletes entries, so History never shows a day that is
 * about to vanish.) The fake applies `createdAt >= since`, so an entry EXACTLY 30 days old is kept and
 * one a single second older is dropped — that pair of entries pins the cutoff down to the second.
 */
class ObserveDailyTotalsUseCaseTest {

    private val manila = ZoneId.of("Asia/Manila")
    private val now: Instant = ZonedDateTime.of(2026, 9, 30, 12, 0, 0, 0, manila).toInstant()
    private val clock = Clock.fixed(now, manila)

    private val repository = FakeFoodEntryRepository()

    // Saves an entry created at `createdAt` directly in the repository. We can't use SaveFoodEntryUseCase
    // here: it always stamps "now" from the clock, and these tests need entries from the past.
    private suspend fun saveAt(createdAt: Instant, name: String, calories: Int) {
        val epochDay = createdAt.atZone(manila).toLocalDate().toEpochDay() // same rule as SaveFoodEntryUseCase
        repository.save(name, calories, createdAt, epochDay)
    }

    @Test
    fun `since is exactly 30 days before now`() = runTest {
        val cutoff = now.minus(Duration.ofDays(30))
        saveAt(cutoff, "Exactly 30 days old", 100) // on the boundary → kept
        saveAt(cutoff.minusSeconds(1), "One second too old", 999) // just past the boundary → dropped
        saveAt(now, "Today", 200) // recent → kept

        val totals = ObserveDailyTotalsUseCase(repository, clock)().first()

        // Newest day first; the 999 kcal entry must not appear anywhere.
        assertEquals(
            listOf(
                DailyTotal(date = now.atZone(manila).toLocalDate(), totalCalories = 200),
                DailyTotal(date = cutoff.atZone(manila).toLocalDate(), totalCalories = 100),
            ),
            totals,
        )
    }

    @Test
    fun `sums calories per day`() = runTest {
        saveAt(now, "Breakfast", 300)
        saveAt(now.plusSeconds(60), "Lunch", 500)

        val totals = ObserveDailyTotalsUseCase(repository, clock)().first()

        assertEquals(listOf(DailyTotal(now.atZone(manila).toLocalDate(), 800)), totals)
    }
}
