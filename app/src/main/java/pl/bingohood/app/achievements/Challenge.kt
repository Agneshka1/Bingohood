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
        title = "Pierwsze Bingo",
        type = ChallengeType.BINGO_WINS,
        target = 1,
        description = "Zdobądź pierwsze bingo",
        iconRes = R.drawable.achievements,
    ),
    Challenge(
        title = "Odkrywca",
        type = ChallengeType.VISITED_PLACES,
        target = 10,
        description = "Odwiedź 10 różnych miejsc",
        iconRes = R.drawable.baseline_explore_24,
    ),
    Challenge(
        title = "Weteran Bingo",
        type = ChallengeType.BINGO_WINS,
        target = 15,
        description = "Zdobądź 15 bingo",
        iconRes = R.drawable.baseline_workspace_premium_24,
    ),
    Challenge(
        title = "Maratończyk",
        type = ChallengeType.PLACES_IN_ONE_DAY,
        target = 5,
        description = "Odwiedź 5 miejsc jednego dnia",
        iconRes = R.drawable.baseline_schedule_24,
    ),
)
