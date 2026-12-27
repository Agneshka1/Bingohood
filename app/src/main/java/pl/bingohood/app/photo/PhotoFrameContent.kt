package pl.bingohood.app.photo

import androidx.compose.ui.graphics.Color

data class PhotoFrameContent(
    val title: String,
    val subtitle: String,
    val icon: Int?, // if null - shows spinner
    val iconColor: Color,
    val iconBackground: Color,
    val borderColor: Color,
    val isDashed: Boolean,
    val isClickable: Boolean
)
