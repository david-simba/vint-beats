package com.davidsimba.vintbeats.feature.onboarding.ui

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import android.content.Intent
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidsimba.vintbeats.feature.onboarding.R
import com.davidsimba.vintbeats.core.designsystem.R as DsR

private const val LANDING_URL = "https://vint-music.vercel.app/app"
private const val KOFI_URL = "https://ko-fi.com/davidsimbaec"
private const val GITHUB_URL = "https://github.com/david-simba/vint-beats"

/** Encabezado de los pasos 3-5: botón volver de 44dp y la barra de progreso. */
@Composable
private fun StepHeader(filled: Int, onBack: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(start = Spacing.sm, end = Spacing.xl, top = Spacing.sm),
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.onboarding_back),
                tint = White,
            )
        }
        ProgressBar(filled = filled, modifier = Modifier.weight(1f).padding(start = Spacing.xs))
    }
}

/** Estructura común: encabezado fijo, contenido con scroll y botones fijos abajo (nunca se tapan). */
@Composable
private fun StepScaffold(
    filled: Int,
    onBack: () -> Unit,
    bottom: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .statusBarsPadding(),
    ) {
        StepHeader(filled = filled, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.xxl),
            content = content,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.xxl)
                .padding(top = Spacing.md, bottom = Spacing.xl)
                .navigationBarsPadding(),
            content = bottom,
        )
    }
}

@Composable
private fun StepTitle(title: String, body: String) {
    Text(
        text = title,
        color = White,
        fontSize = TextSize.xxxl,
        lineHeight = 34.sp,
        fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.fillMaxWidth().padding(top = Spacing.xl),
    )
    Text(
        text = body,
        color = Muted,
        fontSize = TextSize.lg,
        lineHeight = 21.sp,
        modifier = Modifier.fillMaxWidth().padding(top = Spacing.sm),
    )
}

// ───────────────────────── Paso 3: Para ti cada 24 horas ─────────────────────────

@Composable
fun ForYouStep(artistNames: List<String>, onBack: () -> Unit, onNext: () -> Unit) {
    val tiles = listOf(
        VintTheme.colors.accent.copy(alpha = 0.55f),
        VintTheme.colors.accent.copy(alpha = 0.30f),
        Dim,
        Track,
    )
    // Solo ilustrativo: con menos de 4 artistas se repiten.
    val names = if (artistNames.isEmpty()) emptyList() else List(4) { artistNames[it % artistNames.size] }

    StepScaffold(
        filled = 3,
        onBack = onBack,
        bottom = { PrimaryButton(text = stringResource(R.string.onboarding_continue), enabled = true, onClick = onNext) },
    ) {
        StepTitle(
            title = stringResource(R.string.onboarding_foryou_title),
            body = stringResource(R.string.onboarding_foryou_body),
        )
        Spacer(Modifier.height(Spacing.xxl))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.xl))
                .background(Field)
                .border(1.dp, Track, RoundedCornerShape(Radius.xl))
                .padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.onboarding_foryou_card_title),
                    color = White,
                    fontSize = TextSize.xl,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.weight(1f),
                )
                RefreshPill()
            }
            names.forEachIndexed { index, name ->
                ForYouRow(tile = tiles[index], artist = name)
            }
        }
        Spacer(Modifier.height(Spacing.xl))
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = VintTheme.colors.accent,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(Spacing.md))
            Text(
                text = stringResource(R.string.onboarding_foryou_footer),
                color = Muted,
                fontSize = TextSize.md,
                lineHeight = 19.sp,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(Spacing.lg))
    }
}

