package pl.bingohood.app.dto

import kotlinx.serialization.Serializable

@Serializable
data class PlaceDto(
    val name: String,
    val lat: Double,
    val lon: Double,
    val radiusMetres: Int,
    val id: String
)