package pl.bingohood.app.navigation.destination

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import pl.bingohood.app.board.BoardUiState
import pl.bingohood.app.board.BoardViewModel
import pl.bingohood.app.navigation.GuideRoute
import pl.bingohood.app.navigation.PlacePhotoRoute
import pl.bingohood.app.screen.BoardScreen

@Composable
fun BoardDestination(
    navController: NavHostController,
    viewModel: BoardViewModel,
    uiState: BoardUiState,
    activity: ComponentActivity
) {
    BoardScreen(
        boardPhase = uiState.boardPhase,
        places = uiState.places,
        timeLeftInSeconds = uiState.timeLeftInSeconds,
        isDownloading = uiState.isDownloading,
        isInitialized = uiState.isInitialized,
        visitedIndices = uiState.visitedIndices,
        maxInLine = uiState.maxInLine,
        bingoLineIndices = uiState.bingoLineIndices,
        onNavigateToGuide = {
            navController.navigate(GuideRoute)
        },
        onBoardDiscover = {
            viewModel.discoverBoard()
        },
        onTileClick = {
            val boardPlace = uiState.places.find { place -> place.id == it }
            if (boardPlace?.visited == false) {
                navController.navigate(PlacePhotoRoute(it))
            }
        },
        errorMessage = uiState.errorMessage,
        onErrorDismiss = viewModel::clearError,
        isInternetRequired = uiState.isInternetRequired,
        onExitApp = activity::finish,
    )
}