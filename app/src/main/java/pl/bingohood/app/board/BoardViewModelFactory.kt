package pl.bingohood.app.board

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import pl.bingohood.app.data.remote.BoardRepositoryContract

class BoardViewModelFactory(
    private val repository: BoardRepositoryContract
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BoardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BoardViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}