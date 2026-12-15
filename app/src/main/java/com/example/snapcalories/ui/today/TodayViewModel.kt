package com.example.snapcalories.ui.today

import com.example.snapcalories.domain.usecase.DeleteFoodEntryUseCase
import com.example.snapcalories.domain.usecase.ObserveEntriesForDayUseCase
import com.example.snapcalories.domain.usecase.SaveFoodEntryUseCase
import com.example.snapcalories.ui.base.OrbitViewModel
import com.example.snapcalories.ui.today.TodayContract.Effect
import com.example.snapcalories.ui.today.TodayContract.Event
import com.example.snapcalories.ui.today.TodayContract.State
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Brain of the Today screen. Receives Events, updates State, posts Effects. No UI code here
 * (no Compose, no Context, no navigation) → it can be unit-tested on the plain JVM.
 *
 * - `@HiltViewModel`: Hilt may create this ViewModel → the screen gets it with `hiltViewModel()`.
 * - `@Inject constructor(...)`: "Hilt, build me with these." Hilt already knows how to build each use
 *   case (they have `@Inject constructors` too), so it passes them in automatically.
 * - `OrbitViewModel<State, Event, Effect>(State())`: fill the base class's 3 slots with Today's
 *   Contract types, and start from `State()` (empty list, 0 kcal, loading).
 */
@HiltViewModel
class TodayViewModel @Inject constructor(
    private val observeEntriesForDay: ObserveEntriesForDayUseCase,
    private val deleteFoodEntry: DeleteFoodEntryUseCase,
    private val saveFoodEntry: SaveFoodEntryUseCase, // TEMPORARY: only for the AddTestEntry debug event.
) : OrbitViewModel<State, Event, Effect>(State()) {

    // Start-up work: runs once when the screen first subscribes (in tests: runOnCreate()).
    //
    // The database is the single source of truth. We never edit `state.entries` ourselves; we just
    // listen to Room's Flow. Save/delete → Room changes → the Flow emits a new list → state updates.
    //
    // - `intent { }`: a unit of Orbit work (it gives us a coroutine, so we can `collect`).
    // - `repeatOnSubscription { }`: collect only while the UI is observing; stop in the background and
    //   restart when the screen comes back (no wasted work while the app is hidden).
    // - `reduce { }`: swap the State. We're already inside an intent, so no need for `setState`
    //   (that would start a second intent).
    // - The total is recalculated from the list each time, so it can never drift out of sync.
    // - Note: "today" is picked once, when collection starts. If the app stays open past midnight the
    //   list keeps showing yesterday until the screen resubscribes. Fine for now.
    override fun onCreate() {
        intent {
            repeatOnSubscription {
                observeEntriesForDay().collect { entries ->
                    reduce {
                        state.copy(
                            entries = entries,
                            totalCalories = entries.sumOf { it.calories },
                            isLoading = false, // first emission (even an empty list) = loading is done.
                        )
                    }
                }
            }
        }
    }

    // One branch per Event. `Event` is sealed, so the compiler forces every case to be handled.
    override fun onEvent(event: Event) {
        when (event) {
            // Camera comes in Task 6. `Unit` = "do nothing, on purpose".
            Event.CameraClicked -> Unit
            // Don't navigate here — tell the Screen to do it, once.
            Event.HistoryClicked -> postEffect(Effect.NavigateToHistory)
            // `is` because DeleteEntry is a class carrying data (the id); after `is`, Kotlin
            // "smart casts" `event` so `event.id` is available. The objects above match by equality.
            // We only tell the database to delete; the Flow in onCreate then emits the shorter list
            // and the State updates by itself. `intent { }` gives the coroutine the suspend call needs.
            is Event.DeleteEntry -> intent { deleteFoodEntry(event.id) }
            // TEMPORARY (remove in Task 6 when the camera can create real entries).
            Event.AddTestEntry -> intent { saveFoodEntry("Test food", 250) }
        }
    }
}
