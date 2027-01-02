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
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import pl.bingohood.app.database.BingohoodDatabase
import pl.bingohood.app.database.BoardDao
import pl.bingohood.app.database.StatsDao
import pl.bingohood.app.entity.BoardEntity
import pl.bingohood.app.entity.BoardPlaceEntity

@RunWith(AndroidJUnit4::class)
class StatsDaoTest {

    private lateinit var db: BingohoodDatabase
    private lateinit var statsDao: StatsDao
    private lateinit var boardDao: BoardDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, BingohoodDatabase::class.java)
            .setDriver(AndroidSQLiteDriver())
            .build()
        statsDao = db.statsDao()
        boardDao = db.boardDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun emptyDatabaseReturnsZerosAndEmptyDates() = runTest {
        assertEquals(0, statsDao.observeVisitedPlacesCount().first())
        assertEquals(0, statsDao.observeBingoWinsCount().first())
        assertEquals(0, statsDao.observeMaxPlacesInOneDay().first())
        assertEquals(emptyList<String>(), statsDao.observeVisitedDates().first())
    }

    @Test
    fun observeMaxPlacesInOneDayReturnsZeroWhenNoPlacesVisited() = runTest {
        boardDao.insertBoard(BoardEntity(boardDate = "2026-03-01", deadline = 1000L, bootCount = 1))
        boardDao.insertBoardPlaces(
            listOf(
                BoardPlaceEntity(
                    boardDate = "2026-03-01",
                    positionIndex = 0,
                    placeId = "p1",
                    placeName = "Place 1",
                    lat = 54.0,
                    lon = 18.0,
                    radiusMetres = 50,
                    visited = false,
                )
            )
        )

        assertEquals(0, statsDao.observeMaxPlacesInOneDay().first())
    }

    @Test
    fun observeMaxPlacesInOneDayReturnsMaximumFromMultipleDays() = runTest {
        // Dzień 1: 2 odwiedzone miejsca
        boardDao.insertBoard(BoardEntity(boardDate = "2026-03-01", deadline = 1000L, bootCount = 1))
        boardDao.insertBoardPlaces(
            listOf(
                BoardPlaceEntity(boardDate = "2026-03-01", positionIndex = 0, placeId = "p1", placeName = "P1", lat = 54.0, lon = 18.0, radiusMetres = 50, visited = true),
                BoardPlaceEntity(boardDate = "2026-03-01", positionIndex = 1, placeId = "p2", placeName = "P2", lat = 54.0, lon = 18.0, radiusMetres = 50, visited = true),
                BoardPlaceEntity(boardDate = "2026-03-01", positionIndex = 2, placeId = "p3", placeName = "P3", lat = 54.0, lon = 18.0, radiusMetres = 50, visited = false),
            )
        )

        // Dzień 2: 4 odwiedzone miejsca
        boardDao.insertBoard(BoardEntity(boardDate = "2026-03-02", deadline = 1000L, bootCount = 1))
        boardDao.insertBoardPlaces(
            listOf(
                BoardPlaceEntity(boardDate = "2026-03-02", positionIndex = 0, placeId = "p4", placeName = "P4", lat = 54.0, lon = 18.0, radiusMetres = 50, visited = true),
                BoardPlaceEntity(boardDate = "2026-03-02", positionIndex = 1, placeId = "p5", placeName = "P5", lat = 54.0, lon = 18.0, radiusMetres = 50, visited = true),
                BoardPlaceEntity(boardDate = "2026-03-02", positionIndex = 2, placeId = "p6", placeName = "P6", lat = 54.0, lon = 18.0, radiusMetres = 50, visited = true),
                BoardPlaceEntity(boardDate = "2026-03-02", positionIndex = 3, placeId = "p7", placeName = "P7", lat = 54.0, lon = 18.0, radiusMetres = 50, visited = true),
                BoardPlaceEntity(boardDate = "2026-03-02", positionIndex = 4, placeId = "p8", placeName = "P8", lat = 54.0, lon = 18.0, radiusMetres = 50, visited = false),
            )
        )

        assertEquals(4, statsDao.observeMaxPlacesInOneDay().first())
    }
}