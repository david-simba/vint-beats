package com.davidsimba.vintbeats.core.designsystem.components.buttons

import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.padding

@Composable
fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(Radius.xl),
        color = if (selected) VintTheme.colors.raised else VintTheme.colors.raised.copy(alpha = 0f),
        border = if (selected) null else BorderStroke(0.5.dp, VintTheme.colors.ink.copy(alpha = 0.5f)),
        modifier = modifier,
    ) {
        Text(
            text = label,
            color = if (selected) VintTheme.colors.ink else VintTheme.colors.ink.copy(alpha = 0.5f),
            fontSize = TextSize.md,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.sm),
        )
    }
}
