package pl.bingohood.app.gameplay.photo

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pl.bingohood.app.R

@Composable
fun PhotoState.toFrameContent(): PhotoFrameContent {
    val colors = MaterialTheme.colorScheme

    return when (this) {
        PhotoState.EMPTY -> PhotoFrameContent(
            title = "Brak zdjęcia",
            subtitle = "Dotknij, aby zrobić zdjęcie",
            icon = R.drawable.camera,
            iconColor = colors.primary,
            iconBackground = colors.surfaceVariant,
            borderColor = colors.onSurfaceVariant.copy(alpha = 0.35f),
            isDashed = true,
            isClickable = true
        )

        PhotoState.PROCESSING -> PhotoFrameContent(
            title = "Sprawdzanie lokalizacji...",
            subtitle = "Nie wychodź z tego ekranu",
            icon = null,
            iconColor = colors.primary,
            iconBackground = colors.surfaceVariant,
            borderColor = colors.outline,
            isDashed = false,
            isClickable = false
        )

        PhotoState.ACCEPTED -> PhotoFrameContent(
            title = "Miejsce zaliczone",
            subtitle = "Plansza została zaktualizowana",
            icon = R.drawable.check,
            iconColor = colors.onTertiaryContainer,
            iconBackground = colors.tertiaryContainer,
            borderColor = colors.tertiary,
            isDashed = true,
            isClickable = false
        )

        PhotoState.REJECTED -> PhotoFrameContent(
            title = "Jesteś za daleko od miejsca",
            subtitle = "Podejdź bliżej i spróbuj ponownie",
            icon = R.drawable.close,
            iconColor = colors.error,
            iconBackground = colors.error.copy(alpha = 0.1f),
            borderColor = colors.error.copy(alpha = 0.3f),
            isDashed = true,
            isClickable = true
        )
    }
}

@Composable
private fun LoadingSpinner(color: Color) {
    val transition = rememberInfiniteTransition(label = "spinner")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1000, easing = LinearEasing)),
        label = "rotation"
    )

    Canvas(modifier = Modifier.size(28.dp)) {
        val strokeWidth = 3.dp.toPx()
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        val arcTopLeft = Offset(strokeWidth / 2, strokeWidth / 2)
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)

        drawCircle(
            color = color.copy(alpha = 0.15f),
            radius = (size.minDimension - strokeWidth) / 2,
            style = stroke
        )

        drawArc(
            color = color,
            startAngle = rotation - 90f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = stroke
        )
    }
}

@Composable
fun PhotoFrame(
    content: PhotoFrameContent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = content.isClickable, onClick = onClick)
            .drawBehind {
                val strokeWidth = 2.dp.toPx()
                val dashes = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))

                drawRoundRect(
                    color = content.borderColor,
                    topLeft = Offset(strokeWidth / 2, strokeWidth / 2),
                    size = Size(size.width - strokeWidth, size.height - strokeWidth),
                    cornerRadius = CornerRadius(20.dp.toPx()),
                    style = Stroke(
                        width = strokeWidth,
                        pathEffect = if (content.isDashed) dashes else null
                    )
                )
            }
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(color = content.iconBackground, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (content.icon == null) {
                LoadingSpinner(color = content.iconColor)
            } else {
                Icon(
                    painter = painterResource(id = content.icon),
                    contentDescription = null,
                    tint = content.iconColor,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = content.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = content.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
