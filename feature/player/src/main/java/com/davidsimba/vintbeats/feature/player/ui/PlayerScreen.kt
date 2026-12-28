package com.davidsimba.vintbeats.feature.player.ui

import com.davidsimba.vintbeats.core.designsystem.theme.PlayerLayoutKind
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.HeartBroken
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.res.stringResource
import com.davidsimba.vintbeats.core.designsystem.R as DsR
import com.davidsimba.vintbeats.core.designsystem.components.feedback.BottomSheet
import com.davidsimba.vintbeats.core.designsystem.components.feedback.BottomSheetMenuItem
import com.davidsimba.vintbeats.core.model.Track
import com.davidsimba.vintbeats.feature.player.R
import kotlinx.coroutines.launch

/** Pantalla del reproductor: reúne el estado y las acciones y deja el dibujo al diseño elegido. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    onBack: () -> Unit,
    onArtistSelected: (browseId: String) -> Unit,
    onAddToPlaylist: (Track) -> Unit = {},
    onPlayingFromClick: (() -> Unit)? = null,
    viewModel: PlaybackViewModel,
    onOpenJam: () -> Unit = {},
) {
    val state = rememberPlayerUiState(viewModel)
    var showOptionsSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()
    val actions = rememberPlayerActions(
        viewModel = viewModel,
        onBack = onBack,
        onOpenOptions = { showOptionsSheet = true },
        onTopBarClick = if (state.inJam) onOpenJam else onPlayingFromClick,
        onArtistClick = { track -> scope.launch { viewModel.resolveArtistId(track)?.let(onArtistSelected) } },
    )

    when (VintTheme.playerLayout) {
        PlayerLayoutKind.Classic -> ClassicPlayerLayout(state = state, actions = actions)
        PlayerLayoutKind.Futuristic -> FuturisticPlayerLayout(state = state, actions = actions)
    }

    val hasLocalFile = state.hasLocalFile
    val isDownloading = state.isDownloading
    val isFavorite = state.isFavorite
    val trackForCard = state.currentTrack
    val coverAsBackground = state.coverAsBackground
        if (showOptionsSheet) {
            BottomSheet(
                onDismiss = { showOptionsSheet = false },
                sheetState = sheetState
            ) {
                if (!hasLocalFile) {
                    BottomSheetMenuItem(
                        label = stringResource(
                            if (isDownloading) DsR.string.player_option_downloading
                            else DsR.string.player_option_download
                        ),
                        icon = Icons.Rounded.Download,
                        enabled = !isDownloading,
                        onClick = {
                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                showOptionsSheet = false
                                viewModel.downloadCurrentTrack()
                            }
                        }
                    )
                }
                BottomSheetMenuItem(
                    label = stringResource(
                        if (isFavorite) DsR.string.action_remove_favorite else DsR.string.action_add_favorite
                    ),
                    icon = if (isFavorite) Icons.Rounded.HeartBroken else Icons.Rounded.FavoriteBorder,
                    onClick = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showOptionsSheet = false
                            viewModel.toggleFavorite()
                        }
                    }
                )
                BottomSheetMenuItem(
                    label = stringResource(R.string.jam_title),
                    icon = Icons.Rounded.Group,
                    onClick = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showOptionsSheet = false
                            onOpenJam()
                        }
                    }
                )
                BottomSheetMenuItem(
                    label = stringResource(DsR.string.action_add_to_playlist),
                    icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                    enabled = trackForCard != null,
                    onClick = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showOptionsSheet = false
                            trackForCard?.let(onAddToPlaylist)
                        }
                    }
                )
                BottomSheetMenuItem(
                    label = stringResource(
                        if (coverAsBackground) R.string.player_option_cover_square
                        else R.string.player_option_cover_background
                    ),
                    icon = if (coverAsBackground) Icons.Rounded.CropSquare else Icons.Rounded.Image,
                    onClick = {
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            showOptionsSheet = false
                            viewModel.toggleCoverStyle()
                        }
                    }
                )
            }
        }
}
