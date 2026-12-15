package com.example.snapcalories.ui.daydetail

import com.example.snapcalories.domain.model.FoodEntry
import com.example.snapcalories.ui.base.UiEvent
import com.example.snapcalories.ui.base.UiSideEffect
import com.example.snapcalories.ui.base.UiState
import java.time.LocalDate

object DayDetailContract {
    data class State(
        val date: LocalDate,
        val entries: List<FoodEntry> = emptyList(),
        val totalCalories: Int = 0,
        val isLoading: Boolean = true
    ) : UiState

    sealed interface Event: UiEvent{
        data class DeleteEntry(val id:Long): Event
    }

    sealed interface Effect: UiSideEffect{

    }
}