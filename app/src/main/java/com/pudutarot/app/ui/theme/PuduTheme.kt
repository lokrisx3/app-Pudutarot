package com.pudutarot.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class PuduPalette(
    val isNight: Boolean,
    val skyTop: Color,
    val skyBottom: Color,
    val panelStart: Color,
    val panelEnd: Color,
    val panelBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val goldAccent: Color,
    val goldHalo: Color,
    val buttonStart: Color,
    val buttonEnd: Color,
    val buttonSelectedStart: Color,
    val buttonSelectedEnd: Color,
    val divider: Color,
    val sheetBackground: Color,
    val activeMeaningHighlight: Color
)

val DayPuduPalette = PuduPalette(
    isNight = false,
    skyTop = Color(0xFF87CEFA),
    skyBottom = Color(0xFFB3E5FF),
    panelStart = Color(0xCCEEF8FF),
    panelEnd = Color(0xB8D8F0FF),
    panelBorder = Color(0x663AA8E0),
    textPrimary = Color(0xFF083047),
    textSecondary = Color(0xFF1A4B66),
    goldAccent = Color(0xFFD9A600),
    goldHalo = Color(0xCCF0C929),
    buttonStart = Color(0xFF3AA8E0),
    buttonEnd = Color(0xFF157DCC),
    buttonSelectedStart = Color(0xFF4BB7ED),
    buttonSelectedEnd = Color(0xFF1F8CD9),
    divider = Color(0x33083047),
    sheetBackground = Color(0xFFEAF6FF),
    activeMeaningHighlight = Color(0x2E3AA8E0)
)

val NightPuduPalette = PuduPalette(
    isNight = true,
    skyTop = Color(0xFF0B2A3A),
    skyBottom = Color(0xFF020615),
    panelStart = Color(0xB80A121E),
    panelEnd = Color(0xAD060A14),
    panelBorder = Color(0x24FFFFFF),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFD6DCE5),
    goldAccent = Color(0xFFF0C929),
    goldHalo = Color(0xCCF0C929),
    buttonStart = Color(0xFF0A3D4A),
    buttonEnd = Color(0xFF0D5C5C),
    buttonSelectedStart = Color(0xFF115868),
    buttonSelectedEnd = Color(0xFF167575),
    divider = Color(0x3DF0C929),
    sheetBackground = Color(0xFF0A1424),
    activeMeaningHighlight = Color(0x2AF0C929)
)

val LocalPuduColors = staticCompositionLocalOf { DayPuduPalette }

private val PuduTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        letterSpacing = 1.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp
    )
)

@Composable
fun PuduTarotTheme(
    isNightMode: Boolean,
    content: @Composable () -> Unit
) {
    val target = if (isNightMode) NightPuduPalette else DayPuduPalette
    val animSpec = tween<Color>(durationMillis = 420)

    val skyTop by animateColorAsState(target.skyTop, animSpec, label = "skyTop")
    val skyBottom by animateColorAsState(target.skyBottom, animSpec, label = "skyBottom")
    val panelStart by animateColorAsState(target.panelStart, animSpec, label = "panelStart")
    val panelEnd by animateColorAsState(target.panelEnd, animSpec, label = "panelEnd")
    val panelBorder by animateColorAsState(target.panelBorder, animSpec, label = "panelBorder")
    val textPrimary by animateColorAsState(target.textPrimary, animSpec, label = "textPrimary")
    val textSecondary by animateColorAsState(target.textSecondary, animSpec, label = "textSecondary")
    val goldAccent by animateColorAsState(target.goldAccent, animSpec, label = "goldAccent")
    val buttonStart by animateColorAsState(target.buttonStart, animSpec, label = "buttonStart")
    val buttonEnd by animateColorAsState(target.buttonEnd, animSpec, label = "buttonEnd")
    val buttonSelectedStart by animateColorAsState(target.buttonSelectedStart, animSpec, label = "buttonSelStart")
    val buttonSelectedEnd by animateColorAsState(target.buttonSelectedEnd, animSpec, label = "buttonSelEnd")
    val divider by animateColorAsState(target.divider, animSpec, label = "divider")
    val sheetBackground by animateColorAsState(target.sheetBackground, animSpec, label = "sheetBg")
    val activeHighlight by animateColorAsState(target.activeMeaningHighlight, animSpec, label = "activeHighlight")

    val animatedPalette = PuduPalette(
        isNight = isNightMode,
        skyTop = skyTop,
        skyBottom = skyBottom,
        panelStart = panelStart,
        panelEnd = panelEnd,
        panelBorder = panelBorder,
        textPrimary = textPrimary,
        textSecondary = textSecondary,
        goldAccent = goldAccent,
        goldHalo = target.goldHalo,
        buttonStart = buttonStart,
        buttonEnd = buttonEnd,
        buttonSelectedStart = buttonSelectedStart,
        buttonSelectedEnd = buttonSelectedEnd,
        divider = divider,
        sheetBackground = sheetBackground,
        activeMeaningHighlight = activeHighlight
    )

    val colorScheme = if (isNightMode) {
        darkColorScheme(
            primary = Color(0xFF0D5C5C),
            secondary = Color(0xFFF0C929),
            background = Color(0xFF020615),
            surface = Color(0xFF0A1424),
            onPrimary = Color.White,
            onBackground = Color.White,
            onSurface = Color.White
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF157DCC),
            secondary = Color(0xFFE6B800),
            background = Color(0xFF87CEFA),
            surface = Color(0xFFEAF6FF),
            onPrimary = Color.White,
            onBackground = Color(0xFF083047),
            onSurface = Color(0xFF083047)
        )
    }

    CompositionLocalProvider(LocalPuduColors provides animatedPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PuduTypography,
            content = content
        )
    }
}
