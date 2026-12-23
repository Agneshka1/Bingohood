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
import pl.bingohood.app.network.BoardNetworkException

class BoardRepository(
    private val boardNetworkDataSource: BoardNetworkDataSourceContract,
    private val boardDao: BoardDao,
    private val transactionRunner: TransactionRunner,
    private val deviceClock: DeviceClockContract

) : BoardRepositoryContract {

    override fun getLatestBoard(): Flow<Board?> {
        return boardDao.getLatestBoardWithPlaces().map { it?.toModel() }
    }

    override suspend fun syncGameplayState(onBoardDownload: () -> Unit): GameplayState {
        val bootCount = deviceClock.bootCount()
        val elapsed = deviceClock.elapsedRealtime()
        val latestBoard = boardDao.getLatestBoardWithPlaces().first()

        try {
            val expiration = boardNetworkDataSource.getBingoExpiration()
            if (expiration.date != latestBoard?.board?.boardDate) {
                onBoardDownload()
                val todayBoard = expiration.toBoardEntity(elapsed, bootCount)
                val places = boardNetworkDataSource.getTodayBoard().places
                    .mapIndexed { index, place -> place.toEntity(expiration.date, index) }

                transactionRunner.runInTransaction {
                    boardDao.insertBoard(todayBoard)
                    boardDao.insertBoardPlaces(places)
                }

                return GameplayState.PLAYABLE

            } else {
                val deadline = expiration.toDeadline(elapsed)
                boardDao.updateBootCountAndDeadline(expiration.date, deadline, bootCount)
                if (getSecondsLeft() <= 0) return GameplayState.EXPIRED
            }

        } catch (e: BoardNetworkException.Network) { // offline mode
            val previousBootCount = latestBoard?.board?.bootCount ?: return GameplayState.INTERNET_REQUIRED
            if (previousBootCount != bootCount || bootCount == -1) {
                return GameplayState.INTERNET_REQUIRED
            }

            val deadline = latestBoard.board.deadline
            if (deadline <= elapsed) {
                return GameplayState.EXPIRED
            }
        }

        return GameplayState.PLAYABLE
    }

    override suspend fun getSecondsLeft(): Int {
        val latestBoard = boardDao.getLatestBoardWithPlaces().first() ?: return 0;
        if (latestBoard.board.bootCount != deviceClock.bootCount()) return 0

        val secondsLeft = (latestBoard.board.deadline - deviceClock.elapsedRealtime()) / 1000
        return secondsLeft.coerceAtLeast(0).toInt()
    }

    override suspend fun isRebootedSinceLastSync(): Boolean {
        val latestBoard = boardDao.getLatestBoardWithPlaces().first() ?: return false
        return latestBoard.board.bootCount != deviceClock.bootCount()
    }

    override suspend fun markPlaceAsVisited(boardDate: String, placeId: String) {
        boardDao.markPlaceAsVisited(boardDate, placeId)
    }

    override suspend fun markBingo(boardDate: String) {
        boardDao.markBingo(boardDate)
    }

    override suspend fun markDiscovered(boardDate: String) {
        boardDao.markDiscovered(boardDate)
    }
}