/** Pastilla "Nuevo en 24 h" con un ícono de refrescar que gira despacio (3 s por vuelta). */
@Composable
private fun RefreshPill() {
    val reduceMotion = rememberReduceMotion()
    val angle by rememberInfiniteTransition(label = "refresh").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing)),
        label = "refresh_angle",
    )
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(VintTheme.colors.accent.copy(alpha = 0.15f))
            .padding(horizontal = Spacing.md, vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = null,
            tint = VintTheme.colors.accent,
            modifier = Modifier
                .size(14.dp)
                .graphicsLayer { rotationZ = if (reduceMotion) 0f else angle },
        )
        Spacer(Modifier.width(Spacing.sm))
        Text(
            text = stringResource(R.string.onboarding_foryou_pill),
            color = VintTheme.colors.accent,
            fontSize = TextSize.sm,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ForYouRow(tile: Color, artist: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(44.dp).clip(RoundedCornerShape(Radius.sm)).background(tile))
        Column(modifier = Modifier.weight(1f).padding(horizontal = Spacing.md)) {
            Box(Modifier.fillMaxWidth(0.6f).height(10.dp).clip(CircleShape).background(Track))
            Text(
                text = stringResource(R.string.onboarding_foryou_because, artist),
                color = Muted,
                fontSize = TextSize.sm,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = Spacing.sm),
            )
        }
        Text(
            text = stringResource(R.string.onboarding_foryou_new),
            color = VintTheme.colors.accent,
            fontSize = TextSize.xs,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

// ───────────────────────── Paso 4: Importa tus playlists ─────────────────────────

@Composable
fun ImportStep(onBack: () -> Unit, onNext: () -> Unit) {
    StepScaffold(
        filled = 4,
        onBack = onBack,
        bottom = { PrimaryButton(text = stringResource(R.string.onboarding_continue), enabled = true, onClick = onNext) },
    ) {
        StepTitle(
            title = stringResource(R.string.onboarding_import_title),
            body = stringResource(R.string.onboarding_import_body),
        )
        Spacer(Modifier.height(Spacing.xxl))
        ProfilePreviewCard()
        Spacer(Modifier.height(Spacing.lg))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            SourceCard(
                label = stringResource(R.string.onboarding_import_spotify),
                painter = painterResource(R.drawable.ic_onboarding_import),
                modifier = Modifier.weight(1f),
            )
            SourceCard(
                label = stringResource(R.string.onboarding_import_youtube),
                icon = Icons.Rounded.PlayArrow,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(Spacing.xl))
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Rounded.Link,
                contentDescription = null,
                tint = Muted,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(Spacing.md))
            Text(
                text = stringResource(R.string.onboarding_import_note),
                color = Muted,
                fontSize = TextSize.md,
                lineHeight = 19.sp,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(Spacing.lg))
    }
}

/** Imitación decorativa del Perfil: avatar gris, la sección "Tu música" y la fila de importar resaltada. No es interactiva. */
@Composable
private fun ProfilePreviewCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radius.xl))
            .background(Field)
            .border(1.dp, Track, RoundedCornerShape(Radius.xl))
            .padding(Spacing.lg),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(Track))
            Spacer(Modifier.width(Spacing.md))
            Box(Modifier.fillMaxWidth(0.4f).height(12.dp).clip(CircleShape).background(Track))
        }
        Text(
            text = stringResource(R.string.onboarding_import_section),
            color = Dim,
            fontSize = TextSize.xs,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = Spacing.xl, bottom = Spacing.sm),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(Radius.lg))
                .border(1.5.dp, VintTheme.colors.accent, RoundedCornerShape(Radius.lg))
                .padding(horizontal = Spacing.md, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(36.dp).clip(CircleShape).background(Track),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_onboarding_import),
                    contentDescription = null,
                    tint = White,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = Spacing.md)) {
                Text(
                    text = stringResource(R.string.onboarding_import_row_title),
                    color = White,
                    fontSize = TextSize.lg,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.onboarding_import_row_subtitle),
                    color = Muted,
                    fontSize = TextSize.sm,
                )
            }
        }
    }
}

/** Tarjeta de origen con ícono genérico, sin logos de marca. */
@Composable
private fun SourceCard(
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    painter: Painter? = null,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(Radius.lg))
            .background(Field)
            .border(1.dp, Track, RoundedCornerShape(Radius.lg))
            .padding(vertical = Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(Track),
            contentAlignment = Alignment.Center,
        ) {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null, tint = White, modifier = Modifier.size(24.dp))
            } else if (painter != null) {
                Icon(painter = painter, contentDescription = null, tint = White, modifier = Modifier.size(24.dp))
            }
        }
        Text(
            text = label,
            color = White,
            fontSize = TextSize.md,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Spacing.md),
        )
    }
}

// ───────────────────────── Paso 5: Apoya y comparte ─────────────────────────

