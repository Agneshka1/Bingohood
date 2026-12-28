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
import pl.bingohood.app.database.StatsDao

@RunWith(AndroidJUnit4::class)
class StatsDaoTest {

    private lateinit var db: BingohoodDatabase
    private lateinit var statsDao: StatsDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, BingohoodDatabase::class.java)
            .setDriver(AndroidSQLiteDriver())
            .build()
        statsDao = db.statsDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun emptyDatabaseReturnsZerosAndEmptyDates() = runTest {
        assertEquals(0, statsDao.observeVisitedPlacesCount().first())
        assertEquals(0, statsDao.observeBingoWinsCount().first())
        assertEquals(emptyList<String>(), statsDao.observeVisitedDates().first())
    }
}