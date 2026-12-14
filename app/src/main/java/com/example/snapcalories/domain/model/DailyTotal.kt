package com.example.snapcalories.domain.model

import java.time.LocalDate

/**
 * One row of the History screen: "Sep 28 · 1,850 kcal".
 *
 * Domain version of the database's `DayTotalRow`. The database stores the day as a number (`epochDay`)
 * because that's easy to group and compare in SQL; the rest of the app gets a real `LocalDate`, which is
 * readable and easy to format. The repository converts between the two.
 */
data class DailyTotal(
    val date: LocalDate,
    val totalCalories: Int,
)
