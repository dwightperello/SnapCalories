package com.example.snapcalories.domain.usecase

import com.example.snapcalories.domain.model.DailyTotal
import com.example.snapcalories.domain.repository.FoodEntryRepository
import kotlinx.coroutines.flow.Flow
import java.time.Clock
import java.time.Duration
import javax.inject.Inject

/**
 * History screen's data: one total per day, but only for the last 30 days.
 *
 * - 30 days matches the cleanup job (entries are deleted 30 days after creation), so History never
 *   shows a day that's about to vanish.
 * - The repository already returns a `Flow`, so we just pass it through. No casts, no local variable:
 *   a Flow is not a List, and `as List<...>` on it would crash at runtime.
 * - The clock is injected (not `Instant.now()`) so tests can freeze time.
 */
class ObserveDailyTotalsUseCase @Inject constructor(
    private val repository: FoodEntryRepository,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<List<DailyTotal>> =
        repository.observeDailyTotals(since = clock.instant().minus(RETENTION))
}

// Top-level + private = visible only in this file, no companion object needed.
private val RETENTION: Duration = Duration.ofDays(30)
