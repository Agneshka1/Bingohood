package pl.bingohood.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = NavyBlue,
    onPrimary = Color.White,
    secondary = BingoTileBorder,
    secondaryContainer = BingoTileBg,
    onSecondaryContainer = BingoTileText,
    onSecondary = Color.White,
    tertiary = VisitedTileBorder,
    tertiaryContainer = VisitedTileBg,
    onTertiaryContainer = VisitedTileText,
    onTertiary = Color.White,
    background = Color(0xFF0F172A),
    onBackground = Color.White,
    surface = Color(0xFF1E293B),
    onSurface = Color.White,
    surfaceVariant = GrayCell,
    onSurfaceVariant = SubtitleColor,
    outline = DividerColor,
    outlineVariant = DividerColor,
)

private val LightColorScheme = lightColorScheme(
    surfaceContainer = Color(0xFFF5F7FA),
    primary = NavyBlue,
    onPrimary = Color.White,
    secondary = BingoTileBorder,
    secondaryContainer = BingoTileBg,
    onSecondaryContainer = BingoTileText,
    onSecondary = Color.White,
    tertiary = VisitedTileBorder,
    tertiaryContainer = VisitedTileBg,
    onTertiaryContainer = VisitedTileText,
    onTertiary = Color.White,
    background = Color.White,
    onBackground = NavyBlue,
    surface = Color.White,
    onSurface = NavyBlue,
    surfaceVariant = GrayCell,
    onSurfaceVariant = SubtitleColor,
    outline = DividerColor,
    outlineVariant = DividerColor,
)

@Composable
fun BingohoodTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
