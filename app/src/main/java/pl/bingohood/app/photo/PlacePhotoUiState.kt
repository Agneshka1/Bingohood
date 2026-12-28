package pl.bingohood.app.photo

data class PlacePhotoUiState(
    val photoState: PhotoState = PhotoState.EMPTY,
    val errorMessage: String? = null
)