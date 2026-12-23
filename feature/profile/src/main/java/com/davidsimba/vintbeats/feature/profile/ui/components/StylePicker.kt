package com.davidsimba.vintbeats.feature.profile.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.VintStyle
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme

/** Una tarjeta por estilo, con una vista previa pintada con sus propios colores. */
@Composable
fun StylePicker(
    styles: List<VintStyle>,
    selectedId: String,
    nameOf: @Composable (VintStyle) -> String,
    onSelect: (VintStyle) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(Spacing.lg),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        styles.forEach { style ->
            StyleOption(
                style = style,
                name = nameOf(style),
                selected = style.id == selectedId,
                onClick = { onSelect(style) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StyleOption(
    style: VintStyle,
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = style.colors
    val shape = RoundedCornerShape(Radius.md)
    Column(
        modifier = modifier
            .clip(shape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = selected },
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(shape)
                .background(c.page)
                .border(
                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) c.accent else c.outline),
                    shape = shape,
                )
                .padding(Spacing.md),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Box(Modifier.fillMaxWidth(0.6f).height(8.dp).clip(CircleShape).background(c.ink))
                Box(Modifier.fillMaxWidth(0.4f).height(6.dp).clip(CircleShape).background(c.muted))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .clip(RoundedCornerShape(Radius.sm))
                        .background(c.surface),
                )
            }
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(c.accent),
            )
        }
        Text(
            text = name,
            color = VintTheme.colors.ink,
            fontSize = TextSize.md,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}
