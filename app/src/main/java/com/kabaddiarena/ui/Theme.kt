package com.kabaddiarena.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val KabaddiOrange = Color(0xFFFF6B00)
val KabaddiDarkOrange = Color(0xFFE65500)
val KabaddiGold = Color(0xFFFFB800)
val KabaddiDark = Color(0xFF1A1A2E)
val KabaddiDarkSurface = Color(0xFF16213E)
val KabaddiCard = Color(0xFF0F3460)
val KabaddiGreen = Color(0xFF00C853)
val KabaddiRed = Color(0xFFFF1744)

private val KabaddiColorScheme = darkColorScheme(
    primary = KabaddiOrange,
    secondary = KabaddiGold,
    background = KabaddiDark,
    surface = KabaddiDarkSurface,
    onPrimary = Color.White,
    onSecondary = KabaddiDark,
    onBackground = Color.White,
    onSurface = Color.White,
    error = KabaddiRed
)

@Composable
fun KabaddiArenaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KabaddiColorScheme,
        content = content
    )
}
