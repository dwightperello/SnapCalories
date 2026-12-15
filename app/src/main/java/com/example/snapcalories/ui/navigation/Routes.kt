package com.example.snapcalories.ui.navigation

import kotlinx.serialization.Serializable

/**
 * The app's destinations ("routes"), one small type per screen. This file is the map of the app:
 * read it to know which screens exist and what each one needs to be opened.
 *
 * Why types instead of strings like "day/{id}"? The compiler checks them: you can't typo a route or
 * pass the wrong kind of argument. Navigation turns the object into text behind the scenes (that's
 * what `@Serializable` is for) and turns it back into an object on the receiving side.
 *
 *  - `object` = a screen that needs no input.
 *  - `data class` = a screen that needs input; the properties ARE the arguments.
 */

@Serializable
object TodayRoute

@Serializable
object HistoryRoute

// Opened from History with the tapped day. `epochDay` = days since 1970-01-01, the same number the
// database stores. Used from Session 5b (the Day detail screen).
@Serializable
data class DayDetailRoute(val epochDay: Long)
