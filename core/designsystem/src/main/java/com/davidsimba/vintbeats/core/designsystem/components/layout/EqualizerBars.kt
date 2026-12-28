package com.davidsimba.vintbeats.core.designsystem.components.layout

import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import androidx.compose.foundation.layout.width
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private val barConfig = listOf(
    500 to 0.4f,
    350 to 1.0f,
    600 to 0.6f,
    280 to 0.9f,
    450 to 0.5f,
    380 to 0.75f,
    520 to 0.55f,
    300 to 0.85f,
    470 to 0.45f,
    420 to 0.95f,
    560 to 0.65f,
    310 to 0.8f,
    490 to 0.35f,
    330 to 0.7f,
    580 to 0.9f,
    260 to 0.5f,
    440 to 0.8f,
    360 to 0.6f,
    510 to 1.0f,
    290 to 0.45f,
)

@Composable
fun EqualizerBars(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    maxHeight: Dp = 16.dp,
    barCount: Int = barConfig.size
) {
    val transition = rememberInfiniteTransition(label = "eq")

    val fractions = barConfig.take(barCount).map { (duration, peak) ->
        val fraction by transition.animateFloat(
            initialValue = 0.15f,
            targetValue = if (isPlaying) peak else 0.15f,
            animationSpec = InfiniteRepeatableSpec(
                animation = tween(durationMillis = duration),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar"
        )
        fraction
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(maxHeight),
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        verticalAlignment = Alignment.Bottom
    ) {
        fractions.forEach { fraction ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(fraction)
                    .background(color, RoundedCornerShape(topStart = Radius.xs, topEnd = Radius.xs))
            )
        }
    }
}

/**
 * Tres barras anchas junto al título de la canción activa. Mientras suena (desde el centro, en vertical), la del medio se encoge cuando las
 * de los lados crecen, y al revés; en pausa quedan quietas.
 */
@Composable
fun NowPlayingBars(isPlaying: Boolean, modifier: Modifier = Modifier) {
    val color = VintTheme.colors.accentLight
    val transition = rememberInfiniteTransition(label = "nowPlaying")
    val wave by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = InfiniteRepeatableSpec(animation = tween(durationMillis = 550), repeatMode = RepeatMode.Reverse),
        label = "wave",
    )
    // Lados: la ola; centro: su opuesto.
    val side = if (isPlaying) wave else 0.6f
    val middle = if (isPlaying) 1.25f - wave else 0.35f
    Row(
        modifier = modifier.height(14.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf(side, middle, side).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight(fraction.coerceIn(0.2f, 1f))
                    .background(color, RoundedCornerShape(2.dp)),
            )
        }
    }
}
