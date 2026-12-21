package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("Auto");

    companion object {
        fun fromCode(raw: String?): ThemeMode =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: LIGHT
    }
}

enum class AppColorTheme(
    val displayName: String,
    val subtitle: String,
    val swatchPrimary: Color,
    val swatchSecondary: Color,
    val swatchSurface: Color
) {
    ROYAL_MAROON(
        displayName = "Kumkum",
        subtitle = "Temple Maroon & Gold",
        swatchPrimary = TempleMaroon,
        swatchSecondary = SacredSaffron,
        swatchSurface = SandalwoodCream
    ),
    SAFFRON_SUNSET(
        displayName = "Kesar",
        subtitle = "Sacred Saffron & Amber",
        swatchPrimary = Color(0xFFD15B12),
        swatchSecondary = Color(0xFF9C4200),
        swatchSurface = Color(0xFFFFF6EB)
    ),
    TULSI_EMERALD(
        displayName = "Tulsi",
        subtitle = "Emerald Leaf & Brass",
        swatchPrimary = Color(0xFF1E6B4B),
        swatchSecondary = Color(0xFFB3861B),
        swatchSurface = Color(0xFFF3FBF6)
    ),
    PEACOCK_INDIGO(
        displayName = "Mayur",
        subtitle = "Peacock Blue & Teal",
        swatchPrimary = Color(0xFF1B4F72),
        swatchSecondary = Color(0xFF148F77),
        swatchSurface = Color(0xFFF2F8FC)
    ),
    LOTUS_ROSE(
        displayName = "Kamala",
        subtitle = "Lotus Rose & Coral",
        swatchPrimary = Color(0xFFAD2E5E),
        swatchSecondary = Color(0xFFD47A2A),
        swatchSurface = Color(0xFFFFF4F7)
    ),
    SANDALWOOD_GOLD(
        displayName = "Chandan",
        subtitle = "Bronze Ochre & Cream",
        swatchPrimary = Color(0xFF7D5A20),
        swatchSecondary = Color(0xFFC28E2C),
        swatchSurface = Color(0xFFFAF6EE)
    );

    companion object {
        fun fromCode(raw: String?): AppColorTheme =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: ROYAL_MAROON
    }
}

