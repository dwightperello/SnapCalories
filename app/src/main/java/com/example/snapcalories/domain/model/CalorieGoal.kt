package com.example.snapcalories.domain.model

/**
 * The daily calorie target, in kcal. Read by the progress ring (Today, Day detail) and the History bars.
 *
 * ONE named constant instead of the number 1500 scattered around: change it here and every screen follows.
 * Later, when users should set their own goal, this becomes a value saved in settings (e.g. DataStore)
 * and read through a use case; the screens would only change where they get the number from.
 */
const val DAILY_CALORIE_GOAL = 1500
