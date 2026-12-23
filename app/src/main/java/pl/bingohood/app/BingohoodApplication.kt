package pl.bingohood.app

import android.app.Application
import pl.bingohood.app.clock.DeviceClockImpl
import pl.bingohood.app.database.BingohoodDatabase
import pl.bingohood.app.database.RoomTransactionRunner
import pl.bingohood.app.network.BoardNetworkDataSource
import pl.bingohood.app.repository.BoardRepository

class BingohoodApplication : Application() {

    val boardRepository by lazy {
        val database = BingohoodDatabase.getDatabase(this)
        val boardDao = database.boardDao()
        val transactionRunner = RoomTransactionRunner(database)
        val deviceClock = DeviceClockImpl(this)
        val boardNetworkDataSource = BoardNetworkDataSource()
        BoardRepository(boardNetworkDataSource, boardDao, transactionRunner, deviceClock)
    }
}