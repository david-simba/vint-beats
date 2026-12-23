package com.davidsimba.vintbeats.feature.artist.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidsimba.vintbeats.core.designsystem.components.cards.PlaylistCard
import com.davidsimba.vintbeats.core.designsystem.components.cards.RadioCard
import com.davidsimba.vintbeats.core.model.Artist
import com.davidsimba.vintbeats.core.model.ArtistMix
import com.davidsimba.vintbeats.core.model.ArtistRadio
import com.davidsimba.vintbeats.feature.artist.R

/** "Para escuchar": las mismas tarjetas del Home (playlist del artista y radio). */
@Composable
fun ArtistListenSection(
    artist: Artist,
    mix: ArtistMix?,
    mixThumbnailUrl: String?,
    radio: ArtistRadio?,
    mixLoading: Boolean,
    radioLoading: Boolean,
    onMixClick: () -> Unit,
    onRadioClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = stringResource(R.string.artist_listen),
            color = Color.White,
            fontSize = TextSize.xl,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(start = Spacing.xl, end = Spacing.xl, bottom = Spacing.md),
        )
        LazyRow(
            contentPadding = PaddingValues(start = Spacing.xl, end = Spacing.xl),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            if (mixLoading) item { ListenCardSkeleton() }
            if (mix != null) {
                item {
                    Column(modifier = Modifier.width(180.dp)) {
                        PlaylistCard(
                            id = artist.id,
                            name = artist.name,
                            thumbnailUrl = mixThumbnailUrl,
                            onClick = onMixClick,
                        )
                        Text(
                            text = stringResource(R.string.artist_playlist_by, artist.name),
                            color = VintTheme.colors.muted,
                            fontSize = TextSize.sm,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = Spacing.sm),
                        )
                    }
                }
            }
            if (radioLoading) item { ListenCardSkeleton() }
            if (radio != null) {
                item {
                    val names = radio.tracks.map { it.artist }
                        .flatMap { it.split(",", "&") }
                        .map { it.trim() }
                        .filter { it.isNotBlank() && !it.equals(artist.name, ignoreCase = true) }
                        .distinct()
                        .take(2)
                    Column(modifier = Modifier.width(180.dp)) {
                        RadioCard(
                            artistId = artist.id,
                            artistName = artist.name,
                            images = radio.artistImages,
                            onClick = onRadioClick,
                        )
                        val subtitle = when (names.size) {
                            0 -> null
                            1 -> stringResource(R.string.artist_radio_with_one, names[0])
                            else -> stringResource(R.string.artist_radio_with_two, names[0], names[1])
                        }
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                color = VintTheme.colors.muted,
                                fontSize = TextSize.sm,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = Spacing.sm),
                            )
                        }
                    }
                }
            }
        }
    }
}
