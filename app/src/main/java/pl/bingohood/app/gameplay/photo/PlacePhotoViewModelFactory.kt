package pl.bingohood.app.gameplay.photo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import pl.bingohood.app.gameplay.location.LocationProviderContract
import pl.bingohood.app.repository.BoardRepositoryContract

class PlacePhotoViewModelFactory(
    private val locationProvider: LocationProviderContract,
    private val boardRepository: BoardRepositoryContract
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlacePhotoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PlacePhotoViewModel(locationProvider, boardRepository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}