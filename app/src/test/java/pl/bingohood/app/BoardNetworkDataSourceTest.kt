package pl.bingohood.app

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test
import pl.bingohood.app.network.BoardNetworkDataSource
import pl.bingohood.app.network.BoardNetworkException
import java.io.IOException

class BoardNetworkDataSourceTest {

    @Test
    fun `getTodayBoard returns board from server`() = runBlocking {
        val engine = MockEngine {
            respond(
                content = """{"date":"2026-12-06","places":[]}""",
                status = HttpStatusCode.OK,
                headers = headersOf(
                    HttpHeaders.ContentType,
                    "application/json"
                )
            )
        }

        val client = HttpClient(engine) {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                })
            }
        }

        try {
            val dataSource = BoardNetworkDataSource(client)
            val board = dataSource.getTodayBoard()

            assertEquals("2026-12-06", board.date)
            assertEquals(0, board.places.size)
        } finally {
            client.close()
        }
    }

    @Test
    fun `getTodayBoard throws server error on HTTP 500`() = runBlocking {
        val engine = MockEngine {
            respond(
                content = "Server error",
                status = HttpStatusCode.InternalServerError
            )
        }

        val client = HttpClient(engine) {
            expectSuccess = true
        }

        try {
            val dataSource = BoardNetworkDataSource(client)

            try {
                dataSource.getTodayBoard()
                throw AssertionError("Expected server error")
            } catch (e: BoardNetworkException.Server) {
                // Expected server error
            }
        } finally {
            client.close()
        }
    }

    @Test
    fun `getTodayBoard throws invalid data on bad JSON`() = runBlocking {
        val engine = MockEngine {
            respond(
                content = "not json",
                status = HttpStatusCode.OK,
                headers = headersOf(
                    HttpHeaders.ContentType,
                    "application/json"
                )
            )
        }

        val client = HttpClient(engine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        try {
            val dataSource = BoardNetworkDataSource(client)

            try {
                dataSource.getTodayBoard()
                throw AssertionError("Expected invalid data error")
            } catch (e: BoardNetworkException.InvalidData) {
                // Expected
            }
        } finally {
            client.close()
        }
    }

    @Test
    fun `getTodayBoard throws network error when there is no connection`() = runBlocking {
        val engine = MockEngine {
            throw IOException("no internet")
        }

        val client = HttpClient(engine)

        try {
            val dataSource = BoardNetworkDataSource(client)

            try {
                dataSource.getTodayBoard()
                throw AssertionError("Expected network error")
            } catch (e: BoardNetworkException.Network) {
                // Expected network error
            }
        } finally {
            client.close()
        }
    }

    @Test
    fun `getBingoExpiration returns date and seconds left from server`() = runBlocking {
        val engine = MockEngine {
            respond(
                content = """{"date":"2026-12-23","secondsLeft":3600}""",
                status = HttpStatusCode.OK,
                headers = headersOf(
                    HttpHeaders.ContentType,
                    "application/json"
                )
            )
        }

        val client = HttpClient(engine) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        try {
            val dataSource = BoardNetworkDataSource(client)
            val expiration = dataSource.getBingoExpiration()

            assertEquals("2026-12-23", expiration.date)
            assertEquals(3600, expiration.secondsLeft.toInt())
        } finally {
            client.close()
        }
    }

    @Test
    fun `getBingoExpiration throws network error when there is no connection`() = runBlocking {
        val engine = MockEngine {
            throw IOException("no internet")
        }

        val client = HttpClient(engine)

        try {
            val dataSource = BoardNetworkDataSource(client)

            try {
                dataSource.getBingoExpiration()
                throw AssertionError("Expected network error")
            } catch (e: BoardNetworkException.Network) {
                // Expected network error
            }
        } finally {
            client.close()
        }
    }
}
