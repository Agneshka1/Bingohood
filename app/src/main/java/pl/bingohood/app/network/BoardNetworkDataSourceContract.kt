package pl.bingohood.app.network

import pl.bingohood.app.dto.BoardDto
import pl.bingohood.app.dto.ExpirationDto

interface BoardNetworkDataSourceContract {
    suspend fun getTodayBoard(): BoardDto
    suspend fun getBingoExpiration(): ExpirationDto
}