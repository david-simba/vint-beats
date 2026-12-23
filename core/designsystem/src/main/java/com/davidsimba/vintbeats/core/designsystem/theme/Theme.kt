package com.davidsimba.vintbeats.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember

private val LightColorScheme = lightColorScheme()

@Composable
fun VintBeatsTheme(
    style: VintStyle = VintStyleVint,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalVintStyle provides style) {
        MaterialTheme(
            colorScheme = LightColorScheme,
            typography = remember(style.fontFamily) { vintTypography(style.fontFamily) },
            shapes = VintShapes,
            content = content
        )
    }
}
