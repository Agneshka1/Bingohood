package pl.bingohood.app.model

data class Board(
    val date: String,
    val places: List<BoardPlace>,
    val hasBingo: Boolean,
    val discovered: Boolean,
    val bingoLine: Int? = null
)