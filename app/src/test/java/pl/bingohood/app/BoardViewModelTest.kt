package pl.bingohood.app

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import pl.bingohood.app.board.BoardPhase
import pl.bingohood.app.board.BoardViewModel
import pl.bingohood.app.repository.BoardRepository

@OptIn(ExperimentalCoroutinesApi::class)
class BoardViewModelTest {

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
        val repository = BoardRepository(
            FakeBoardNetworkDataSource(),
            FakeBoardDao(),
            FakeTransactionRunner(),
            FakeDeviceClock()
        )
        val viewModel = BoardViewModel(repository)
        runCurrent()

        viewModel.discoverBoard()
        runCurrent()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(9, viewModel.uiState.value.places.size)
        assertEquals("Place place-0", viewModel.uiState.value.places[0].name)
        assertEquals(BoardPhase.DISCOVERED, viewModel.uiState.value.boardPhase)
        assertNull(viewModel.uiState.value.errorMessage)

        viewModel.viewModelScope.cancel()
    }
}
