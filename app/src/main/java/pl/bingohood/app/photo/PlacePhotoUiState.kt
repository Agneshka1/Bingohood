package pl.bingohood.app.photo

import android.net.Uri

data class PlacePhotoUiState(
    val photoState: PhotoState = PhotoState.EMPTY,
    val photoUri: Uri? = null,
    val errorMessage: String? = null
)