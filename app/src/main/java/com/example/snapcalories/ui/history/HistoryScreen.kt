package com.example.snapcalories.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.snapcalories.domain.model.DailyTotal
import com.example.snapcalories.ui.components.SnapTopBar
import com.example.snapcalories.ui.history.HistoryContract.Effect
import com.example.snapcalories.ui.history.HistoryContract.Event
import com.example.snapcalories.ui.history.HistoryContract.State
import com.example.snapcalories.ui.theme.SnapCaloriesTheme
import org.orbitmvi.orbit.compose.collectAsState
import org.orbitmvi.orbit.compose.collectSideEffect
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// Same pattern as TodayScreen: HistoryScreen (connected) + HistoryContent (pure UI) + @Previews.

/**
 * CONNECTED screen: gets the ViewModel (Hilt), reads State, turns Effects into navigation.
 *
 * Both navigation actions come IN as lambdas. This screen only knows WHEN to go back or open a day;
 * the NavHost decides HOW (`navController.popBackStack()` / `navigate(DayDetailRoute(epochDay))`).
 */
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onNavigateToDay: (epochDay: Long) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.collectAsState()

    // The ViewModel posts NavigateToDay once per tap; we forward it to the caller.
    viewModel.collectSideEffect { effect ->
        when (effect) {
            is Effect.NavigateToDay -> onNavigateToDay(effect.epochDay)
        }
    }

    HistoryContent(state = state, onBack = onBack, onEvent = viewModel::onEvent)
}

/**
 * PURE UI: draws whatever State it's given, reports taps as Events. No ViewModel → previewable.
 * `onBack` is a plain parameter (not an Event): going back is pure navigation, no logic to test.
 */
@Composable
fun HistoryContent(
    state: State,
    onBack: () -> Unit,
    onEvent: (Event) -> Unit,
) {
    Scaffold(
        topBar = { SnapTopBar(title = "History", onBack = onBack) },
    ) { innerPadding ->
        // innerPadding = space taken by the toolbar/system bars; apply it in EVERY branch.
        when {
            state.isLoading -> {
                Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            state.days.isEmpty() -> {
                Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Text("Nothing logged in the last 30 days")
                }
            }

            else -> {
                LazyColumn(contentPadding = innerPadding) {
                    // `key` = the date, so Compose knows which row is which when the list changes.
                    items(state.days, key = { it.date.toEpochDay() }) { day ->
                        DayRow(
                            day = day,
                            onClick = { onEvent(Event.DayClicked(day.date.toEpochDay())) },
                        )
                    }
                }
            }
        }
    }
}

// Shown as "Sep 28". Created once, not on every redraw.
private val dayFormatter = DateTimeFormatter.ofPattern("MMM d")

/**
 * One History row: "Sep 28 · 1,850 kcal". Only used on this screen, so it lives in this file
 * (shared composables go in ui/components/).
 * The Event carries the day as an epochDay number, the same format the database and routes use.
 */
@Composable
private fun DayRow(
    day: DailyTotal,
    onClick: () -> Unit,
) {
    ListItem(
        // clickable on the whole row, not just the text.
        modifier = Modifier.clickable(onClick = onClick),
        headlineContent = {
            // "%,d" adds the thousands separator: 1850 → "1,850".
            Text("${day.date.format(dayFormatter)} · ${"%,d".format(day.totalCalories)} kcal")
        },
    )
}

// Previews: give HistoryContent a fake State — no ViewModel, no Hilt. One per case.

@Preview(name = "Loaded", showSystemUi = true)
@Composable
private fun HistoryContentLoadedPreview() {
    SnapCaloriesTheme {
        HistoryContent(
            state = State(
                days = listOf(
                    DailyTotal(LocalDate.of(2026, 9, 30), 1850),
                    DailyTotal(LocalDate.of(2026, 9, 29), 2100),
                    DailyTotal(LocalDate.of(2026, 9, 28), 640),
                ),
                isLoading = false,
            ),
            onBack = {},
            onEvent = {},
        )
    }
}

@Preview(name = "Empty", showSystemUi = true)
@Composable
private fun HistoryContentEmptyPreview() {
    SnapCaloriesTheme {
        HistoryContent(state = State(isLoading = false), onBack = {}, onEvent = {})
    }
}

@Preview(name = "Loading", showSystemUi = true)
@Composable
private fun HistoryContentLoadingPreview() {
    SnapCaloriesTheme {
        HistoryContent(state = State(), onBack = {}, onEvent = {})
    }
}
