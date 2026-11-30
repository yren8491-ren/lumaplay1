package com.lumaplay.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LumaDark = darkColorScheme(
    primary = Color(0xFF7C9CFF),
    background = Color(0xFF08090C),
    surface = Color(0xFF14161C),
    onSurface = Color(0xFFE8E9ED),
    onBackground = Color(0xFFE8E9ED)
)

@Composable
fun LumaPlayTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LumaDark, content = content)
}