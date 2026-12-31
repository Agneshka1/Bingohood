package pl.bingohood.app.gameplay.photo

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.bingohood.app.gameplay.location.LocationProviderContract
import pl.bingohood.app.gameplay.location.isAtCorrectLocation
import pl.bingohood.app.model.BoardPlace
import pl.bingohood.app.repository.BoardRepositoryContract

class PlacePhotoViewModel(
    private val locationProvider: LocationProviderContract,
    private val boardRepository: BoardRepositoryContract
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlacePhotoUiState())
    val uiState: StateFlow<PlacePhotoUiState> = _uiState.asStateFlow()
    private var pendingPhotoUri: Uri? = null

    fun savePendingUri(uri: Uri) {
        pendingPhotoUri = uri
    }

    fun onCameraResult(isPhotoTaken: Boolean, boardPlace: BoardPlace) {
        if (isPhotoTaken) {
            checkLocation(boardPlace)
        }
    }

    fun showLocationDeniedError() {
        _uiState.update {
            it.copy(
                errorMessage = "Aplikacja potrzebuje uprawnień do sprawdzenia lokalizacji"
            )
        }
    }

    fun checkGpsEnabled(): Boolean {
        if (locationProvider.isLocationEnabled()) {
            return true
        }

        _uiState.update {
            it.copy(
                errorMessage = "Włącz GPS w telefonie, aby miejsce mogło być zaliczone",
                isGpsDisabled = true
            )
        }
        return false
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null, isGpsDisabled = false) }
    }

    private fun checkLocation(boardPlace: BoardPlace) {
        viewModelScope.launch {
            _uiState.update { it.copy(photoState = PhotoState.PROCESSING) }

            val userLocation = locationProvider.getUserLocation()
            if (userLocation == null) {
                _uiState.update {
                    it.copy(
                        photoState = PhotoState.EMPTY,
                        errorMessage = "Wystąpił błąd podczas pobrania lokalizacji"
                    )
                }

            } else if (!isAtCorrectLocation(boardPlace, userLocation)) {
                _uiState.update {
                    it.copy(photoState = PhotoState.REJECTED)
                }

            } else {
                boardRepository.getLatestBoard().first()?.let {
                    boardRepository.markPlaceAsVisited(it.date, boardPlace.id)
                }
                _uiState.update {
                    it.copy(photoState = PhotoState.ACCEPTED, photoUri = pendingPhotoUri)
                }
            }
        }
    }
}