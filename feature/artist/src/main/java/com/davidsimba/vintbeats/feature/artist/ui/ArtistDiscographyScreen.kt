package com.davidsimba.vintbeats.feature.artist.ui

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.davidsimba.vintbeats.core.designsystem.components.feedback.LocalIsOnline
import com.davidsimba.vintbeats.core.designsystem.components.feedback.NoConnectionState
import com.davidsimba.vintbeats.core.model.Album
import com.davidsimba.vintbeats.feature.artist.R
import com.davidsimba.vintbeats.feature.artist.ui.components.DiscographyCard
import com.davidsimba.vintbeats.feature.artist.ui.components.FilterPill
import com.davidsimba.vintbeats.feature.artist.ui.components.ListenCardSkeleton

private enum class DiscographyTab { Albums, Singles, Eps }

/** "Ver todo" de la discografía: todos los álbumes, sencillos y EP del artista, por pestañas. */
@Composable
fun ArtistDiscographyScreen(
    onBack: () -> Unit,
    onAlbumSelected: (Album) -> Unit,
    viewModel: ArtistDiscographyViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selected by remember {
        mutableStateOf(
            when (viewModel.initialTab) {
                "singles" -> DiscographyTab.Singles
                "eps" -> DiscographyTab.Eps
                else -> DiscographyTab.Albums
            }
        )
    }

    val isOnline = LocalIsOnline.current
    LaunchedEffect(isOnline) {
        if (isOnline && uiState is DiscographyUiState.Error) viewModel.load()
    }

    Box(modifier = Modifier.fillMaxSize().background(VintTheme.colors.page).statusBarsPadding()) {
        Row(
            modifier = Modifier.padding(horizontal = Spacing.xs, vertical = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.artist_back),
                    tint = Color.White,
                )
            }
            Text(
                text = stringResource(R.string.artist_discography),
                color = Color.White,
                fontSize = TextSize.xl,
                fontWeight = FontWeight.ExtraBold,
            )
        }

        Box(modifier = Modifier.fillMaxSize().padding(top = 56.dp)) {
            when (val state = uiState) {
                is DiscographyUiState.Loading -> DiscographyGrid(tabs = null, selected = selected, onSelect = { selected = it }) {
                    items(6) { ListenCardSkeleton(size = 160.dp) }
                }

                is DiscographyUiState.Error -> {
                    if (!isOnline) {
                        NoConnectionState(onRetry = viewModel::load)
                    } else {
                        Text(
                            text = stringResource(R.string.artist_discography_error),
                            color = Color.White,
                            modifier = Modifier.align(Alignment.Center).padding(Spacing.xxl),
                        )
                    }
                }

                is DiscographyUiState.Success -> {
                    val d = state.discography
                    val visible = when (selected) {
                        DiscographyTab.Albums -> d.albums
                        DiscographyTab.Singles -> d.singles
                        DiscographyTab.Eps -> d.eps
                    }
                    DiscographyGrid(tabs = d, selected = selected, onSelect = { selected = it }) {
                        if (visible.isEmpty()) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Text(
                                    text = stringResource(R.string.artist_discography_empty),
                                    color = VintTheme.colors.muted,
                                    fontSize = TextSize.md,
                                    modifier = Modifier.padding(top = Spacing.sm),
                                )
                            }
                        }
                        items(visible, key = { it.id }) { album ->
                            DiscographyCard(
                                album = album,
                                onClick = { onAlbumSelected(album) },
                                modifier = Modifier,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscographyGrid(
    tabs: com.davidsimba.vintbeats.core.model.ArtistDiscography?,
    selected: DiscographyTab,
    onSelect: (DiscographyTab) -> Unit,
    content: androidx.compose.foundation.lazy.grid.LazyGridScope.() -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = Spacing.xl, end = Spacing.xl, bottom = 120.dp),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                // Las pestañas sin contenido se ocultan, salvo la seleccionada.
                val shown = DiscographyTab.entries.filter { tab ->
                    tabs == null || tab == selected || when (tab) {
                        DiscographyTab.Albums -> tabs.albums.isNotEmpty()
                        DiscographyTab.Singles -> tabs.singles.isNotEmpty()
                        DiscographyTab.Eps -> tabs.eps.isNotEmpty()
                    }
                }
                items(shown) { tab ->
                    FilterPill(
                        text = stringResource(
                            when (tab) {
                                DiscographyTab.Albums -> R.string.artist_albums
                                DiscographyTab.Singles -> R.string.artist_only_singles
                                DiscographyTab.Eps -> R.string.artist_only_eps
                            }
                        ),
                        selected = tab == selected,
                        onClick = { onSelect(tab) },
                    )
                }
            }
        }
        content()
    }
}
