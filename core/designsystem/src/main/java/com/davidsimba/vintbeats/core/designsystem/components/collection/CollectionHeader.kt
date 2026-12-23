package com.davidsimba.vintbeats.core.designsystem.components.collection

import androidx.compose.foundation.layout.Arrangement
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.davidsimba.vintbeats.core.designsystem.components.image.CoverMosaic
import com.davidsimba.vintbeats.core.designsystem.R

/** Estado del botón "Descargar todo" de un álbum o playlist. */
sealed interface DownloadAllState {
    data object Idle : DownloadAllState
    data class InProgress(val done: Int, val total: Int) : DownloadAllState
    data object Done : DownloadAllState
}

@Composable
fun CollectionHeader(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String?,
    imageUrl: String?,
    imageUrls: List<String> = emptyList(),
    placeholderIcon: ImageVector,
    iconTint: Color = VintTheme.colors.ink,
    containerHeight: Dp = 420.dp,
    imageAlignment: Alignment = Alignment.Center,
    isPlaying: Boolean = false,
    onPlayAll: (() -> Unit)? = null,
    /** Si no es null aparece el botón de descargar todo, a la izquierda del de reproducir. */
    onDownloadAll: (() -> Unit)? = null,
    downloadState: DownloadAllState = DownloadAllState.Idle,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(containerHeight)
            .clipToBounds()
    ) {
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = imageAlignment,
                modifier = Modifier.fillMaxSize()
            )
        } else if (imageUrls.isNotEmpty()) {
            CoverMosaic(covers = imageUrls, modifier = Modifier.fillMaxSize())
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                iconTint.copy(alpha = 0.12f),
                                VintTheme.colors.page
                            ),
                            radius = 800f
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = placeholderIcon,
                    contentDescription = null,
                    tint = iconTint.copy(alpha = 0.2f),
                    modifier = Modifier.size(120.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Black.copy(alpha = 0.0f),
                            0.45f to Color.Black.copy(alpha = 0.1f),
                            1.0f to VintTheme.colors.page
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(Spacing.xl),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = VintTheme.colors.ink,
                    fontSize = TextSize.xxxl,
                    fontWeight = FontWeight.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(Spacing.xs))
                    Text(
                        text = subtitle,
                        color = VintTheme.colors.ink.copy(alpha = 0.7f),
                        fontSize = TextSize.md,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (onDownloadAll != null) {
                Spacer(Modifier.width(Spacing.md))
                DownloadAllButton(state = downloadState, onClick = onDownloadAll)
            }

            if (onPlayAll != null) {
                Spacer(Modifier.width(Spacing.md))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(52.dp)
                        .border(1.5.dp, VintTheme.colors.ink.copy(alpha = 0.4f), CircleShape)
                ) {
                    IconButton(
                        onClick = onPlayAll,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.action_play_all),
                            tint = VintTheme.colors.ink,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadAllButton(state: DownloadAllState, onClick: () -> Unit) {
    val description = stringResource(
        when (state) {
            DownloadAllState.Idle -> R.string.action_download_all
            is DownloadAllState.InProgress -> R.string.action_downloading_all
            DownloadAllState.Done -> R.string.action_downloaded_all
        }
    )
    val ink = VintTheme.colors.ink
    val border = ink.copy(alpha = 0.4f)
    when (state) {
        // Mientras baja: una píldora con el aro y "3/12", así se ve cuánto falta.
        is DownloadAllState.InProgress -> Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            modifier = Modifier
                .height(52.dp)
                .border(1.5.dp, border, CircleShape)
                .padding(horizontal = Spacing.lg)
                .semantics { contentDescription = description }
        ) {
            val total = state.total.coerceAtLeast(1)
            if (state.done > 0) {
                CircularProgressIndicator(
                    progress = { state.done.toFloat() / total },
                    color = ink,
                    trackColor = ink.copy(alpha = 0.2f),
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                CircularProgressIndicator(color = ink, strokeWidth = 2.5.dp, modifier = Modifier.size(20.dp))
            }
            Text(
                text = "${state.done}/${state.total}",
                color = ink,
                fontSize = TextSize.md,
                fontWeight = FontWeight.SemiBold,
            )
        }
        else -> Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(52.dp)
                .border(1.5.dp, border, CircleShape)
                .semantics { contentDescription = description }
        ) {
            if (state == DownloadAllState.Done) {
                Icon(Icons.Rounded.DownloadDone, contentDescription = null, tint = ink, modifier = Modifier.size(26.dp))
            } else {
                IconButton(onClick = onClick, modifier = Modifier.size(52.dp)) {
                    Icon(Icons.Rounded.Download, contentDescription = null, tint = ink, modifier = Modifier.size(26.dp))
                }
            }
        }
    }
}
