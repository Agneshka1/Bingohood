package pl.bingohood.app.navigation.destination

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import pl.bingohood.app.BingohoodApplication
import pl.bingohood.app.screen.StatsScreen
import pl.bingohood.app.stats.StatsViewModel
import pl.bingohood.app.stats.StatsViewModelFactory

@Composable
fun StatsDestination(activity: ComponentActivity) {
    val application = activity.application as BingohoodApplication
    val statsViewModel: StatsViewModel = viewModel(
        viewModelStoreOwner = activity,
        factory = StatsViewModelFactory(application.statsRepository)
    )
    val playerStats by statsViewModel.playerStats.collectAsStateWithLifecycle()

    StatsScreen(playerStats = playerStats)
}

