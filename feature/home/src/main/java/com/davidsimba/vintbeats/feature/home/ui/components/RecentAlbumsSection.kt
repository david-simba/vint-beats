package com.davidsimba.vintbeats.feature.home.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.davidsimba.vintbeats.core.model.RecentAlbum
import com.davidsimba.vintbeats.feature.home.R

@Composable
fun RecentAlbumsSection(
    albums: List<RecentAlbum>,
    onAlbumClick: (RecentAlbum) -> Unit,
) {
    Column(modifier = Modifier.padding(bottom = Spacing.xxxl)) {
        Text(
            text = stringResource(R.string.home_albumes_recientes),
            color = VintTheme.colors.ink,
            fontSize = TextSize.xl,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(start = Spacing.xl, end = Spacing.xl, bottom = Spacing.md)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = Spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            items(albums, key = { it.albumId }) { album ->
                Column {
                    AsyncImage(
                        model = album.thumbnailUrl,
                        contentDescription = album.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(180.dp)
                            .height(180.dp)
                            .clip(RoundedCornerShape(Radius.sm))
                            .background(VintTheme.colors.mutedDeep)
                            .clickable { onAlbumClick(album) }
                    )
                    Spacer(Modifier.height(Spacing.sm))
                    Text(
                        text = album.title,
                        color = VintTheme.colors.ink,
                        fontSize = TextSize.card,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(180.dp)
                    )
                    Text(
                        text = album.artist,
                        color = VintTheme.colors.muted,
                        fontSize = TextSize.sm,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.width(180.dp)
                    )
                }
            }
        }
    }
}
