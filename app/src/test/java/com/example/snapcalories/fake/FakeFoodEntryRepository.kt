package com.example.snapcalories.fake

import com.example.snapcalories.domain.model.DailyTotal
import com.example.snapcalories.domain.model.FoodEntry
import com.example.snapcalories.domain.repository.FoodEntryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate

/**
 * A FAKE = a small, real, working implementation for tests — here an in-memory list instead of Room.
 * (A MOCK would be a library object you script: "when X is called, return Y". Fakes are plain Kotlin,
 * easier to read, and reusable across many tests — e.g. the ViewModel tests in Session 4c.)
 *
 * Lives in `src/test` → never shipped in the app. No database, no emulator: tests run in milliseconds.
 */
class FakeFoodEntryRepository : FoodEntryRepository {

    // The in-memory "table". MutableStateFlow → anyone observing gets the new list on every change,
    // just like Room's live Flows.
    private val entries = MutableStateFlow<List<FoodEntry>>(emptyList())
    private var nextId = 1L // imitates Room's autoGenerate

    // Read-only views for assertions: tests check what was saved / deleted.
    val savedEntries: List<FoodEntry> get() = entries.value
    val deletedIds = mutableListOf<Long>()

    override fun observeEntriesForDay(date: LocalDate): Flow<List<FoodEntry>> =
        entries.map { all ->
            all.filter { it.epochDay == date.toEpochDay() }
                .sortedByDescending { it.createdAt } // same order as the real DAO: newest first
        }

    // Same rules as the DAO's SQL: only entries since `since`, one total per day, newest day first.
    override fun observeDailyTotals(since: Instant): Flow<List<DailyTotal>> =
        entries.map { all ->
            all.filter { it.createdAt >= since }
                .groupBy { it.epochDay }
                .map { (epochDay, dayEntries) ->
                    DailyTotal(LocalDate.ofEpochDay(epochDay), dayEntries.sumOf { it.calories })
                }
                .sortedByDescending { it.date }
        }

    override suspend fun save(foodName: String, calories: Int, createdAt: Instant, epochDay: Long) {
        entries.value = entries.value + FoodEntry(nextId++, foodName, calories, createdAt, epochDay)
    }

    override suspend fun delete(id: Long) {
        deletedIds += id
        entries.value = entries.value.filterNot { it.id == id }
    }

    override suspend fun deleteOlderThan(cutoff: Instant): Int {
        val (old, kept) = entries.value.partition { it.createdAt < cutoff }
        entries.value = kept
        return old.size
    }
}
