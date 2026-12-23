package com.davidsimba.vintbeats.core.designsystem.components.feedback

import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** Bloque gris con el brillo de [shimmerBrush], base de todos los skeletons. */
@Composable
fun SkeletonBlock(
    brush: Brush,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(Radius.sm),
) {
    Box(modifier = modifier.clip(shape).background(brush))
}

/** Fila de canción de carga: portada, dos líneas de texto. */
@Composable
fun TrackRowSkeleton(brush: Brush, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.xl, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        SkeletonBlock(brush, Modifier.size(54.dp), RoundedCornerShape(Radius.sm))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            SkeletonBlock(brush, Modifier.fillMaxWidth(0.6f).height(13.dp), RoundedCornerShape(Radius.xs))
            SkeletonBlock(brush, Modifier.fillMaxWidth(0.4f).height(11.dp), RoundedCornerShape(Radius.xs))
        }
    }
}
