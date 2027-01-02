package pl.bingohood.app.navigation.destination

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import pl.bingohood.app.BingohoodApplication
import pl.bingohood.app.board.BoardUiState
import pl.bingohood.app.gameplay.location.LocationProviderImpl
import pl.bingohood.app.navigation.BoardRoute
import pl.bingohood.app.gameplay.photo.PlacePhotoViewModel
import pl.bingohood.app.gameplay.photo.PlacePhotoViewModelFactory
import pl.bingohood.app.gameplay.photo.createPhotoUri
import pl.bingohood.app.gameplay.photo.savePhotoToGallery
import pl.bingohood.app.screen.PlacePhotoScreen

@Composable
fun PlacePhotoDestination(
    navController: NavHostController,
    uiState: BoardUiState,
    placeId: String
) {
    val context = LocalContext.current
    val locationProvider = LocationProviderImpl(context.applicationContext)
    val boardRepository = (context.applicationContext as BingohoodApplication).boardRepository

    val photoViewModel: PlacePhotoViewModel = viewModel(
        factory = PlacePhotoViewModelFactory(locationProvider, boardRepository)
    )

    val photoUiState by photoViewModel.uiState.collectAsStateWithLifecycle()
    val place = uiState.places.find { place -> place.id == placeId }

    val takePicture = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
        onResult = { isPhotoTaken -> place?.let { photoViewModel.onCameraResult(isPhotoTaken, it) } }
    )

    val photoUri = photoUiState.photoUri
    LaunchedEffect(photoUri) {
        if (photoUri != null) {
            savePhotoToGallery(context, photoUri)
        }
    }

    val locationPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            val isGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

            if (!isGranted) {
                photoViewModel.showLocationDeniedError()

            } else if (photoViewModel.checkGpsEnabled()) {
                val uri = createPhotoUri(context)
                photoViewModel.savePendingUri(uri)
                takePicture.launch(uri)
            }
        }
    )

    if (place != null) {
        PlacePhotoScreen(
            boardPlace = place,
            photoState = photoUiState.photoState,
            onPhotoClick = {
                locationPermission.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            },
            onNavigateBack = { navController.popBackStack() },
            locationErrorMessage = photoUiState.errorMessage,
            onErrorDismiss = { photoViewModel.clearError() },
            onOpenSettings = {
                if (photoUiState.isGpsDisabled) {
                    openLocationSettings(context)

                } else {
                    openAppSettings(context)
                }
                photoViewModel.clearError()
            }
        )

    } else if (uiState.isInitialized) {
        LaunchedEffect(Unit) {
            navController.popBackStack(BoardRoute, inclusive = false)
        }
    }
}

private fun openLocationSettings(context: Context) {
    context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
}

private fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null)
    )
    context.startActivity(intent)
}