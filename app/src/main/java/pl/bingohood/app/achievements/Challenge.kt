package pl.bingohood.app.achievements

import androidx.annotation.DrawableRes
import pl.bingohood.app.R
import pl.bingohood.app.model.PlayerStats

enum class ChallengeType {
    BINGO_WINS,
    VISITED_PLACES,
    PLACES_IN_ONE_DAY,
}

data class Challenge(
    val title: String,
    val type: ChallengeType,
    val target: Int,
    val description: String,
    @param:DrawableRes val iconRes: Int,
) {
    fun currentProgress(stats: PlayerStats): Int = when (type) {
        ChallengeType.BINGO_WINS -> stats.bingoWinsCount
        ChallengeType.VISITED_PLACES -> stats.visitedPlacesCount
        ChallengeType.PLACES_IN_ONE_DAY -> stats.maxPlacesInOneDay
    }

    fun isUnlocked(stats: PlayerStats): Boolean = currentProgress(stats) >= target
}

val defaultChallenges: List<Challenge> = listOf(
    Challenge(
        title = "Zdobądź pierwsze bingo",
        type = ChallengeType.BINGO_WINS,
        target = 1,
        description = "Ukończ pierwszą linię na planszy bingo",
        iconRes = R.drawable.achievements,
    ),
    Challenge(
        title = "Odwiedź 10 miejsc",
        type = ChallengeType.VISITED_PLACES,
        target = 10,
        description = "Odwiedź łącznie 10 różnych miejsc w mieście",
        iconRes = R.drawable.baseline_explore_24,
    ),
    Challenge(
        title = "Zdobądź 15 bingo",
        type = ChallengeType.BINGO_WINS,
        target = 15,
        description = "Zdobądź w sumie 15 wygranych plansz bingo",
        iconRes = R.drawable.baseline_workspace_premium_24,
    ),
    Challenge(
        title = "Odwiedź 5 miejsc jednego dnia",
        type = ChallengeType.PLACES_IN_ONE_DAY,
        target = 5,
        description = "Odwiedź co najmniej 5 miejsc w ciągu jednego dnia",
        iconRes = R.drawable.baseline_schedule_24,
    ),
)
