package pl.bingohood.app

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import pl.bingohood.app.entity.BoardEntity
import pl.bingohood.app.entity.BoardPlaceEntity
import pl.bingohood.app.gameplay.GameplayState
import pl.bingohood.app.network.BoardNetworkException
import pl.bingohood.app.repository.BoardRepository

class BoardRepositoryTest {

    private val network = FakeBoardNetworkDataSource()
    private val dao = FakeBoardDao()
    private val transactions = FakeTransactionRunner()
    private val clock = FakeDeviceClock()

    private val repository = BoardRepository(
        boardNetworkDataSource = network,
        boardDao = dao,
        transactionRunner = transactions,
        deviceClock = clock
    )

    @Test
    fun onlineWithEmptyDatabaseSavesTheBoardAndReturnsPlayable() = runTest {
        clock.elapsed = 1_000L
        clock.boot = 5
        network.expiration = expirationDto(date = TODAY, secondsLeft = 3600)

        val state = repository.syncGameplayState()

        assertEquals(GameplayState.PLAYABLE, state)
        val saved = storedBoard()
        assertEquals(TODAY, saved.board.boardDate)
        assertEquals(1_000L + 3_600_000L, saved.board.deadline)
        assertEquals(5, saved.board.bootCount)
        assertFalse(saved.board.hasBingo)
        assertEquals(PLACES_PER_BOARD, saved.places.size)
        assertTrue(saved.places.none { it.visited })
    }

    @Test
    fun onlineSavesPlacesWithPositionEqualToServerOrder() = runTest {
        val serverOrder = listOf("g", "c", "a", "i", "e", "b", "h", "d", "f")
        network.board = boardDto(ids = serverOrder)

        repository.syncGameplayState()

        val savedOrder = storedBoard().places.sortedBy { it.positionIndex }.map { it.placeId }
        assertEquals(serverOrder, savedOrder)
        assertEquals((0 until PLACES_PER_BOARD).toList(), storedBoard().places.map { it.positionIndex }.sorted())
    }

    @Test
    fun onlineSavesTheNewBoardInASingleTransaction() = runTest {
        repository.syncGameplayState()

        assertEquals(1, transactions.runs)
        assertEquals(1, network.boardCalls)
    }

    @Test
    fun onlineWithBoardFromPreviousDayStoresTheNewOne() = runTest {
        storeBoard(date = YESTERDAY, deadline = 500L)
        network.expiration = expirationDto(date = TODAY)

        val state = repository.syncGameplayState()

        assertEquals(GameplayState.PLAYABLE, state)
        assertEquals(TODAY, storedBoard().board.boardDate)
        assertEquals(1, network.boardCalls)
    }

    @Test
    fun onlineBoardDownloadFailureSavesNothingAndRequiresInternet() = runTest {
        network.expiration = expirationDto(date = TODAY)
        network.boardFailure = networkError()

        val state = repository.syncGameplayState()

        assertEquals(GameplayState.INTERNET_REQUIRED, state)
        assertNull(dao.getLatestBoardWithPlaces().first())
        assertEquals(0, transactions.runs)
    }

    @Test
    fun onlineWithTheSameBoardDoesNotDownloadTheBoardAgain() = runTest {
        storeBoard(date = TODAY)
        network.expiration = expirationDto(date = TODAY, secondsLeft = 100)

        repository.syncGameplayState()

        assertEquals(0, network.boardCalls)
        assertEquals(0, transactions.runs)
        assertEquals(1, network.expirationCalls)
    }

    @Test
    fun onlineWithTheSameBoardRefreshesDeadlineAndBootCount() = runTest {
        storeBoard(date = TODAY, deadline = 100L, bootCount = 1)
        clock.elapsed = 500L
        clock.boot = 2
        network.expiration = expirationDto(date = TODAY, secondsLeft = 100)

        val state = repository.syncGameplayState()

        assertEquals(GameplayState.PLAYABLE, state)
        assertEquals(500L + 100_000L, storedBoard().board.deadline)
        assertEquals(2, storedBoard().board.bootCount)
    }

    @Test
    fun onlineWithTheSameBoardKeepsVisitedPlacesAndBingo() = runTest {
        storeBoard(date = TODAY)
        dao.markPlaceAsVisited(TODAY, "place-3")
        dao.markBingo(TODAY, 0)
        network.expiration = expirationDto(date = TODAY, secondsLeft = 100)

        repository.syncGameplayState()

        val saved = storedBoard()
        assertEquals(listOf("place-3"), saved.places.filter { it.visited }.map { it.placeId })
        assertTrue(saved.board.hasBingo)
    }

