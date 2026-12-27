package pl.bingohood.app.gameplay

import java.time.LocalDate

object ActiveDaysCalculator {

    fun calculateStreak(
        visitedDates: Set<LocalDate>,
        today: LocalDate,
    ): Int {
        val validDates = visitedDates.filter { !it.isAfter(today) }.toSet()
        if (validDates.isEmpty()) return 0

        val startDate = when {
            today in validDates -> today
            today.minusDays(1) in validDates -> today.minusDays(1)
            else -> return 0
        }

        var streak = 0
        var current = startDate
        while (current in validDates) {
            streak++
            current = current.minusDays(1)
        }
        return streak
    }
}