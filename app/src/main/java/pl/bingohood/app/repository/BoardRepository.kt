package pl.bingohood.app.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import pl.bingohood.app.clock.DeviceClockContract
import pl.bingohood.app.database.BoardDao
import pl.bingohood.app.database.TransactionRunner
import pl.bingohood.app.gameplay.GameplayState
import pl.bingohood.app.model.Board
import pl.bingohood.app.network.BoardNetworkDataSourceContract

class BoardRepository(
    private val boardNetworkDataSource: BoardNetworkDataSourceContract,
    private val boardDao: BoardDao,
    private val transactionRunner: TransactionRunner,
    private val deviceClock: DeviceClockContract

) : BoardRepositoryContract {

    override fun getLatestBoard(): Flow<Board?> {
        return boardDao.getLatestBoardWithPlaces().map { it?.toModel() }
    }

    override suspend fun syncGameplayState(): GameplayState {
        return TODO()
    }

    override suspend fun getSecondsLeft(): Int {
        val latestBoard = boardDao.getLatestBoardWithPlaces().first() ?: return 0;
        val secondsLeft = (latestBoard.board.deadline - deviceClock.elapsedRealtime()) / 1000
        return secondsLeft.coerceAtLeast(0).toInt()
    }

    override suspend fun markPlaceAsVisited(boardDate: String, placeId: String) {
        boardDao.markPlaceAsVisited(boardDate, placeId)
    }

    override suspend fun markBingo(boardDate: String) {
        boardDao.markBingo(boardDate)
    }
}