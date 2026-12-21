package pl.bingohood.app.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(tableName = "board_place",
    foreignKeys = [
        ForeignKey(
            entity = BoardEntity::class,
            parentColumns = ["board_date"],
            childColumns = ["board_date"],
            onUpdate = ForeignKey.CASCADE,
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["board_date", "position_index"], unique = true),
        Index(value = ["board_date", "place_id"], unique = true)
    ]
)
data class BoardPlaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long=0,
    @ColumnInfo(name = "board_date") val boardDate: String,
    @ColumnInfo(name = "position_index") val positionIndex: Int,
    @ColumnInfo(name = "place_id") val placeId: String,
    @ColumnInfo(name = "place_name") val placeName: String,
    val lat: Double,
    val lon: Double,
    @ColumnInfo(name = "radius_metres") val radiusMetres: Int,
    val visited: Boolean=false
)