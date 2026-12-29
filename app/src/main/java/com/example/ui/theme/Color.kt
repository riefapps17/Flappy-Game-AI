package com.example.ui.theme

import androidx.compose.ui.graphics.Color

data class GameBoyPalette(
    val id: String,
    val name: String,
    val bg: Color,
    val light: Color,
    val dark: Color,
    val black: Color
)

object GameBoyPalettes {
    val ORIGINAL = GameBoyPalette(
        id = "ORIGINAL",
        name = "ORIGINAL GREEN",
        bg = Color(0xFF9BBC0F),
        light = Color(0xFF8BAC0F),
        dark = Color(0xFF306230),
        black = Color(0xFF0F380F)
    )
    val GRAYSCALE = GameBoyPalette(
        id = "GRAYSCALE",
        name = "GRAYSCALE DMG",
        bg = Color(0xFFE2E2E2),
        light = Color(0xFFA8A8A8),
        dark = Color(0xFF5A5A5A),
        black = Color(0xFF111111)
    )
    val DESERT = GameBoyPalette(
        id = "DESERT",
        name = "DESERT SAND",
        bg = Color(0xFFE8D8A8),
        light = Color(0xFFC5B078),
        dark = Color(0xFF7A6030),
        black = Color(0xFF332610)
    )
    val ICE_BLUE = GameBoyPalette(
        id = "ICE_BLUE",
        name = "ICE BLUE FROSTY",
        bg = Color(0xFFC8E6FF),
        light = Color(0xFF8AC0F0),
        dark = Color(0xFF2E5A8A),
        black = Color(0xFF0E2442)
    )
    val BERRY_RED = GameBoyPalette(
        id = "BERRY_RED",
        name = "BERRY RED POCKET",
        bg = Color(0xFFFFD4D4),
        light = Color(0xFFE89898),
        dark = Color(0xFF913838),
        black = Color(0xFF4A1212)
    )
    val NIGHT_BLACK = GameBoyPalette(
        id = "NIGHT_BLACK",
        name = "NIGHT INVERTED",
        bg = Color(0xFF606060),
        light = Color(0xFF383838),
        dark = Color(0xFF181818),
        black = Color(0xFF000000)
    )

    val all = listOf(ORIGINAL, GRAYSCALE, DESERT, ICE_BLUE, BERRY_RED, NIGHT_BLACK)

    fun byId(id: String): GameBoyPalette =
        all.firstOrNull { it.id == id } ?: ORIGINAL
}
