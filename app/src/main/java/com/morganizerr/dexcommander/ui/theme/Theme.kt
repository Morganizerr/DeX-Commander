package com.morganizerr.dexcommander.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.morganizerr.dexcommander.R
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

data class CommanderPalette(
    val isLight: Boolean,
    val bgRoot: Color,
    val bgTitleBar: Color,
    val bgTabActive: Color,
    val bgTabInactive: Color,
    val bgRibbon: Color,
    val bgAddressBar: Color,
    val bgSidebar: Color,
    val bgPane: Color,
    val bgPaneHeader: Color,
    val bgRowAlt: Color,
    val bgRowHover: Color,
    val bgRowSelected: Color,
    val bgRowCursor: Color,
    val bgPreview: Color,
    val bgCard: Color,
    val bgInput: Color,
    val border: Color,
    val borderSubtle: Color,
    val borderActive: Color,
    val borderInactive: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accentCyan: Color,
    val accentBlue: Color,
    val accentFolder: Color,
    val accentGreen: Color,
    val accentAmber: Color,
    val accentPurple: Color,
    val accentRed: Color,
    val accentPink: Color
)

enum class AppTheme(
    val label: String,
    val swatch: Color,
    val palette: CommanderPalette
) {
    FINDER_LIGHT(
        label = "Finder Light",
        swatch = Color(0xFF2E9DF7),
        palette = CommanderPalette(
            isLight = true,
            bgRoot = Color(0xFFFFFFFF),
            bgTitleBar = Color(0xFFF6F6F7),
            bgTabActive = Color(0xFFFFFFFF),
            bgTabInactive = Color(0xFFE9E9EC),
            bgRibbon = Color(0xFFF6F6F7),
            bgAddressBar = Color(0xFFF2F2F4),
            bgSidebar = Color(0xFFE8E8EC),
            bgPane = Color(0xFFFFFFFF),
            bgPaneHeader = Color(0xFFF4F4F6),
            bgRowAlt = Color(0xFFFAFAFC),
            bgRowHover = Color(0xFFEFEFF2),
            bgRowSelected = Color(0xFFDCEEFF),
            bgRowCursor = Color(0xFFEAF4FF),
            bgPreview = Color(0xFFF5F5F7),
            bgCard = Color(0xFFFFFFFF),
            bgInput = Color(0xFFEBEBEE),
            border = Color(0xFFD6D6DA),
            borderSubtle = Color(0xFFE4E4E8),
            borderActive = Color(0xFF2E9DF7),
            borderInactive = Color(0xFFDCDCE0),
            textPrimary = Color(0xFF1D1D1F),
            textSecondary = Color(0xFF515154),
            textMuted = Color(0xFF86868B),
            accentCyan = Color(0xFF2E9DF7),
            accentBlue = Color(0xFF0A84FF),
            accentFolder = Color(0xFF5FC3F8),
            accentGreen = Color(0xFF34C759),
            accentAmber = Color(0xFFFF9F0A),
            accentPurple = Color(0xFFAF52DE),
            accentRed = Color(0xFFFF3B30),
            accentPink = Color(0xFFFF2D55)
        )
    ),
    FINDER_DARK(
        label = "Finder Dark",
        swatch = Color(0xFF5FC3F8),
        palette = CommanderPalette(
            isLight = false,
            bgRoot = Color(0xFF1B1B1D),
            bgTitleBar = Color(0xFF262628),
            bgTabActive = Color(0xFF1B1B1D),
            bgTabInactive = Color(0xFF2E2E30),
            bgRibbon = Color(0xFF262628),
            bgAddressBar = Color(0xFF212123),
            bgSidebar = Color(0xFF232326),
            bgPane = Color(0xFF1B1B1D),
            bgPaneHeader = Color(0xFF252527),
            bgRowAlt = Color(0xFF1E1E20),
            bgRowHover = Color(0xFF2D2D30),
            bgRowSelected = Color(0xFF1E4466),
            bgRowCursor = Color(0xFF272729),
            bgPreview = Color(0xFF222224),
            bgCard = Color(0xFF2A2A2D),
            bgInput = Color(0xFF323235),
            border = Color(0xFF38383B),
            borderSubtle = Color(0xFF2F2F32),
            borderActive = Color(0xFF2E9DF7),
            borderInactive = Color(0xFF333336),
            textPrimary = Color(0xFFF5F5F7),
            textSecondary = Color(0xFFBDBDC2),
            textMuted = Color(0xFF8E8E93),
            accentCyan = Color(0xFF2E9DF7),
            accentBlue = Color(0xFF5FC3F8),
            accentFolder = Color(0xFF5FC3F8),
            accentGreen = Color(0xFF30D158),
            accentAmber = Color(0xFFFFD60A),
            accentPurple = Color(0xFFBF5AF2),
            accentRed = Color(0xFFFF453A),
            accentPink = Color(0xFFFF375F)
        )
    ),
    WINDOWS_DARK(
        label = "Windows Dark",
        swatch = Color(0xFF4CC2FF),
        palette = CommanderPalette(
            isLight = false,
            bgRoot = Color(0xFF191919),
            bgTitleBar = Color(0xFF141414),
            bgTabActive = Color(0xFF202020),
            bgTabInactive = Color(0xFF141414),
            bgRibbon = Color(0xFF202020),
            bgAddressBar = Color(0xFF191919),
            bgSidebar = Color(0xFF191919),
            bgPane = Color(0xFF1C1C1C),
            bgPaneHeader = Color(0xFF232323),
            bgRowAlt = Color(0xFF1E1E1E),
            bgRowHover = Color(0xFF2A2A2A),
            bgRowSelected = Color(0xFF2C3640),
            bgRowCursor = Color(0xFF272727),
            bgPreview = Color(0xFF1D1D1D),
            bgCard = Color(0xFF252525),
            bgInput = Color(0xFF262626),
            border = Color(0xFF2E2E2E),
            borderSubtle = Color(0xFF262626),
            borderActive = Color(0xFF4CC2FF),
            borderInactive = Color(0xFF2B2B2B),
            textPrimary = Color(0xFFF3F3F3),
            textSecondary = Color(0xFFBBBBBB),
            textMuted = Color(0xFF8A8A8A),
            accentCyan = Color(0xFF4CC2FF),
            accentBlue = Color(0xFF60CDFF),
            accentFolder = Color(0xFFE8B931),
            accentGreen = Color(0xFF6CCB5F),
            accentAmber = Color(0xFFF5B731),
            accentPurple = Color(0xFFB48EFF),
            accentRed = Color(0xFFFF6B6B),
            accentPink = Color(0xFFF48FB1)
        )
    ),
    OBSIDIAN_GOLD(
        label = "Obsidian Gold",
        swatch = Color(0xFFF5A623),
        palette = CommanderPalette(
            isLight = false,
            bgRoot = Color(0xFF101010),
            bgTitleBar = Color(0xFF0A0A0A),
            bgTabActive = Color(0xFF191919),
            bgTabInactive = Color(0xFF0A0A0A),
            bgRibbon = Color(0xFF161616),
            bgAddressBar = Color(0xFF101010),
            bgSidebar = Color(0xFF121212),
            bgPane = Color(0xFF141414),
            bgPaneHeader = Color(0xFF1E1E1E),
            bgRowAlt = Color(0xFF171717),
            bgRowHover = Color(0xFF242424),
            bgRowSelected = Color(0xFF2D2518),
            bgRowCursor = Color(0xFF221E18),
            bgPreview = Color(0xFF141414),
            bgCard = Color(0xFF1E1E1E),
            bgInput = Color(0xFF1D1D1D),
            border = Color(0xFF2C261D),
            borderSubtle = Color(0xFF221F1A),
            borderActive = Color(0xFFF5A623),
            borderInactive = Color(0xFF242424),
            textPrimary = Color(0xFFF5F5F5),
            textSecondary = Color(0xFFC2BCB0),
            textMuted = Color(0xFF8A8375),
            accentCyan = Color(0xFFF5A623),
            accentBlue = Color(0xFFFFC14D),
            accentFolder = Color(0xFFF5B731),
            accentGreen = Color(0xFF6CCB5F),
            accentAmber = Color(0xFFF5A623),
            accentPurple = Color(0xFFBFA2FF),
            accentRed = Color(0xFFFF6B6B),
            accentPink = Color(0xFFF48FB1)
        )
    ),
    WINDOWS_LIGHT(
        label = "Windows Light",
        swatch = Color(0xFF0067C0),
        palette = CommanderPalette(
            isLight = true,
            bgRoot = Color(0xFFF3F3F3),
            bgTitleBar = Color(0xFFEAEAEA),
            bgTabActive = Color(0xFFF9F9F9),
            bgTabInactive = Color(0xFFEAEAEA),
            bgRibbon = Color(0xFFF9F9F9),
            bgAddressBar = Color(0xFFF3F3F3),
            bgSidebar = Color(0xFFF3F3F3),
            bgPane = Color(0xFFFFFFFF),
            bgPaneHeader = Color(0xFFF5F5F5),
            bgRowAlt = Color(0xFFFAFAFA),
            bgRowHover = Color(0xFFEFEFEF),
            bgRowSelected = Color(0xFFE1EFFA),
            bgRowCursor = Color(0xFFEDF4FA),
            bgPreview = Color(0xFFF7F7F7),
            bgCard = Color(0xFFFFFFFF),
            bgInput = Color(0xFFFFFFFF),
            border = Color(0xFFE0E0E0),
            borderSubtle = Color(0xFFE9E9E9),
            borderActive = Color(0xFF0067C0),
            borderInactive = Color(0xFFE0E0E0),
            textPrimary = Color(0xFF1A1A1A),
            textSecondary = Color(0xFF555555),
            textMuted = Color(0xFF7A7A7A),
            accentCyan = Color(0xFF0067C0),
            accentBlue = Color(0xFF0078D4),
            accentFolder = Color(0xFFD9A300),
            accentGreen = Color(0xFF107C10),
            accentAmber = Color(0xFFC27C00),
            accentPurple = Color(0xFF6B46C1),
            accentRed = Color(0xFFC42B1C),
            accentPink = Color(0xFFC2185B)
        )
    ),
    NORD_FROST(
        label = "Nord Frost",
        swatch = Color(0xFF88C0D0),
        palette = CommanderPalette(
            isLight = false,
            bgRoot = Color(0xFF2E3440),
            bgTitleBar = Color(0xFF242933),
            bgTabActive = Color(0xFF3B4252),
            bgTabInactive = Color(0xFF242933),
            bgRibbon = Color(0xFF353C4A),
            bgAddressBar = Color(0xFF2E3440),
            bgSidebar = Color(0xFF2B303B),
            bgPane = Color(0xFF313744),
            bgPaneHeader = Color(0xFF3B4252),
            bgRowAlt = Color(0xFF343B49),
            bgRowHover = Color(0xFF434C5E),
            bgRowSelected = Color(0xFF434C5E),
            bgRowCursor = Color(0xFF3B4252),
            bgPreview = Color(0xFF2E3440),
            bgCard = Color(0xFF3B4252),
            bgInput = Color(0xFF3B4252),
            border = Color(0xFF434C5E),
            borderSubtle = Color(0xFF3A4252),
            borderActive = Color(0xFF88C0D0),
            borderInactive = Color(0xFF3D4556),
            textPrimary = Color(0xFFECEFF4),
            textSecondary = Color(0xFFD8DEE9),
            textMuted = Color(0xFF9AA5B8),
            accentCyan = Color(0xFF88C0D0),
            accentBlue = Color(0xFF81A1C1),
            accentFolder = Color(0xFFEBCB8B),
            accentGreen = Color(0xFFA3BE8C),
            accentAmber = Color(0xFFEBCB8B),
            accentPurple = Color(0xFFB48EAD),
            accentRed = Color(0xFFBF616A),
            accentPink = Color(0xFFB48EAD)
        )
    ),
    MIDNIGHT_PURPLE(
        label = "Midnight Purple",
        swatch = Color(0xFFBB9AF7),
        palette = CommanderPalette(
            isLight = false,
            bgRoot = Color(0xFF1A1B26),
            bgTitleBar = Color(0xFF13141C),
            bgTabActive = Color(0xFF24283B),
            bgTabInactive = Color(0xFF13141C),
            bgRibbon = Color(0xFF1F2335),
            bgAddressBar = Color(0xFF1A1B26),
            bgSidebar = Color(0xFF16161E),
            bgPane = Color(0xFF1D1F2E),
            bgPaneHeader = Color(0xFF24283B),
            bgRowAlt = Color(0xFF202231),
            bgRowHover = Color(0xFF2C314A),
            bgRowSelected = Color(0xFF33395A),
            bgRowCursor = Color(0xFF272B42),
            bgPreview = Color(0xFF191B28),
            bgCard = Color(0xFF24283B),
            bgInput = Color(0xFF24283B),
            border = Color(0xFF32374D),
            borderSubtle = Color(0xFF272B3F),
            borderActive = Color(0xFFBB9AF7),
            borderInactive = Color(0xFF2B3045),
            textPrimary = Color(0xFFC0CAF5),
            textSecondary = Color(0xFFA9B1D6),
            textMuted = Color(0xFF737AA2),
            accentCyan = Color(0xFFBB9AF7),
            accentBlue = Color(0xFF7AA2F7),
            accentFolder = Color(0xFFE0AF68),
            accentGreen = Color(0xFF9ECE6A),
            accentAmber = Color(0xFFE0AF68),
            accentPurple = Color(0xFFBB9AF7),
            accentRed = Color(0xFFF7768E),
            accentPink = Color(0xFFFF75A0)
        )
    ),
    EMERALD_FOREST(
        label = "Emerald Forest",
        swatch = Color(0xFF34D399),
        palette = CommanderPalette(
            isLight = false,
            bgRoot = Color(0xFF0F1914),
            bgTitleBar = Color(0xFF0A110E),
            bgTabActive = Color(0xFF16241D),
            bgTabInactive = Color(0xFF0A110E),
            bgRibbon = Color(0xFF131F19),
            bgAddressBar = Color(0xFF0F1914),
            bgSidebar = Color(0xFF0D1612),
            bgPane = Color(0xFF121D17),
            bgPaneHeader = Color(0xFF192921),
            bgRowAlt = Color(0xFF14201A),
            bgRowHover = Color(0xFF1E3128),
            bgRowSelected = Color(0xFF1D3A2D),
            bgRowCursor = Color(0xFF192C23),
            bgPreview = Color(0xFF101A15),
            bgCard = Color(0xFF16241D),
            bgInput = Color(0xFF17271F),
            border = Color(0xFF233A2E),
            borderSubtle = Color(0xFF1C2E25),
            borderActive = Color(0xFF34D399),
            borderInactive = Color(0xFF203429),
            textPrimary = Color(0xFFECFDF5),
            textSecondary = Color(0xFFA7C9B8),
            textMuted = Color(0xFF6F9481),
            accentCyan = Color(0xFF34D399),
            accentBlue = Color(0xFF6EE7B7),
            accentFolder = Color(0xFFE8B931),
            accentGreen = Color(0xFF34D399),
            accentAmber = Color(0xFFFBBF24),
            accentPurple = Color(0xFFA78BFA),
            accentRed = Color(0xFFF87171),
            accentPink = Color(0xFFF472B6)
        )
    ),
    DRACULA(
        label = "Dracula",
        swatch = Color(0xFFFF79C6),
        palette = CommanderPalette(
            isLight = false,
            bgRoot = Color(0xFF282A36),
            bgTitleBar = Color(0xFF21222C),
            bgTabActive = Color(0xFF343746),
            bgTabInactive = Color(0xFF21222C),
            bgRibbon = Color(0xFF2D303E),
            bgAddressBar = Color(0xFF282A36),
            bgSidebar = Color(0xFF21222C),
            bgPane = Color(0xFF282A36),
            bgPaneHeader = Color(0xFF343746),
            bgRowAlt = Color(0xFF2B2E3B),
            bgRowHover = Color(0xFF3B3F52),
            bgRowSelected = Color(0xFF44475A),
            bgRowCursor = Color(0xFF36394A),
            bgPreview = Color(0xFF242632),
            bgCard = Color(0xFF313442),
            bgInput = Color(0xFF343746),
            border = Color(0xFF44475A),
            borderSubtle = Color(0xFF373A4A),
            borderActive = Color(0xFFFF79C6),
            borderInactive = Color(0xFF3B3E50),
            textPrimary = Color(0xFFF8F8F2),
            textSecondary = Color(0xFFD6D6CE),
            textMuted = Color(0xFF8C92B3),
            accentCyan = Color(0xFFFF79C6),
            accentBlue = Color(0xFF8BE9FD),
            accentFolder = Color(0xFFF1FA8C),
            accentGreen = Color(0xFF50FA7B),
            accentAmber = Color(0xFFFFB86C),
            accentPurple = Color(0xFFBD93F9),
            accentRed = Color(0xFFFF5555),
            accentPink = Color(0xFFFF79C6)
        )
    ),
    SOLARIZED_SAND(
        label = "Solarized Sand",
        swatch = Color(0xFFCB4B16),
        palette = CommanderPalette(
            isLight = true,
            bgRoot = Color(0xFFFDF6E3),
            bgTitleBar = Color(0xFFE7DFCB),
            bgTabActive = Color(0xFFFDF6E3),
            bgTabInactive = Color(0xFFE7DFCB),
            bgRibbon = Color(0xFFF3ECDA),
            bgAddressBar = Color(0xFFEEE8D5),
            bgSidebar = Color(0xFFEEE8D5),
            bgPane = Color(0xFFFDF6E3),
            bgPaneHeader = Color(0xFFEEE8D5),
            bgRowAlt = Color(0xFFF8F1DD),
            bgRowHover = Color(0xFFEAE2CC),
            bgRowSelected = Color(0xFFE8DCC0),
            bgRowCursor = Color(0xFFEDE3CB),
            bgPreview = Color(0xFFF5EEDB),
            bgCard = Color(0xFFEEE8D5),
            bgInput = Color(0xFFFDF6E3),
            border = Color(0xFFD9D0B8),
            borderSubtle = Color(0xFFE4DBC4),
            borderActive = Color(0xFFCB4B16),
            borderInactive = Color(0xFFD9D0B8),
            textPrimary = Color(0xFF2E3A3D),
            textSecondary = Color(0xFF586E75),
            textMuted = Color(0xFF839496),
            accentCyan = Color(0xFFCB4B16),
            accentBlue = Color(0xFF268BD2),
            accentFolder = Color(0xFFB58900),
            accentGreen = Color(0xFF2AA198),
            accentAmber = Color(0xFFB58900),
            accentPurple = Color(0xFF6C71C4),
            accentRed = Color(0xFFDC322F),
            accentPink = Color(0xFFD33682)
        )
    ),
    CRIMSON_AMOLED(
        label = "Crimson AMOLED",
        swatch = Color(0xFFEF4444),
        palette = CommanderPalette(
            isLight = false,
            bgRoot = Color(0xFF000000),
            bgTitleBar = Color(0xFF000000),
            bgTabActive = Color(0xFF111111),
            bgTabInactive = Color(0xFF000000),
            bgRibbon = Color(0xFF0B0B0B),
            bgAddressBar = Color(0xFF000000),
            bgSidebar = Color(0xFF050505),
            bgPane = Color(0xFF000000),
            bgPaneHeader = Color(0xFF111111),
            bgRowAlt = Color(0xFF070707),
            bgRowHover = Color(0xFF191919),
            bgRowSelected = Color(0xFF2B1111),
            bgRowCursor = Color(0xFF180C0C),
            bgPreview = Color(0xFF060606),
            bgCard = Color(0xFF111111),
            bgInput = Color(0xFF121212),
            border = Color(0xFF262626),
            borderSubtle = Color(0xFF1A1A1A),
            borderActive = Color(0xFFEF4444),
            borderInactive = Color(0xFF1F1F1F),
            textPrimary = Color(0xFFFAFAFA),
            textSecondary = Color(0xFFBFBFBF),
            textMuted = Color(0xFF7D7D7D),
            accentCyan = Color(0xFFEF4444),
            accentBlue = Color(0xFFF87171),
            accentFolder = Color(0xFFE8B931),
            accentGreen = Color(0xFF4ADE80),
            accentAmber = Color(0xFFF59E0B),
            accentPurple = Color(0xFFC084FC),
            accentRed = Color(0xFFEF4444),
            accentPink = Color(0xFFFB7185)
        )
    )
}

