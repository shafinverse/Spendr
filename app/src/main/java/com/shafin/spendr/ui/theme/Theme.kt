package com.shafin.spendr.ui.theme

import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shafin.spendr.R
import com.shafin.spendr.data.settings.ThemeMode

data class AccentOption(@StringRes val nameRes: Int, val light: Color, val dark: Color)

val AccentOptions = listOf(
    AccentOption(R.string.accent_navy, Color(0xFF12346F), Color(0xFF9DB8F2)),
    AccentOption(R.string.accent_green, Color(0xFF1B7F4B), Color(0xFF7FD6A3)),
    AccentOption(R.string.accent_purple, Color(0xFF6A3FC0), Color(0xFFC6B0FF)),
    AccentOption(R.string.accent_orange, Color(0xFFC4570A), Color(0xFFFFB27A)),
    AccentOption(R.string.accent_red, Color(0xFFC62828), Color(0xFFFF9A9A)),
    AccentOption(R.string.accent_pink, Color(0xFFC2185B), Color(0xFFFFA6C9)),
    AccentOption(R.string.accent_teal, Color(0xFF00796B), Color(0xFF6FDCCF)),
    AccentOption(R.string.accent_gold, Color(0xFF9A6B00), Color(0xFFF2CF6B))
)

private val SpendrShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val SpendrTypography = Typography().let {
    it.copy(
        displayMedium = it.displayMedium.copy(fontWeight = FontWeight.SemiBold),
        displaySmall = it.displaySmall.copy(fontWeight = FontWeight.SemiBold),
        headlineMedium = it.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = it.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = it.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        titleSmall = it.titleSmall.copy(fontWeight = FontWeight.SemiBold)
    )
}

@Composable
fun SpendrTheme(
    themeMode: ThemeMode,
    accentIndex: Int,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val accent = AccentOptions[accentIndex.coerceIn(AccentOptions.indices)]
    val scheme = if (dark) {
        darkColorScheme(
            primary = accent.dark,
            onPrimary = Color(0xFF101010),
            primaryContainer = lerp(accent.dark, Color.Black, 0.55f),
            onPrimaryContainer = lerp(accent.dark, Color.White, 0.75f),
            secondary = accent.dark,
            secondaryContainer = lerp(accent.dark, Color.Black, 0.5f),
            onSecondaryContainer = lerp(accent.dark, Color.White, 0.8f),
            background = lerp(Color(0xFF0F1115), accent.dark, 0.05f),
            onBackground = Color(0xFFE6E8EC),
            surface = lerp(Color(0xFF0F1115), accent.dark, 0.05f),
            onSurface = Color(0xFFE6E8EC),
            surfaceVariant = Color(0xFF262A32),
            onSurfaceVariant = Color(0xFFA9AFBA),
            surfaceContainerLowest = Color(0xFF0B0D10),
            surfaceContainerLow = Color(0xFF171A21),
            surfaceContainer = Color(0xFF1B1F26),
            surfaceContainerHigh = Color(0xFF222730),
            surfaceContainerHighest = Color(0xFF2A2F39),
            outline = Color(0xFF6B7280),
            outlineVariant = Color(0xFF353A44)
        )
    } else {
        lightColorScheme(
            primary = accent.light,
            onPrimary = Color.White,
            primaryContainer = lerp(accent.light, Color.White, 0.85f),
            onPrimaryContainer = lerp(accent.light, Color.Black, 0.5f),
            secondary = accent.light,
            secondaryContainer = lerp(accent.light, Color.White, 0.82f),
            onSecondaryContainer = lerp(accent.light, Color.Black, 0.5f),
            background = lerp(Color(0xFFF6F7FB), accent.light, 0.06f),
            surface = lerp(Color(0xFFF6F7FB), accent.light, 0.06f),
            surfaceVariant = Color(0xFFE6E9F0),
            onSurfaceVariant = Color(0xFF50586A),
            surfaceContainerLowest = Color.White,
            surfaceContainerLow = Color.White,
            surfaceContainer = Color(0xFFEEF0F6),
            surfaceContainerHigh = Color(0xFFE8EAF1),
            surfaceContainerHighest = Color(0xFFE1E4EC),
            outline = Color(0xFF8A92A3),
            outlineVariant = Color(0xFFD5D9E2)
        )
    }
    MaterialTheme(colorScheme = scheme, typography = SpendrTypography, shapes = SpendrShapes, content = content)
}
