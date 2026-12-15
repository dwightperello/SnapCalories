package com.example.snapcalories.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.snapcalories.ui.theme.SnapCaloriesTheme

/**
 * A circular progress ring with a slot in the middle for any content (text, an icon...).
 *
 * - `progress` = 0f..1f (0 = empty ring, 1 = full circle). Values above 1 are clamped to a full ring.
 * - `isOver` switches the arc to the error colour (used when the daily goal is exceeded).
 * - The arc animates to its new value, so adding or deleting an entry makes the ring move smoothly.
 *
 * Stateless: the caller decides what the numbers mean; the ring only draws them.
 */
@Composable
fun CalorieRing(
    progress: Float,
    modifier: Modifier = Modifier,
    isOver: Boolean = false,
    size: Dp = 120.dp,
    strokeWidth: Dp = 12.dp,
    trackColor: Color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f),
    content: @Composable () -> Unit,
) {
    // Smoothly animate from the old value to the new one instead of jumping.
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        label = "calorie ring progress",
    )
    val arcColor = if (isOver) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            // Draw inside the canvas by half the stroke, otherwise the thick line would be cut at the edges.
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            val inset = strokeWidth.toPx() / 2
            val arcSize = Size(this.size.width - strokeWidth.toPx(), this.size.height - strokeWidth.toPx())
            val topLeft = Offset(inset, inset)

            // Background track: the full circle.
            drawArc(color = trackColor, startAngle = 0f, sweepAngle = 360f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
            // Progress: starts at the top (-90°) and goes clockwise.
            drawArc(color = arcColor, startAngle = -90f, sweepAngle = 360f * animatedProgress, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
        }
        content()
    }
}

@Preview
@Composable
private fun CalorieRingPreview() {
    SnapCaloriesTheme {
        CalorieRing(progress = 0.65f) { androidx.compose.material3.Text("975") }
    }
}
