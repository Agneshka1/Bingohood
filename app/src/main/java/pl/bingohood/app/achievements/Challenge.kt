package pl.bingohood.app.achievements

import androidx.annotation.DrawableRes
import pl.bingohood.app.R
import pl.bingohood.app.model.PlayerStats

data class Challenge(
    val title: String,
    val type: ChallengeType,
    val target: Int,
    @param:DrawableRes val iconRes: Int,
) {

    val description: String
        get() = when (type) {
            ChallengeType.BINGO_WINS -> if (target == 1) "Zdobądź pierwsze bingo" else "Zdobądź $target bingo"
            ChallengeType.VISITED_PLACES -> "Odwiedź $target różnych miejsc"
            ChallengeType.PLACES_IN_ONE_DAY -> "Odwiedź $target miejsc jednego dnia"
        }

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
        iconRes = R.drawable.achievements,
    ),
    Challenge(
        title = "Odkrywca",
        type = ChallengeType.VISITED_PLACES,
        target = 10,
        iconRes = R.drawable.baseline_explore_24,
    ),
    Challenge(
        title = "Weteran Bingo",
        type = ChallengeType.BINGO_WINS,
        target = 15,
        iconRes = R.drawable.baseline_workspace_premium_24,
    ),
    Challenge(
        title = "Maratończyk",
        type = ChallengeType.PLACES_IN_ONE_DAY,
        target = 5,
        iconRes = R.drawable.baseline_schedule_24,
    ),
)
