package pl.bingohood.app.repository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import pl.bingohood.app.database.StatsDao
import pl.bingohood.app.gameplay.ActiveDaysCalculator
import pl.bingohood.app.model.PlayerStats
import java.time.Clock
import java.time.LocalDate
import java.time.format.DateTimeParseException

class StatsRepository(
    private val statsDao: StatsDao,
    private val clock: Clock,
    scope: CoroutineScope,
    sharingStarted: SharingStarted = SharingStarted.WhileSubscribed(5_000),
) : StatsRepositoryContract {

    override val playerStats: StateFlow<PlayerStats> = combine(
        statsDao.observeVisitedPlacesCount(),
        statsDao.observeBingoWinsCount(),
        statsDao.observeVisitedDates(),
    ) { visitedPlacesCount, bingoWinsCount, rawDates ->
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
        )
    }.stateIn(
        scope = scope,
        started = sharingStarted,
        initialValue = PlayerStats(),
    )
}