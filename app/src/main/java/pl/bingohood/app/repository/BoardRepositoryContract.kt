package pl.bingohood.app.repository

import kotlinx.coroutines.flow.Flow
import pl.bingohood.app.gameplay.GameplayState
import pl.bingohood.app.model.Board

interface BoardRepositoryContract {

    fun getLatestBoard() : Flow<Board?>
    suspend fun syncGameplayState(onBoardDownload: () -> Unit = {}) : GameplayState
    suspend fun getSecondsLeft() : Int
    fun secondsLeftCountdown() : Flow<Int>
    suspend fun isRebootedSinceLastSync() : Boolean
    suspend fun markPlaceAsVisited(boardDate: String, placeId: String)
    suspend fun markBingo(boardDate: String)
    suspend fun markDiscovered(boardDate: String)
}