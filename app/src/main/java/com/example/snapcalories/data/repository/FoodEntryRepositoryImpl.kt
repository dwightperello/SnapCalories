package com.example.snapcalories.data.repository

import com.example.snapcalories.data.local.FoodEntryDao
import com.example.snapcalories.data.local.FoodEntryEntity
import com.example.snapcalories.domain.model.DailyTotal
import com.example.snapcalories.domain.model.FoodEntry
import com.example.snapcalories.domain.repository.FoodEntryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

/**
 * The real `FoodEntryRepository`, backed by Room. Its job is translation: domain types in/out,
 * database types (Entity, epoch millis, DayTotalRow) only inside this file.
 * `@Inject constructor` → Hilt can build it; RepositoryModule `@Binds` it to the interface.
 */
class FoodEntryRepositoryImpl @Inject constructor(
    private val dao: FoodEntryDao,
) : FoodEntryRepository {

    // Two different `map`s: Flow.map transforms each emitted LIST; List.map transforms each ITEM in it.
    override fun observeEntriesForDay(date: LocalDate): Flow<List<FoodEntry>> =
        dao.observeByDay(date.toEpochDay()).map { list -> list.map { it.toDomain() } }

    // Why the map: the DAO gives DayTotalRow (day as a number); the app wants DailyTotal (a real date).
    override fun observeDailyTotals(since: Instant): Flow<List<DailyTotal>> =
        dao.observeDailyTotals(since.toEpochMilli()).map { rows ->
            rows.map { DailyTotal(LocalDate.ofEpochDay(it.epochDay), it.totalCalories) }
        }

    override suspend fun save(
        foodName: String,
        calories: Int,
        createdAt: Instant,
        epochDay: Long,
    ) {
        // Why Entity, not FoodEntry: the DAO stores the database shape.
        // `id` is left out so it stays 0 and Room picks the next free one.
        val entity = FoodEntryEntity(
            foodName = foodName,
            calories = calories,
            createdAt = createdAt.toEpochMilli(), // the column is a Long
            epochDay = epochDay,
        )
        dao.insert(entity)
    }

    override suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    override suspend fun deleteOlderThan(cutoff: Instant): Int {
        return dao.deleteOlderThan(cutoff.toEpochMilli()) // how many rows were deleted
    }
}

// Why: Room returns the storage shape (FoodEntryEntity), but the app works with FoodEntry.
// Mapping here keeps database details out of the screens. `private` = only this file needs it.
private fun FoodEntryEntity.toDomain() = FoodEntry(
    id = id,
    foodName = foodName,
    calories = calories,
    createdAt = Instant.ofEpochMilli(createdAt), // stored as a Long, used as an Instant
    epochDay = epochDay,
)