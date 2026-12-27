package pl.bingohood.app

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import pl.bingohood.app.model.PlayerStats
import pl.bingohood.app.repository.StatsRepository

@OptIn(ExperimentalCoroutinesApi::class)
class StatsRepositoryTest {

    @Test
    fun `combines counts and streak reactively`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val repoJob = Job()
        val repoScope = CoroutineScope(dispatcher + repoJob)

        try {
            val dao = FakeStatsDao(
                visitedPlaces = 3,
                bingoWins = 1,
                visitedDates = listOf("2026-12-27", "2026-12-26", "2026-12-24"),
            )
            val repository = StatsRepository(
                statsDao = dao,
                clock = fixedClockAt("2026-12-27"),
                scope = repoScope,
                sharingStarted = SharingStarted.Eagerly,
            )

            val collectJob = repoScope.launch { repository.playerStats.collect() }
            runCurrent()

            assertEquals(
                PlayerStats(
                    visitedPlacesCount = 3,
                    bingoWinsCount = 1,
                    activeDaysStreak = 2,
                ),
                repository.playerStats.value,
            )

            dao.visitedPlacesFlow.value = 5
            dao.bingoWinsFlow.value = 2
            dao.visitedDatesFlow.value = listOf("2026-12-27", "2026-12-26", "2026-12-25")
            runCurrent()

            assertEquals(
                PlayerStats(
                    visitedPlacesCount = 5,
                    bingoWinsCount = 2,
                    activeDaysStreak = 3,
                ),
                repository.playerStats.value,
            )

            collectJob.cancel()
        } finally {
            repoJob.cancel()
        }
    }

    @Test
    fun `ignores malformed and blank date strings`() = runTest {
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        val repoJob = Job()
        val repoScope = CoroutineScope(dispatcher + repoJob)

        try {
            val dao = FakeStatsDao(
                visitedPlaces = 2,
                bingoWins = 0,
                visitedDates = listOf("2026-12-27", "", "not-a-date", " 2026-12-26 "),
            )
            val repository = StatsRepository(
                statsDao = dao,
                clock = fixedClockAt("2026-12-27"),
                scope = repoScope,
                sharingStarted = SharingStarted.Eagerly,
            )

            val collectJob = repoScope.launch { repository.playerStats.collect() }
            runCurrent()

            assertEquals(2, repository.playerStats.value.activeDaysStreak)
            collectJob.cancel()
        } finally {
            repoJob.cancel()
        }
    }
}