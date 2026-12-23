package com.davidsimba.vintbeats.feature.profile.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import androidx.compose.runtime.ReadOnlyComposable
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CardColor: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.surface
private val Secondary: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.muted
private val Tertiary: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.mutedDeep
private val Primary: Color
    @Composable @ReadOnlyComposable get() = VintTheme.colors.ink

/** Título de sección en mayúsculas ("AJUSTES", "ACERCA DE"). */
@Composable
fun ProfileSectionTitle(title: String) {
    Text(
        text = title.uppercase(),
        color = Secondary,
        fontSize = TextSize.sm,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = Spacing.xs, bottom = Spacing.sm),
    )
}

/** Tarjeta con filas separadas por una línea de 1dp. */
@Composable
fun ProfileCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .background(CardColor),
        content = content,
    )
}

@Composable
fun ProfileRowDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(VintTheme.colors.raised))
}

/** Botón "Editar perfil": pastilla de 32dp con borde y área táctil de 44dp. */
@Composable
fun ProfileEditPill(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .height(44.dp)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier
                .height(32.dp)
                .clip(CircleShape)
                .border(BorderStroke(1.dp, VintTheme.colors.outline), CircleShape)
                .padding(horizontal = Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(Spacing.sm))
            Text(text = text, color = Primary, fontSize = TextSize.sm, fontWeight = FontWeight.Bold)
        }
    }
}

/** Tarjeta destacada "Apoya al creador"; toda ella es un solo elemento táctil. */
@Composable
fun ProfileSupportCard(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.lg))
            .background(CardColor)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.lg, vertical = Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(VintTheme.colors.accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = null,
                tint = VintTheme.colors.accent,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(Spacing.lg))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Primary, fontSize = TextSize.lg, fontWeight = FontWeight.ExtraBold)
            Text(text = subtitle, color = Secondary, fontSize = TextSize.md)
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Tertiary,
            modifier = Modifier.size(18.dp),
        )
    }
}

/** Fila de ajuste con interruptor; tocar cualquier parte de la fila lo cambia. */
@Composable
fun ProfileToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(horizontal = Spacing.lg, vertical = Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(Radius.md))
                .background(VintTheme.colors.raised),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.width(Spacing.lg))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Primary, fontSize = TextSize.lg, fontWeight = FontWeight.Bold)
            Text(text = subtitle, color = Secondary, fontSize = TextSize.sm)
        }
        Spacer(Modifier.width(Spacing.md))
        ProfileSwitch(checked)
    }
}

/** Fila de navegación con ícono en cuadrado de 36dp, título, subtítulo y chevron. */
@Composable
fun ProfileIconNavRow(
    iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.lg, vertical = Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(Radius.md))
                .background(VintTheme.colors.raised),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.width(Spacing.lg))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Primary, fontSize = TextSize.lg, fontWeight = FontWeight.Bold)
            Text(text = subtitle, color = Secondary, fontSize = TextSize.sm)
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Tertiary,
            modifier = Modifier.size(18.dp),
        )
    }
}

/** Igual que la fila con ícono de recurso, pero con un [ImageVector] de Material. */
@Composable
fun ProfileIconNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    badge: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.lg, vertical = Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(Radius.md))
                .background(VintTheme.colors.raised),
            contentAlignment = Alignment.Center,
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Primary, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(Spacing.lg))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = Primary, fontSize = TextSize.lg, fontWeight = FontWeight.Bold)
            Text(text = subtitle, color = Secondary, fontSize = TextSize.sm)
        }
        if (badge != null) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(VintTheme.colors.accent.copy(alpha = 0.16f))
                    .padding(horizontal = Spacing.md, vertical = Spacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(VintTheme.colors.accent))
                Spacer(Modifier.width(Spacing.sm))
                Text(text = badge, color = VintTheme.colors.accent, fontSize = TextSize.sm, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(Spacing.sm))
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Tertiary,
            modifier = Modifier.size(18.dp),
        )
    }
}

/** Interruptor de 52x32dp: solo dibuja el estado, el toque lo gestiona la fila. */
@Composable
private fun ProfileSwitch(checked: Boolean) {
    val track by animateColorAsState(
        if (checked) VintTheme.colors.accent else VintTheme.colors.outline,
        tween(200),
        label = "switch_track",
    )
    val thumb by animateColorAsState(
        if (checked) VintTheme.colors.onAccent else Secondary,
        tween(200),
        label = "switch_thumb",
    )
    val thumbX by animateDpAsState(if (checked) 24.dp else 4.dp, tween(200), label = "switch_x")
    Box(
        modifier = Modifier
            .size(width = 52.dp, height = 32.dp)
            .clip(CircleShape)
            .background(track),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbX)
                .size(24.dp)
                .clip(CircleShape)
                .background(thumb),
        )
    }
}

/** Fila de navegación de al menos 56dp, con valor opcional (p. ej. la versión) y chevron. */
@Composable
fun ProfileNavRow(title: String, trailingText: String? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = Primary,
            fontSize = TextSize.lg,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        if (!trailingText.isNullOrBlank()) {
            Text(text = trailingText, color = Tertiary, fontSize = TextSize.md)
            Spacer(Modifier.width(Spacing.sm))
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Tertiary,
            modifier = Modifier.size(18.dp),
        )
    }
}
