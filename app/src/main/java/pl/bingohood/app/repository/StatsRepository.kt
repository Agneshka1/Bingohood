package pl.bingohood.app.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import pl.bingohood.app.database.StatsDao
import pl.bingohood.app.stats.ActiveDaysCalculator
import pl.bingohood.app.model.PlayerStats
import java.time.Clock
import java.time.LocalDate
import java.time.format.DateTimeParseException

class StatsRepository(
    private val statsDao: StatsDao,
    private val clock: Clock,
) : StatsRepositoryContract {

    override fun getPlayerStats(): Flow<PlayerStats> {
        return combine(
            statsDao.observeVisitedPlacesCount(),
            statsDao.observeBingoWinsCount(),
            statsDao.observeVisitedDates(),
            statsDao.observeMaxPlacesInOneDay(),
        ) { visitedPlacesCount, bingoWinsCount, rawDates, maxPlacesInOneDay ->
            val today = LocalDate.now(clock)
            val parsedDates = rawDates.mapNotNull { raw ->
                try {
                    LocalDate.parse(raw.trim())
                } catch (_: DateTimeParseException) {
                    null
                }
            }.toSet()

            PlayerStats(
                visitedPlacesCount = visitedPlacesCount,
                bingoWinsCount = bingoWinsCount,
                activeDaysStreak = ActiveDaysCalculator.calculateStreak(
                    visitedDates = parsedDates,
                    today = today,
                ),
                maxPlacesInOneDay = maxPlacesInOneDay,
            )
        }
    }
}