object CommanderColors {
    var BgRoot by mutableStateOf(AppTheme.WINDOWS_DARK.palette.bgRoot)
        private set
    var BgTitleBar by mutableStateOf(AppTheme.WINDOWS_DARK.palette.bgTitleBar)
        private set
    var BgTabActive by mutableStateOf(AppTheme.WINDOWS_DARK.palette.bgTabActive)
        private set
    var BgTabInactive by mutableStateOf(AppTheme.WINDOWS_DARK.palette.bgTabInactive)
        private set
    var BgRibbon by mutableStateOf(AppTheme.WINDOWS_DARK.palette.bgRibbon)
        private set
    var BgAddressBar by mutableStateOf(AppTheme.WINDOWS_DARK.palette.bgAddressBar)
        private set
    var BgSidebar by mutableStateOf(AppTheme.WINDOWS_DARK.palette.bgSidebar)
        private set
    var BgPane by mutableStateOf(AppTheme.WINDOWS_DARK.palette.bgPane)
        private set
    var BgPaneHeader by mutableStateOf(AppTheme.WINDOWS_DARK.palette.bgPaneHeader)
        private set
    var BgRowAlt by mutableStateOf(AppTheme.WINDOWS_DARK.palette.bgRowAlt)
        private set
    var BgRowHover by mutableStateOf(AppTheme.WINDOWS_DARK.palette.bgRowHover)
        private set
    var BgRowSelected by mutableStateOf(AppTheme.WINDOWS_DARK.palette.bgRowSelected)
        private set
    var BgRowCursor by mutableStateOf(AppTheme.WINDOWS_DARK.palette.bgRowCursor)
        private set
    var BgPreview by mutableStateOf(AppTheme.WINDOWS_DARK.palette.bgPreview)
        private set
    var BgCard by mutableStateOf(AppTheme.WINDOWS_DARK.palette.bgCard)
        private set
    var BgInput by mutableStateOf(AppTheme.WINDOWS_DARK.palette.bgInput)
        private set

