package pl.bingohood.app.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "board")
data class BoardEntity(
    @PrimaryKey @ColumnInfo(name = "board_date") val boardDate: String,
    val deadline: Long,
    @ColumnInfo(name = "boot_count") val bootCount: Int,
    @ColumnInfo(name = "has_bingo") val hasBingo: Boolean=false,
    val discovered: Boolean=false,
    @ColumnInfo(name = "bingo_line") val bingoLine: Int? = null
)
