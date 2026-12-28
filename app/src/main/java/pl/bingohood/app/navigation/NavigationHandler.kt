package pl.bingohood.app.navigation

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import pl.bingohood.app.board.BoardViewModel
import pl.bingohood.app.database.BingohoodDatabase
import pl.bingohood.app.repository.StatsRepository
import pl.bingohood.app.screen.AchievementsScreen
import pl.bingohood.app.screen.BoardScreen
import pl.bingohood.app.screen.GuideScreen
import pl.bingohood.app.screen.PlacePhotoScreen
import pl.bingohood.app.screen.StatsScreen
import pl.bingohood.app.ui.components.BingohoodBottomBar
import java.time.Clock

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
                        popUpTo(navController.graph.findStartDestination().id)
                        launchSingleTop = true
                    }
                },
            )
        },
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            modifier = Modifier.padding(paddingValues = innerPadding),
        )
    }
}

@Composable
private fun AppNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    val activity = LocalActivity.current as ComponentActivity
    val viewModel: BoardViewModel = viewModel(viewModelStoreOwner = activity)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = BoardRoute,
        modifier = modifier,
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
                onExitApp = activity::finish,
            )
        }

        composable<StatsRoute> {
            val context = LocalContext.current
            val appContext = remember(context) { context.applicationContext }
            val statsScope = remember(appContext) {
                CoroutineScope(SupervisorJob() + Dispatchers.IO)
            }
            val statsRepository = remember(appContext, statsScope) {
                val database = BingohoodDatabase.getDatabase(appContext)
                StatsRepository(
                    statsDao = database.statsDao(),
                    clock = Clock.systemDefaultZone(),
                    scope = statsScope,
                )
            }

            DisposableEffect(statsScope) {
                onDispose {
                    statsScope.cancel()
                }
            }

            StatsScreen(
                statsRepository = statsRepository,
                modifier = modifier,
            )
        }

        composable<AchievementsRoute> { AchievementsScreen() }

        composable<PlacePhotoRoute> {
            val placeId = it.toRoute<PlacePhotoRoute>().id
            val place = uiState.places.find { place -> place.id == placeId }

            if (place != null) {
                PlacePhotoScreen(
                    boardPlace = place,
                    onNavigateBack = { navController.popBackStack() }
                )

            } else if (uiState.isInitialized) {
                LaunchedEffect(Unit) {
                    navController.popBackStack(BoardRoute, inclusive = false)
                }
            }
        }

        composable<GuideRoute> {
            GuideScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}