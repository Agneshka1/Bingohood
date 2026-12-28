package pl.bingohood.app

import pl.bingohood.app.repository.StatsRepository
import java.time.Clock
import android.app.Application
import pl.bingohood.app.clock.DeviceClockImpl
import pl.bingohood.app.database.BingohoodDatabase
import pl.bingohood.app.database.RoomTransactionRunner
import pl.bingohood.app.network.BoardNetworkDataSource
import pl.bingohood.app.repository.BoardRepository

class BingohoodApplication : Application() {

    private val database by lazy { BingohoodDatabase.getDatabase(this) }

    val boardRepository by lazy {
        val boardDao = database.boardDao()
        val transactionRunner = RoomTransactionRunner(database)
        val deviceClock = DeviceClockImpl(this)
        val boardNetworkDataSource = BoardNetworkDataSource()
        BoardRepository(boardNetworkDataSource, boardDao, transactionRunner, deviceClock)
    }

    val statsRepository by lazy {
        StatsRepository(database.statsDao(), Clock.systemDefaultZone())
    }
}

@Rule