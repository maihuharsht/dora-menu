package com.harshit.doramenu.data

import java.time.LocalDate
import java.time.LocalTime

data class MenuChoice(
    val hostel: Int,
    val mess: Int,
) {
    init {
        require(hostel in 1..2) { "Hostel must be 1 (Men) or 2 (Ladies)." }
        require(mess in 1..3) { "Mess must be 1 (Special), 2 (Veg), or 3 (Non-Veg)." }
    }

    val hostelLabel: String
        get() = if (hostel == 1) "Men's Hostel" else "Ladies' Hostel"

    val messLabel: String
        get() = when (mess) {
            1 -> "Special Mess"
            2 -> "Veg Mess"
            else -> "Non-Veg Mess"
        }
}

data class MenuFeed(
    val hostel: Int,
    val mess: Int,
    val days: List<DayMenu>,
)

data class DayMenu(
    val date: LocalDate,
    val meals: List<MealMenu>,
)

data class MealMenu(
    val type: Int,
    val rawItems: String,
) {
    val items: List<String>
        get() = rawItems.split(',').map(String::trim).filter(String::isNotBlank)
}

enum class MealKind(val feedType: Int, val label: String) {
    BREAKFAST(1, "Breakfast"),
    LUNCH(2, "Lunch"),
    SNACKS(3, "Snacks"),
    DINNER(4, "Dinner");

    companion object {
        fun fromFeedType(type: Int): MealKind? = entries.firstOrNull { it.feedType == type }
    }
}

enum class MealStatus {
    NOW_SERVING,
    UP_NEXT,
}

data class UpcomingMeal(
    val date: LocalDate,
    val kind: MealKind,
    val items: List<String>,
    val start: LocalTime,
    val end: LocalTime,
    val status: MealStatus,
)

data class MenuLoadResult(
    val feed: MenuFeed?,
    val fromCache: Boolean,
    val lastUpdatedMillis: Long?,
    val message: String? = null,
)
