package com.davidsimba.vintbeats.feature.home.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidsimba.vintbeats.core.designsystem.components.cards.PlaylistCard
import com.davidsimba.vintbeats.core.model.PlaylistItem
import com.davidsimba.vintbeats.feature.home.R

/** Las tarjetas de siempre de la playlist del artista; la etiqueta ("This is" / "Lo mejor de") depende del idioma. */
@Composable
fun BestOfArtistsSection(
    artists: List<PlaylistItem>,
    onPlaylistSelected: (id: String, thumbnailUrl: String?, artistId: String?, artistName: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(bottom = Spacing.xxxl)) {
        Text(
            text = stringResource(R.string.home_lo_mejor_de_tus_artistas),
            color = VintTheme.colors.ink,
            fontSize = TextSize.xl,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(start = Spacing.xl, end = Spacing.xl, bottom = Spacing.md),
        )
        // Sin padding a la derecha: el carrusel llega hasta el borde de la pantalla.
        LazyRow(
            contentPadding = PaddingValues(start = Spacing.xl),
            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            items(artists, key = { it.id }) { artist ->
                val name = artist.artistName ?: artist.title
                Column {
                    PlaylistCard(
                        id = artist.id,
                        name = name,
                        thumbnailUrl = artist.thumbnailUrl,
                        onClick = {
                            onPlaylistSelected(artist.id, artist.thumbnailUrl, artist.artistId, artist.artistName)
                        },
                    )
                    CardSubtitle(text = stringResource(R.string.home_playlist_de, name))
                }
            }
        }
    }
}
