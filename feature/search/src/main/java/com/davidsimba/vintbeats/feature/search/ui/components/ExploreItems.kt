package com.davidsimba.vintbeats.feature.search.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.davidsimba.vintbeats.core.model.ExploreCategory
import com.davidsimba.vintbeats.core.model.PlaylistSummary
import com.davidsimba.vintbeats.feature.search.ui.CategorySheetState
import androidx.compose.material3.CircularProgressIndicator
import com.davidsimba.vintbeats.core.designsystem.components.track.TrackInfo
import com.davidsimba.vintbeats.feature.search.R

fun LazyListScope.exploreGrid(
    categories: List<ExploreCategory>,
    onCategoryClick: (ExploreCategory) -> Unit
) {
    item(key = "explorar_titulo") {
        SearchSectionTitle(
            text = stringResource(R.string.search_explore_title),
            modifier = Modifier.padding(top = Spacing.md),
        )
    }
    if (categories.isEmpty()) {
        items(3) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xl)
                    .padding(bottom = Spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
            ) {
                ExploreCardSkeleton(modifier = Modifier.weight(1f))
                ExploreCardSkeleton(modifier = Modifier.weight(1f))
            }
        }
        return
    }

    val ordered = categories.seasonalLast()
    items(ordered.chunked(2)) { row ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xl)
                .padding(bottom = Spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
        ) {
            row.forEach { category ->
                val index = ordered.indexOf(category)
                val title = category.nameRes()?.let { stringResource(it) } ?: category.title
                ExploreCard(
                    title = title,
                    color = exploreCardColors[index % exploreCardColors.size],
                    modifier = Modifier.weight(1f),
                    onClick = { onCategoryClick(category) }
                )
            }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        }
    }
}


@Composable
fun CategorySheetContent(
    state: CategorySheetState,
    onPlaylistSelected: (PlaylistSummary) -> Unit
) {
    when (state) {
        is CategorySheetState.Loading -> {
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = VintTheme.colors.muted)
            }
        }
        is CategorySheetState.Error -> {
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(stringResource(R.string.explore_playlists_error), color = VintTheme.colors.muted, fontSize = TextSize.md)
            }
        }
        is CategorySheetState.Success -> {
            val result = state.result
            LazyColumn(contentPadding = PaddingValues(bottom = Spacing.xxxl)) {
                item {
                    Text(
                        text = result.title,
                        color = VintTheme.colors.ink,
                        fontSize = TextSize.xl,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.md)
                    )
                }
                items(result.playlists) { playlist ->
                    PlaylistRow(playlist = playlist, onClick = { onPlaylistSelected(playlist) })
                }
            }
        }
        is CategorySheetState.Hidden -> {}
    }
}

@Composable
fun PlaylistRow(playlist: PlaylistSummary, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = playlist.thumbnailUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(Radius.sm))
                .background(VintTheme.colors.page)
        )
        Spacer(Modifier.width(Spacing.lg))
        TrackInfo(
            title = playlist.title,
            artist = playlist.subtitle,
            titleSize = 14.sp,
            titleWeight = FontWeight.SemiBold
        )
    }
}
