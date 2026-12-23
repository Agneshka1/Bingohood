package pl.bingohood.app.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.request.get
import io.ktor.serialization.JsonConvertException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import pl.bingohood.app.dto.BoardDto
import pl.bingohood.app.dto.ExpirationDto
import java.io.IOException

class BoardNetworkDataSource(
    private val client: HttpClient = BingoHttpClient.client
) : BoardNetworkDataSourceContract {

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
            throw BoardNetworkException.Network(e)
        } catch (e: ResponseException) {
            throw BoardNetworkException.Server(e)
        } catch (e: JsonConvertException) {
            throw BoardNetworkException.InvalidData(e)
        } catch (e: SerializationException) {
            throw BoardNetworkException.InvalidData(e)
    }
}