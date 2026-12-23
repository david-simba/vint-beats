package com.davidsimba.vintbeats.feature.home.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidsimba.vintbeats.core.designsystem.components.avatar.Avatar
import com.davidsimba.vintbeats.core.designsystem.components.avatar.AvatarRobot
import com.davidsimba.vintbeats.feature.home.R
import java.time.LocalTime

@Composable
fun HomeHeader(
    userName: String,
    photoPath: String?,
    photoVersion: Long,
    avatarRobot: String,
    onProfileClick: () -> Unit,
    showUpdateDot: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val greetingRes = remember {
        when (LocalTime.now().hour) {
            in 0..11 -> R.string.home_buenos_dias
            in 12..18 -> R.string.home_buenas_tardes
            else -> R.string.home_buenas_noches
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.xl, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            Avatar(
                photoPath = photoPath,
                photoVersion = photoVersion,
                size = 44.dp,
                robot = AvatarRobot.fromId(avatarRobot),
                onClick = onProfileClick,
                clickLabel = stringResource(R.string.home_open_profile),
                clickable = true,
            )
            if (showUpdateDot) {
                // Punto rojo: hay una versión nueva; el detalle está en Perfil > Actualizaciones.
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(12.dp)
                        .background(VintTheme.colors.page, CircleShape)
                        .padding(2.dp)
                        .background(VintTheme.colors.accent, CircleShape),
                )
            }
        }
        Spacer(Modifier.width(Spacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(greetingRes),
                color = VintTheme.colors.muted,
                fontSize = TextSize.md,
                fontWeight = FontWeight.Medium,
            )
            if (userName.isNotBlank()) {
                Text(
                    text = userName,
                    color = VintTheme.colors.ink,
                    fontSize = TextSize.xxl,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
