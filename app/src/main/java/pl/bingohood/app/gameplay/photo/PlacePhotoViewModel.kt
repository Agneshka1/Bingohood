package pl.bingohood.app.gameplay.photo

import android.net.Uri
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import pl.bingohood.app.gameplay.location.LocationProviderContract

class PlacePhotoViewModel(private val locationProvider: LocationProviderContract) : ViewModel() {

    private val _uiState = MutableStateFlow(PlacePhotoUiState())
    val uiState: StateFlow<PlacePhotoUiState> = _uiState.asStateFlow()
    private var pendingPhotoUri: Uri? = null

    fun savePendingUri(uri: Uri) {
        pendingPhotoUri = uri
    }

    fun onCameraResult(isPhotoTaken: Boolean) {
        if (isPhotoTaken) {
            _uiState.update {
                it.copy(
                    photoUri = pendingPhotoUri,
                    photoState = PhotoState.PROCESSING
                )
            }
        }
    }

    fun showLocationDeniedError() {
        _uiState.update {
            it.copy(
                errorMessage = "Aplikacja potrzebuje uprawnień do sprawdzenia lokalizacji"
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}