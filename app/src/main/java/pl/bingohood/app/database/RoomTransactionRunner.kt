package pl.bingohood.app.database

import androidx.room3.withWriteTransaction

class RoomTransactionRunner(private val database: BingohoodDatabase) : TransactionRunner {

    override suspend fun <T> runInTransaction(block: suspend () -> T): T {
        return database.withWriteTransaction {
            block()
        }
    }
}