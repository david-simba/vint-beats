package com.davidsimba.vintbeats.core.designsystem.components.avatar

import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.composed
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/** Anillo de selección: 3dp en acento, separado 3dp del círculo (se dibuja hacia fuera). */
fun Modifier.selectionRing(selected: Boolean): Modifier = composed {
    val color = VintTheme.colors.accent
    drawBehind {
        if (selected) {
            drawCircle(
                color = color,
                radius = size.minDimension / 2 + 4.5.dp.toPx(),
                style = Stroke(width = 3.dp.toPx()),
            )
        }
    }
}

/** Opción redonda de 60dp para elegir un robot como avatar. Para usar dentro de un `selectableGroup`. */
@Composable
fun AvatarRobotOption(
    robot: AvatarRobot,
    selected: Boolean,
    description: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(60.dp)
            .selectionRing(selected)
            .clip(CircleShape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = description },
    ) {
        Avatar(photoPath = null, photoVersion = 0L, robot = robot, size = 60.dp)
    }
}
