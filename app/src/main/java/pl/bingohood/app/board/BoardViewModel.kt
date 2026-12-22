package pl.bingohood.app.board

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.bingohood.app.network.BoardNetworkDataSourceContract
import pl.bingohood.app.network.BoardNetworkException
import pl.bingohood.app.model.BoardPlace
import kotlin.time.Duration.Companion.seconds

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

class BoardViewModel(
    private val repository: BoardNetworkDataSourceContract
) : ViewModel() {

    private val _uiState = MutableStateFlow(BoardUiState())
    val uiState: StateFlow<BoardUiState> = _uiState.asStateFlow()

    private fun startTimer(initialSeconds: Int) {
        viewModelScope.launch {
            var secondsLeft = initialSeconds

            while (secondsLeft > 0) {
                _uiState.update {
                    it.copy(timeLeftInSeconds = secondsLeft--)
                }
                delay(1.seconds)
            }

            resetBoard()
        }
    }

    private fun resetBoard() {
        _uiState.value = BoardUiState()
    }

    fun discoverBoard() {
        if (uiState.value.isLoading) return

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                val board = repository.getTodayBoard()
                val expiration = repository.getBingoExpiration()

                val realPlaces = board.places.map { dto ->
                    BoardPlace(
                        dto.id,
                        dto.name,
                        lat = dto.lat,
                        lon = dto.lon,
                        radiusMetres = dto.radiusMetres,
                        visited = false, // todo
                        positionIndex = 0 // todo
                    )
                }

                _uiState.update { currentState ->
                    currentState.copy(
                        boardPhase = BoardPhase.DISCOVERED,
                        places = realPlaces,
                        timeLeftInSeconds = expiration.secondsLeft,
                        isLoading = false,
                        errorMessage = null
                    )
                }

                startTimer(expiration.secondsLeft)

            } catch (e: CancellationException) {
                throw e
            } catch (e: BoardNetworkException) {
                showError(e.message)
            } catch (e: Exception) {
                Log.e("BoardViewModel", "Nieoczekiwany błąd", e)
                showError(null)
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun showError(message: String?) {
        _uiState.update {
            it.copy(
                isLoading = false,
                errorMessage = message ?: "Nie udało się pobrać planszy"
            )
        }
    }

    fun toggleTileVisited(index: Int) {
        _uiState.update { currentState ->
            if (currentState.boardPhase != BoardPhase.DISCOVERED) {
                return@update currentState
            }

            val newVisited = if (index in currentState.visitedIndices) {
                currentState.visitedIndices - index
            } else {
                currentState.visitedIndices + index
            }

            currentState.copy(
                visitedIndices = newVisited
            )
        }
    }
}