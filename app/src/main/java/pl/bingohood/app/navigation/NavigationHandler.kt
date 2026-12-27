package pl.bingohood.app.navigation

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import pl.bingohood.app.board.BoardViewModel
import pl.bingohood.app.screen.AchievementsScreen
import pl.bingohood.app.screen.BoardScreen
import pl.bingohood.app.screen.GuideScreen
import pl.bingohood.app.screen.PlacePhotoScreen
import pl.bingohood.app.screen.StatsScreen
import pl.bingohood.app.ui.components.BingohoodBottomBar

@Composable
fun NavigationHandler() {
    val navController = rememberNavController()
    val currentDestination = navController.currentBackStackEntryAsState().value?.destination

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            BingohoodBottomBar(
                currentDestination = currentDestination,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding -> AppNavHost(navController, modifier = Modifier.padding(innerPadding)) }
}

@Composable
private fun AppNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    val activity = LocalActivity.current as ComponentActivity
    val viewModel: BoardViewModel = viewModel(viewModelStoreOwner = activity)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = BoardRoute,
        modifier = modifier
    ) {
        composable<BoardRoute> {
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
                    navController.navigate(PlacePhotoRoute(it))
                },
                errorMessage = uiState.errorMessage,
                onErrorDismiss = viewModel::clearError,
                isInternetRequired = uiState.isInternetRequired,
                onExitApp = activity::finish
            )
        }

        composable<StatsRoute> { StatsScreen() }
        composable<AchievementsRoute> { AchievementsScreen() }

        composable<PlacePhotoRoute> {
            val placeId = it.toRoute<PlacePhotoRoute>().id

            uiState.places.find { place -> place.id == placeId }?.let { place ->
                PlacePhotoScreen(
                    boardPlace = place,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        composable<GuideRoute> {
            GuideScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}