    @Test
    fun onlineWithTheSameBoardAndNoTimeLeftReturnsExpired() = runTest {
        storeBoard(date = TODAY)
        network.expiration = expirationDto(date = TODAY, secondsLeft = 0)

        assertEquals(GameplayState.EXPIRED, repository.syncGameplayState())
    }

    @Test
    fun onlineWithTheSameBoardAndOneSecondLeftReturnsPlayable() = runTest {
        storeBoard(date = TODAY)
        network.expiration = expirationDto(date = TODAY, secondsLeft = 1)

        assertEquals(GameplayState.PLAYABLE, repository.syncGameplayState())
    }

    @Test
    fun serverErrorIsRethrownAndStoredBoardStaysUntouched() = runTest {
        storeBoard(date = TODAY, deadline = 10_000_000L, bootCount = 5)
        val before = storedBoard()
        network.failure = serverError()

        try {
            repository.syncGameplayState()
            throw AssertionError("Expected server error")
        } catch (e: BoardNetworkException.Server) {
            // Expected server error
        }

        assertEquals(before, storedBoard())
    }

    @Test
    fun invalidDataErrorIsRethrownAndStoredBoardStaysUntouched() = runTest {
        storeBoard(date = TODAY, deadline = 10_000_000L, bootCount = 5)
        val before = storedBoard()
        network.failure = invalidDataError()

        try {
            repository.syncGameplayState()
            throw AssertionError("Expected invalid data error")
        } catch (e: BoardNetworkException.InvalidData) {
            // Expected invalid data error
        }

        assertEquals(before, storedBoard())
    }

    @Test
    fun offlineWithoutStoredBoardRequiresInternet() = runTest {
        network.failure = networkError()

        assertEquals(GameplayState.INTERNET_REQUIRED, repository.syncGameplayState())
    }

    @Test
    fun offlineWithSameBootAndTimeLeftIsPlayable() = runTest {
        storeBoard(deadline = 10_000L, bootCount = 5)
        clock.elapsed = 1_000L
        clock.boot = 5
        network.failure = networkError()

        assertEquals(GameplayState.PLAYABLE, repository.syncGameplayState())
    }

    @Test
    fun offlineWithSameBootAndDeadlineInThePastIsExpired() = runTest {
        storeBoard(deadline = 500L, bootCount = 5)
        clock.elapsed = 1_000L
        clock.boot = 5
        network.failure = networkError()

        assertEquals(GameplayState.EXPIRED, repository.syncGameplayState())
    }

    @Test
    fun offlineWithDeadlineExactlyNowIsExpired() = runTest {
        storeBoard(deadline = 1_000L, bootCount = 5)
        clock.elapsed = 1_000L
        clock.boot = 5
        network.failure = networkError()

        assertEquals(GameplayState.EXPIRED, repository.syncGameplayState())
    }

    @Test
    fun offlineWithDeadlineOneMillisecondAheadIsPlayable() = runTest {
        storeBoard(deadline = 1_001L, bootCount = 5)
        clock.elapsed = 1_000L
        clock.boot = 5
        network.failure = networkError()

        assertEquals(GameplayState.PLAYABLE, repository.syncGameplayState())
    }

    @Test
    fun offlineAfterRebootRequiresInternetEvenWithTimeLeft() = runTest {
        storeBoard(deadline = 10_000_000L, bootCount = 5)
        clock.boot = 6
        network.failure = networkError()

        assertEquals(GameplayState.INTERNET_REQUIRED, repository.syncGameplayState())
    }

    @Test
    fun offlineWithLowerBootCountThanStoredRequiresInternet() = runTest {
        storeBoard(deadline = 10_000_000L, bootCount = 5)
        clock.boot = 3
        network.failure = networkError()

        assertEquals(GameplayState.INTERNET_REQUIRED, repository.syncGameplayState())
    }

    @Test
    fun offlineWithUnknownBootCountRequiresInternetEvenIfItMatchesStoredOne() = runTest {
        storeBoard(deadline = 10_000_000L, bootCount = -1)
        clock.boot = -1
        network.failure = networkError()

        assertEquals(GameplayState.INTERNET_REQUIRED, repository.syncGameplayState())
    }

    @Test
    fun offlineAfterRebootChecksBootCountBeforeDeadline() = runTest {
        storeBoard(deadline = 500L, bootCount = 5)
        clock.elapsed = 1_000L
        clock.boot = 6
        network.failure = networkError()

        assertEquals(GameplayState.INTERNET_REQUIRED, repository.syncGameplayState())
    }

