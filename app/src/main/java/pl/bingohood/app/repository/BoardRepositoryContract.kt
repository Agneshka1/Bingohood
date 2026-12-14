package pl.bingohood.app.repository

import pl.bingohood.app.data.remote.dto.BoardDto
import pl.bingohood.app.data.remote.dto.ExpirationDto

interface BoardRepositoryContract {
    suspend fun getTodayBoard(): BoardDto
    suspend fun getBingoExpiration(): ExpirationDto
}