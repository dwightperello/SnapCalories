package com.example.snapcalories.ui.history

import com.example.snapcalories.domain.model.DailyTotal
import com.example.snapcalories.domain.usecase.ObserveDailyTotalsUseCase
import com.example.snapcalories.fake.FakeFoodEntryRepository
import com.example.snapcalories.ui.history.HistoryContract.Effect
import com.example.snapcalories.ui.history.HistoryContract.Event
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.orbitmvi.orbit.test.testWithInternalState
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/**
 * Unit tests for HistoryViewModel — plain JVM, fake repository, frozen clock (same recipe as the
 * Today tests). "Now" is 30 Sep 2026 12:00 in Manila.
 */
class HistoryViewModelTest {

    private val manila = ZoneId.of("Asia/Manila")
    private val now: Instant = ZonedDateTime.of(2026, 9, 30, 12, 0, 0, 0, manila).toInstant()
    private val clock = Clock.fixed(now, manila)

    private val repository = FakeFoodEntryRepository()

    private fun createViewModel() = HistoryViewModel(
        observeDailyTotals = ObserveDailyTotalsUseCase(repository, clock),
    )

    // Saves an entry `daysAgo` days before "now". Direct repository.save because the entries must be in
    // the past (SaveFoodEntryUseCase always stamps "now").
    private suspend fun saveDaysAgo(daysAgo: Long, name: String, calories: Int) {
        val createdAt = now.minus(Duration.ofDays(daysAgo))
        repository.save(name, calories, createdAt, createdAt.atZone(manila).toLocalDate().toEpochDay())
    }

    private fun day(daysAgo: Long): LocalDate = now.minus(Duration.ofDays(daysAgo)).atZone(manila).toLocalDate()

    @Test
    fun `shows daily totals newest first`() = runTest {
        // ARRANGE: saved OLDEST first on purpose, so the test fails if the order isn't fixed somewhere.
        saveDaysAgo(2, "Old lunch", 300)
        saveDaysAgo(2, "Old dinner", 400) // same day as above → one total of 700
        saveDaysAgo(0, "Today", 500)
        saveDaysAgo(1, "Yesterday", 600)

        createViewModel().testWithInternalState(this) {
            runOnCreate()

            val loaded = awaitInternalState()
            assertEquals(
                listOf(
                    DailyTotal(day(0), 500),
                    DailyTotal(day(1), 600),
                    DailyTotal(day(2), 700),
                ),
                loaded.days,
            )
            assertFalse(loaded.isLoading)

            // The Flow keeps listening, so end the test explicitly.
            cancelAndIgnoreRemainingItems()
        }
    }

    @Test
    fun `DayClicked posts NavigateToDay`() = runTest {
        createViewModel().testWithInternalState(this) {
            // ACT: user taps a day row. The row knows its day as an epochDay number.
            containerHost.onEvent(Event.DayClicked(epochDay = 20_000))

            // ASSERT: the ViewModel doesn't navigate; it posts a one-time Effect carrying the same day.
            expectSideEffect(Effect.NavigateToDay(epochDay = 20_000))
        }
    }
}
