package pl.bingohood.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ExpirationDto(
    val date: String,
    val secondsLeft: Int
)