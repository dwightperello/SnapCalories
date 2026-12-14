package com.example.snapcalories.domain.usecase

import com.example.snapcalories.domain.repository.FoodEntryRepository
import javax.inject.Inject

/**
 * Use case = ONE thing the app can do, as a small class. ViewModels call use cases, never the repository
 * directly → the app's rules live in one findable place, and ViewModels stay thin.
 *
 * This one is a simple pass-through (no rules yet), but keeping it means every ViewModel talks to the
 * domain the same way. If deleting ever needs a rule (e.g. also delete the photo), only this file changes.
 *
 * `operator fun invoke` lets you call the object like a function: `deleteFoodEntry(id)`.
 */
class DeleteFoodEntryUseCase @Inject constructor(
    private val repository: FoodEntryRepository,
) {
    suspend operator fun invoke(id: Long) = repository.delete(id)
}
