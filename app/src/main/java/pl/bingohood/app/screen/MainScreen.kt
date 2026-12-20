package pl.bingohood.app.screen

import androidx.compose.runtime.remember
import pl.bingohood.app.board.BoardViewModelFactory
import pl.bingohood.app.repository.BoardRepository
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import pl.bingohood.app.board.BoardViewModel
import pl.bingohood.app.navigation.AchievementsRoute
import pl.bingohood.app.navigation.BoardRoute
import pl.bingohood.app.navigation.GuideRoute
import pl.bingohood.app.navigation.StatsRoute
import pl.bingohood.app.ui.components.BingohoodBottomBar

@Composable
fun MainScreen() {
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
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BoardRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<BoardRoute> {
                val factory = remember {
                    BoardViewModelFactory(BoardRepository())
                }

                val viewModel: BoardViewModel = viewModel(
                    factory = factory
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                
                BoardScreen(
                    boardPhase = uiState.boardPhase,
                    places = uiState.places,
                    timeLeftInSeconds = uiState.timeLeftInSeconds,
                    isLoading = uiState.isLoading,
                    visitedIndices = uiState.visitedIndices,
                    maxInLine = uiState.maxInLine,
                    bingoLineIndices = uiState.bingoLineIndices,
                    onTileClick = { viewModel.toggleTileVisited(it) },
                    onNavigateToGuide = {
                        navController.navigate(GuideRoute)
                    },
                    onBoardDiscover = {
                        viewModel.discoverBoard()
                    },
                    errorMessage = uiState.errorMessage,
                    onErrorDismiss = viewModel::clearError
                )
            }

            composable<StatsRoute> { StatsScreen() }
            composable<AchievementsRoute> { AchievementsScreen() }

            composable<GuideRoute> {
                GuideScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
