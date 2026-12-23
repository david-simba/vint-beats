package com.davidsimba.vintbeats.feature.profile.ui.components

import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidsimba.vintbeats.feature.profile.R

internal val PageBg = Color(0xFF0E0E10)
internal val PageCard = Color(0xFF1C1C1F)
internal val PageText = Color(0xFFF4F4F5)
internal val PageMuted = Color(0xFFA1A1AA)
internal val PageDim = Color(0xFF71717A)
internal val PageLine = Color(0xFF27272A)

/** Enlace de descarga de Vint y correo de contacto, compartidos por las páginas de Acerca de. */
internal const val VINT_LINK = "https://vint-music.vercel.app/app"
internal const val VINT_EMAIL = "vintbeats.app@gmail.com"

/** Estructura de las páginas internas del Perfil: fondo oscuro, encabezado con volver y contenido con scroll. */
@Composable
fun ProfilePage(
    title: String,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBg)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 20.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.profile_back),
                    tint = PageText,
                    modifier = Modifier.size(24.dp),
                )
            }
            Text(
                text = title,
                color = PageText,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.xl)
                .padding(top = Spacing.lg, bottom = Spacing.xxxl)
                .navigationBarsPadding(),
            content = content,
        )
    }
}

/** Documento legal: fecha de actualización y secciones con título y texto. */
@Composable
fun LegalPage(
    title: String,
    lastUpdated: String,
    sections: List<Pair<String, String>>,
    onBack: () -> Unit,
) {
    ProfilePage(title = title, onBack = onBack) {
        Text(
            text = lastUpdated,
            color = PageDim,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 20.dp),
        )
        sections.forEach { (sectionTitle, body) ->
            Text(
                text = sectionTitle,
                color = PageText,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = body,
                color = PageMuted,
                fontSize = 14.sp,
                lineHeight = 21.sp,
            )
            Spacer(Modifier.height(22.dp))
        }
    }
}

/** Botón principal de ancho completo: blanco activo, gris desactivado. */
@Composable
fun ProfilePrimaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(CircleShape)
            .background(if (enabled) PageText else PageLine)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (enabled) PageBg else PageDim,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}
