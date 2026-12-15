package com.example.snapcalories.ui.daydetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.snapcalories.domain.model.FoodEntry
import com.example.snapcalories.ui.components.CalorieTotalCard
import com.example.snapcalories.ui.components.FoodEntryRow
import com.example.snapcalories.ui.components.SnapTopBar
import com.example.snapcalories.ui.components.cardListPadding
import com.example.snapcalories.ui.daydetail.DayDetailContract.Event
import com.example.snapcalories.ui.daydetail.DayDetailContract.State
import com.example.snapcalories.ui.theme.SnapCaloriesTheme
import org.orbitmvi.orbit.compose.collectAsState
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// Same pattern as TodayScreen / HistoryScreen: DayDetailScreen (connected) + DayDetailContent (pure UI).

/**
 * CONNECTED screen: gets the ViewModel (Hilt) and reads State. The ViewModel already knows which day
 * to show (it read it from the route), so the screen needs no day parameter.
 *
 * No `collectSideEffect` here: this screen has no Effects (its Effect interface is empty).
 * Going back comes in as a lambda; the NavHost decides how.
 */
@Composable
fun DayDetailScreen(
    onBack: () -> Unit,
    viewModel: DayDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.collectAsState()
    DayDetailContent(state = state, onBack = onBack, onEvent = viewModel::onEvent)
}

// Toolbar title, e.g. "Sep 28, 2026". Created once, not on every redraw.
private val titleFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")

/**
 * PURE UI: draws whatever State it's given, reports taps as Events. No ViewModel → previewable.
 * Reuses the shared pieces from ui/components/ (toolbar, total card, food row) — the same ones Today uses.
 */
@Composable
fun DayDetailContent(
    state: State,
    onBack: () -> Unit,
    onEvent: (Event) -> Unit,
) {
    Scaffold(
        topBar = { SnapTopBar(title = state.date.format(titleFormatter), onBack = onBack) },
    ) { innerPadding ->
        // innerPadding = space taken by the toolbar/system bars; apply it in EVERY branch.
        when {
            state.isLoading -> {
                Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            // Also what you see after deleting the last entry of the day.
            state.entries.isEmpty() -> {
                Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                    Text("No food logged this day")
                }
            }

            else -> {
                LazyColumn(
                    contentPadding = cardListPadding(innerPadding),
                    verticalArrangement = Arrangement.spacedBy(8.dp), // gap between the cards
                ) {
                    item {
                        CalorieTotalCard(
                            totalCalories = state.totalCalories,
                            label = "Total", // The card defaults to "Today"; this isn't necessarily today.
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }
                    items(state.entries, key = { it.id }) { entry ->
                        FoodEntryRow(
                            entry = entry,
                            onDelete = { onEvent(Event.DeleteEntry(entry.id)) },
                        )
                    }
                }
            }
        }
    }
}

// Previews: a fake State, no ViewModel or Hilt needed. One per case.

@Preview(name = "Loaded", showSystemUi = true)
@Composable
private fun DayDetailContentLoadedPreview() {
    val entries = listOf(
        FoodEntry(id = 1, foodName = "Chicken adobo", calories = 450, createdAt = Instant.EPOCH, epochDay = 0),
        FoodEntry(id = 2, foodName = "Rice", calories = 200, createdAt = Instant.EPOCH, epochDay = 0),
    )
    SnapCaloriesTheme {
        DayDetailContent(
            state = State(date = LocalDate.of(2026, 9, 28), entries = entries, totalCalories = 650, isLoading = false),
            onBack = {},
            onEvent = {},
        )
    }
}

@Preview(name = "Empty", showSystemUi = true)
@Composable
private fun DayDetailContentEmptyPreview() {
    SnapCaloriesTheme {
        DayDetailContent(
            state = State(date = LocalDate.of(2026, 9, 28), isLoading = false),
            onBack = {},
            onEvent = {},
        )
    }
}

@Preview(name = "Loading", showSystemUi = true)
@Composable
private fun DayDetailContentLoadingPreview() {
    SnapCaloriesTheme {
        DayDetailContent(state = State(date = LocalDate.of(2026, 9, 28)), onBack = {}, onEvent = {})
    }
}
