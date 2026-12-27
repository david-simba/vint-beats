package com.davidsimba.vintbeats.feature.playlist

import com.davidsimba.vintbeats.core.designsystem.components.feedback.CollectionSkeleton
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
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

/** Estado de carga de Playlist: la misma cabecera con vinilo y la lista de canciones. */
@Composable
fun PlaylistSkeleton(modifier: Modifier = Modifier) {
    CollectionSkeleton(modifier)
}