private fun lightSchemeFor(palette: AppColorTheme): ColorScheme = when (palette) {
    AppColorTheme.ROYAL_MAROON -> lightColorScheme(
        primary = TempleMaroon,
        onPrimary = Color.White,
        primaryContainer = TempleMaroonContainer,
        onPrimaryContainer = OnTempleMaroonContainer,
        secondary = SacredSaffron,
        onSecondary = Color.White,
        secondaryContainer = SaffronContainer,
        onSecondaryContainer = OnSaffronContainer,
        tertiary = TulsiGreen,
        onTertiary = Color.White,
        tertiaryContainer = TulsiGreenContainer,
        onTertiaryContainer = Color(0xFF0A3823),
        background = SandalwoodCream,
        onBackground = InkPrimary,
        surface = IvoryCard,
        onSurface = InkPrimary,
        surfaceVariant = ParchmentSubtle,
        onSurfaceVariant = InkSecondary,
        outline = WarmOutline,
        outlineVariant = WarmOutlineSubtle,
        error = AlertVermilion,
        onError = Color.White,
        errorContainer = AlertVermilionContainer,
        onErrorContainer = Color(0xFF410E0B)
    )

    AppColorTheme.SAFFRON_SUNSET -> lightColorScheme(
        primary = Color(0xFFD15B12),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFE2CB),
        onPrimaryContainer = Color(0xFF4A1B00),
        secondary = Color(0xFFB37B0A),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFF0C8),
        onSecondaryContainer = Color(0xFF432C00),
        tertiary = TulsiGreen,
        onTertiary = Color.White,
        tertiaryContainer = TulsiGreenContainer,
        onTertiaryContainer = Color(0xFF0A3823),
        background = Color(0xFFFFF6EB),
        onBackground = Color(0xFF2B1B0F),
        surface = Color(0xFFFFFDF9),
        onSurface = Color(0xFF2B1B0F),
        surfaceVariant = Color(0xFFF9ECDD),
        onSurfaceVariant = Color(0xFF634832),
        outline = Color(0xFFE4CCB3),
        outlineVariant = Color(0xFFF1E0CE),
        error = AlertVermilion,
        onError = Color.White,
        errorContainer = AlertVermilionContainer,
        onErrorContainer = Color(0xFF410E0B)
    )

    AppColorTheme.TULSI_EMERALD -> lightColorScheme(
        primary = Color(0xFF1E6B4B),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD2F0E0),
        onPrimaryContainer = Color(0xFF063822),
        secondary = Color(0xFFB3861B),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFF9EFC9),
        onSecondaryContainer = Color(0xFF402D00),
        tertiary = Color(0xFF2C6E7F),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD6EEF4),
        onTertiaryContainer = Color(0xFF083542),
        background = Color(0xFFF3FBF6),
        onBackground = Color(0xFF13261E),
        surface = Color(0xFFFAFEFB),
        onSurface = Color(0xFF13261E),
        surfaceVariant = Color(0xFFE4F2EA),
        onSurfaceVariant = Color(0xFF3E594C),
        outline = Color(0xFFC2DCCD),
        outlineVariant = Color(0xFFD7EAE0),
        error = AlertVermilion,
        onError = Color.White,
        errorContainer = AlertVermilionContainer,
        onErrorContainer = Color(0xFF410E0B)
    )

    AppColorTheme.PEACOCK_INDIGO -> lightColorScheme(
        primary = Color(0xFF1B4F72),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD2E8F8),
        onPrimaryContainer = Color(0xFF08273D),
        secondary = Color(0xFF148F77),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFD1F2EB),
        onSecondaryContainer = Color(0xFF063B30),
        tertiary = Color(0xFFB87B14),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFCECC8),
        onTertiaryContainer = Color(0xFF3F2800),
        background = Color(0xFFF2F8FC),
        onBackground = Color(0xFF12212E),
        surface = Color(0xFFFAFCFE),
        onSurface = Color(0xFF12212E),
        surfaceVariant = Color(0xFFE3EEF6),
        onSurfaceVariant = Color(0xFF3D5263),
        outline = Color(0xFFC0D3E2),
        outlineVariant = Color(0xFFD8E5EF),
        error = AlertVermilion,
        onError = Color.White,
        errorContainer = AlertVermilionContainer,
        onErrorContainer = Color(0xFF410E0B)
    )

    AppColorTheme.LOTUS_ROSE -> lightColorScheme(
        primary = Color(0xFFAD2E5E),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFAD8E4),
        onPrimaryContainer = Color(0xFF470822),
        secondary = Color(0xFFD47A2A),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFCE7D2),
        onSecondaryContainer = Color(0xFF4A2500),
        tertiary = TulsiGreen,
        onTertiary = Color.White,
        tertiaryContainer = TulsiGreenContainer,
        onTertiaryContainer = Color(0xFF0A3823),
        background = Color(0xFFFFF4F7),
        onBackground = Color(0xFF2D1520),
        surface = Color(0xFFFFFBFC),
        onSurface = Color(0xFF2D1520),
        surfaceVariant = Color(0xFFF6E6EC),
        onSurfaceVariant = Color(0xFF664251),
        outline = Color(0xFFE3C4D0),
        outlineVariant = Color(0xFFEFDAE3),
        error = AlertVermilion,
        onError = Color.White,
        errorContainer = AlertVermilionContainer,
        onErrorContainer = Color(0xFF410E0B)
    )

    AppColorTheme.SANDALWOOD_GOLD -> lightColorScheme(
        primary = Color(0xFF7D5A20),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFF4E4C4),
        onPrimaryContainer = Color(0xFF372400),
        secondary = Color(0xFFC28E2C),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFAEFD2),
        onSecondaryContainer = Color(0xFF3E2A00),
        tertiary = TulsiGreen,
        onTertiary = Color.White,
        tertiaryContainer = TulsiGreenContainer,
        onTertiaryContainer = Color(0xFF0A3823),
        background = Color(0xFFFAF6EE),
        onBackground = Color(0xFF261E12),
        surface = Color(0xFFFFFCF7),
        onSurface = Color(0xFF261E12),
        surfaceVariant = Color(0xFFEFE8D8),
        onSurfaceVariant = Color(0xFF5D503C),
        outline = Color(0xFFD9CDB5),
        outlineVariant = Color(0xFFE8DFCD),
        error = AlertVermilion,
        onError = Color.White,
        errorContainer = AlertVermilionContainer,
        onErrorContainer = Color(0xFF410E0B)
    )
}

