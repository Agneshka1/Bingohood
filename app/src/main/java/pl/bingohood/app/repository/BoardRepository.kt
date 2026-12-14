package pl.bingohood.app.repository

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.serialization.JsonConvertException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import pl.bingohood.app.network.BingoHttpClient
import pl.bingohood.app.data.remote.dto.BoardDto
import pl.bingohood.app.data.remote.dto.ExpirationDto
import java.io.IOException

class BoardRepository(
    private val client: HttpClient = BingoHttpClient.client
) : BoardRepositoryContract {

    override suspend fun getTodayBoard(): BoardDto = safeCall {
        client.get("api/board/today").body()
    }

    override suspend fun getBingoExpiration(): ExpirationDto = safeCall {
        client.get("api/bingo/expiration").body()
    }

    private suspend fun <T> safeCall(block: suspend () -> T): T =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            throw BoardRepositoryException.Network(e)
        } catch (e: ResponseException) {
            throw BoardRepositoryException.Server(e)
        } catch (e: JsonConvertException) {
            throw BoardRepositoryException.InvalidData(e)
        } catch (e: SerializationException) {
            throw BoardRepositoryException.InvalidData(e)
    }
}