@Composable
fun SupportStep(
    onBack: () -> Unit,
    onFinish: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val shareText = stringResource(R.string.onboarding_share_text, LANDING_URL)
    val chooserTitle = stringResource(R.string.onboarding_share_chooser)

    StepScaffold(
        filled = 5,
        onBack = onBack,
        bottom = {
            PrimaryButton(text = stringResource(R.string.onboarding_start), enabled = true, onClick = onFinish)
            LegalNotice(onOpenTerms = onOpenTerms, onOpenPrivacy = onOpenPrivacy)
        },
    ) {
        FloatingHummingbird()
        Text(
            text = stringResource(R.string.onboarding_support_title),
            color = White,
            fontSize = TextSize.xxxl,
            lineHeight = 34.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = Spacing.xs),
        )
        Text(
            text = stringResource(R.string.onboarding_support_body),
            color = Muted,
            fontSize = TextSize.lg,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = Spacing.sm),
        )
        Spacer(Modifier.height(Spacing.xxl))
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            ActionRow(
                icon = Icons.Rounded.Share,
                title = stringResource(R.string.onboarding_share_title),
                subtitle = stringResource(R.string.onboarding_share_subtitle),
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(send, chooserTitle))
                },
            )
            ActionRow(
                icon = Icons.Rounded.Favorite,
                title = stringResource(R.string.onboarding_kofi_title),
                subtitle = stringResource(R.string.onboarding_kofi_subtitle),
                onClick = { uriHandler.openUri(KOFI_URL) },
            )
            ActionRow(
                icon = Icons.Rounded.Star,
                title = stringResource(R.string.onboarding_github_title),
                subtitle = stringResource(R.string.onboarding_github_subtitle),
                onClick = { uriHandler.openUri(GITHUB_URL) },
            )
        }
        Spacer(Modifier.height(Spacing.lg))
    }
}

/** Colibrí de 170dp con flotación suave (sube 8dp en 3 s) y un brillo radial en acento detrás. */
@Composable
private fun FloatingHummingbird() {
    val reduceMotion = rememberReduceMotion()
    val t by rememberInfiniteTransition(label = "float").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3000, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "float_t",
    )
    val rise = with(LocalDensity.current) { 8.dp.toPx() }
    Box(
        modifier = Modifier.fillMaxWidth().height(210.dp).padding(top = Spacing.sm),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .requiredSize(200.dp)
                .background(
                    Brush.radialGradient(listOf(VintTheme.colors.accent.copy(alpha = 0.22f), Color.Transparent)),
                    CircleShape,
                ),
        )
        Image(
            painter = painterResource(DsR.drawable.dj_colibri_activo),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(170.dp)
                .graphicsLayer { translationY = if (reduceMotion) 0f else -rise * t },
        )
    }
}

/** Fila tocable de 76dp: ícono en círculo, título, subtítulo y chevron. */
@Composable
private fun ActionRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(RoundedCornerShape(Radius.xl))
            .background(Field)
            .border(1.dp, Track, RoundedCornerShape(Radius.xl))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(VintTheme.colors.accent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = VintTheme.colors.accent, modifier = Modifier.size(22.dp))
        }
        Column(modifier = Modifier.weight(1f).padding(horizontal = Spacing.md)) {
            Text(
                text = title,
                color = White,
                fontSize = TextSize.lg,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                color = Muted,
                fontSize = TextSize.sm,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = Muted,
            modifier = Modifier.size(24.dp),
        )
    }
}

/** Aviso de aceptación en un solo párrafo, con los dos documentos como enlaces dentro del texto. */
@Composable
private fun LegalNotice(onOpenTerms: () -> Unit, onOpenPrivacy: () -> Unit) {
    val terms = stringResource(R.string.onboarding_terms_link)
    val privacy = stringResource(R.string.onboarding_privacy_link)
    val template = stringResource(R.string.onboarding_terms_notice, "\u0001", "\u0002")
    val linkStyle = TextLinkStyles(
        style = SpanStyle(color = Muted, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline),
    )
    val text = buildAnnotatedString {
        template.forEach { ch ->
            when (ch) {
                '\u0001' -> withLink(LinkAnnotation.Clickable("terms", linkStyle) { onOpenTerms() }) { append(terms) }
                '\u0002' -> withLink(LinkAnnotation.Clickable("privacy", linkStyle) { onOpenPrivacy() }) { append(privacy) }
                else -> append(ch)
            }
        }
    }
    Text(
        text = text,
        color = Dim,
        fontSize = TextSize.sm,
        lineHeight = 18.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(top = Spacing.sm),
    )
}
