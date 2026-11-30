package com.davidsimba.vintbeats.feature.artist.ui.components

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
import com.davidsimba.vintbeats.core.designsystem.components.feedback.shimmerBrush

@Composable
private fun SkeletonBlock(brush: Brush, modifier: Modifier, shape: RoundedCornerShape = RoundedCornerShape(6.dp)) {
    Box(modifier = modifier.clip(shape).background(brush))
}

/** Estado de carga de toda la pantalla de Artista: cabecera, discografía y canciones. */
@Composable
fun ArtistScreenSkeleton(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val brush = shimmerBrush()
    Box(modifier = modifier) {
        LazyColumn(userScrollEnabled = false) {
            item { Box(Modifier.fillMaxWidth().height(380.dp).background(brush)) }
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SkeletonBlock(brush, Modifier.width(110.dp).height(36.dp), RoundedCornerShape(18.dp))
                    SkeletonBlock(brush, Modifier.size(36.dp), CircleShape)
                }
            }
            item {
                SkeletonBlock(brush, Modifier.padding(horizontal = 20.dp, vertical = 4.dp).width(110.dp).height(18.dp))
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    userScrollEnabled = false,
                ) {
                    items(3) { ListenCardSkeleton(brush) }
                }
            }
            item {
                Column(Modifier.padding(top = 28.dp)) {
                    SkeletonBlock(brush, Modifier.padding(horizontal = 20.dp, vertical = 4.dp).width(130.dp).height(18.dp))
                    repeat(4) { TrackRowSkeleton(brush) }
                }
            }
        }
        Box(
            modifier = Modifier
                .statusBarsPadding()
                .padding(8.dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.4f))
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = Color.White)
        }
    }
}

@Composable
private fun TrackRowSkeleton(brush: Brush) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SkeletonBlock(brush, Modifier.size(54.dp), RoundedCornerShape(8.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SkeletonBlock(brush, Modifier.fillMaxWidth(0.6f).height(13.dp), RoundedCornerShape(4.dp))
            SkeletonBlock(brush, Modifier.fillMaxWidth(0.4f).height(11.dp), RoundedCornerShape(4.dp))
        }
    }
}

/** Tarjeta de carga de "Para escuchar" (playlist o radio), del mismo tamaño que las reales. */
@Composable
fun ListenCardSkeleton(brush: Brush = shimmerBrush(), size: Dp = 180.dp) {
    Column(Modifier.width(size)) {
        SkeletonBlock(brush, Modifier.size(size), RoundedCornerShape(8.dp))
        Spacer(Modifier.height(10.dp))
        SkeletonBlock(brush, Modifier.width(120.dp).height(10.dp), RoundedCornerShape(4.dp))
    }
}
