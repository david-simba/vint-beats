package com.davidsimba.vintbeats.core.designsystem.components.collection

import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import com.davidsimba.vintbeats.core.designsystem.components.background.rememberLightPaletteColor
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Animatable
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

/**
 * Cabecera de álbum, playlist o colección: la portada con un disco de vinilo asomando por detrás (gira mientras suena),
 * sobre un degradado del color de la portada, y debajo título, subtítulo y las acciones.
 */
@Composable
fun CollectionHeader(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String?,
    imageUrl: String?,
    imageUrls: List<String> = emptyList(),
    placeholderIcon: ImageVector,
    iconTint: Color = VintTheme.colors.ink,
    /** La portada sin imagen se pinta con el color de acento y el icono en blanco (como el cuadro de "Para ti" en Inicio). */
    accentPlaceholder: Boolean = false,
    isPlaying: Boolean = false,
    onPlayAll: (() -> Unit)? = null,
    /** Si no es null aparece el botón Aleatorio. */
    onShuffle: (() -> Unit)? = null,
    /** Si no es null aparece el botón de descargar todo. */
    onDownloadAll: (() -> Unit)? = null,
    downloadState: DownloadAllState = DownloadAllState.Idle,
) {
    val tint = rememberLightPaletteColor(imageUrl ?: imageUrls.firstOrNull(), VintTheme.colors.accent)
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) rotation.animateTo(rotation.value + 360f, tween(7000, easing = LinearEasing))
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0f to tint.copy(alpha = 0.55f),
                    0.55f to tint.copy(alpha = 0.22f),
                    1f to Color.Transparent,
                )
            )
            .statusBarsPadding()
            .padding(top = 64.dp, bottom = Spacing.lg)
            .padding(horizontal = Spacing.xl),
    ) {
        // El contenedor mide cover + lo que asoma el disco (igual que en la web).
        Box(modifier = Modifier.width(COVER_SIZE + VINYL_PEEK).height(COVER_SIZE)) {
            Vinyl(
                labelColor = tint,
                rotation = { rotation.value },
                modifier = Modifier
                    .offset(x = COVER_SIZE - VINYL_SIZE + VINYL_PEEK, y = Spacing.sm)
                    .size(VINYL_SIZE),
            )
            val shape = RoundedCornerShape(Radius.md)
            Box(
                modifier = Modifier
                    .size(COVER_SIZE)
                    .shadow(20.dp, shape)
                    .clip(shape)
                    .background(VintTheme.colors.surface)
            ) {
                when {
                    imageUrl != null -> AsyncImage(
                        model = imageUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    imageUrls.isNotEmpty() -> CoverMosaic(covers = imageUrls, modifier = Modifier.fillMaxSize())
                    else -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (accentPlaceholder) Brush.linearGradient(listOf(VintTheme.colors.accent, VintTheme.colors.accentDeep))
                                else Brush.radialGradient(listOf(iconTint.copy(alpha = 0.18f), VintTheme.colors.surface))
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            placeholderIcon,
                            contentDescription = null,
                            tint = if (accentPlaceholder) VintTheme.colors.onAccent else iconTint.copy(alpha = 0.5f),
                            modifier = Modifier.size(if (accentPlaceholder) 88.dp else 72.dp),
                        )
                    }
                }
            }
        }

        Text(
            text = title,
            color = VintTheme.colors.ink,
            fontSize = TextSize.xxxl,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = Spacing.xl),
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                color = VintTheme.colors.ink.copy(alpha = 0.7f),
                fontSize = TextSize.md,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = Spacing.xs),
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(top = Spacing.lg),
        ) {
            if (onPlayAll != null) {
                HeaderPill(
                    label = stringResource(if (isPlaying) R.string.action_pause else R.string.action_play),
                    icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    filled = true,
                    onClick = onPlayAll,
                )
            }
            if (onShuffle != null) {
                val shuffleLabel = stringResource(R.string.action_shuffle)
                IconButton(
                    onClick = onShuffle,
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.5.dp, VintTheme.colors.ink.copy(alpha = 0.4f), CircleShape),
                ) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = shuffleLabel, tint = VintTheme.colors.ink, modifier = Modifier.size(24.dp))
                }
            }
            if (onDownloadAll != null) DownloadAllButton(state = downloadState, onClick = onDownloadAll)
        }
    }
}

private val COVER_SIZE = 192.dp
private val VINYL_SIZE = 176.dp
private val VINYL_PEEK = 56.dp

@Composable
private fun HeaderPill(label: String, icon: ImageVector, filled: Boolean, onClick: () -> Unit) {
    val ink = VintTheme.colors.ink
    val content = if (filled) VintTheme.colors.page else ink
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        modifier = Modifier
            .height(48.dp)
            .clip(CircleShape)
            .then(if (filled) Modifier.background(ink) else Modifier.border(1.5.dp, ink.copy(alpha = 0.4f), CircleShape))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.xl),
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(22.dp))
        Text(text = label, color = content, fontSize = TextSize.md, fontWeight = FontWeight.Bold)
    }
}

/** Disco de vinilo: surcos, etiqueta del color de la portada, agujero y un brillo que gira con él. */
@Composable
private fun Vinyl(labelColor: Color, rotation: () -> Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.graphicsLayer { rotationZ = rotation() }) {
        val radius = size.minDimension / 2f
        drawCircle(Color(0xFF0A0A0C), radius)
        var ring = radius
        while (ring > radius * 0.22f) {
            drawCircle(Color(0xFF222228), ring, style = Stroke(1.dp.toPx()))
            ring -= 4.dp.toPx()
        }
        drawCircle(labelColor, radius * 0.19f)
        drawCircle(Color(0xFF101014), radius * 0.03f)
        drawCircle(
            brush = Brush.sweepGradient(
                0f to Color.Transparent,
                0.08f to Color.Transparent,
                0.12f to Color.White.copy(alpha = 0.14f),
                0.17f to Color.Transparent,
                0.58f to Color.Transparent,
                0.62f to Color.White.copy(alpha = 0.09f),
                0.67f to Color.Transparent,
                1f to Color.Transparent,
                center = center,
            ),
            radius = radius,
        )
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
                .height(48.dp)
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
                .size(48.dp)
                .border(1.5.dp, border, CircleShape)
                .semantics { contentDescription = description }
        ) {
            if (state == DownloadAllState.Done) {
                Icon(Icons.Rounded.DownloadDone, contentDescription = null, tint = ink, modifier = Modifier.size(26.dp))
            } else {
                IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.Download, contentDescription = null, tint = ink, modifier = Modifier.size(26.dp))
                }
            }
        }
    }
}
