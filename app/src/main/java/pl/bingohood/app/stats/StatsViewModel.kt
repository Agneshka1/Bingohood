package pl.bingohood.app.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import pl.bingohood.app.model.PlayerStats
import pl.bingohood.app.repository.StatsRepositoryContract

class StatsViewModel(
    repository: StatsRepositoryContract
) : ViewModel() {

    val playerStats = repository.getPlayerStats().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = PlayerStats()
    )
}