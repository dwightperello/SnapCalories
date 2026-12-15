package com.example.snapcalories.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Padding for the screens' card lists, so Today, History and Day detail line up the same way.
 *
 * Starts from the Scaffold's `innerPadding` (space taken by the toolbar and system bars) and adds the
 * app's own breathing room: 16dp on the sides, a little above the first card, and `bottomExtra` below the
 * last one (Today passes more so the camera button never covers the last entry).
 */
fun cardListPadding(innerPadding: PaddingValues, bottomExtra: Dp = 16.dp): PaddingValues =
    PaddingValues(
        start = 16.dp,
        end = 16.dp,
        top = innerPadding.calculateTopPadding() + 8.dp,
        bottom = innerPadding.calculateBottomPadding() + bottomExtra,
    )
