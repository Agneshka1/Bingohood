package pl.bingohood.app.database

interface TransactionRunner {
    suspend fun <T> runInTransaction(block: suspend () -> T) : T
}