package pl.bingohood.app.gameplay.photo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import pl.bingohood.app.gameplay.location.LocationProviderContract

class PlacePhotoViewModelFactory(private val locationProvider: LocationProviderContract) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlacePhotoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PlacePhotoViewModel(locationProvider) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}