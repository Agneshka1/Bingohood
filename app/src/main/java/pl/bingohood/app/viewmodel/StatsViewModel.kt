package pl.bingohood.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import pl.bingohood.app.model.PlayerStats
import pl.bingohood.app.repository.StatsRepositoryContract

class StatsViewModel(
    repository: StatsRepositoryContract
) : ViewModel() {

    val playerStats = repository.playerStats.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlayerStats()
    )

    companion object {
        fun factory(repository: StatsRepositoryContract): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(StatsViewModel::class.java))
                    return StatsViewModel(repository) as T
                }
            }
    }
}

@Rule