package com.example.snapcalories.ui.daydetail

import androidx.lifecycle.SavedStateHandle
import com.example.snapcalories.domain.usecase.DeleteFoodEntryUseCase
import com.example.snapcalories.domain.usecase.ObserveEntriesForDayUseCase
import com.example.snapcalories.ui.base.OrbitViewModel
import com.example.snapcalories.ui.daydetail.DayDetailContract.Effect
import com.example.snapcalories.ui.daydetail.DayDetailContract.Event
import com.example.snapcalories.ui.daydetail.DayDetailContract.State
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import javax.inject.Inject

/**
 * Brain of the Day detail screen: the foods of ONE day (the day the user tapped in History), with delete.
 * Same recipe as TodayViewModel; the only new part is learning WHICH day to show.
 *
 * - `SavedStateHandle`: a small bag Android keeps for this ViewModel. When the NavHost opens
 *   `DayDetailRoute(epochDay)`, it stores the route's arguments in it. Hilt hands it to
 *   `@HiltViewModel` constructors automatically, already filled for this screen.
 * - The key is the route's property name (`epochDay`). We read it directly instead of using
 *   `toRoute<DayDetailRoute>()`: that function builds an Android Bundle inside, which doesn't work in
 *   plain JVM unit tests. The price is a string that must match the route; DayDetailViewModelTest has
 *   a test that fails if they ever drift apart.
 * - The day goes into the INITIAL State (the base-class call below can use constructor parameters), so
 *   `state.date` is right from the very first frame and is the single place that holds the day.
 */
@HiltViewModel
class DayDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeEntriesForDay: ObserveEntriesForDayUseCase,
    private val deleteFoodEntry: DeleteFoodEntryUseCase,
) : OrbitViewModel<State, Event, Effect>(
    State(date = LocalDate.ofEpochDay(checkNotNull(savedStateHandle.get<Long>(EPOCH_DAY_KEY)))),
) {

    // Listen to Room while the screen is visible. Unlike Today, we pass the day explicitly
    // (`state.date`, set from the route) instead of using the use case's "today" default.
    override fun onCreate() {
        intent {
            val date = state.date
            repeatOnSubscription {
                observeEntriesForDay(date).collect { entries ->
                    reduce {
                        state.copy(
                            entries = entries,
                            totalCalories = entries.sumOf { it.calories }, // from the list: can't drift.
                            isLoading = false,
                        )
                    }
                }
            }
        }
    }

    override fun onEvent(event: Event) {
        when (event) {
            // Only tell the database; the Flow in onCreate emits the shorter list and State updates.
            is Event.DeleteEntry -> intent { deleteFoodEntry(event.id) }
        }
    }
}

// Must equal the name of DayDetailRoute's property (checked by a test).
internal const val EPOCH_DAY_KEY = "epochDay"
