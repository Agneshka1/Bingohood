package pl.bingohood.app.screen

import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.bingohood.app.R
import pl.bingohood.app.board.BoardPhase
import pl.bingohood.app.model.BoardPlace
import pl.bingohood.app.ui.components.BingohoodButton
import pl.bingohood.app.ui.components.BingohoodHeader
import pl.bingohood.app.ui.components.ErrorDialog
import kotlin.math.abs

private const val UNKNOWN_PLACE = "?"

@Composable
fun BoardScreen(
    boardPhase: BoardPhase,
    places: List<BoardPlace>,
    timeLeftInSeconds: Int,
    isDownloading: Boolean = false,
    isInitialized: Boolean = true,
    onNavigateToGuide: () -> Unit,
    onBoardDiscover: () -> Unit,
    modifier: Modifier = Modifier,
    visitedIndices: Set<Int> = emptySet(),
    maxInLine: Int = 0,
    bingoLineIndices: Set<Int> = emptySet(),
    onTileClick: (String) -> Unit = {},
    errorMessage: String? = null,
    onErrorDismiss: () -> Unit = {},
    isInternetRequired: Boolean = false,
    onExitApp: () -> Unit = {}
) {
    if (!isInitialized) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {}
        return
    }

    if (isInternetRequired) {
        ErrorDialog(
            message = "Połącz się z internetem i uruchom aplikację ponownie.",
            confirmText = "Wyjdź z aplikacji",
            onConfirm = onExitApp
        )
    }

    errorMessage?.let { message ->
        ErrorDialog(
            message = message,
            confirmText = "Spróbuj ponownie",
            onConfirm = {
                onErrorDismiss()
                onBoardDiscover()
            },
            dismissText = "Zamknij",
            onDismiss = onErrorDismiss
        )
    }

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val scale = if (isLandscape) 0.75f else 1f
    val density = LocalDensity.current

    CompositionLocalProvider(
        LocalDensity provides Density(density.density * scale, density.fontScale)
    ) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BingohoodHeader(subtitle = "Zdobądź bingo!")

                Spacer(modifier = Modifier.height(24.dp))

                if (boardPhase == BoardPhase.UNDISCOVERED) {
                    Column(
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Codzienne wyzwanie",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                        Text(
                            text = "Odkryj dzisiejszą planszę!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Odwiedź 3 miejsca w jednej linii, by wygrać",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            BingoProgressTracker(maxInLine = maxInLine)
                        }

                        Text(
                            text = "Kliknij kafelek, aby dodać zdjęcie miejsca",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                var index = 0
                Column(
                    modifier = Modifier
                        .widthIn(max = 480.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    repeat(3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            repeat(3) {
                                val currentIndex = index
                                val placeName = places.getOrNull(currentIndex)?.name ?: UNKNOWN_PLACE

                                BoardTile(
                                    placeName = placeName,
                                    boardPhase = boardPhase,
                                    index = currentIndex,
                                    isVisited = currentIndex in visitedIndices,
                                    isBingoLine = currentIndex in bingoLineIndices,
                                    enabled = boardPhase == BoardPhase.DISCOVERED,
                                    onClick = { onTileClick(places[currentIndex].id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                                index++
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (boardPhase == BoardPhase.DISCOVERED) {
                        BoardTimerCard(timeLeftInSeconds = timeLeftInSeconds)
                    } else {
                        BingohoodButton(
                            text = if (isDownloading) "Pobieranie planszy..." else "Odkryj planszę",
                            onClick = onBoardDiscover,
                            modifier = Modifier.fillMaxWidth(),
                            iconRes = R.drawable.star_border,
                            iconTint = MaterialTheme.colorScheme.secondary
                        )
                    }

                    OutlinedButton(
                        onClick = onNavigateToGuide,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.baseline_info_24),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Zasady gry",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BingoProgressTracker(maxInLine: Int) {
    if (maxInLine >= 3) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.secondaryContainer,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.achievements),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Masz BINGO!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    } else {
        val text = when (maxInLine) {
            1 -> "Jeszcze 2 miejsca do BINGO"
            2 -> "Już tylko 1 miejsce do BINGO!"
            else -> "3 miejsca do BINGO"
        }
        val textColor = if (maxInLine == 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text, color = textColor, fontWeight = FontWeight.Medium)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (i in 0 until 3) {
                    val color = when {
                        i < maxInLine -> if (maxInLine == 1) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    Box(
                        modifier = Modifier
                            .height(8.dp)
                            .weight(1f)
                            .background(color, CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
fun BoardTimerCard(
    timeLeftInSeconds: Int,
    modifier: Modifier = Modifier
) {
    val hours = timeLeftInSeconds / 3600
    val minutes = (timeLeftInSeconds % 3600) / 60
    val seconds = timeLeftInSeconds % 60

    val formattedHours = hours.toString().padStart(2, '0')
    val formattedMinutes = minutes.toString().padStart(2, '0')
    val formattedSeconds = seconds.toString().padStart(2, '0')

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Lewa strona - Ikona i teksty
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.baseline_schedule_24),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Nowa plansza",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "pojawi się za",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                    )
                }
            }

            // Prawa strona - Zegar cyfrowy
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TimerDigitBox(text = formattedHours, textColor = MaterialTheme.colorScheme.onPrimary)
                Text(":", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                TimerDigitBox(text = formattedMinutes, textColor = MaterialTheme.colorScheme.onPrimary)
                Text(":", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                TimerDigitBox(text = formattedSeconds, textColor = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

@Composable
private fun TimerDigitBox(text: String, textColor: Color) {
    Box(
        modifier = Modifier
            .height(48.dp)
            .width(44.dp)
            .background(
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
fun BoardTile(
    placeName: String,
    boardPhase: BoardPhase,
    index: Int,
    isVisited: Boolean,
    isBingoLine: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    val rotation by animateFloatAsState(
        targetValue = if (boardPhase == BoardPhase.DISCOVERED) 180f else 0f,
        animationSpec = tween(durationMillis = 400, delayMillis = index * 50),
        label = "flipAnimation"
    )

    val isFlipped by remember { derivedStateOf { rotation > 90f } }
    var revealedName by remember { mutableStateOf(placeName) }

    LaunchedEffect(boardPhase, placeName) {
        if (boardPhase == BoardPhase.DISCOVERED) revealedName = placeName
    }

    val currentText = if (isFlipped) revealedName else UNKNOWN_PLACE
    val isPlaceholder = currentText == UNKNOWN_PLACE
    val isHighlighted = isBingoLine || isVisited

    val (bgColor, borderColor) = when {
        isBingoLine -> colors.secondaryContainer to colors.secondary
        isVisited -> colors.tertiaryContainer to colors.tertiary
        else -> colors.surface to colors.outlineVariant
    }
    val textColor = if (isHighlighted) colors.primary else colors.onSurfaceVariant

    Card(
        modifier = modifier
            .clickable(enabled = enabled, onClick = onClick)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density

                val scale = 0.92f + 0.08f * abs(rotation - 90f) / 90f
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
                .graphicsLayer { if (isFlipped) rotationY = 180f },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = currentText,
                fontSize = if (isPlaceholder) 24.sp else 14.sp,
                fontWeight = when {
                    isHighlighted -> FontWeight.SemiBold
                    isPlaceholder -> FontWeight.Bold
                    else -> FontWeight.Medium
                },
                color = textColor,
                textAlign = TextAlign.Center,
                lineHeight = if (isPlaceholder) 28.sp else 18.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
