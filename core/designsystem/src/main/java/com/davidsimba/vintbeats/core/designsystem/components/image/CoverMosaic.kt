package com.davidsimba.vintbeats.core.designsystem.components.image

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage

/**
 * Portada de una playlist hecha con las portadas de sus canciones: con 4 o más, una cuadrícula 2x2; con 3, una grande y dos apiladas;
 * con 2, dos mitades; con 1, esa completa; sin ninguna, `placeholder`. Ocupa el tamaño que le dé quien la usa.
 */
@Composable
fun CoverMosaic(
    covers: List<String>,
    modifier: Modifier = Modifier,
    placeholder: @Composable BoxScope.() -> Unit = {},
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when {
            covers.size >= 4 -> Column(modifier = Modifier.fillMaxSize()) {
                covers.take(4).chunked(2).forEach { pair ->
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        pair.forEach { url -> MosaicImage(url, Modifier.weight(1f).fillMaxHeight()) }
                    }
                }
            }
            // Tres: una grande a la izquierda y dos apiladas a la derecha.
            covers.size == 3 -> Row(modifier = Modifier.fillMaxSize()) {
                MosaicImage(covers[0], Modifier.weight(1f).fillMaxHeight())
                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    MosaicImage(covers[1], Modifier.weight(1f).fillMaxWidth())
                    MosaicImage(covers[2], Modifier.weight(1f).fillMaxWidth())
                }
            }
            covers.size == 2 -> Row(modifier = Modifier.fillMaxSize()) {
                covers.forEach { url -> MosaicImage(url, Modifier.weight(1f).fillMaxHeight()) }
            }
            covers.isNotEmpty() -> MosaicImage(covers.first(), Modifier.fillMaxSize())
            else -> placeholder()
        }
    }
}

@Composable
private fun MosaicImage(url: String, modifier: Modifier) {
    AsyncImage(model = url, contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier)
}
