package com.davidsimba.vintbeats.core.designsystem.components.feedback

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidsimba.vintbeats.core.designsystem.R

/** true si hay internet. Lo provee la raíz de la app; por defecto se asume conectado. */
val LocalIsOnline = compositionLocalOf { true }

/** Estado de pantalla completa para cuando algo no carga porque no hay internet. */
@Composable
fun NoConnectionState(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = Spacing.xxxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier.size(64.dp).background(VintTheme.colors.surface, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = VintTheme.colors.muted, modifier = Modifier.size(28.dp))
        }
        Text(
            text = stringResource(R.string.no_connection_title),
            color = VintTheme.colors.ink,
            fontSize = TextSize.lg,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Spacing.lg),
        )
        Text(
            text = stringResource(R.string.no_connection_message),
            color = VintTheme.colors.muted,
            fontSize = TextSize.md,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Spacing.sm),
        )
        Box(
            modifier = Modifier
                .padding(top = Spacing.xl)
                .height(44.dp)
                .clip(CircleShape)
                .background(VintTheme.colors.ink)
                .clickable(role = Role.Button, onClick = onRetry)
                .padding(horizontal = Spacing.xxl),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.no_connection_retry),
                color = VintTheme.colors.page,
                fontSize = TextSize.md,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}
