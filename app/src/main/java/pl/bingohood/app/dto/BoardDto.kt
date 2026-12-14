package pl.bingohood.app.dto

import kotlinx.serialization.Serializable

@Serializable
data class BoardDto(
    val date: String,
    val places: List<PlaceDto>
)