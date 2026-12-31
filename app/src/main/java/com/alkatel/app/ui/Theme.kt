package com.alkatel.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.alkatel.app.R
import com.alkatel.app.data.ThemeMode

private val AlkaPrimary = Color(0xFF0284C7)
private val AlkaSecondary = Color(0xFF0D9488)
private val AlkaTertiary = Color(0xFF7C3AED)

private val LightColors = lightColorScheme(
    primary = AlkaPrimary,
    secondary = AlkaSecondary,
    tertiary = AlkaTertiary,
    background = Color(0xFFF4F7FB),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onBackground = Color(0xFF0B1220),
    onSurface = Color(0xFF0B1220)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF38BDF8),
    secondary = Color(0xFF2DD4BF),
    tertiary = Color(0xFFA78BFA),
    background = Color(0xFF0B1220),
    surface = Color(0xFF131C2E),
    onPrimary = Color(0xFF04263B),
    onBackground = Color(0xFFE6EDF7),
    onSurface = Color(0xFFE6EDF7)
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
        content = content
    )
}
