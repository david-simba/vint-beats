package com.davidsimba.vintbeats.feature.home.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CardSubtitle(text: String) {
    Spacer(Modifier.height(Spacing.md))
    Text(
        text = text,
        color = VintTheme.colors.muted,
        fontSize = TextSize.sm,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.width(175.dp)
    )
}