    var Border by mutableStateOf(AppTheme.WINDOWS_DARK.palette.border)
        private set
    var BorderSubtle by mutableStateOf(AppTheme.WINDOWS_DARK.palette.borderSubtle)
        private set
    var BorderActive by mutableStateOf(AppTheme.WINDOWS_DARK.palette.borderActive)
        private set
    var BorderInactive by mutableStateOf(AppTheme.WINDOWS_DARK.palette.borderInactive)
        private set

    var TextPrimary by mutableStateOf(AppTheme.WINDOWS_DARK.palette.textPrimary)
        private set
    var TextSecondary by mutableStateOf(AppTheme.WINDOWS_DARK.palette.textSecondary)
        private set
    var TextMuted by mutableStateOf(AppTheme.WINDOWS_DARK.palette.textMuted)
        private set

    var AccentCyan by mutableStateOf(AppTheme.WINDOWS_DARK.palette.accentCyan)
        private set
    var AccentBlue by mutableStateOf(AppTheme.WINDOWS_DARK.palette.accentBlue)
        private set
    var AccentFolder by mutableStateOf(AppTheme.WINDOWS_DARK.palette.accentFolder)
        private set
    var AccentGreen by mutableStateOf(AppTheme.WINDOWS_DARK.palette.accentGreen)
        private set
    var AccentAmber by mutableStateOf(AppTheme.WINDOWS_DARK.palette.accentAmber)
        private set
    var AccentPurple by mutableStateOf(AppTheme.WINDOWS_DARK.palette.accentPurple)
        private set
    var AccentRed by mutableStateOf(AppTheme.WINDOWS_DARK.palette.accentRed)
        private set
    var AccentPink by mutableStateOf(AppTheme.WINDOWS_DARK.palette.accentPink)
        private set

