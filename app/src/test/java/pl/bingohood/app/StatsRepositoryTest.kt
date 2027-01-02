package pl.bingohood.app

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import pl.bingohood.app.model.PlayerStats
import pl.bingohood.app.repository.StatsRepository

class StatsRepositoryTest {

    @Test
    fun `combines counts and streak reactively`() = runTest {
        val dao = FakeStatsDao(
            visitedPlaces = 3,
            bingoWins = 1,
            visitedDates = listOf("2026-12-27", "2026-12-26", "2026-12-24"),
            maxPlacesInOneDay = 2,
        )

        val repository = StatsRepository(
            statsDao = dao,
            clock = fixedClockAt("2026-12-27"),
        )

        assertEquals(
            PlayerStats(
                visitedPlacesCount = 3,
                bingoWinsCount = 1,
                activeDaysStreak = 2,
                maxPlacesInOneDay = 2,
            ),
            repository.getPlayerStats().first(),
        )

        dao.visitedPlacesFlow.value = 5
        dao.bingoWinsFlow.value = 2
        dao.visitedDatesFlow.value = listOf(
            "2026-12-27",
            "2026-12-26",
            "2026-12-25",
        )
        dao.maxPlacesInOneDayFlow.value = 4

        assertEquals(
            PlayerStats(
                visitedPlacesCount = 5,
                bingoWinsCount = 2,
                activeDaysStreak = 3,
                maxPlacesInOneDay = 4,
            ),
            repository.getPlayerStats().first(),
        )
    }

    @Test
    fun `ignores malformed and blank date strings`() = runTest {
        val dao = FakeStatsDao(
            visitedPlaces = 2,
            bingoWins = 0,
            visitedDates = listOf(
                "2026-12-27",
                "",
                "not-a-date",
                " 2026-12-26 ",
            ),
        )

        val repository = StatsRepository(
            statsDao = dao,
            clock = fixedClockAt("2026-12-27"),
        )

        assertEquals(
            2,
            repository.getPlayerStats().first().activeDaysStreak,
        )
    }
}