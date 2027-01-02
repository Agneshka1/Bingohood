package pl.bingohood.app.board

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.bingohood.app.gameplay.GameplayState
import pl.bingohood.app.model.Board
import pl.bingohood.app.network.BoardNetworkException
import pl.bingohood.app.repository.BoardRepositoryContract
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.seconds

class BoardViewModel(private val repository: BoardRepositoryContract) : ViewModel() {

    private val _uiState = MutableStateFlow(BoardUiState())
    val uiState: StateFlow<BoardUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var discoverRequested = false

    init {
        viewModelScope.launch {
            val board = repository.getLatestBoard().first()

            if (board?.discovered == true) {
                sync()
                if (repository.getSecondsLeft() > 0) startTimer()
            } else {
                showBoard(board)
                if (uiState.value.timeLeftInSeconds > 0) startTimer()
                syncBoard()
            }

            collectBoard()
        }
    }

    fun discoverBoard() {
        viewModelScope.launch {
            val board = repository.getLatestBoard().first()
            if (board != null && repository.getSecondsLeft() > 0) {
                repository.markDiscovered(board.date)
            } else {
                discoverRequested = true
                _uiState.update { it.copy(isDownloading = true) }
                if (!uiState.value.isLoading) syncBoard()
            }
        }
    }

    private fun collectBoard() {
        viewModelScope.launch {
            repository.getLatestBoard().collect { board ->
                showBoard(board)
                if (board != null && !board.hasBingo) {
                    uiState.value.completedLine?.let { repository.markBingo(board.date, it) }
                }
            }
        }
    }

    private suspend fun showBoard(board: Board?) {
        val secondsLeft = repository.getSecondsLeft()
        val discovered = board != null && board.discovered && secondsLeft > 0

        _uiState.update {
            it.copy(
                isInitialized = true,
                boardPhase = if (discovered) BoardPhase.DISCOVERED else BoardPhase.UNDISCOVERED,
                places = if (discovered) board.places else emptyList(),
                bingoLine = if (discovered) board.bingoLine else null,
                timeLeftInSeconds = secondsLeft
            )
        }
    }

    private fun syncBoard() {
        viewModelScope.launch { sync() }
    }

    private suspend fun sync() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null, isInternetRequired = false) }

        try {
            when (repository.syncGameplayState()) {
                GameplayState.PLAYABLE -> {
                    if (discoverRequested) {
                        repository.getLatestBoard().first()?.let { repository.markDiscovered(it.date) }
                    }
                    startTimer()
                }

                GameplayState.EXPIRED -> {
                    timerJob?.cancel()
                    if (discoverRequested) {
                        showError("Nie udało się pobrać nowej planszy. Sprawdź połączenie z internetem i spróbuj ponownie")
                    }
                }

                GameplayState.INTERNET_REQUIRED ->
                    _uiState.update { it.copy(isInternetRequired = true) }
            }

        } catch (e: CancellationException) {
            throw e

        } catch (e: BoardNetworkException) {
            showError(e.message)

        } catch (e: Exception) {
            Log.e("BoardViewModel", "Nieoczekwiany błąd", e)
            showError(null)

        } finally {
            discoverRequested = false
            _uiState.update { it.copy(isLoading = false, isDownloading = false) }
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            repository.secondsLeftCountdown().collect { secondsLeft ->
                _uiState.update { it.copy(timeLeftInSeconds = secondsLeft) }
            }

            delay(1.seconds)
            resetBoard()
            syncBoard()
        }
    }

    private fun showError(message: String?) {
        _uiState.update {
            it.copy(
                isLoading = false,
                errorMessage = message ?: "Nie udało się pobrać planszy"
            )
        }
    }

    private fun resetBoard() {
        _uiState.value = BoardUiState(isInitialized = true)
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}