    fun apply(p: CommanderPalette) {
        BgRoot = p.bgRoot
        BgTitleBar = p.bgTitleBar
        BgTabActive = p.bgTabActive
        BgTabInactive = p.bgTabInactive
        BgRibbon = p.bgRibbon
        BgAddressBar = p.bgAddressBar
        BgSidebar = p.bgSidebar
        BgPane = p.bgPane
        BgPaneHeader = p.bgPaneHeader
        BgRowAlt = p.bgRowAlt
        BgRowHover = p.bgRowHover
        BgRowSelected = p.bgRowSelected
        BgRowCursor = p.bgRowCursor
        BgPreview = p.bgPreview
        BgCard = p.bgCard
        BgInput = p.bgInput
        Border = p.border
        BorderSubtle = p.borderSubtle
        BorderActive = p.borderActive
        BorderInactive = p.borderInactive
        TextPrimary = p.textPrimary
        TextSecondary = p.textSecondary
        TextMuted = p.textMuted
        AccentCyan = p.accentCyan
        AccentBlue = p.accentBlue
        AccentFolder = p.accentFolder
        AccentGreen = p.accentGreen
        AccentAmber = p.accentAmber
        AccentPurple = p.accentPurple
        AccentRed = p.accentRed
        AccentPink = p.accentPink
    }
}


val InterFontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

val FinderTypography = Typography(
    titleLarge = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, letterSpacing = (-0.25).sp),
    titleMedium = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, letterSpacing = (-0.2).sp),
    titleSmall = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 13.sp, letterSpacing = (-0.15).sp),
    bodyLarge = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Normal, fontSize = 14.sp, letterSpacing = (-0.12).sp),
    bodyMedium = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Normal, fontSize = 12.5.sp, letterSpacing = (-0.1).sp),
    bodySmall = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Normal, fontSize = 11.sp, letterSpacing = (-0.05).sp),
    labelLarge = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 12.5.sp, letterSpacing = (-0.1).sp),
    labelMedium = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 0.sp),
    labelSmall = TextStyle(fontFamily = InterFontFamily, fontWeight = FontWeight.Medium, fontSize = 10.sp, letterSpacing = 0.sp)
)

@Composable
fun DeXCommanderTheme(
    appTheme: AppTheme = AppTheme.WINDOWS_DARK,
    content: @Composable () -> Unit
) {
    CommanderColors.apply(appTheme.palette)
    val p = appTheme.palette
    val scheme = if (p.isLight) {
        lightColorScheme(
            primary = p.accentCyan,
            onPrimary = Color.White,
            secondary = p.accentGreen,
            onSecondary = Color.White,
            background = p.bgRoot,
            onBackground = p.textPrimary,
            surface = p.bgPane,
            onSurface = p.textPrimary,
            surfaceVariant = p.bgPaneHeader,
            onSurfaceVariant = p.textSecondary,
            error = p.accentRed,
            outline = p.border
        )
    } else {
        darkColorScheme(
            primary = p.accentCyan,
            onPrimary = p.bgRoot,
            secondary = p.accentGreen,
            onSecondary = p.bgRoot,
            background = p.bgRoot,
            onBackground = p.textPrimary,
            surface = p.bgPane,
            onSurface = p.textPrimary,
            surfaceVariant = p.bgPaneHeader,
            onSurfaceVariant = p.textSecondary,
            error = p.accentRed,
            outline = p.border
        )
    }

    MaterialTheme(
        colorScheme = scheme,
        typography = FinderTypography,
        content = content
    )
}
