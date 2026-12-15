package com.example.snapcalories.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.snapcalories.R // OUR app's R (our drawables) — not androidx.compose.ui.R
import com.example.snapcalories.domain.model.FoodEntry
import com.example.snapcalories.ui.theme.SnapCaloriesTheme
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// "12:30 PM". `withZone` is needed because an Instant has no timezone: we show the time on the phone's clock.
// Created once, not on every redraw.
private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a").withZone(ZoneId.systemDefault())

/**
 * One food in a list, as a rounded card: name + time on the left, kcal and a delete button on the right.
 * Shared by Today and Day detail.
 * Stateless: data in (`entry`), clicks out (`onDelete`) — the caller decides what "delete" means.
 */
@Composable
fun FoodEntryRow(
    entry: FoodEntry,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        // ListItem = Material's standard row (headline, supporting text, trailing slot). Its own background
        // is made transparent so the Card's colour shows through.
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            headlineContent = { Text(entry.foodName, fontWeight = FontWeight.SemiBold) },
            supportingContent = { Text(timeFormatter.format(entry.createdAt)) },
            trailingContent = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${entry.calories} kcal",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                    IconButton(onClick = onDelete) {
                        // contentDescription = what TalkBack reads aloud; say what the button does.
                        Icon(painterResource(R.drawable.ic_delete), contentDescription = "Delete ${entry.foodName}")
                    }
                }
            },
        )
    }
}

@Preview
@Composable
private fun FoodEntryRowPreview() {
    SnapCaloriesTheme {
        FoodEntryRow(
            entry = FoodEntry(id = 1, foodName = "Chicken adobo", calories = 450, createdAt = Instant.EPOCH, epochDay = 0),
            onDelete = {},
        )
    }
}
