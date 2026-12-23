package com.davidsimba.vintbeats.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val LightColorScheme = lightColorScheme()

@Composable
fun VintBeatsTheme(
    style: VintStyle = VintStyleVint,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalVintStyle provides style) {
        MaterialTheme(
            colorScheme = LightColorScheme,
            typography = VintBeatsTypography,
            shapes = VintShapes,
            content = content
        )
    }
}
