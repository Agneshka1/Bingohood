package pl.bingohood.app.data.remote

import io.ktor.serialization.JsonConvertException
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import pl.bingohood.app.data.remote.dto.BoardDto
import pl.bingohood.app.data.remote.dto.ExpirationDto
import java.io.IOException

sealed class BoardRepositoryException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause) {

    class Network(cause: Throwable) :
        BoardRepositoryException("Brak połączenia z internetem", cause)

    class Server(cause: Throwable) :
        BoardRepositoryException("Błąd serwera", cause)

    class InvalidData(cause: Throwable) :
        BoardRepositoryException("Nieprawidłowy format danych", cause)
}

interface BoardRepositoryContract {
    suspend fun getTodayBoard(): BoardDto
    suspend fun getBingoExpiration(): ExpirationDto
}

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