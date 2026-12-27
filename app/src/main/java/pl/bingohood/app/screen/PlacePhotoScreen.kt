package pl.bingohood.app.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.bingohood.app.model.BoardPlace
import pl.bingohood.app.ui.components.BingohoodHeader

@Composable
fun PlacePhotoScreen(
    boardPlace: BoardPlace,
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {}
) {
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

            Text(
                text = "Miejsce do zaliczenia: ${boardPlace.name}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}