private fun darkSchemeFor(palette: AppColorTheme): ColorScheme = when (palette) {
    AppColorTheme.ROYAL_MAROON -> darkColorScheme(
        primary = DarkSaffron,
        onPrimary = Color(0xFF3E1C00),
        primaryContainer = DarkMaroonContainer,
        onPrimaryContainer = DarkMaroonAccent,
        secondary = DarkGold,
        onSecondary = Color(0xFF382A00),
        secondaryContainer = DarkSaffronContainer,
        onSecondaryContainer = DarkSaffron,
        tertiary = DarkTulsiGreen,
        onTertiary = Color(0xFF003822),
        tertiaryContainer = DarkTulsiContainer,
        onTertiaryContainer = DarkTulsiGreen,
        background = ObsidianIndigo,
        onBackground = DarkInkPrimary,
        surface = ObsidianSurface,
        onSurface = DarkInkPrimary,
        surfaceVariant = ObsidianSurfaceHigh,
        onSurfaceVariant = DarkInkSecondary,
        outline = ObsidianOutline,
        outlineVariant = Color(0xFF282D42),
        error = DarkAlertRed,
        onError = Color(0xFF601410),
        errorContainer = DarkAlertContainer,
        onErrorContainer = DarkAlertRed
    )

    AppColorTheme.SAFFRON_SUNSET -> darkColorScheme(
        primary = Color(0xFFFFB270),
        onPrimary = Color(0xFF4B2100),
        primaryContainer = Color(0xFF622D04),
        onPrimaryContainer = Color(0xFFFFDCBE),
        secondary = Color(0xFFF0C95A),
        onSecondary = Color(0xFF3A2B00),
        secondaryContainer = Color(0xFF4C3A06),
        onSecondaryContainer = Color(0xFFFDE69B),
        tertiary = DarkTulsiGreen,
        onTertiary = Color(0xFF003822),
        tertiaryContainer = DarkTulsiContainer,
        onTertiaryContainer = DarkTulsiGreen,
        background = Color(0xFF171310),
        onBackground = Color(0xFFF7EEE6),
        surface = Color(0xFF211B16),
        onSurface = Color(0xFFF7EEE6),
        surfaceVariant = Color(0xFF2C241D),
        onSurfaceVariant = Color(0xFFD1BFA9),
        outline = Color(0xFF45382C),
        outlineVariant = Color(0xFF332920),
        error = DarkAlertRed,
        onError = Color(0xFF601410),
        errorContainer = DarkAlertContainer,
        onErrorContainer = DarkAlertRed
    )

    AppColorTheme.TULSI_EMERALD -> darkColorScheme(
        primary = Color(0xFF7FD9AB),
        onPrimary = Color(0xFF003821),
        primaryContainer = Color(0xFF134E34),
        onPrimaryContainer = Color(0xFFC3F6DB),
        secondary = Color(0xFFE7C55D),
        onSecondary = Color(0xFF392B00),
        secondaryContainer = Color(0xFF493909),
        onSecondaryContainer = Color(0xFFF9E49E),
        tertiary = Color(0xFF83D0E2),
        onTertiary = Color(0xFF003642),
        tertiaryContainer = Color(0xFF104B59),
        onTertiaryContainer = Color(0xFFC3EFF8),
        background = Color(0xFF0F1714),
        onBackground = Color(0xFFE5F2EB),
        surface = Color(0xFF16211D),
        onSurface = Color(0xFFE5F2EB),
        surfaceVariant = Color(0xFF1F2D27),
        onSurfaceVariant = Color(0xFFB3CCC0),
        outline = Color(0xFF32473E),
        outlineVariant = Color(0xFF24352E),
        error = DarkAlertRed,
        onError = Color(0xFF601410),
        errorContainer = DarkAlertContainer,
        onErrorContainer = DarkAlertRed
    )

    AppColorTheme.PEACOCK_INDIGO -> darkColorScheme(
        primary = Color(0xFF8CCBF4),
        onPrimary = Color(0xFF00324F),
        primaryContainer = Color(0xFF0F4464),
        onPrimaryContainer = Color(0xFFCDE9FC),
        secondary = Color(0xFF6BD8BF),
        onSecondary = Color(0xFF00382E),
        secondaryContainer = Color(0xFF0A4D41),
        onSecondaryContainer = Color(0xFFC0F7EA),
        tertiary = Color(0xFFF0C36D),
        onTertiary = Color(0xFF3E2900),
        tertiaryContainer = Color(0xFF533907),
        onTertiaryContainer = Color(0xFFFDE4B0),
        background = Color(0xFF0E151C),
        onBackground = Color(0xFFE6EFF7),
        surface = Color(0xFF151F29),
        onSurface = Color(0xFFE6EFF7),
        surfaceVariant = Color(0xFF1E2B38),
        onSurfaceVariant = Color(0xFFB3C5D6),
        outline = Color(0xFF324557),
        outlineVariant = Color(0xFF233240),
        error = DarkAlertRed,
        onError = Color(0xFF601410),
        errorContainer = DarkAlertContainer,
        onErrorContainer = DarkAlertRed
    )

    AppColorTheme.LOTUS_ROSE -> darkColorScheme(
        primary = Color(0xFFFFA9C6),
        onPrimary = Color(0xFF530927),
        primaryContainer = Color(0xFF6E193A),
        onPrimaryContainer = Color(0xFFFFD8E5),
        secondary = Color(0xFFF5B77B),
        onSecondary = Color(0xFF472400),
        secondaryContainer = Color(0xFF5B3108),
        onSecondaryContainer = Color(0xFFFFDFC0),
        tertiary = DarkTulsiGreen,
        onTertiary = Color(0xFF003822),
        tertiaryContainer = DarkTulsiContainer,
        onTertiaryContainer = DarkTulsiGreen,
        background = Color(0xFF191115),
        onBackground = Color(0xFFF6E9EE),
        surface = Color(0xFF23181D),
        onSurface = Color(0xFFF6E9EE),
        surfaceVariant = Color(0xFF2E2027),
        onSurfaceVariant = Color(0xFFD2B7C2),
        outline = Color(0xFF49333D),
        outlineVariant = Color(0xFF36242C),
        error = DarkAlertRed,
        onError = Color(0xFF601410),
        errorContainer = DarkAlertContainer,
        onErrorContainer = DarkAlertRed
    )

    AppColorTheme.SANDALWOOD_GOLD -> darkColorScheme(
        primary = Color(0xFFE8C478),
        onPrimary = Color(0xFF3B2800),
        primaryContainer = Color(0xFF50390D),
        onPrimaryContainer = Color(0xFFFAE6B8),
        secondary = Color(0xFFD4AC63),
        onSecondary = Color(0xFF362500),
        secondaryContainer = Color(0xFF4A3611),
        onSecondaryContainer = Color(0xFFF5DEAC),
        tertiary = DarkTulsiGreen,
        onTertiary = Color(0xFF003822),
        tertiaryContainer = DarkTulsiContainer,
        onTertiaryContainer = DarkTulsiGreen,
        background = Color(0xFF161410),
        onBackground = Color(0xFFF3ECE0),
        surface = Color(0xFF201C16),
        onSurface = Color(0xFFF3ECE0),
        surfaceVariant = Color(0xFF2B261E),
        onSurfaceVariant = Color(0xFFCBBFA9),
        outline = Color(0xFF433B2E),
        outlineVariant = Color(0xFF312B22),
        error = DarkAlertRed,
        onError = Color(0xFF601410),
        errorContainer = DarkAlertContainer,
        onErrorContainer = DarkAlertRed
    )
}

val PanchangShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun SuryaPanchangTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    colorTheme: AppColorTheme = AppColorTheme.ROYAL_MAROON,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> systemDark
    }
    val colorScheme = if (useDark) darkSchemeFor(colorTheme) else lightSchemeFor(colorTheme)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !useDark
                    isAppearanceLightNavigationBars = !useDark
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PanchangShapes,
        content = content
    )
}
