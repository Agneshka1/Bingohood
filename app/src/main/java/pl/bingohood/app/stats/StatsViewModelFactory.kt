package pl.bingohood.app.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import pl.bingohood.app.repository.StatsRepositoryContract

class StatsViewModelFactory(private val repository: StatsRepositoryContract) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StatsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StatsViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
