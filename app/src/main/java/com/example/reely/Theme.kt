package com.example.reely


import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ReelyBackground = Color(0xFF101218)
val ReelyCard = Color(0xFF20232C)
val ReelyPurple = Color(0xFFC4B5FD)
val ReelyOnPurple = Color(0xFF161222)
val ReelyMuted = Color(0xFFC5C7D0)

private val ReelyColors = darkColorScheme(
    primary = ReelyPurple,
    onPrimary = ReelyOnPurple,
    background = ReelyBackground,
    onBackground = Color.White,
    surface = ReelyCard,
    onSurface = Color.White
)

@Composable
fun ReelyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ReelyColors, content = content)
}