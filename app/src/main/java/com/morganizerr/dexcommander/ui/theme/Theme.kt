package com.morganizerr.dexcommander.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object CommanderColors {
    val BgRoot = Color(0xFF0A0E17)
    val BgRibbon = Color(0xFF101726)
    val BgPane = Color(0xFF111927)
    val BgPaneHeader = Color(0xFF172133)
    val BgRowAlt = Color(0xFF141D2E)
    val BgRowSelected = Color(0xFF1A3452)
    val BgRowCursor = Color(0xFF1D2C44)
    val BgPreview = Color(0xFF0E1420)
    val BgInput = Color(0xFF0C121D)
    val Border = Color(0xFF243248)
    val BorderActive = Color(0xFF38BDF8)
    val BorderInactive = Color(0xFF1E293B)

    val TextPrimary = Color(0xFFE6EDF7)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)

    val AccentCyan = Color(0xFF38BDF8)
    val AccentBlue = Color(0xFF60A5FA)
    val AccentGreen = Color(0xFF22C55E)
    val AccentAmber = Color(0xFFF59E0B)
    val AccentPurple = Color(0xFFA78BFA)
    val AccentRed = Color(0xFFEF4444)
    val AccentPink = Color(0xFFF472B6)
}

private val DarkScheme = darkColorScheme(
    primary = CommanderColors.AccentCyan,
    onPrimary = CommanderColors.BgRoot,
    secondary = CommanderColors.AccentGreen,
    onSecondary = CommanderColors.BgRoot,
    background = CommanderColors.BgRoot,
    onBackground = CommanderColors.TextPrimary,
    surface = CommanderColors.BgPane,
    onSurface = CommanderColors.TextPrimary,
    surfaceVariant = CommanderColors.BgPaneHeader,
    onSurfaceVariant = CommanderColors.TextSecondary,
    error = CommanderColors.AccentRed,
    outline = CommanderColors.Border
)

@Composable
fun DeXCommanderTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        content = content
    )
}
