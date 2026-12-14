package pl.bingohood.app.dto

import kotlinx.serialization.Serializable

@Serializable
data class ExpirationDto(
    val date: String,
    val secondsLeft: Int
)