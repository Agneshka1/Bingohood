package pl.bingohood.app

import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModelProvider
import pl.bingohood.app.stats.StatsViewModel
import pl.bingohood.app.stats.StatsViewModelFactory
import pl.bingohood.app.board.BoardViewModel
import pl.bingohood.app.board.BoardViewModelFactory
import pl.bingohood.app.navigation.NavigationHandler
import pl.bingohood.app.ui.theme.BingohoodTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        val repository = (application as BingohoodApplication).boardRepository
        val boardViewModel = ViewModelProvider(this, BoardViewModelFactory(repository))[BoardViewModel::class.java]

        splashScreen.setKeepOnScreenCondition { !boardViewModel.uiState.value.isInitialized }
        splashScreen.setOnExitAnimationListener { splashScreenView ->
            (splashScreenView.view as ViewGroup).removeAllViews()
            splashScreenView.view.animate()
                .alpha(0f)
                .setDuration(300)
                .withEndAction { splashScreenView.remove() }
        }

        val statsRepository = (application as BingohoodApplication).statsRepository
        ViewModelProvider(this, StatsViewModelFactory(statsRepository))[StatsViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            BingohoodTheme {
                NavigationHandler()
            }
        }
    }
}
