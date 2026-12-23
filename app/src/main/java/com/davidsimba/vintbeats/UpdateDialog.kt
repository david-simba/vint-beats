package com.davidsimba.vintbeats

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.davidsimba.vintbeats.core.designsystem.R as DsR
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.davidsimba.vintbeats.core.data.update.DownloadState
import com.davidsimba.vintbeats.core.data.update.UpdateState

private val SheetShape = RoundedCornerShape(Radius.xxl)

/** Colibrí DJ de 120dp que sube 6dp en 3 s y vuelve; quieto si el sistema pide reducir el movimiento. */
@Composable
private fun FloatingHummingbird() {
    val context = LocalContext.current
    val reduceMotion = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    val offset = if (reduceMotion) 0f else {
        val t = rememberInfiniteTransition(label = "hummingbird")
        t.animateFloat(
            initialValue = 0f,
            targetValue = -6f,
            animationSpec = infiniteRepeatable(tween(3000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "hummingbird_offset",
        ).value
    }
    Image(
        painter = painterResource(DsR.drawable.dj_colibri_activo),
        contentDescription = null,
        modifier = Modifier.size(120.dp).offset(y = offset.dp),
    )
}

/**
 * Aviso de nueva versión como hoja inferior flotante (12dp de margen). Con `force` no se puede descartar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateDialog(
    update: UpdateState.Available,
    download: DownloadState,
    onDownload: () -> Unit,
    onDismiss: () -> Unit,
) {
    val glowColor = VintTheme.colors.accent.copy(alpha = 0.28f)
    val uriHandler = LocalUriHandler.current
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { !update.force || it != SheetValue.Hidden },
    )
    ModalBottomSheet(
        onDismissRequest = { if (!update.force) onDismiss() },
        sheetState = sheetState,
        containerColor = Color.Transparent,
        scrimColor = Color.Black.copy(alpha = 0.6f),
        shape = SheetShape,
        dragHandle = null,
        contentWindowInsets = { androidx.compose.foundation.layout.WindowInsets(0) },
    ) {
        Box(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(start = Spacing.md, end = Spacing.md, bottom = Spacing.md)
                .clip(SheetShape)
                .background(VintTheme.colors.surface)
                .border(1.dp, VintTheme.colors.muted.copy(alpha = 0.2f), SheetShape)
                .drawBehind {
                    // Brillo radial suave del acento detrás de la parte superior.
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(glowColor, Color.Transparent),
                            center = Offset(size.width / 2f, 0f),
                            radius = size.width * 0.7f,
                        ),
                    )
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Spacing.xxl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .padding(top = Spacing.md, bottom = Spacing.lg)
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(VintTheme.colors.muted.copy(alpha = 0.4f)),
                )
                FloatingHummingbird()
                Spacer(Modifier.height(Spacing.md))
                Text(
                    text = stringResource(R.string.update_dialog_label, update.version),
                    color = VintTheme.colors.accent,
                    fontSize = TextSize.xs,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(VintTheme.colors.accent.copy(alpha = 0.14f))
                        .padding(horizontal = Spacing.md, vertical = Spacing.xs),
                )
                Spacer(Modifier.height(Spacing.md))
                Text(
                    text = stringResource(R.string.update_dialog_title),
                    color = VintTheme.colors.ink,
                    fontSize = TextSize.xxl,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    text = stringResource(R.string.update_dialog_body),
                    color = VintTheme.colors.muted,
                    fontSize = TextSize.md,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(Spacing.xxl))
                UpdateActions(
                    download = download,
                    force = update.force,
                    // Solo los enlaces directos a un APK se bajan dentro de la app.
                    onDownload = {
                        if (update.url.startsWith("https://") && update.url.substringBefore('?').endsWith(".apk")) {
                            onDownload()
                        } else {
                            uriHandler.openUri(update.url)
                        }
                    },
                    onOpenBrowser = { uriHandler.openUri(update.url) },
                    onLater = onDismiss,
                )
                Spacer(Modifier.height(Spacing.md))
            }
        }
    }
}
