package com.harshit.doramenu.data

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object NextMealResolver {
    val campusZone: ZoneId = ZoneId.of("Asia/Kolkata")

    private data class MealWindow(val kind: MealKind, val start: LocalTime, val end: LocalTime)

    private fun windowsFor(date: LocalDate): List<MealWindow> {
        val weekend = date.dayOfWeek.value == 6 || date.dayOfWeek.value == 7
        val breakfastStart = if (weekend) LocalTime.of(7, 30) else LocalTime.of(7, 0)
        val breakfastEnd = if (weekend) LocalTime.of(9, 30) else LocalTime.of(9, 0)
        return listOf(
            MealWindow(MealKind.BREAKFAST, breakfastStart, breakfastEnd),
            MealWindow(MealKind.LUNCH, LocalTime.of(12, 30), LocalTime.of(14, 30)),
            MealWindow(MealKind.SNACKS, LocalTime.of(16, 30), LocalTime.of(18, 15)),
            MealWindow(MealKind.DINNER, LocalTime.of(19, 0), LocalTime.of(21, 0)),
        )
    }

    /**
     * Returns the meal currently being served, otherwise the earliest future meal
     * whose date and meal entry are present in the published VIT menu feed.
     * Missing dates are deliberately not predicted or fabricated.
     */
    fun find(feed: MenuFeed, now: LocalDateTime = LocalDateTime.now(campusZone)): UpcomingMeal? {
        val daysByDate = feed.days.associateBy(DayMenu::date)

        for (offset in 0..31) {
            val date = now.toLocalDate().plusDays(offset.toLong())
            val day = daysByDate[date] ?: continue
            val mealByType = day.meals.associateBy(MealMenu::type)

            for (window in windowsFor(date)) {
                val menuEntry = mealByType[window.kind.feedType] ?: continue
                val items = menuEntry.items
                if (items.isEmpty()) continue

                val startAt = date.atTime(window.start)
                val endAt = date.atTime(window.end)
                val status = when {
                    now >= startAt && now < endAt -> MealStatus.NOW_SERVING
                    startAt > now -> MealStatus.UP_NEXT
                    else -> null
                } ?: continue

                return UpcomingMeal(
                    date = date,
                    kind = window.kind,
                    items = items,
                    start = window.start,
                    end = window.end,
                    status = status,
                )
            }
        }
        return null
    }

    fun countdownLabel(meal: UpcomingMeal, now: LocalDateTime = LocalDateTime.now(campusZone)): String {
        if (meal.status == MealStatus.NOW_SERVING) return "NOW SERVING"
        val startAt = meal.date.atTime(meal.start)
        val minutes = Duration.between(now, startAt).toMinutes().coerceAtLeast(0)
        val whenLabel = when (meal.date) {
            now.toLocalDate() -> "TODAY"
            now.toLocalDate().plusDays(1) -> "TOMORROW"
            else -> meal.date.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, java.util.Locale.ENGLISH).uppercase(java.util.Locale.ROOT)
        }
        val timeLabel = meal.start.format(java.time.format.DateTimeFormatter.ofPattern("h:mm a", java.util.Locale.ENGLISH))
        val relative = when {
            minutes < 60 -> "in ${minutes}m"
            else -> "in ${minutes / 60}h ${minutes % 60}m"
        }
        return "$whenLabel · $relative · $timeLabel"
    }
}
