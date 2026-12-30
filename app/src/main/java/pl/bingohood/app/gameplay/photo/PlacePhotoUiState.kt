package pl.bingohood.app.gameplay.photo

import android.net.Uri

data class PlacePhotoUiState(
    val photoState: PhotoState = PhotoState.EMPTY,
    val photoUri: Uri? = null,
    val errorMessage: String? = null,
    val isGpsDisabled: Boolean = false
)