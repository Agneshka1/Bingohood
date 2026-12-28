package pl.bingohood.app

import org.junit.Assert.assertEquals
import org.junit.Test
import pl.bingohood.app.gameplay.ActiveDaysCalculator
import java.time.LocalDate

class ActiveDaysCalculatorTest {

    private val today = LocalDate.of(2026, 12, 26)

    @Test
    fun `empty dates returns 0`() {
        val result = ActiveDaysCalculator.calculateStreak(emptySet(), today)
        assertEquals(0, result)
    }

    @Test
    fun `only today returns 1`() {
        val dates = setOf(today)
        val result = ActiveDaysCalculator.calculateStreak(dates, today)
        assertEquals(1, result)
    }

    @Test
    fun `today and yesterday returns 2`() {
        val dates = setOf(today, today.minusDays(1))
        val result = ActiveDaysCalculator.calculateStreak(dates, today)
        assertEquals(2, result)
    }

    @Test
    fun `only yesterday returns 1 because streak does not break before end of today`() {
        val dates = setOf(today.minusDays(1))
        val result = ActiveDaysCalculator.calculateStreak(dates, today)
        assertEquals(1, result)
    }

    @Test
    fun `yesterday and day before returns 2 when today has no activity`() {
        val dates = setOf(today.minusDays(1), today.minusDays(2))
        val result = ActiveDaysCalculator.calculateStreak(dates, today)
        assertEquals(2, result)
    }

    @Test
    fun `gap of one full day breaks streak`() {
        val dates = setOf(today, today.minusDays(2))
        val result = ActiveDaysCalculator.calculateStreak(dates, today)
        assertEquals(1, result)
    }

    @Test
    fun `last activity two days ago returns 0`() {
        val dates = setOf(today.minusDays(2))
        val result = ActiveDaysCalculator.calculateStreak(dates, today)
        assertEquals(0, result)
    }

    @Test
    fun `duplicate and unsorted dates count each day once`() {
        val dates = setOf(
            today.minusDays(2),
            today,
            today.minusDays(1),
            today,
            today.minusDays(2),
        )
        val result = ActiveDaysCalculator.calculateStreak(dates, today)
        assertEquals(3, result)
    }

    @Test
    fun `future dates are ignored`() {
        val dates = setOf(
            today.plusDays(1),
            today.plusDays(5),
            today,
            today.minusDays(1),
        )
        val result = ActiveDaysCalculator.calculateStreak(dates, today)
        assertEquals(2, result)
    }

    @Test
    fun `only future dates returns 0`() {
        val dates = setOf(today.plusDays(1), today.plusDays(2))
        val result = ActiveDaysCalculator.calculateStreak(dates, today)
        assertEquals(0, result)
    }

    @Test
    fun `streak continues across year boundary`() {
        val janFirst = LocalDate.of(2027, 1, 1)
        val dates = setOf(
            LocalDate.of(2026, 12, 31),
            janFirst,
        )
        val result = ActiveDaysCalculator.calculateStreak(dates, janFirst)
        assertEquals(2, result)
    }

    @Test
    fun `streak continues across leap day`() {
        val marchFirst = LocalDate.of(2024, 3, 1)
        val dates = setOf(
            LocalDate.of(2024, 2, 28),
            LocalDate.of(2024, 2, 29),
            marchFirst,
        )
        val result = ActiveDaysCalculator.calculateStreak(dates, marchFirst)
        assertEquals(3, result)
    }
}