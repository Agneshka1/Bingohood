package pl.bingohood.app.board

import pl.bingohood.app.model.BoardPlace

data class BoardUiState(
    val boardPhase: BoardPhase = BoardPhase.UNDISCOVERED,
    val places: List<BoardPlace> = emptyList(),
    val timeLeftInSeconds: Int = 0,
    val isLoading: Boolean = false,
    val isDownloading: Boolean = false,
    val isInitialized: Boolean = false,
    val errorMessage: String? = null,
    val isInternetRequired: Boolean = false,
    val bingoLine: Int? = null
) {
    val visitedIndices: Set<Int> = places
        .filter { it.visited }
        .map { it.positionIndex }
        .toSet()

    val maxInLine: Int
        get() = LINES.maxOf { line -> line.count { it in visitedIndices } }

    val completedLine: Int?
        get() {
            val index = LINES.indexOfFirst { line -> line.all { it in visitedIndices } }
            return index.takeIf { it >= 0 }
        }

    val bingoLineIndices: Set<Int>
        get() {
            val index = bingoLine ?: return emptySet()
            return LINES[index].toSet()
        }

    private companion object {
        val LINES = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
    }
}