package pl.bingohood.app.model

data class PlayerStats(
    val visitedPlacesCount: Int = 0,
    val bingoWinsCount: Int = 0,
    val activeDaysStreak: Int = 0,
    val maxPlacesInOneDay: Int = 0,
)