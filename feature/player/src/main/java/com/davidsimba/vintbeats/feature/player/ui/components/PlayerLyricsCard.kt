package com.davidsimba.vintbeats.feature.player.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidsimba.vintbeats.core.model.LyricLine
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.davidsimba.vintbeats.feature.player.R

@Composable
fun PlayerLyricsCard(
    modifier: Modifier = Modifier,
    lines: List<LyricLine>,
    isLoading: Boolean = false,
    currentIndex: Int,
    cardBgColor: Color = VintTheme.colors.raised,
    onExpand: () -> Unit = {}
) {
    val listState = rememberLazyListState()
    var initialScrollDone by remember(lines) { mutableStateOf(false) }

    LaunchedEffect(lines) {
        listState.scrollToItem(0)
    }

    LaunchedEffect(currentIndex) {
        if (currentIndex < 0) return@LaunchedEffect
        if (!initialScrollDone) {
            listState.scrollToItem(maxOf(0, currentIndex - 1))
            initialScrollDone = true
        } else if (!listState.isScrollInProgress) {
            listState.animateScrollToItem(maxOf(0, currentIndex - 1))
        }
    }

    PlayerSectionCard(backgroundColor = cardBgColor, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.player_lyrics_title),
                color = Color.White,
                fontSize = TextSize.lg,
                fontWeight = FontWeight.ExtraBold
            )
            IconButton(
                onClick = onExpand,
                modifier = Modifier.size(44.dp)
            ) {
                // Círculo de 36dp algo más oscuro que la tarjeta; el área táctil sigue siendo de 44dp.
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_expand_arrows),
                        contentDescription = stringResource(R.string.player_expand_lyrics),
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(Spacing.xs))

        if (isLoading) {
            LyricsSkeleton()
        } else if (lines.isEmpty()) {
            Text(
                text = stringResource(R.string.lyrics_none),
                color = Color.White.copy(alpha = 0.6f),
                fontSize = TextSize.lg,
                lineHeight = 22.sp
            )
        } else {
            Box(modifier = Modifier.fillMaxWidth().height(260.dp)) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxWidth(),
                    userScrollEnabled = false,
                ) {
                    itemsIndexed(lines, key = { index, _ -> index }) { index, line ->
                        val alpha by animateFloatAsState(
                            targetValue = when {
                                index == currentIndex -> 1f
                                index > currentIndex -> 0.55f
                                else -> 0.3f
                            },
                            animationSpec = tween(400),
                            label = "lyric_alpha"
                        )
                        // La línea actual (blanca) respira: más espacio arriba y abajo.
                        val verticalPadding by animateDpAsState(
                            targetValue = if (index == currentIndex) 16.dp else 5.dp,
                            animationSpec = tween(400),
                            label = "lyric_padding"
                        )
                        Text(
                            text = line.text,
                            color = Color.White,
                            fontSize = TextSize.xl,
                            fontWeight = FontWeight.ExtraBold,
                            lineHeight = 26.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = verticalPadding)
                                .padding(end = Spacing.sm)
                                .graphicsLayer { this.alpha = alpha }
                        )
                    }
                    item { Spacer(Modifier.height(60.dp)) }
                }

                val topAlpha by animateFloatAsState(
                    targetValue = if (listState.firstVisibleItemIndex > 0 ||
                        listState.firstVisibleItemScrollOffset > 0) 1f else 0f,
                    animationSpec = tween(200),
                    label = "top_fade"
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(cardBgColor.copy(alpha = topAlpha), Color.Transparent)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .align(Alignment.BottomCenter)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, cardBgColor)))
                )
            }
        }
    }
}

@Composable
private fun LyricsSkeleton() {
    val alpha by rememberInfiniteTransition(label = "skeleton").animateFloat(
        initialValue = 0.15f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "skeleton_alpha"
    )
    val widths = remember { listOf(0.75f, 0.55f, 0.85f, 0.45f, 0.65f) }
    Column(modifier = Modifier.fillMaxWidth().height(120.dp), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
        widths.forEach { fraction ->
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(12.dp)
                    .background(
                        color = VintTheme.colors.ink.copy(alpha = alpha),
                        shape = RoundedCornerShape(Radius.sm)
                    )
            )
        }
    }
}
