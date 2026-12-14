package com.example.snapcalories.domain.usecase

import com.example.snapcalories.domain.repository.FoodEntryRepository
import java.time.Clock
import javax.inject.Inject

/**
 * Saves a food the user confirmed. The caller only gives WHAT was eaten; this use case decides WHEN
 * (the app's rule), so every screen saves entries the same way.
 *
 * - `clock.instant()` instead of `Instant.now()`: tests inject a fixed clock (e.g. 23:59 in Manila).
 * - `epochDay` = the user's LOCAL calendar day. An Instant has no timezone, so we place it in the
 *   clock's zone first: 23:59 in Manila is still Sep 30 locally, even though it's 15:59 UTC.
 * - `atZone(...).toLocalDate()` instead of `LocalDate.ofInstant(...)`: ofInstant needs API 34,
 *   our minSdk is 26 → it would crash on older phones.
 */
class SaveFoodEntryUseCase @Inject constructor(
    private val repository: FoodEntryRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(foodName: String, calories: Int) {
        val createdAt = clock.instant()
        val epochDay = createdAt.atZone(clock.zone).toLocalDate().toEpochDay()
        repository.save(foodName, calories, createdAt, epochDay)
    }
}
