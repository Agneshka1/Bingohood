package pl.bingohood.app

import pl.bingohood.app.clock.DeviceClockContract
import pl.bingohood.app.database.BoardDao
import pl.bingohood.app.database.TransactionRunner
import pl.bingohood.app.dto.BoardDto
import pl.bingohood.app.dto.ExpirationDto
import pl.bingohood.app.dto.PlaceDto
import pl.bingohood.app.entity.BoardEntity
import pl.bingohood.app.entity.BoardPlaceEntity
import pl.bingohood.app.network.BoardNetworkDataSourceContract
import pl.bingohood.app.network.BoardNetworkException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import pl.bingohood.app.entity.BoardWithPlaces

const val TODAY = "2026-12-23"
const val YESTERDAY = "2026-12-22"

fun placeDto(id: String) = PlaceDto(
    name = "Place $id",
    lat = 54.35,
    lon = 18.65,
    radiusMetres = 50,
    id = id
)

fun boardDto(date: String = TODAY, ids: List<String> = defaultPlaceIds()) =
    BoardDto(date = date, places = ids.map(::placeDto))

fun expirationDto(date: String = TODAY, secondsLeft: Int = 3600) =
    ExpirationDto(date = date, secondsLeft = secondsLeft)

fun networkError() = BoardNetworkException.Network(RuntimeException("no internet"))
fun serverError() = BoardNetworkException.Server(RuntimeException("server error"))
fun invalidDataError() = BoardNetworkException.InvalidData(RuntimeException("bad JSON"))

fun defaultPlaceIds(): List<String> = (0..8).map { "place-$it" }

class FakeDeviceClock(
    var elapsed: Long = 1_000L,
    var boot: Int = 5
) : DeviceClockContract {
    override fun elapsedRealtime(): Long = elapsed
    override fun bootCount(): Int = boot
}

class FakeTransactionRunner : TransactionRunner {
    var runs = 0
        private set

    override suspend fun <T> runInTransaction(block: suspend () -> T): T {
        runs++
        return block()
    }
}

class FakeBoardNetworkDataSource : BoardNetworkDataSourceContract {
    var expiration: ExpirationDto = expirationDto()
    var board: BoardDto = boardDto()

    // When set, both requests throw it.
    var failure: Throwable? = null

    // When set, only getTodayBoard throws it.
    var boardFailure: Throwable? = null

    var expirationCalls = 0
        private set
    var boardCalls = 0
        private set

    override suspend fun getBingoExpiration(): ExpirationDto {
        expirationCalls++
        failure?.let { throw it }
        return expiration
    }

    override suspend fun getTodayBoard(): BoardDto {
        boardCalls++
        failure?.let { throw it }
        boardFailure?.let { throw it }
        return board
    }
}

// In-memory BoardDao that works like Room: IGNORE on duplicates, newest board by date, Flow updates.
class FakeBoardDao : BoardDao {
    private val boards = mutableMapOf<String, BoardEntity>()
    private val places = mutableListOf<BoardPlaceEntity>()
    private val latest = MutableStateFlow<BoardWithPlaces?>(null)
    private var nextId = 1L

    override suspend fun insertBoard(board: BoardEntity) {
        boards.putIfAbsent(board.boardDate, board)
        refresh()
    }

    override suspend fun insertBoardPlaces(boardPlaces: List<BoardPlaceEntity>) {
        for (place in boardPlaces) {
            val duplicate = places.any {
                it.boardDate == place.boardDate &&
                        (it.positionIndex == place.positionIndex || it.placeId == place.placeId)
            }
            if (!duplicate) places.add(place.copy(id = nextId++))
        }
        refresh()
    }

    override suspend fun markPlaceAsVisited(boardDate: String, placeId: String) {
        updatePlaces { if (it.boardDate == boardDate && it.placeId == placeId) it.copy(visited = true) else it }
    }

    override suspend fun markBingo(boardDate: String, bingoLine: Int) {
        boards[boardDate]?.let { boards[boardDate] = it.copy(hasBingo = true, bingoLine = bingoLine) }
        refresh()
    }

    override suspend fun markDiscovered(boardDate: String) {
        boards[boardDate]?.let { boards[boardDate] = it.copy(discovered = true) }
        refresh()
    }

    override suspend fun updateBootCountAndDeadline(boardDate: String, deadline: Long, bootCount: Int) {
        boards[boardDate]?.let { boards[boardDate] = it.copy(deadline = deadline, bootCount = bootCount) }
        refresh()
    }

    override fun getLatestBoardWithPlaces(): Flow<BoardWithPlaces?> = latest

    private fun updatePlaces(change: (BoardPlaceEntity) -> BoardPlaceEntity) {
        for (i in places.indices) places[i] = change(places[i])
        refresh()
    }

    private fun refresh() {
        val date = boards.keys.maxOrNull()
        latest.value = date?.let {
            BoardWithPlaces(
                boards.getValue(it),
                places.filter { p -> p.boardDate == it })
        }
    }
}