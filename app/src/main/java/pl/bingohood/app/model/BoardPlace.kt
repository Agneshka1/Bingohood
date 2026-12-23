package pl.bingohood.app.model

data class BoardPlace(
    val id: String,
    val name: String,
    val lat: Double,
    val lon: Double,
    val radiusMetres: Int,
    val visited: Boolean,
    val positionIndex: Int
)