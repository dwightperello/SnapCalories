package com.example.snapcalories.ui.history

import com.example.snapcalories.domain.usecase.ObserveDailyTotalsUseCase
import com.example.snapcalories.ui.base.OrbitViewModel
import com.example.snapcalories.ui.history.HistoryContract.Effect
import com.example.snapcalories.ui.history.HistoryContract.Event
import com.example.snapcalories.ui.history.HistoryContract.State
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Brain of the History screen: one calorie total per day (last 30 days), and which day the user tapped.
 * Same recipe as TodayViewModel. The 30-day window and the Clock live in ObserveDailyTotalsUseCase,
 * and the newest-first order comes from the repository, so neither is handled here.
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val observeDailyTotals: ObserveDailyTotalsUseCase,
) : OrbitViewModel<State, Event, Effect>(State()) {
    // Listen to Room while the screen is visible: every database change → a new `days` list.
    override fun onCreate() {
        intent {
            repeatOnSubscription {
                observeDailyTotals().collect { days ->
                    reduce { state.copy(days = days, isLoading = false) }
                }
            }
        }
    }

    override fun onEvent(event: Event) {
       when(event){
          // `is` because DayClicked carries data (the day). We don't navigate here; we post an
          // Effect and the Screen does it.
          is Event.DayClicked -> postEffect(Effect.NavigateToDay(event.epochDay))
       }
    }

}