package pl.bingohood.app.board

import pl.bingohood.app.model.BoardPlace

data class BoardUiState(
    val boardPhase: BoardPhase = BoardPhase.UNDISCOVERED,
    val places: List<BoardPlace> = emptyList(),
    val timeLeftInSeconds: Int = 0,
    val visitedIndices: Set<Int> = emptySet(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val maxInLine: Int
        get() {
            val lines = listOf(
                listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
                listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
                listOf(0, 4, 8), listOf(2, 4, 6)
            )

            return lines.maxOfOrNull { line ->
                line.count { it in visitedIndices }
            } ?: 0
        }

    val bingoLineIndices: Set<Int>
        get() {
            val lines = listOf(
                listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
                listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
                listOf(0, 4, 8), listOf(2, 4, 6)
            )

            return lines
                .filter { line -> line.count { it in visitedIndices } == 3 }
                .flatten()
                .toSet()
        }
}