package pl.bingohood.app.database

import androidx.room3.Database
import androidx.room3.RoomDatabase
import pl.bingohood.app.entity.BoardEntity
import pl.bingohood.app.entity.BoardPlaceEntity

@Database(entities = [BoardEntity::class, BoardPlaceEntity::class], version = 1)
abstract class BingohoodDatabase : RoomDatabase() {
    abstract fun boardDao(): BoardDao
}