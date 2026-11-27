package com.salati.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmeraldPrimary = Color(0xFF0D5C46)
val EmeraldDark = Color(0xFF073B2D)
val EmeraldLight = Color(0xFF1A7F63)
val GoldAccent = Color(0xFFC89D3C)
val GoldSoft = Color(0xFFF3E7C9)
val SandBackground = Color(0xFFF6F5F0)
val CardLight = Color(0xFFFFFFFF)

val DarkBackground = Color(0xFF0A1612)
val DarkSurface = Color(0xFF12241E)
val DarkEmeraldPrimary = Color(0xFF34B38A)

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5EFE6),
    onPrimaryContainer = EmeraldDark,
    secondary = GoldAccent,
    onSecondary = Color.White,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = Color(0xFF3E2C04),
    background = SandBackground,
    onBackground = Color(0xFF14211D),
    surface = CardLight,
    onSurface = Color(0xFF14211D),
    surfaceVariant = Color(0xFFE9ECE8),
    onSurfaceVariant = Color(0xFF43534D)
)

private val DarkColors = darkColorScheme(
    primary = DarkEmeraldPrimary,
    onPrimary = Color(0xFF04261B),
    primaryContainer = Color(0xFF0D4A38),
    onPrimaryContainer = Color(0xFFD5EFE6),
    secondary = GoldAccent,
    onSecondary = Color(0xFF281C00),
    secondaryContainer = Color(0xFF4B3708),
    onSecondaryContainer = GoldSoft,
    background = DarkBackground,
    onBackground = Color(0xFFE7EFEA),
    surface = DarkSurface,
    onSurface = Color(0xFFE7EFEA),
    surfaceVariant = Color(0xFF1C332B),
    onSurfaceVariant = Color(0xFFA8BDB5)
)

@Composable
fun SalatiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}
