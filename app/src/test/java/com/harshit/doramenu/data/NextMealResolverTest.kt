package com.harshit.doramenu.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class NextMealResolverTest {
    private fun sampleFeed(date: LocalDate, breakfast: String = "Idli, Sambar"): MenuFeed = MenuFeed(
        hostel = 1,
        mess = 1,
        days = listOf(
            DayMenu(
                date,
                listOf(
                    MealMenu(1, breakfast),
                    MealMenu(2, "Rice, Dal"),
                    MealMenu(3, "Samosa"),
                    MealMenu(4, "Chapati, Curry"),
                ),
            ),
            DayMenu(
                date.plusDays(1),
                listOf(MealMenu(1, "Pongal, Chutney")),
            ),
        ),
    )

    @Test
    fun showsCurrentMealWhileItsServingWindowIsOpen() {
        val date = LocalDate.of(2026, 12, 8)
        val result = NextMealResolver.find(sampleFeed(date), LocalDateTime.of(date, LocalTime.of(8, 10)))
        assertNotNull(result)
        assertEquals(MealKind.BREAKFAST, result?.kind)
        assertEquals(MealStatus.NOW_SERVING, result?.status)
    }

    @Test
    fun selectsLunchAfterBreakfastHasFinished() {
        val date = LocalDate.of(2026, 12, 8)
        val result = NextMealResolver.find(sampleFeed(date), LocalDateTime.of(date, LocalTime.of(10, 0)))
        assertNotNull(result)
        assertEquals(MealKind.LUNCH, result?.kind)
        assertEquals(MealStatus.UP_NEXT, result?.status)
    }

    @Test
    fun usesWeekendBreakfastStartTime() {
        val saturday = LocalDate.of(2026, 12, 12)
        val result = NextMealResolver.find(sampleFeed(saturday), LocalDateTime.of(saturday, LocalTime.of(7, 10)))
        assertNotNull(result)
        assertEquals(MealKind.BREAKFAST, result?.kind)
        assertEquals(LocalTime.of(7, 30), result?.start)
        assertEquals(LocalTime.of(9, 30), result?.end)
        assertEquals(MealStatus.UP_NEXT, result?.status)
    }
}
