package com.davidsimba.vintbeats.core.designsystem.components.feedback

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
            modifier = Modifier.size(64.dp).background(Color(0xFF1C1C1F), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.CloudOff, contentDescription = null, tint = Color(0xFFA1A1AA), modifier = Modifier.size(28.dp))
        }
        Text(
            text = stringResource(R.string.no_connection_title),
            color = Color(0xFFF4F4F5),
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp),
        )
        Text(
            text = stringResource(R.string.no_connection_message),
            color = Color(0xFFA1A1AA),
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp),
        )
        Box(
            modifier = Modifier
                .padding(top = Spacing.xl)
                .height(44.dp)
                .clip(CircleShape)
                .background(Color(0xFFF4F4F5))
                .clickable(role = Role.Button, onClick = onRetry)
                .padding(horizontal = Spacing.xxl),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = stringResource(R.string.no_connection_retry),
                color = Color(0xFF0E0E10),
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
            )
        }
    }
}
