package com.example.snapcalories.ui.history

import com.example.snapcalories.domain.model.DailyTotal
import com.example.snapcalories.ui.base.UiEvent
import com.example.snapcalories.ui.base.UiSideEffect
import com.example.snapcalories.ui.base.UiState

object HistoryContract{
    data class State(
        val days: List<DailyTotal> = emptyList(),
        val isLoading: Boolean = true,
    ) : UiState

    sealed interface Event : UiEvent{
        data class DayClicked(val epochDay: Long) : Event
    }

    sealed interface Effect : UiSideEffect{
        data class NavigateToDay(val epochDay: Long) :Effect
    }
}