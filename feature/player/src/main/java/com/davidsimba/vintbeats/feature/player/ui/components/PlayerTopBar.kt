package com.davidsimba.vintbeats.feature.player.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.davidsimba.vintbeats.feature.player.R
import com.davidsimba.vintbeats.core.designsystem.components.inputs.ClickableText

@Composable
fun PlayerTopBar(
    onBack: () -> Unit,
    onMoreOptions: () -> Unit,
    playingFromName: String? = null,
    onPlayingFromClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = VintTheme.colors.ink
            )
        }

        if (playingFromName != null) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.playing_from_label),
                    color = VintTheme.colors.ink.copy(alpha = 0.6f),
                    fontSize = TextSize.xs,
                    fontWeight = FontWeight.Normal,
                )
                ClickableText(
                    text = playingFromName,
                    onClick = onPlayingFromClick,
                    color = VintTheme.colors.ink,
                    fontSize = TextSize.md,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        } else {
            Spacer(Modifier.weight(1f))
        }

        IconButton(onClick = onMoreOptions) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "More options",
                tint = VintTheme.colors.ink
            )
        }
    }
}
