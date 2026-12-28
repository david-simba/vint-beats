package com.davidsimba.vintbeats.feature.search.ui.components

import com.davidsimba.vintbeats.core.designsystem.components.layout.NowPlayingBars
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.davidsimba.vintbeats.feature.search.R

@Composable
fun SearchSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = VintTheme.colors.ink,
        fontSize = TextSize.xl,
        fontWeight = FontWeight.ExtraBold,
        modifier = modifier
            .fillMaxWidth()
            .padding(start = Spacing.xl, end = Spacing.xl, top = Spacing.xl, bottom = Spacing.sm),
    )
}

/** Fila de resultado: 60dp de alto, portada de 52dp (circular para artistas). */
@Composable
fun SearchResultRow(
    title: String,
    subtitle: String,
    thumbnailUrl: String?,
    circular: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    isPlaying: Boolean = false,
) {
    val description = stringResource(R.string.search_result_description, title, subtitle)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .semantics { contentDescription = description }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.xl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = thumbnailUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(52.dp)
                .clip(if (circular) CircleShape else RoundedCornerShape(Radius.sm))
                .background(VintTheme.colors.surface),
        )
        Spacer(Modifier.width(Spacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isActive) {
                    NowPlayingBars(isPlaying = isPlaying)
                    Spacer(Modifier.width(Spacing.sm))
                }
                Text(
                    text = title,
                    color = if (isActive) VintTheme.colors.accentLight else VintTheme.colors.ink,
                    fontSize = TextSize.md,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
            }
            Text(
                text = subtitle,
                color = VintTheme.colors.muted,
                fontSize = TextSize.sm,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun SearchNoResults(query: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.xxxl, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.search_no_results, query),
            color = VintTheme.colors.ink,
            fontSize = TextSize.lg,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(Spacing.sm))
        Text(
            text = stringResource(R.string.search_no_results_hint),
            color = VintTheme.colors.muted,
            fontSize = TextSize.md,
            textAlign = TextAlign.Center,
        )
    }
}
