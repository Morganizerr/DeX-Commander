package com.morganizerr.dexcommander.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object CommanderColors {
    // Windows 11 File Explorer Dark Mode (Fluent / Mica inspired)
    val BgRoot = Color(0xFF191919)
    val BgTitleBar = Color(0xFF141414)
    val BgTabActive = Color(0xFF202020)
    val BgTabInactive = Color(0xFF141414)
    val BgRibbon = Color(0xFF202020)
    val BgAddressBar = Color(0xFF191919)
    val BgSidebar = Color(0xFF191919)
    val BgPane = Color(0xFF1C1C1C)
    val BgPaneHeader = Color(0xFF232323)
    val BgRowAlt = Color(0xFF1E1E1E)
    val BgRowHover = Color(0xFF2A2A2A)
    val BgRowSelected = Color(0xFF2C3640)
    val BgRowCursor = Color(0xFF272727)
    val BgPreview = Color(0xFF1D1D1D)
    val BgCard = Color(0xFF252525)
    val BgInput = Color(0xFF262626)

    val Border = Color(0xFF2E2E2E)
    val BorderSubtle = Color(0xFF262626)
    val BorderActive = Color(0xFF4CC2FF)
    val BorderInactive = Color(0xFF2B2B2B)

    val TextPrimary = Color(0xFFF3F3F3)
    val TextSecondary = Color(0xFFBBBBBB)
    val TextMuted = Color(0xFF8A8A8A)

    val AccentCyan = Color(0xFF4CC2FF)
    val AccentBlue = Color(0xFF60CDFF)
    val AccentFolder = Color(0xFFE8B931)
    val AccentGreen = Color(0xFF6CCB5F)
    val AccentAmber = Color(0xFFF5B731)
    val AccentPurple = Color(0xFFB48EFF)
    val AccentRed = Color(0xFFFF6B6B)
    val AccentPink = Color(0xFFF48FB1)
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