    @Test
    fun offlineDoesNotChangeTheStoredBoard() = runTest {
        storeBoard(deadline = 10_000L, bootCount = 5)
        val before = storedBoard()
        network.failure = networkError()

        repository.syncGameplayState()

        assertEquals(before, storedBoard())
        assertEquals(0, transactions.runs)
    }

    @Test
    fun offlineAfterOnlineSyncIsPlayableUntilTheSavedDeadline() = runTest {
        clock.elapsed = 1_000L
        clock.boot = 5
        network.expiration = expirationDto(date = TODAY, secondsLeft = 60)
        repository.syncGameplayState()

        clock.elapsed = 60_999L
        network.failure = networkError()

        assertEquals(GameplayState.PLAYABLE, repository.syncGameplayState())
    }

    @Test
    fun offlineAfterOnlineSyncIsExpiredAtTheSavedDeadline() = runTest {
        clock.elapsed = 1_000L
        clock.boot = 5
        network.expiration = expirationDto(date = TODAY, secondsLeft = 60)
        repository.syncGameplayState()

        clock.elapsed = 61_000L
        network.failure = networkError()

        assertEquals(GameplayState.EXPIRED, repository.syncGameplayState())
    }

    @Test
    fun secondsLeftAfterOnlineSyncCountsDownWithTheClock() = runTest {
        clock.elapsed = 1_000L
        network.expiration = expirationDto(date = TODAY, secondsLeft = 60)
        repository.syncGameplayState()

        clock.elapsed = 31_000L

        assertEquals(30, repository.getSecondsLeft())
    }

    @Test
    fun secondsLeftIsZeroWithoutStoredBoard() = runTest {
        assertEquals(0, repository.getSecondsLeft())
    }

    @Test
    fun secondsLeftIsTheRemainingTimeInWholeSeconds() = runTest {
        clock.elapsed = 1_000L
        storeBoard(deadline = 1_000L + 90_500L)

        assertEquals(90, repository.getSecondsLeft())
    }

    @Test
    fun secondsLeftIsZeroAfterTheDeadline() = runTest {
        clock.elapsed = 5_000L
        storeBoard(deadline = 1_000L)

        assertEquals(0, repository.getSecondsLeft())
    }

    @Test
    fun latestBoardIsNullWhenNothingIsStored() = runTest {
        assertNull(repository.getLatestBoard().first())
    }

    @Test
    fun latestBoardIsMappedToModelWithPlacesSortedByPosition() = runTest {
        dao.insertBoard(BoardEntity(boardDate = TODAY, deadline = 1L, bootCount = 1))
        dao.insertBoardPlaces(places(TODAY).reversed())

        val board = repository.getLatestBoard().first()!!

        assertEquals(TODAY, board.date)
        assertFalse(board.hasBingo)
        assertEquals((0 until PLACES_PER_BOARD).toList(), board.places.map { it.positionIndex })
        assertEquals("place-0", board.places.first().id)
        assertEquals("Place place-0", board.places.first().name)
    }

    @Test
    fun latestBoardIsTheOneWithNewestDate() = runTest {
        storeBoard(date = YESTERDAY)
        storeBoard(date = TODAY)

        assertEquals(TODAY, repository.getLatestBoard().first()!!.date)
    }

    @Test
    fun markingPlaceAsVisitedChangesOnlyThatPlace() = runTest {
        storeBoard()

        repository.markPlaceAsVisited(TODAY, "place-2")

        val places = repository.getLatestBoard().first()!!.places
        assertEquals(listOf("place-2"), places.filter { it.visited }.map { it.id })
    }

    @Test
    fun markingBingoSetsTheFlagOnTheBoard() = runTest {
        storeBoard()

        repository.markBingo(TODAY, 0)

        assertTrue(repository.getLatestBoard().first()!!.hasBingo)
    }

    private suspend fun storeBoard(
        date: String = TODAY,
        deadline: Long = 10_000_000L,
        bootCount: Int = 5
    ) {
        dao.insertBoard(BoardEntity(boardDate = date, deadline = deadline, bootCount = bootCount))
        dao.insertBoardPlaces(places(date))
    }

    private suspend fun storedBoard() = dao.getLatestBoardWithPlaces().first()!!

    private fun places(date: String): List<BoardPlaceEntity> =
        defaultPlaceIds().mapIndexed { index, id ->
            BoardPlaceEntity(
                boardDate = date,
                positionIndex = index,
                placeId = id,
                placeName = "Place $id",
                lat = 54.35,
                lon = 18.65,
                radiusMetres = 50
            )
        }

    private companion object {
        const val PLACES_PER_BOARD = 9
    }
}