package pl.bingohood.app.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow
import pl.bingohood.app.entity.BoardEntity
import pl.bingohood.app.entity.BoardPlaceEntity
import pl.bingohood.app.entity.BoardWithPlaces

@Dao
interface BoardDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBoard(board: BoardEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBoardPlaces(boardPlaces: List<BoardPlaceEntity>)

    @Query("UPDATE board_place SET visited = 1 WHERE board_date = :boardDate AND place_id = :placeId")
    suspend fun markPlaceAsVisited(boardDate: String, placeId: String)

    @Query("UPDATE board SET has_bingo = 1, bingo_line = :bingoLine WHERE board_date = :boardDate")
    suspend fun markBingo(boardDate: String, bingoLine: Int)

    @Query("UPDATE board SET discovered = 1 WHERE board_date = :boardDate")
    suspend fun markDiscovered(boardDate: String)

    @Query("UPDATE board SET boot_count = :bootCount, deadline = :deadline WHERE board_date = :boardDate")
    suspend fun updateBootCountAndDeadline(boardDate: String, deadline: Long, bootCount: Int)

    @Transaction
    @Query("SELECT * FROM board ORDER BY board_date DESC LIMIT 1")
    fun getLatestBoardWithPlaces() : Flow<BoardWithPlaces?>
}