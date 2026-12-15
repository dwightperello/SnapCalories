package com.example.snapcalories.domain.usecase

import com.example.snapcalories.domain.model.FoodEntry
import com.example.snapcalories.domain.repository.FoodEntryRepository
import kotlinx.coroutines.flow.Flow
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/**
 * Live list of one day's foods (Today screen, Day detail screen).
 *
 * - Returns a `Flow`, not a list: the screen keeps listening and updates by itself after a save/delete.
 *   No `suspend` needed — creating a Flow is instant; the work happens when someone collects it.
 * - Default `date = LocalDate.now(clock)`: "today" comes from the injected Clock, never from the system
 *   directly, so tests can pin "today" to any date. (`LocalDate.now(clock)` is fine on API 26.)
 */
class ObserveEntriesForDayUseCase @Inject constructor(
    private val repository: FoodEntryRepository,
    private val clock: Clock,
) {
    operator fun invoke(date: LocalDate = LocalDate.now(clock)): Flow<List<FoodEntry>> =
        repository.observeEntriesForDay(date)
}
