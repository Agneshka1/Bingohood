package pl.bingohood.app.achievements

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.bingohood.app.R
import pl.bingohood.app.model.PlayerStats

class ChallengeTest {

    @Test
    fun `bingo wins challenge progress and unlocking`() {
        val challenge = Challenge(
            title = "Zdobądź pierwsze bingo",
            type = ChallengeType.BINGO_WINS,
            target = 1,
            description = "Test description",
            iconRes = R.drawable.achievements,
        )

        val lockedStats = PlayerStats(bingoWinsCount = 0)
        assertEquals(0, challenge.currentProgress(lockedStats))
        assertFalse(challenge.isUnlocked(lockedStats))

        val unlockedStats = PlayerStats(bingoWinsCount = 1)
        assertEquals(1, challenge.currentProgress(unlockedStats))
        assertTrue(challenge.isUnlocked(unlockedStats))

        val exceedingStats = PlayerStats(bingoWinsCount = 5)
        assertEquals(5, challenge.currentProgress(exceedingStats))
        assertTrue(challenge.isUnlocked(exceedingStats))
    }

    @Test
    fun `visited places challenge progress and unlocking`() {
        val challenge = Challenge(
            title = "Odwiedź 10 miejsc",
            type = ChallengeType.VISITED_PLACES,
            target = 10,
            description = "Test description",
            iconRes = R.drawable.ic_location,
        )

        val lockedStats = PlayerStats(visitedPlacesCount = 9)
        assertEquals(9, challenge.currentProgress(lockedStats))
        assertFalse(challenge.isUnlocked(lockedStats))

        val unlockedStats = PlayerStats(visitedPlacesCount = 10)
        assertEquals(10, challenge.currentProgress(unlockedStats))
        assertTrue(challenge.isUnlocked(unlockedStats))

        val exceedingStats = PlayerStats(visitedPlacesCount = 15)
        assertEquals(15, challenge.currentProgress(exceedingStats))
        assertTrue(challenge.isUnlocked(exceedingStats))
    }

    @Test
    fun `places in one day challenge progress and unlocking`() {
        val challenge = Challenge(
            title = "Odwiedź 5 miejsc jednego dnia",
            type = ChallengeType.PLACES_IN_ONE_DAY,
            target = 5,
            description = "Test description",
            iconRes = R.drawable.baseline_schedule_24,
        )

        val lockedStats = PlayerStats(maxPlacesInOneDay = 4)
        assertEquals(4, challenge.currentProgress(lockedStats))
        assertFalse(challenge.isUnlocked(lockedStats))

        val unlockedStats = PlayerStats(maxPlacesInOneDay = 5)
        assertEquals(5, challenge.currentProgress(unlockedStats))
        assertTrue(challenge.isUnlocked(unlockedStats))

        val exceedingStats = PlayerStats(maxPlacesInOneDay = 8)
        assertEquals(8, challenge.currentProgress(exceedingStats))
        assertTrue(challenge.isUnlocked(exceedingStats))
    }

    @Test
    fun `default challenges list contains required challenges`() {
        assertEquals(4, defaultChallenges.size)
        assertEquals(ChallengeType.BINGO_WINS, defaultChallenges[0].type)
        assertEquals(1, defaultChallenges[0].target)

        assertEquals(ChallengeType.VISITED_PLACES, defaultChallenges[1].type)
        assertEquals(10, defaultChallenges[1].target)

        assertEquals(ChallengeType.BINGO_WINS, defaultChallenges[2].type)
        assertEquals(15, defaultChallenges[2].target)

        assertEquals(ChallengeType.PLACES_IN_ONE_DAY, defaultChallenges[3].type)
        assertEquals(5, defaultChallenges[3].target)
    }
}
