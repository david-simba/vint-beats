package com.davidsimba.vintbeats.core.designsystem.components.track

import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TrackInfo(
    title: String,
    artist: String,
    modifier: Modifier = Modifier,
    titleSize: TextUnit = 13.sp,
    artistSize: TextUnit = 11.sp,
    titleWeight: FontWeight = FontWeight.Bold,
    titleColor: Color = VintTheme.colors.ink,
    artistColor: Color = VintTheme.colors.muted,
    artistWeight: FontWeight? = null,
    textAlign: TextAlign = TextAlign.Start,
    /** Contenido a la izquierda del título (por ejemplo, las barras de "sonando"). */
    titleLeading: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (titleLeading != null) {
                titleLeading()
                Spacer(Modifier.width(Spacing.sm))
            }
            Text(
                text = title,
                color = titleColor,
                fontSize = titleSize,
                lineHeight = titleSize,
                fontWeight = titleWeight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = textAlign,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
        Text(
            text = artist,
            color = artistColor,
            fontSize = artistSize,
            lineHeight = artistSize,
            fontWeight = artistWeight,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign
        )
    }
}
