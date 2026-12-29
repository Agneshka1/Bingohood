package pl.bingohood.app.navigation.destination

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import pl.bingohood.app.board.BoardUiState
import pl.bingohood.app.navigation.BoardRoute
import pl.bingohood.app.photo.PlacePhotoViewModel
import pl.bingohood.app.photo.createPhotoUri
import pl.bingohood.app.screen.PlacePhotoScreen

@Composable
fun PlacePhotoDestination(
    navController: NavHostController,
    uiState: BoardUiState,
    placeId: String
) {
    val place = uiState.places.find { place -> place.id == placeId }
    val photoViewModel: PlacePhotoViewModel = viewModel()
    val photoUiState by photoViewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val takePicture = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { isPhotoTaken -> photoViewModel.onCameraResult(isPhotoTaken) }
    )

    if (place != null) {
        PlacePhotoScreen(
            boardPlace = place,
            photoState = photoUiState.photoState,
            onPhotoClick = {
                val uri = createPhotoUri(context)
                photoViewModel.savePendingUri(uri)
                takePicture.launch(uri)
            },
            onNavigateBack = { navController.popBackStack() }
        )

    } else if (uiState.isInitialized) {
        LaunchedEffect(Unit) {
            navController.popBackStack(BoardRoute, inclusive = false)
        }
    }
}