package com.alkatel.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.alkatel.app.R
import com.alkatel.app.data.ThemeMode

// ---- ALKA emerald identity -------------------------------------------------
val AlkaDeepGreen = Color(0xFF06281A)
val AlkaEmerald = Color(0xFF047857)
val AlkaGreen = Color(0xFF128C7E)
val AlkaBright = Color(0xFF25D366)
val AlkaTeal = Color(0xFF0F766E)
val AlkaMint = Color(0xFFA7F3D0)

/** Signature gradient: deep green -> emerald -> bright green -> teal. */
val AlkaGradient: Brush = Brush.linearGradient(
    listOf(Color(0xFF075E54), Color(0xFF128C7E), AlkaBright, Color(0xFF0D9488))
)

/** Lighter stops for dark surfaces / hero backgrounds. */
val AlkaGradientLight: Brush = Brush.linearGradient(
    listOf(Color(0xFF6EE7B7), AlkaBright, Color(0xFF2DD4BF))
)

/** Hero header gradient (deep green, diagonal). */
val AlkaHeroGradient: Brush = Brush.linearGradient(
    listOf(Color(0xFF041F13), Color(0xFF0B3D24), Color(0xFF075E54), Color(0xFF128C7E))
)

/** Danger gradient for destructive actions. */
val AlkaDangerGradient: Brush = Brush.linearGradient(
    listOf(Color(0xFFB91C1C), Color(0xFFDC2626), Color(0xFFF0524F))
)

/** True when the current color scheme is the dark one. */
val isAlkaDark: Boolean
    @Composable
    @ReadOnlyComposable
    get() = MaterialTheme.colorScheme.background.luminance() < 0.5f

private val LightColors = lightColorScheme(
    primary = AlkaEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = AlkaTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF134E4A),
    tertiary = Color(0xFF16A34A),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFDCFCE7),
    onTertiaryContainer = Color(0xFF14532D),
    background = Color(0xFFF1F7F3),
    onBackground = Color(0xFF0A2016),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0A2016),
    surfaceVariant = Color(0xFFE3F0E8),
    onSurfaceVariant = Color(0xFF4B6357),
    outline = Color(0xFFA9C6B4),
    outlineVariant = Color(0xFFD5E6DB),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF2FE08C),
    onPrimary = Color(0xFF032117),
    primaryContainer = Color(0xFF0B3D24),
    onPrimaryContainer = AlkaMint,
    secondary = Color(0xFF2DD4BF),
    onSecondary = Color(0xFF04211D),
    secondaryContainer = Color(0xFF0C3A34),
    onSecondaryContainer = Color(0xFF99F6E4),
    tertiary = Color(0xFF4ADE80),
    onTertiary = Color(0xFF052E16),
    tertiaryContainer = Color(0xFF14532D),
    onTertiaryContainer = Color(0xFFBBF7D0),
    background = Color(0xFF04120B),
    onBackground = Color(0xFFE6F5EC),
    surface = Color(0xFF0A1F14),
    onSurface = Color(0xFFE6F5EC),
    surfaceVariant = Color(0xFF123324),
    onSurfaceVariant = Color(0xFF9DBFA9),
    outline = Color(0xFF2A5C40),
    outlineVariant = Color(0xFF1E4A33),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFECACA)
)

/** Generous, soft corner scale used across the whole UI. */
private val AlkaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

/** Bundled Vazirmatn font for the Persian UI. */
val VazirmatnFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_medium, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

private fun TextStyle.withVazirmatn(): TextStyle = copy(fontFamily = VazirmatnFamily)

private val AlkaTypography: Typography = Typography().let { base ->
    Typography(
        displayLarge = base.displayLarge.withVazirmatn(),
        displayMedium = base.displayMedium.withVazirmatn(),
        displaySmall = base.displaySmall.withVazirmatn(),
        headlineLarge = base.headlineLarge.withVazirmatn(),
        headlineMedium = base.headlineMedium.withVazirmatn(),
        headlineSmall = base.headlineSmall.withVazirmatn(),
        titleLarge = base.titleLarge.withVazirmatn(),
        titleMedium = base.titleMedium.withVazirmatn(),
        titleSmall = base.titleSmall.withVazirmatn(),
        bodyLarge = base.bodyLarge.withVazirmatn(),
        bodyMedium = base.bodyMedium.withVazirmatn(),
        bodySmall = base.bodySmall.withVazirmatn(),
        labelLarge = base.labelLarge.withVazirmatn(),
        labelMedium = base.labelMedium.withVazirmatn(),
        labelSmall = base.labelSmall.withVazirmatn()
    )
}

@Composable
fun AlkaTelTheme(themeMode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = AlkaTypography,
        shapes = AlkaShapes,
        content = content
    )
}
