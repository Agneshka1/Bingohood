package pl.bingohood.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModelProvider
import pl.bingohood.app.viewmodel.StatsViewModel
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

        splashScreen.setKeepOnScreenCondition { !boardViewModel.uiState.value.isInitialized }

        val statsRepository = (application as BingohoodApplication).statsRepository
        ViewModelProvider(this, StatsViewModel.factory(statsRepository))[StatsViewModel::class.java]

        enableEdgeToEdge()

        enableEdgeToEdge()

        enableEdgeToEdge()
        setContent {
            BingohoodTheme {
                NavigationHandler()
            }
        }
    }
}
