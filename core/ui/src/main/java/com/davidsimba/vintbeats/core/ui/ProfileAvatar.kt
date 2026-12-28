package com.davidsimba.vintbeats.core.ui

import androidx.compose.runtime.getValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.davidsimba.vintbeats.core.designsystem.R as DsR
import com.davidsimba.vintbeats.core.designsystem.components.avatar.Avatar
import com.davidsimba.vintbeats.core.designsystem.components.avatar.AvatarRobot
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme

/** Acción de abrir el perfil; la provee la navegación una sola vez para que cualquier pantalla pueda mostrar el avatar. */
val LocalOpenProfile = compositionLocalOf<() -> Unit> { {} }

/**
 * Acceso al perfil: la foto (o el robot) del usuario, con un punto si hay una versión nueva.
 * Va a la izquierda del título de las pestañas principales.
 */
@Composable
fun ProfileAvatar(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    viewModel: ProfileAvatarViewModel = hiltViewModel(),
) {
    val photoPath by viewModel.photoPath.collectAsStateWithLifecycle()
    val photoVersion by viewModel.photoVersion.collectAsStateWithLifecycle()
    val robot by viewModel.avatarRobot.collectAsStateWithLifecycle()
    val hasUpdate by viewModel.hasUpdate.collectAsStateWithLifecycle()
    val openProfile = LocalOpenProfile.current

    Box(modifier = modifier) {
        Avatar(
            photoPath = photoPath,
            photoVersion = photoVersion,
            size = size,
            robot = AvatarRobot.fromId(robot),
            onClick = openProfile,
            clickLabel = stringResource(DsR.string.action_open_profile),
            clickable = true,
        )
        if (hasUpdate) {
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
}
