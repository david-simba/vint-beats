package com.davidsimba.vintbeats.dj

import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import android.provider.Settings
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import kotlin.math.sin
import androidx.compose.material3.Icon
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.davidsimba.vintbeats.core.designsystem.R as DsR

private val OrbSize = 250.dp
private val IdleImageWidth = 250.dp
private val LiveImageWidth = 290.dp
private val LiveHaloSize = 460.dp
private val HaloSize = 480.dp
private val LiveRed = Color(0xFFF0473A)
private val NoteColor = Color(0xFFFF8A80)

@Composable
fun DjOrb(
    live: Boolean,
    busy: Boolean,
    haloTint: Color = VintTheme.colors.accent,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val reduceMotion = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    val transition = rememberInfiniteTransition(label = "dj_orb")
    val idleBreathe by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3000), RepeatMode.Reverse),
        label = "idle_breathe",
    )
    val liveBreathe by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "live_breathe",
    )
    val sway by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "sway",
    )
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "drift",
    )
    val notesProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5000, easing = LinearEasing)),
        label = "notes",
    )
    val idleT = if (reduceMotion) 0.5f else idleBreathe
    val liveT = if (reduceMotion) 0.5f else liveBreathe
    val swayT = if (reduceMotion) 0f else sway
    val driftT = if (reduceMotion) 0.5f else drift

    Box(modifier = modifier.size(OrbSize), contentAlignment = Alignment.Center) {
        if (live) {
            Box(
                modifier = Modifier
                    .requiredSize(LiveHaloSize)
                    .graphicsLayer {
                        val scale = if (reduceMotion) 1f else 1f + 0.08f * liveT
                        scaleX = scale
                        scaleY = scale
                        alpha = if (reduceMotion) 0.7f else 0.55f + 0.35f * liveT
                    }
                    .background(Brush.radialGradient(listOf(LiveRed.copy(alpha = 0.30f), Color.Transparent)), CircleShape),
            )
        } else {
            Box(
                modifier = Modifier
                    .requiredSize(HaloSize)
                    .graphicsLayer {
                        val scale = 1f + 0.04f * idleT
                        scaleX = scale
                        scaleY = scale
                        alpha = 0.5f + 0.25f * idleT
                    }
                    .background(Brush.radialGradient(listOf(haloTint.copy(alpha = 0.19f), Color.Transparent)), CircleShape),
            )
        }
        Box(
            modifier = Modifier
                .size(OrbSize)
                .clickable(
                    enabled = !busy,
                    role = Role.Button,
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = onClick,
                )
                .semantics { this.contentDescription = contentDescription },
            contentAlignment = Alignment.Center,
        ) {
            if (live && !reduceMotion) MusicNotes(progress = notesProgress)
            val imageWidth = if (live) LiveImageWidth else IdleImageWidth
            Image(
                painter = painterResource(if (live) DsR.drawable.dj_colibri_activo else DsR.drawable.dj_colibri_inactivo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .requiredSize(width = imageWidth, height = imageWidth * 0.859f)
                    .graphicsLayer {
                        if (live) {
                            translationY = -4.dp.toPx() * swayT
                            translationX = (-8f + 16f * driftT).dp.toPx()
                            rotationZ = -1f + 3f * swayT
                            transformOrigin = TransformOrigin(0.55f, 0.62f)
                        }
                        alpha = if (busy) 0.55f + 0.45f * (if (live) liveT else idleT) else 1f
                    },
            )
        }
    }
}

private val NoteXOffsets = listOf((-46).dp, 10.dp, 62.dp, (-18).dp, 36.dp)
private val NoteSizes = listOf(16.dp, 20.dp, 15.dp, 18.dp, 14.dp)

@Composable
private fun MusicNotes(progress: Float) {
    NoteXOffsets.forEachIndexed { i, x ->
        val p = (progress + i.toFloat() / NoteXOffsets.size) % 1f
        val alpha = (1f - p) * (p * 6f).coerceAtMost(1f)
        val sway = sin((p * 2f + i * 0.7f) * Math.PI.toFloat()) * 8f
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = NoteColor,
            modifier = Modifier
                .size(NoteSizes[i])
                .offset(x = x + sway.dp, y = 60.dp - 190.dp * p)
                .graphicsLayer { this.alpha = alpha },
        )
    }
}
