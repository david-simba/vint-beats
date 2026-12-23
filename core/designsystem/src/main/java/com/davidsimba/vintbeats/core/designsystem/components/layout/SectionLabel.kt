package com.davidsimba.vintbeats.core.designsystem.components.layout

import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SectionLabel(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        color = VintTheme.colors.ink,
        fontSize = TextSize.lg,
        fontWeight = FontWeight.Bold,
        modifier = modifier.padding(horizontal = Spacing.lg, vertical = Spacing.lg)
    )
}
