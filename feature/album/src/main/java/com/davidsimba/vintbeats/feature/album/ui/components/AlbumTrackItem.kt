package com.davidsimba.vintbeats.feature.album.ui.components

import com.davidsimba.vintbeats.core.designsystem.components.layout.NowPlayingBars
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.core.designsystem.components.track.TrackInfo

@Composable
fun AlbumTrackItem(
    index: Int,
    track: Track,
    onClick: () -> Unit,
    onMenuClick: () -> Unit,
    isActive: Boolean = false,
    isPlaying: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = Spacing.lg, end = Spacing.xs, top = Spacing.md, bottom = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        Text(
            text = index.toString(),
            color = VintTheme.colors.muted,
            fontSize = TextSize.md,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(20.dp)
        )
        TrackInfo(
            title = track.title,
            artist = track.artist,
            modifier = Modifier.weight(1f),
            titleSize = 14.sp,
            artistSize = 12.sp,
            titleColor = if (isActive) VintTheme.colors.accentLight else VintTheme.colors.ink,
            titleLeading = if (isActive) ({ NowPlayingBars(isPlaying = isPlaying) }) else null,
        )
        IconButton(
            onClick = onMenuClick,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = null,
                tint = VintTheme.colors.muted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
