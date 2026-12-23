package com.davidsimba.vintbeats.feature.profile.ui

import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidsimba.vintbeats.feature.profile.R
import com.davidsimba.vintbeats.feature.profile.ui.components.PageDim
import com.davidsimba.vintbeats.feature.profile.ui.components.PageMuted
import com.davidsimba.vintbeats.feature.profile.ui.components.PageText
import com.davidsimba.vintbeats.feature.profile.ui.components.ProfilePage
import com.davidsimba.vintbeats.core.designsystem.R as DsR

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val versionName = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull()
            .orEmpty()
    }

    ProfilePage(title = stringResource(R.string.profile_about), onBack = onBack) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LogoHero(size = 120.dp)
            Text(
                text = "Vint",
                color = PageText,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(top = Spacing.sm),
            )
            Text(
                text = "${stringResource(R.string.about_version)} $versionName",
                color = PageDim,
                fontSize = TextSize.md,
                modifier = Modifier.padding(top = 2.dp),
            )
            Text(
                text = stringResource(R.string.about_tagline),
                color = PageText,
                fontSize = TextSize.lg,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = Spacing.xl),
            )
            Text(
                text = stringResource(R.string.about_description),
                color = PageMuted,
                fontSize = TextSize.md,
                lineHeight = 21.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = Spacing.sm, start = Spacing.md, end = Spacing.md),
            )
        }

        Spacer(Modifier.height(Spacing.xxxl))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = stringResource(R.string.about_created_by), color = PageDim, fontSize = TextSize.sm)
            Text(text = stringResource(R.string.about_copyright), color = PageDim, fontSize = TextSize.sm)
        }
    }
}

/** Colibrí de Vint con un brillo radial suave en acento detrás. */
@Composable
internal fun LogoHero(size: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier.fillMaxWidth().height(size + 40.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .requiredSize(size + 80.dp)
                .background(
                    Brush.radialGradient(listOf(VintTheme.colors.accent.copy(alpha = 0.20f), Color.Transparent)),
                    CircleShape,
                ),
        )
        Image(
            painter = painterResource(DsR.drawable.dj_colibri_activo),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(size),
        )
    }
}
