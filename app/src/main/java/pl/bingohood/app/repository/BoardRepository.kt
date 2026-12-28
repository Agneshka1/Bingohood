package pl.bingohood.app.repository

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import pl.bingohood.app.clock.DeviceClockContract
import pl.bingohood.app.database.BoardDao
import pl.bingohood.app.database.TransactionRunner
import pl.bingohood.app.gameplay.GameplayState
import pl.bingohood.app.model.Board
import pl.bingohood.app.network.BoardNetworkDataSourceContract
import pl.bingohood.app.network.BoardNetworkException
import kotlin.time.Duration.Companion.seconds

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
        val savedBoard = boardDao.getLatestBoardWithPlaces().first()

        try {
            val expiration = boardNetworkDataSource.getBingoExpiration()

            if (expiration.date != savedBoard?.board?.boardDate) {
                onBoardDownload()
                val newBoard = expiration.toBoardEntity(elapsed, bootCount)
                val downloadedBoard = boardNetworkDataSource.getTodayBoard()

                if (downloadedBoard.date != expiration.date) {
                    throw BoardNetworkException.InvalidData(RuntimeException("Date conflict has occurred"))
                }

                val newPlaces = downloadedBoard.places
                    .mapIndexed { index, place -> place.toEntity(expiration.date, index) }

                if (newPlaces.distinctBy { it.placeId }.size != 9) {
                    throw BoardNetworkException.InvalidData(RuntimeException("Board could not be prepared correctly"))
                }

                transactionRunner.runInTransaction {
                    boardDao.insertBoard(newBoard)
                    boardDao.insertBoardPlaces(newPlaces)
                }

                return GameplayState.PLAYABLE

            } else {
                val deadline = expiration.toDeadline(elapsed)
                boardDao.updateBootCountAndDeadline(expiration.date, deadline, bootCount)
                if (getSecondsLeft() <= 0) return GameplayState.EXPIRED
            }

        } catch (e: BoardNetworkException.Network) { // offline mode
            val previousBootCount = savedBoard?.board?.bootCount ?: return GameplayState.INTERNET_REQUIRED
            if (previousBootCount != bootCount || bootCount == -1) {
                return GameplayState.INTERNET_REQUIRED
            }

            val deadline = savedBoard.board.deadline
            if (deadline <= elapsed) {
                return GameplayState.EXPIRED
            }
        }

        return GameplayState.PLAYABLE
    }

    override suspend fun getSecondsLeft(): Int {
        return secondsUntil(validDeadline() ?: return 0)
    }

    override fun secondsLeftCountdown(): Flow<Int> {
        return flow {
            val deadline = validDeadline()
            var secondsLeft = deadline?.let(::secondsUntil) ?: 0
            emit(secondsLeft)

            while (deadline != null && secondsLeft > 0) {
                delay(1.seconds)
                secondsLeft = secondsUntil(deadline)
                emit(secondsLeft)
            }
        }
    }

    private suspend fun validDeadline(): Long? {
        val board = boardDao.getLatestBoardWithPlaces().first()?.board ?: return null
        return board.deadline.takeIf { board.bootCount == deviceClock.bootCount() }
    }

    private fun secondsUntil(deadline: Long): Int {
        val secondsLeft = (deadline - deviceClock.elapsedRealtime()) / 1000
        return secondsLeft.coerceAtLeast(0).toInt()
    }

    override suspend fun isRebootedSinceLastSync(): Boolean {
        val savedBoard = boardDao.getLatestBoardWithPlaces().first() ?: return false
        return savedBoard.board.bootCount != deviceClock.bootCount()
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