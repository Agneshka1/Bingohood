package pl.bingohood.app

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import pl.bingohood.app.database.BingohoodDatabase
import pl.bingohood.app.database.BoardDao
import pl.bingohood.app.entity.BoardEntity
import pl.bingohood.app.entity.BoardPlaceEntity

@RunWith(AndroidJUnit4::class)
class BoardDaoTest {

    private lateinit var db: BingohoodDatabase
    private lateinit var dao: BoardDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder<BingohoodDatabase>(context)
            .setDriver(AndroidSQLiteDriver())
            .build()
        dao = db.boardDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun savedBoardIsReadBackWithAllPlaces() = runTest {
        saveBoard(DATE, deadline = 5_000L, bootCount = 7)

        val result = dao.getLatestBoardWithPlaces().first()

        assertNotNull(result)
        assertEquals(DATE, result!!.board.boardDate)
        assertEquals(5_000L, result.board.deadline)
        assertEquals(7, result.board.bootCount)
        assertFalse(result.board.hasBingo)
        assertEquals((0 until PLACES_PER_BOARD).toList(), result.places.map { it.positionIndex }.sorted())
        assertTrue(result.places.none { it.visited })
    }

    @Test
    fun markingPlaceAsVisitedChangesOnlyThatPlace() = runTest {
        saveBoard(DATE)

        dao.markPlaceAsVisited(DATE, "place-3")

        val places = dao.getLatestBoardWithPlaces().first()!!.places
        assertEquals(listOf("place-3"), places.filter { it.visited }.map { it.placeId })
    }

    @Test
    fun markingPlaceAsVisitedTwiceKeepsItVisited() = runTest {
        saveBoard(DATE)

        dao.markPlaceAsVisited(DATE, "place-3")
        dao.markPlaceAsVisited(DATE, "place-3")

        val places = dao.getLatestBoardWithPlaces().first()!!.places
        assertEquals(1, places.count { it.visited })
        assertTrue(places.single { it.placeId == "place-3" }.visited)
    }

    @Test
    fun markingPlaceAsVisitedDoesNotTouchOtherBoardsWithTheSamePlace() = runTest {
        saveBoard(OLDER_DATE)
        saveBoard(DATE)

        dao.markPlaceAsVisited(OLDER_DATE, "place-3")

        val latest = dao.getLatestBoardWithPlaces().first()!!
        assertEquals(DATE, latest.board.boardDate)
        assertTrue(latest.places.none { it.visited })
    }

    @Test
    fun markingBingoSetsTheFlagOnTheBoard() = runTest {
        saveBoard(DATE)

        dao.markBingo(DATE, 0)

        assertTrue(dao.getLatestBoardWithPlaces().first()!!.board.hasBingo)
    }

    @Test
    fun updatingDeadlineChangesDeadlineAndBootCountTogether() = runTest {
        saveBoard(DATE, deadline = 1_000L, bootCount = 1)

        dao.updateBootCountAndDeadline(DATE, deadline = 9_000L, bootCount = 2)

        val board = dao.getLatestBoardWithPlaces().first()!!.board
        assertEquals(9_000L, board.deadline)
        assertEquals(2, board.bootCount)
    }

    @Test
    fun savingTheSameBoardAgainKeepsProgressAndDoesNotDuplicatePlaces() = runTest {
        saveBoard(DATE)
        dao.markPlaceAsVisited(DATE, "place-3")

        saveBoard(DATE)

        val places = dao.getLatestBoardWithPlaces().first()!!.places
        assertEquals(PLACES_PER_BOARD, places.size)
        assertTrue(places.single { it.placeId == "place-3" }.visited)
    }

    @Test
    fun latestBoardIsChosenByBoardDateNotByInsertionOrder() = runTest {
        saveBoard(DATE)
        saveBoard(OLDER_DATE)

        val latest = dao.getLatestBoardWithPlaces().first()

        assertEquals(DATE, latest!!.board.boardDate)
    }

    @Test
    fun emptyDatabaseHasNoLatestBoard() = runTest {
        assertNull(dao.getLatestBoardWithPlaces().first())
    }

    private suspend fun saveBoard(date: String, deadline: Long = 1_000L, bootCount: Int = 1) {
        dao.insertBoard(BoardEntity(boardDate = date, deadline = deadline, bootCount = bootCount))
        dao.insertBoardPlaces(places(date))
    }

    private fun places(date: String): List<BoardPlaceEntity> =
        List(PLACES_PER_BOARD) { index ->
            BoardPlaceEntity(
                boardDate = date,
                positionIndex = index,
                placeId = "place-$index",
                placeName = "Place $index",
                lat = 54.35 + index * 0.001,
                lon = 18.65 + index * 0.001,
                radiusMetres = 50,
                visited = false
            )
        }

    private companion object {
        const val DATE = "2026-12-20"
        const val OLDER_DATE = "2026-12-19"
        const val PLACES_PER_BOARD = 9
    }
}