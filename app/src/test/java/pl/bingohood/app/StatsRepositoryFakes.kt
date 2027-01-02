package pl.bingohood.app

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import pl.bingohood.app.database.StatsDao
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class FakeStatsDao(
    visitedPlaces: Int = 0,
    bingoWins: Int = 0,
    visitedDates: List<String> = emptyList(),
    maxPlacesInOneDay: Int = 0,
) : StatsDao {

    val visitedPlacesFlow = MutableStateFlow(visitedPlaces)
    val bingoWinsFlow = MutableStateFlow(bingoWins)
    val visitedDatesFlow = MutableStateFlow(visitedDates)
    val maxPlacesInOneDayFlow = MutableStateFlow(maxPlacesInOneDay)

    override fun observeVisitedPlacesCount(): Flow<Int> = visitedPlacesFlow
    override fun observeBingoWinsCount(): Flow<Int> = bingoWinsFlow
    override fun observeVisitedDates(): Flow<List<String>> = visitedDatesFlow
    override fun observeMaxPlacesInOneDay(): Flow<Int> = maxPlacesInOneDayFlow
}

fun fixedClockAt(isoDate: String, zoneOffset: ZoneOffset = ZoneOffset.UTC): Clock {
    val instant = Instant.parse("${isoDate}T12:00:00Z")
    return Clock.fixed(instant, zoneOffset)
}