package pl.bingohood.app.repository

import pl.bingohood.app.dto.BoardDto
import pl.bingohood.app.dto.ExpirationDto

interface BoardRepositoryContract {
    suspend fun getTodayBoard(): BoardDto
    suspend fun getBingoExpiration(): ExpirationDto
}