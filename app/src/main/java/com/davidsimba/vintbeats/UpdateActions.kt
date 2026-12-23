package com.davidsimba.vintbeats

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.davidsimba.vintbeats.core.data.update.DownloadState

/** Parte baja de la hoja: botones, progreso, instalar o error según [download]. */
@Composable
fun UpdateActions(
    download: DownloadState,
    force: Boolean,
    onDownload: () -> Unit,
    onOpenBrowser: () -> Unit,
    onLater: () -> Unit,
) {
    val context = LocalContext.current
    when (download) {
        DownloadState.Idle -> {
            PrimaryButton(stringResource(R.string.update_dialog_confirm), onDownload)
            if (!force) SecondaryButton(stringResource(R.string.update_dialog_later), onLater)
        }
        is DownloadState.Downloading -> DownloadProgress(download)
        is DownloadState.Ready -> {
            // Se vuelve a mirar al regresar de Ajustes.
            var canInstall by remember { mutableStateOf(ApkInstaller.canInstall(context)) }
            LifecycleResumeEffect(Unit) {
                canInstall = ApkInstaller.canInstall(context)
                onPauseOrDispose { }
            }
            if (!canInstall) Hint(stringResource(R.string.update_permission_hint))
            PrimaryButton(
                stringResource(if (canInstall) R.string.update_install else R.string.update_allow),
            ) { ApkInstaller.install(context, download.file) }
            if (!force) SecondaryButton(stringResource(R.string.update_dialog_later), onLater)
        }
        DownloadState.Failed -> {
            Hint(stringResource(R.string.update_failed))
            PrimaryButton(stringResource(R.string.update_retry), onDownload)
            SecondaryButton(stringResource(R.string.update_open_browser), onOpenBrowser)
            if (!force) SecondaryButton(stringResource(R.string.update_dialog_later), onLater)
        }
    }
}

@Composable
private fun DownloadProgress(download: DownloadState.Downloading) {
    val fraction = if (download.total > 0) download.bytes.toFloat() / download.total else 0f
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.update_downloading), color = VintTheme.colors.muted, fontSize = TextSize.md)
            val mb = download.bytes / 1_048_576f
            Text(
                text = if (download.total > 0) {
                    stringResource(
                        R.string.update_progress,
                        (fraction * 100).toInt(), mb, download.total / 1_048_576f,
                    )
                } else {
                    stringResource(R.string.update_progress_unknown, mb)
                },
                color = VintTheme.colors.muted,
                fontSize = TextSize.md,
            )
        }
        Box(
            Modifier
                .padding(top = Spacing.sm)
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(VintTheme.colors.muted.copy(alpha = 0.2f)),
        ) {
            Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().clip(CircleShape).background(VintTheme.colors.accent))
        }
        Spacer(Modifier.height(Spacing.md))
        Hint(stringResource(R.string.update_keep_listening))
    }
}

@Composable
private fun Hint(text: String) {
    Text(
        text = text,
        color = VintTheme.colors.muted.copy(alpha = 0.8f),
        fontSize = TextSize.sm,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.md),
    )
}

@Composable
private fun PrimaryButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(CircleShape)
            .background(VintTheme.colors.accent)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.lg, vertical = Spacing.md),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = VintTheme.colors.onAccent, fontSize = TextSize.lg, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SecondaryButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = VintTheme.colors.muted, fontSize = TextSize.lg, fontWeight = FontWeight.Medium)
    }
}
