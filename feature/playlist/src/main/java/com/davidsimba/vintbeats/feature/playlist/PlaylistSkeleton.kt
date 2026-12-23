package com.davidsimba.vintbeats.feature.playlist

import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.davidsimba.vintbeats.core.designsystem.components.feedback.SkeletonBlock
import com.davidsimba.vintbeats.core.designsystem.components.feedback.TrackRowSkeleton
import com.davidsimba.vintbeats.core.designsystem.components.feedback.shimmerBrush
import com.davidsimba.vintbeats.core.designsystem.theme.VintageBgDark
import com.davidsimba.vintbeats.core.designsystem.theme.vintageBgGradient

/** Estado de carga de Playlist: portada con título y play, y la lista de canciones. */
@Composable
fun PlaylistSkeleton(modifier: Modifier = Modifier) {
    val brush = shimmerBrush()
    LazyColumn(
        userScrollEnabled = false,
        modifier = modifier.fillMaxSize().background(vintageBgGradient),
    ) {
        item {
            Box(Modifier.fillMaxWidth().height(420.dp).background(brush)) {
                // Mismo degradado inferior que el encabezado real, para que la lista entre sin salto.
                Box(
                    Modifier
                        .matchParentSize()
                        .background(Brush.verticalGradient(0.45f to Color.Transparent, 1f to VintageBgDark))
                )
                Row(
                    modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(Spacing.xl),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column(Modifier.weight(1f)) {
                        SkeletonBlock(brush, Modifier.fillMaxWidth(0.7f).height(28.dp))
                        Spacer(Modifier.height(8.dp))
                        SkeletonBlock(brush, Modifier.width(90.dp).height(14.dp), RoundedCornerShape(Radius.xs))
                    }
                    Spacer(Modifier.width(12.dp))
                    SkeletonBlock(brush, Modifier.size(52.dp), CircleShape)
                }
            }
        }
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = Radius.lg, topEnd = Radius.lg))
                    .background(VintageBgDark)
            ) {
                Spacer(Modifier.height(6.dp))
                repeat(8) { TrackRowSkeleton(brush) }
            }
        }
    }
}
