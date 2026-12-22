package pl.bingohood.app

import kotlinx.coroutines.runBlocking
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test
import pl.bingohood.app.network.BoardNetworkDataSource
import pl.bingohood.app.network.BoardNetworkException

class BoardRepositoryTest {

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
            val repository = BoardNetworkDataSource(client)
            val board = repository.getTodayBoard()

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
            val repository = BoardNetworkDataSource(client)

            try {
                repository.getTodayBoard()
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
            val repository = BoardNetworkDataSource(client)

            try {
                repository.getTodayBoard()
                throw AssertionError("Expected invalid data error")
            } catch (e: BoardNetworkException.InvalidData) {
                // Expected
            }
        } finally {
            client.close()
        }
    }
}