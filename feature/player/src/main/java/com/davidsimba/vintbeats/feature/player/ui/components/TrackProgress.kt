package com.davidsimba.vintbeats.feature.player.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import androidx.compose.runtime.ReadOnlyComposable
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val White: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.ink
private val Muted: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.muted

/**
 * Línea de tiempo de la canción: el tiempo transcurrido al inicio de la barra y la duración al final.
 * Se toca o se arrastra para mover la posición (área táctil de 44dp).
 */
@Composable
fun TrackProgress(progress: Float, durationMs: Long, onSeek: (Float) -> Unit, modifier: Modifier = Modifier) {
    val seek by rememberUpdatedState(onSeek)
    var dragFraction by remember { mutableStateOf<Float?>(null) }
    var widthPx by remember { mutableStateOf(0f) }
    val shown = dragFraction ?: progress
    val barHeight by animateDpAsState(if (dragFraction != null) 6.dp else 3.dp, label = "dj_progress_height")
    val thumbSize by animateDpAsState(if (dragFraction != null) 18.dp else 12.dp, label = "dj_progress_thumb")
    val thumbPx = with(LocalDensity.current) { thumbSize.toPx() }
    Row(modifier = modifier.height(44.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = progressTime((shown * durationMs).toLong()),
            color = Muted,
            fontSize = TextSize.xs,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.widthIn(min = 34.dp),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(horizontal = Spacing.sm)
                .onSizeChanged { widthPx = it.width.toFloat() }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (widthPx > 0f) seek((offset.x / widthPx).coerceIn(0f, 1f))
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset -> if (widthPx > 0f) dragFraction = (offset.x / widthPx).coerceIn(0f, 1f) },
                        onDragEnd = {
                            dragFraction?.let(seek)
                            dragFraction = null
                        },
                        onDragCancel = { dragFraction = null },
                        onHorizontalDrag = { change, _ ->
                            if (widthPx > 0f) dragFraction = (change.position.x / widthPx).coerceIn(0f, 1f)
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(barHeight).clip(CircleShape).background(White.copy(alpha = 0.15f))) {
                Box(modifier = Modifier.fillMaxWidth(shown).fillMaxHeight().background(White))
            }
            // Círculo que marca la posición: indica que la barra se puede mover.
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset { IntOffset((shown * widthPx - thumbPx / 2).roundToInt(), 0) }
                    .size(thumbSize)
                    .background(White, CircleShape),
            )
        }
        Text(
            text = progressTime(durationMs),
            color = Muted,
            fontSize = TextSize.xs,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(min = 34.dp),
        )
    }
}

/** "m:ss" a partir de milisegundos. */
private fun progressTime(ms: Long): String {
    val totalSeconds = (ms.coerceAtLeast(0L) / 1000).toInt()
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}
