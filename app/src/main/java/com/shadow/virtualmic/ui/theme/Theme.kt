package com.shadow.virtualmic.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DarkBg = Color(0xFF07070D)
val DarkCard = Color(0xFF12121E)
val DarkBorder = Color(0xFF25254A)
val CyanAccent = Color(0xFF00F0FF)
val PinkAccent = Color(0xFFFF2BD6)
val TextLight = Color(0xFFEEF0FF)
val TextMuted = Color(0xFF9A9AB0)
val DangerRed = Color(0xFFFF3B5C)

private val DarkColorScheme = darkColorScheme(
    primary = CyanAccent,
    secondary = PinkAccent,
    background = DarkBg,
    surface = DarkCard,
    onPrimary = Color(0xFF001015),
    onSecondary = Color(0xFF150012),
    onBackground = TextLight,
    onSurface = TextLight,
    outline = DarkBorder
)

@Composable
fun VirtualSoundTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
