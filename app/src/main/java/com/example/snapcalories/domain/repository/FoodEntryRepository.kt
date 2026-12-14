package com.example.snapcalories.domain.repository

import com.example.snapcalories.domain.model.DailyTotal
import com.example.snapcalories.domain.model.FoodEntry
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate

/**
 * The domain's "contract" for food data: WHAT can be done, not HOW it's stored.
 *
 * - Lives in `domain/` and uses only domain types (FoodEntry, Instant, LocalDate) — no Room imports.
 *   The real implementation (`FoodEntryRepositoryImpl`, data layer) uses Room; tests use a fake
 *   in-memory one. Use cases depend on this interface, so they don't care which one they get.
 * - Hilt hands out the real one via `@Binds` in `di/RepositoryModule`.
 * - Reads return `Flow` WITHOUT `suspend`: building a Flow is instant, and it keeps emitting new lists
 *   as the data changes. Writes are `suspend`: one-off disk work that must run off the main thread.
 */
interface FoodEntryRepository {
    fun observeEntriesForDay(date: LocalDate): Flow<List<FoodEntry>>
    fun observeDailyTotals(since: Instant): Flow<List<DailyTotal>>
    suspend fun save(foodName: String, calories: Int, createdAt: Instant, epochDay: Long)
    suspend fun delete(id: Long)
    suspend fun deleteOlderThan(cutoff: Instant): Int
}
