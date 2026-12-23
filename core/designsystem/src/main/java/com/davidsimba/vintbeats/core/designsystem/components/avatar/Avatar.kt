package com.davidsimba.vintbeats.core.designsystem.components.avatar

import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.io.File

/**
 * Avatar circular: la foto si existe o, si no, el [robot] elegido sobre su color de fondo.
 * Con [showCameraBadge] todo el avatar es un botón (con descripción [clickLabel]) y lleva la insignia de cámara.
 */
@Composable
fun Avatar(
    photoPath: String?,
    photoVersion: Long,
    size: Dp = 100.dp,
    robot: AvatarRobot = AvatarRobot.Default,
    showCameraBadge: Boolean = false,
    clickable: Boolean = showCameraBadge,
    clickLabel: String = "",
    onClick: () -> Unit = {},
) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .size(size)
            .then(
                if (clickable) {
                    // Sin recorte ni ripple rectangular: la insignia sobresale del círculo.
                    Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClick = onClick,
                        )
                        .semantics { contentDescription = clickLabel }
                } else Modifier
            ),
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(CircleShape)
                .background(if (photoPath != null) VintTheme.colors.mutedDeep else robot.background),
            contentAlignment = Alignment.Center,
        ) {
            if (photoPath != null) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(File(photoPath))
                        .memoryCacheKey("profile_photo_$photoVersion")
                        .diskCacheKey("profile_photo_$photoVersion")
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
            } else {
                Image(
                    painter = painterResource(robot.drawable),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
            }
        }
        if (showCameraBadge) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .align(Alignment.BottomEnd)
                    .background(VintTheme.colors.page, CircleShape)
                    .padding(Spacing.xs)
                    .clip(CircleShape)
                    .background(VintTheme.colors.ink),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = null,
                    tint = VintTheme.colors.page,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
