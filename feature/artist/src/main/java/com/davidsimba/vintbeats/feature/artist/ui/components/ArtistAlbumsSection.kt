package com.davidsimba.vintbeats.feature.artist.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.davidsimba.vintbeats.core.model.Album
import com.davidsimba.vintbeats.feature.artist.R

private enum class DiscographyFilter { Albums, Singles, Collaborations }

private fun Album.filter(): DiscographyFilter = when (type?.lowercase()) {
    "single", "ep" -> DiscographyFilter.Singles
    "collaboration", "appears_on" -> DiscographyFilter.Collaborations
    else -> DiscographyFilter.Albums
}

@Composable
fun ArtistDiscographySection(
    albums: List<Album>,
    singles: List<Album>,
    singlesLoading: Boolean,
    onAlbumClick: (Album) -> Unit,
    onSeeAll: (initialTab: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Álbumes y "Sencillos y EP" se muestran siempre; Colaboraciones solo si hay datos.
    val available = DiscographyFilter.entries.filter { f ->
        f != DiscographyFilter.Collaborations || albums.any { it.filter() == f }
    }
    var selected by remember(available) { mutableStateOf(available.first()) }
    val visible = if (selected == DiscographyFilter.Singles) singles else albums.filter { it.filter() == selected }
    val showSinglesSkeleton = selected == DiscographyFilter.Singles && singlesLoading

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = Spacing.xl, end = Spacing.sm, bottom = Spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.artist_discography),
                color = Color.White,
                fontSize = TextSize.xl,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .height(44.dp)
                    .clickable(role = Role.Button) {
                        onSeeAll(if (selected == DiscographyFilter.Singles) "singles" else "albums")
                    }
                    .padding(horizontal = Spacing.md),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.artist_see_all),
                    color = Color.White,
                    fontSize = TextSize.md,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = Spacing.xl),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            items(available) { filter ->
                FilterPill(
                    text = stringResource(
                        when (filter) {
                            DiscographyFilter.Albums -> R.string.artist_albums
                            DiscographyFilter.Singles -> R.string.artist_singles
                            DiscographyFilter.Collaborations -> R.string.artist_collaborations
                        }
                    ),
                    selected = filter == selected,
                    onClick = { selected = filter },
                )
            }
        }
        if (visible.isEmpty() && !showSinglesSkeleton) {
            Text(
                text = stringResource(R.string.artist_no_singles),
                color = VintTheme.colors.muted,
                fontSize = TextSize.md,
                modifier = Modifier.padding(start = Spacing.xl, end = Spacing.xl, top = Spacing.lg),
            )
        }
        LazyRow(
            modifier = Modifier.padding(top = Spacing.md),
            contentPadding = PaddingValues(horizontal = Spacing.xl),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            if (showSinglesSkeleton) {
                items(3) { ListenCardSkeleton(size = 150.dp) }
            } else {
                items(visible, key = { it.id }) { album ->
                    DiscographyCard(album = album, onClick = { onAlbumClick(album) })
                }
            }
        }
    }
}

@Composable
internal fun FilterPill(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(44.dp)
            .clickable(role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        val shape = CircleShape
        Box(
            modifier = Modifier
                .height(36.dp)
                .clip(shape)
                .then(
                    if (selected) Modifier.background(VintTheme.colors.ink)
                    else Modifier.border(1.dp, VintTheme.colors.outline, shape)
                )
                .padding(horizontal = Spacing.lg),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                color = if (selected) VintTheme.colors.page else Color.White,
                fontSize = TextSize.md,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
internal fun DiscographyCard(album: Album, onClick: () -> Unit, modifier: Modifier = Modifier.width(150.dp)) {
    val typeRes = when (album.type?.lowercase()) {
        "single" -> R.string.artist_type_single
        "ep" -> R.string.artist_type_ep
        else -> R.string.artist_type_album
    }
    val typeLabel = stringResource(typeRes)
    val subtitle = album.year?.takeIf { it.isNotBlank() }
        ?.let { stringResource(R.string.artist_type_year, typeLabel, it) } ?: typeLabel

    Column(
        modifier = modifier.clickable(role = Role.Button, onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(Radius.sm))
                .background(VintTheme.colors.surface)
        ) {
            AsyncImage(
                model = album.thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
        Text(
            text = album.title,
            color = Color.White,
            fontSize = TextSize.md,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = Spacing.sm),
        )
        Text(
            text = subtitle,
            color = VintTheme.colors.muted,
            fontSize = TextSize.sm,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
