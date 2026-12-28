package pl.bingohood.app.database

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import pl.bingohood.app.entity.BoardEntity
import pl.bingohood.app.entity.BoardPlaceEntity

@Database(entities = [BoardEntity::class, BoardPlaceEntity::class], version = 1)
abstract class BingohoodDatabase : RoomDatabase() {
    abstract fun boardDao(): BoardDao
    abstract fun statsDao(): StatsDao

    companion object {
        @Volatile
        private var INSTANCE: BingohoodDatabase? = null

        fun getDatabase(context: Context): BingohoodDatabase {
            INSTANCE?.let { return it }

            synchronized(this) {
                INSTANCE?.let { return it }

                val database = buildDatabase(context)
                INSTANCE = database
                return database
            }
        }

        private fun buildDatabase(context: Context) : BingohoodDatabase {
            return Room.databaseBuilder<BingohoodDatabase>(context.applicationContext, "bingohood")
                .setDriver(AndroidSQLiteDriver())
                .build()
        }
    }
}