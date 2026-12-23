package com.davidsimba.vintbeats.feature.artist.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davidsimba.vintbeats.core.designsystem.components.collection.FloatingBackButton
import com.davidsimba.vintbeats.core.designsystem.components.feedback.SkeletonBlock
import com.davidsimba.vintbeats.core.designsystem.components.feedback.TrackRowSkeleton
import com.davidsimba.vintbeats.core.designsystem.components.feedback.shimmerBrush

/** Estado de carga de toda la pantalla de Artista: cabecera, discografía y canciones. */
@Composable
fun ArtistScreenSkeleton(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val brush = shimmerBrush()
    Box(modifier = modifier) {
        LazyColumn(userScrollEnabled = false) {
            item { Box(Modifier.fillMaxWidth().height(380.dp).background(brush)) }
            item {
                Column(Modifier.padding(top = Spacing.xxxl)) {
                    SkeletonBlock(brush, Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.xs).width(130.dp).height(18.dp))
                    repeat(4) { TrackRowSkeleton(brush) }
                }
            }
            item {
                Spacer(Modifier.height(Spacing.xxxl))
                SkeletonBlock(brush, Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.xs).width(110.dp).height(18.dp))
                Spacer(Modifier.height(Spacing.md))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = Spacing.xl),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                    userScrollEnabled = false,
                ) {
                    items(3) { ListenCardSkeleton(brush) }
                }
            }
        }
        FloatingBackButton(onBack = onBack)
    }
}

/** Tarjeta de carga de "Para escuchar" (playlist o radio), del mismo tamaño que las reales. */
@Composable
fun ListenCardSkeleton(brush: Brush = shimmerBrush(), size: Dp = 180.dp) {
    Column(Modifier.width(size)) {
        SkeletonBlock(brush, Modifier.size(size), RoundedCornerShape(Radius.sm))
        Spacer(Modifier.height(Spacing.md))
        SkeletonBlock(brush, Modifier.width(120.dp).height(10.dp), RoundedCornerShape(Radius.xs))
    }
}
