package pl.bingohood.app.database

import androidx.room3.Dao
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StatsDao {

    @Query("SELECT COUNT(*) FROM board_place WHERE visited = 1")
    fun observeVisitedPlacesCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM board WHERE has_bingo = 1")
    fun observeBingoWinsCount(): Flow<Int>

    @Query(
        """
        SELECT DISTINCT board_date
        FROM board_place
        WHERE visited = 1
          AND board_date IS NOT NULL
          AND board_date != ''
        ORDER BY board_date DESC
        """
    )
    fun observeVisitedDates(): Flow<List<String>>

    @Query(
        """
        SELECT COALESCE(MAX(visited_count), 0)
        FROM (
            SELECT COUNT(*) AS visited_count
            FROM board_place
            WHERE visited = 1
              AND board_date IS NOT NULL
              AND board_date != ''
            GROUP BY board_date
        )
        """
    )
    fun observeMaxPlacesInOneDay(): Flow<Int>
}