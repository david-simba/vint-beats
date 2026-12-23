package com.davidsimba.vintbeats.core.designsystem.components.cards

import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.davidsimba.vintbeats.core.designsystem.theme.VintageWhiteMid

@Composable
fun Card(
    modifier: Modifier = Modifier,
    backgroundColor: Color = VintTheme.colors.raised,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .border(1.dp, VintageWhiteMid.copy(alpha = 0.08f), RoundedCornerShape(Radius.lg))
            .background(backgroundColor)
            .padding(start = Spacing.xl, top = Spacing.xxl, end = Spacing.xl, bottom = Spacing.xxxl),
        content = content
    )
}
