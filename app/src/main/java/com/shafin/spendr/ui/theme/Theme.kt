package com.shafin.spendr.ui.theme

import androidx.annotation.StringRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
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
            primaryContainer = lerp(accent.dark, Color.Black, 0.65f),
            onPrimaryContainer = lerp(accent.dark, Color.White, 0.7f),
            secondary = accent.dark,
            secondaryContainer = lerp(accent.dark, Color.Black, 0.7f),
            onSecondaryContainer = lerp(accent.dark, Color.White, 0.7f)
        )
    } else {
        lightColorScheme(
            primary = accent.light,
            onPrimary = Color.White,
            primaryContainer = lerp(accent.light, Color.White, 0.85f),
            onPrimaryContainer = lerp(accent.light, Color.Black, 0.5f),
            secondary = accent.light,
            secondaryContainer = lerp(accent.light, Color.White, 0.85f),
            onSecondaryContainer = lerp(accent.light, Color.Black, 0.5f)
        )
    }
    MaterialTheme(colorScheme = scheme, content = content)
}
