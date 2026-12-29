package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalGameBoyPalette = staticCompositionLocalOf { GameBoyPalettes.ORIGINAL }

@Composable
fun BurungFlappyTheme(
    palette: GameBoyPalette = GameBoyPalettes.ORIGINAL,
    content: @Composable () -> Unit
) {
    val colorScheme = lightColorScheme(
        primary = palette.black,
        onPrimary = palette.bg,
        secondary = palette.dark,
        onSecondary = palette.bg,
        tertiary = palette.light,
        onTertiary = palette.black,
        background = palette.bg,
        onBackground = palette.black,
        surface = palette.light,
        onSurface = palette.black,
        surfaceVariant = palette.dark,
        onSurfaceVariant = palette.bg
    )

    CompositionLocalProvider(LocalGameBoyPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
