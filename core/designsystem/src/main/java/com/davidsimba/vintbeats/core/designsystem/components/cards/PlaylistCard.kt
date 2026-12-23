package com.davidsimba.vintbeats.core.designsystem.components.cards

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.davidsimba.vintbeats.core.designsystem.R
import com.davidsimba.vintbeats.core.designsystem.theme.VintageBlue
import com.davidsimba.vintbeats.core.designsystem.theme.VintageBlueDeep
import com.davidsimba.vintbeats.core.designsystem.theme.VintageGreen
import com.davidsimba.vintbeats.core.designsystem.theme.VintageGreenDeep
import com.davidsimba.vintbeats.core.designsystem.theme.VintageOrange
import com.davidsimba.vintbeats.core.designsystem.theme.VintageOrangeDeep
import kotlin.math.absoluteValue

@Composable
internal fun playlistAccentFor(id: String): Color {
    val colors = listOf(VintTheme.colors.accent, VintageOrange, VintageGreen, VintageBlue)
    return colors[id.hashCode().absoluteValue % colors.size]
}

@Composable
internal fun playlistAccentDeepFor(id: String): Color {
    val colors = listOf(VintTheme.colors.accentDeep, VintageOrangeDeep, VintageGreenDeep, VintageBlueDeep)
    return colors[id.hashCode().absoluteValue % colors.size]
}

@Composable
fun PlaylistCard(
    modifier: Modifier = Modifier,
    id: String,
    name: String,
    thumbnailUrl: String?,
    onClick: () -> Unit,
    showStripe: Boolean = true,
) {
    if (!showStripe) {
        AsyncImage(
            model = thumbnailUrl,
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .width(180.dp)
                .height(180.dp)
                .clip(RoundedCornerShape(Radius.sm))
                .clickable(onClick = onClick)
        )
        return
    }

    val accent = playlistAccentFor(id)
    val accentDeep = playlistAccentDeepFor(id)

    Box(
        modifier = modifier
            .width(180.dp)
            .height(180.dp)
            .clip(RoundedCornerShape(Radius.sm))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.matchParentSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Brush.verticalGradient(listOf(accent, accentDeep)))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(VintTheme.colors.ink)
            )
        }

        Text(
            text = stringResource(R.string.mix_this_is),
            color = VintTheme.colors.ink,
            fontSize = TextSize.sm,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = Spacing.md)
        )

        Image(
            painter = painterResource(R.drawable.ic_vint_logo),
            contentDescription = null,
            colorFilter = ColorFilter.tint(VintTheme.colors.ink, BlendMode.SrcIn),
            modifier = Modifier
                .size(32.dp)
                .align(Alignment.TopStart)
                .padding(top = Spacing.sm, start = Spacing.sm)
        )

        AsyncImage(
            model = thumbnailUrl,
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .align(Alignment.Center)
        )

        Text(
            text = name,
            color = VintTheme.colors.page,
            fontSize = TextSize.md,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = Spacing.md, start = Spacing.md, end = Spacing.md)
        )
    }
}
