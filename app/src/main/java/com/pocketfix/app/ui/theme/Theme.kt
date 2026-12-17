package com.pocketfix.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val SlateBackground = Color(0xFF0F1419)
val SlateSurface = Color(0xFF1A222C)
val CircuitCyan = Color(0xFF22D3EE)
val WarningAmber = Color(0xFFF59E0B)
val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFF94A3B8)

private val PocketFixDarkColors = darkColorScheme(
    primary = CircuitCyan,
    onPrimary = Color(0xFF082F49),
    secondary = WarningAmber,
    onSecondary = Color(0xFF451A03),
    background = SlateBackground,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFF24303F),
    onSurfaceVariant = TextSecondary
)

@Composable
fun PocketFixTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PocketFixDarkColors,
        content = content
    )
}
