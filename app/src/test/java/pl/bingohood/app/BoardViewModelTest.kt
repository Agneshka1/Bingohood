
package pl.bingohood.app

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import pl.bingohood.app.board.BoardPhase
import pl.bingohood.app.board.BoardViewModel
import pl.bingohood.app.data.remote.BoardRepositoryContract
import pl.bingohood.app.data.remote.dto.BoardDto
import pl.bingohood.app.data.remote.dto.PlaceDto

@OptIn(ExperimentalCoroutinesApi::class)
class BoardViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun discoverBoard_loadsPlacesSuccessfully() = runTest(dispatcher) {
        val fakeRepository = FakeBoardRepository(
            BoardDto(
                date = "2026-12-07",
                places = listOf(
                    PlaceDto(
                        id = "1",
                        name = "Park",
                        lat = 54.0,
                        lon = 18.0,
                        radiusMetres = 100
                    )
                )
            )
        )

        val viewModel = BoardViewModel(fakeRepository)

        viewModel.discoverBoard()
        runCurrent()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(1, viewModel.uiState.value.places.size)
        assertEquals("Park", viewModel.uiState.value.places[0].name)
        assertEquals(
            BoardPhase.DISCOVERED,
            viewModel.uiState.value.boardPhase
        )
        assertNull(viewModel.uiState.value.errorMessage)
    }

    private class FakeBoardRepository(
        private val board: BoardDto
    ) : BoardRepositoryContract {

        override suspend fun getTodayBoard(): BoardDto = board
    }
}
