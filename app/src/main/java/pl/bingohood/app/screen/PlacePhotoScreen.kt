package pl.bingohood.app.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.bingohood.app.model.BoardPlace
import pl.bingohood.app.gameplay.photo.PhotoState
import pl.bingohood.app.ui.components.BingohoodHeader
import pl.bingohood.app.gameplay.photo.PhotoFrame
import pl.bingohood.app.gameplay.photo.toFrameContent
import pl.bingohood.app.ui.components.ErrorDialog

@Composable
fun PlacePhotoScreen(
    boardPlace: BoardPlace,
    photoState: PhotoState,
    modifier: Modifier = Modifier,
    onPhotoClick: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
    locationErrorMessage: String? = null,
    onErrorDismiss: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    if (locationErrorMessage != null) {
        ErrorDialog(
            message = locationErrorMessage,
            confirmText = "Otwórz ustawienia",
            onConfirm = onOpenSettings,
            dismissText = "Zamknij",
            onDismiss = onErrorDismiss
        )
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BingohoodHeader(
                subtitle = "Wykonaj zdjęcie",
                backStack = true,
                onNavigateBack = onNavigateBack
            )

            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "POLE DO ZDOBYCIA",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = boardPlace.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            PhotoFrame(content = photoState.toFrameContent(), onClick = onPhotoClick)
        }
    }
}