
package pl.bingohood.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class BoardDto(
    val date: String,
    val places: List<PlaceDto>
)

@Serializable
data class PlaceDto(
    val name: String,
    val lat: Double,
    val lon: Double,
    val radiusMetres: Int,
    val id: String
)
