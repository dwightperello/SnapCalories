package com.example.snapcalories.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.snapcalories.ui.daydetail.DayDetailScreen
import com.example.snapcalories.ui.history.HistoryScreen
import com.example.snapcalories.ui.today.TodayScreen

/**
 * The app's "switchboard": decides WHICH screen is showing and moves between them.
 * Called once from MainActivity.
 *
 * Three parts:
 *  1. `navController` = the remote control + the history of screens visited (the "back stack").
 *     `navigate(x)` puts screen x on top; `popBackStack()` removes the top one (= back).
 *  2. `NavHost` = the frame that shows whichever screen is on top of the back stack.
 *  3. `composable<Route> { }` = one entry per screen: "when the route is X, show this composable".
 *
 * This is the ONLY place that knows about the NavController. Screens don't: they get plain lambdas
 * ("go to history", "go back") and have no idea how navigation works. That keeps them previewable
 * and testable, and the whole navigation graph visible in this one file.
 *
 * The full flow when the user taps a History icon:
 *   tap → TodayScreen sends Event.HistoryClicked → TodayViewModel posts Effect.NavigateToHistory
 *       → TodayScreen's collectSideEffect calls onNavigateToHistory()   (the lambda we pass below)
 *       → navController.navigate(HistoryRoute) → NavHost swaps the screen.
 */
@Composable
fun SnapCaloriesNavHost() {
    // `remember…` = created once and kept across redraws and rotation (a plain `val` would reset).
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = TodayRoute, // First screen when the app opens.
    ) {
        composable<TodayRoute> {
            TodayScreen(
                onNavigateToHistory = { navController.navigate(HistoryRoute) },
            )
        }

        composable<HistoryRoute> {
            HistoryScreen(
                // Back arrow: remove History from the top of the stack → Today is visible again.
                onBack = { navController.popBackStack() },
                // The day travels inside the route object; DayDetailViewModel reads it back out.
                onNavigateToDay = { epochDay -> navController.navigate(DayDetailRoute(epochDay)) },
            )
        }

        composable<DayDetailRoute> {
            // No argument passed here: DayDetailViewModel gets `epochDay` from the route by itself.
            DayDetailScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
