package com.example.snapcalories.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.snapcalories.domain.model.DAILY_CALORIE_GOAL
import com.example.snapcalories.ui.theme.SnapCaloriesTheme

/**
 * The "hero" of Today and Day detail: a progress ring with the total in the middle, and next to it
 * how much of the daily goal is left (or how far over it you are).
 *
 * Stateless: numbers in, nothing out. `label` says which day this is ("Today", "Total"...).
 * `goal` defaults to the app-wide DAILY_CALORIE_GOAL; previews can pass another one.
 */
@Composable
fun CalorieTotalCard(
    totalCalories: Int,
    modifier: Modifier = Modifier,
    label: String = "Today",
    goal: Int = DAILY_CALORIE_GOAL,
) {
    val isOver = totalCalories > goal
    // `coerceAtLeast(1)` guards against a goal of 0 (division by zero) if it ever becomes configurable.
    val progress = totalCalories.toFloat() / goal.coerceAtLeast(1)

    Card(
        modifier = modifier.fillMaxWidth(),
        // Tinted container + matching "on" colour for text = readable in light and dark mode.
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            CalorieRing(progress = progress, isOver = isOver) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // "%,d" = thousands separator: 1850 → "1,850".
                    Text(
                        text = "%,d".format(totalCalories),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(text = "kcal", style = MaterialTheme.typography.labelMedium)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = label, style = MaterialTheme.typography.labelLarge)
                Text(
                    text = if (isOver) "%,d over".format(totalCalories - goal) else "%,d left".format(goal - totalCalories),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isOver) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(text = "of %,d kcal goal".format(goal), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Preview(name = "Under goal")
@Composable
private fun CalorieTotalCardPreview() {
    SnapCaloriesTheme {
        CalorieTotalCard(totalCalories = 950, modifier = Modifier.padding(16.dp))
    }
}

@Preview(name = "Over goal")
@Composable
private fun CalorieTotalCardOverPreview() {
    SnapCaloriesTheme {
        CalorieTotalCard(totalCalories = 1850, modifier = Modifier.padding(16.dp))
    }
}

@Preview(name = "Empty")
@Composable
private fun CalorieTotalCardEmptyPreview() {
    SnapCaloriesTheme {
        CalorieTotalCard(totalCalories = 0, modifier = Modifier.padding(16.dp))
    }
}
