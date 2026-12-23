package pl.bingohood.app.entity

import androidx.room3.Embedded
import androidx.room3.Relation

data class BoardWithPlaces(
    @Embedded val board: BoardEntity,
    @Relation(parentColumns = ["board_date"], entityColumns = ["board_date"])
    val places: List<BoardPlaceEntity>
)