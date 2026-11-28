package com.baptistemace.quitsmoking.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Palette « Nature » : verts clairs. */
object Nature {
    val GreenDark = Color(0xFF1B5E20)
    val Green = Color(0xFF2E7D32)
    val GreenMid = Color(0xFF43A047)
    val GreenLight = Color(0xFF81C784)
    val Mint = Color(0xFFE8F5E9)
    val Background = Color(0xFFF1F8E9)
    val Text = Color(0xFF1C2B1E)
    val TextMuted = Color(0xFF5B6B5D)
    val Danger = Color(0xFFC62828)
}

private val Colors = lightColorScheme(
    primary = Nature.Green,
    onPrimary = Color.White,
    primaryContainer = Nature.Mint,
    onPrimaryContainer = Nature.GreenDark,
    secondary = Nature.GreenMid,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC8E6C9),
    onSecondaryContainer = Nature.GreenDark,
    background = Nature.Background,
    onBackground = Nature.Text,
    surface = Color.White,
    onSurface = Nature.Text,
    surfaceVariant = Nature.Mint,
    onSurfaceVariant = Nature.TextMuted,
    error = Nature.Danger,
)

@Composable
fun QuitSmokingTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, content = content)
}
