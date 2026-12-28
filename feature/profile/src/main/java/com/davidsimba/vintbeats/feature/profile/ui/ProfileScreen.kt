package com.davidsimba.vintbeats.feature.profile.ui

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.davidsimba.vintbeats.core.data.update.UpdateState
import com.davidsimba.vintbeats.feature.profile.R
import com.davidsimba.vintbeats.core.designsystem.components.avatar.Avatar
import com.davidsimba.vintbeats.core.designsystem.components.avatar.AvatarRobot
import com.davidsimba.vintbeats.feature.profile.ui.components.ProfileCard
import com.davidsimba.vintbeats.feature.profile.ui.components.StylePicker
import com.davidsimba.vintbeats.core.designsystem.theme.VintStyles
import com.davidsimba.vintbeats.feature.profile.ui.components.ProfileEditPill
import com.davidsimba.vintbeats.feature.profile.ui.components.ProfileIconNavRow
import com.davidsimba.vintbeats.feature.profile.ui.components.ProfileRowDivider
import com.davidsimba.vintbeats.feature.profile.ui.components.ProfileSectionTitle
import com.davidsimba.vintbeats.feature.profile.ui.components.ProfileSupportCard
import com.davidsimba.vintbeats.feature.profile.ui.components.ProfileToggleRow

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onNavigateToEdit: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToTerms: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToShare: () -> Unit,
    onNavigateToReport: () -> Unit,
    onNavigateToImport: () -> Unit,
    onNavigateToStats: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val name by viewModel.name.collectAsStateWithLifecycle()
    val photoPath by viewModel.photoPath.collectAsStateWithLifecycle()
    val photoVersion by viewModel.photoVersion.collectAsStateWithLifecycle()
    val avatarRobot by viewModel.avatarRobot.collectAsStateWithLifecycle()
    val autoDownload by viewModel.autoDownloadFavorites.collectAsStateWithLifecycle()
    val coverAsBackground by viewModel.coverAsBackground.collectAsStateWithLifecycle()
    val analytics by viewModel.analyticsEnabled.collectAsStateWithLifecycle()
    val styleId by viewModel.styleId.collectAsStateWithLifecycle()
    val update by viewModel.update.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current
    val versionName = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull()
            .orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(VintTheme.colors.page)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.xl)
            .padding(bottom = 120.dp),
    ) {
        Row(
            modifier = Modifier.padding(top = Spacing.xs).offset(x = (-12).dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.profile_back),
                    tint = VintTheme.colors.ink,
                    modifier = Modifier.size(24.dp),
                )
            }
            Text(
                text = stringResource(R.string.profile_title),
                color = VintTheme.colors.ink,
                fontSize = TextSize.xxxl,
                fontWeight = FontWeight.ExtraBold,
            )
        }

        Spacer(Modifier.height(Spacing.xxl))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(
                photoPath = photoPath,
                photoVersion = photoVersion,
                size = 72.dp,
                robot = AvatarRobot.fromId(avatarRobot),
            )
            Spacer(Modifier.width(Spacing.lg))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    color = VintTheme.colors.ink,
                    fontSize = TextSize.xxl,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                ProfileEditPill(
                    text = stringResource(R.string.profile_edit_button),
                    onClick = onNavigateToEdit,
                )
            }
        }

        Spacer(Modifier.height(Spacing.xxl))

        ProfileSupportCard(
            title = stringResource(R.string.profile_support_creator),
            subtitle = stringResource(R.string.profile_support_creator_sub),
            onClick = { uriHandler.openUri("https://ko-fi.com/davidsimbaec") },
        )

        Spacer(Modifier.height(Spacing.xxl))

        ProfileSectionTitle(stringResource(R.string.profile_section_music))
        ProfileCard {
            ProfileIconNavRow(
                iconRes = R.drawable.ic_import_playlist,
                title = stringResource(R.string.profile_import_title),
                subtitle = stringResource(R.string.profile_import_subtitle),
                onClick = onNavigateToImport,
            )
            if (analytics) {
                ProfileRowDivider()
                ProfileIconNavRow(
                    icon = Icons.Rounded.BarChart,
                    title = stringResource(R.string.profile_stats_title),
                    subtitle = stringResource(R.string.profile_stats_subtitle),
                    onClick = onNavigateToStats,
                )
            }
        }

        Spacer(Modifier.height(Spacing.xxl))

        ProfileSectionTitle(stringResource(R.string.profile_section_settings))
        ProfileCard {
            ProfileToggleRow(
                icon = Icons.Rounded.Download,
                title = stringResource(R.string.profile_auto_download_title),
                subtitle = stringResource(R.string.profile_auto_download_subtitle),
                checked = autoDownload,
                onCheckedChange = viewModel::setAutoDownloadFavorites,
            )
            ProfileRowDivider()
            ProfileToggleRow(
                icon = Icons.Rounded.Image,
                title = stringResource(R.string.profile_cover_background_title),
                subtitle = stringResource(R.string.profile_cover_background_subtitle),
                checked = coverAsBackground,
                onCheckedChange = viewModel::setCoverAsBackground,
            )
            ProfileRowDivider()
            ProfileToggleRow(
                icon = Icons.Rounded.BarChart,
                title = stringResource(R.string.profile_analytics_title),
                subtitle = stringResource(R.string.profile_analytics_subtitle),
                checked = analytics,
                onCheckedChange = viewModel::setAnalyticsEnabled,
            )
        }

        Spacer(Modifier.height(Spacing.xxl))

        ProfileSectionTitle(stringResource(R.string.profile_style_section))
        ProfileCard {
            StylePicker(
                styles = VintStyles,
                selectedId = styleId,
                nameOf = { style ->
                    stringResource(
                        when (style.id) {
                            "futuristic" -> R.string.profile_style_futuristic
                            else -> R.string.profile_style_vint
                        },
                    )
                },
                onSelect = { viewModel.setStyle(it.id) },
            )
        }

        Spacer(Modifier.height(Spacing.xxl))

        ProfileSectionTitle(stringResource(R.string.about_section_support))
        ProfileCard {
            ProfileIconNavRow(
                icon = Icons.Rounded.SystemUpdate,
                title = stringResource(R.string.profile_updates_title),
                subtitle = when (val u = update) {
                    UpdateState.Checking -> stringResource(R.string.profile_updates_checking)
                    UpdateState.UpToDate -> stringResource(R.string.profile_updates_up_to_date)
                    UpdateState.Failed -> stringResource(R.string.profile_updates_failed)
                    is UpdateState.Available -> stringResource(R.string.profile_updates_available, u.version)
                },
                badge = if (update is UpdateState.Available) stringResource(R.string.profile_updates_badge) else null,
                onClick = {
                    when (update) {
                        is UpdateState.Available -> viewModel.showUpdate()
                        UpdateState.Checking -> Unit
                        else -> viewModel.checkForUpdate()
                    }
                },
            )
            ProfileRowDivider()
            ProfileIconNavRow(
                icon = Icons.Rounded.Share,
                title = stringResource(R.string.about_share_title),
                subtitle = stringResource(R.string.about_share_subtitle),
                onClick = onNavigateToShare,
            )
            ProfileRowDivider()
            ProfileIconNavRow(
                icon = Icons.Rounded.BugReport,
                title = stringResource(R.string.about_report_title),
                subtitle = stringResource(R.string.about_report_subtitle),
                onClick = onNavigateToReport,
            )
        }

        Spacer(Modifier.height(Spacing.xxl))

        ProfileSectionTitle(stringResource(R.string.profile_section_about))
        ProfileCard {
            ProfileIconNavRow(
                icon = Icons.Rounded.Info,
                title = stringResource(R.string.profile_about),
                subtitle = "${stringResource(R.string.about_version)} $versionName",
                onClick = onNavigateToAbout,
            )
            ProfileRowDivider()
            ProfileIconNavRow(
                icon = Icons.Rounded.PrivacyTip,
                title = stringResource(R.string.about_privacy_title),
                subtitle = stringResource(R.string.about_privacy_subtitle),
                onClick = onNavigateToPrivacy,
            )
            ProfileRowDivider()
            ProfileIconNavRow(
                icon = Icons.Rounded.Description,
                title = stringResource(R.string.profile_terms),
                subtitle = stringResource(R.string.about_terms_subtitle),
                onClick = onNavigateToTerms,
            )
            ProfileRowDivider()
            ProfileIconNavRow(
                icon = Icons.Rounded.Code,
                title = stringResource(R.string.profile_github_title),
                subtitle = stringResource(R.string.profile_github_subtitle),
                onClick = { uriHandler.openUri("https://github.com/david-simba/vint-beats") },
            )
        }

        Text(
            text = buildAnnotatedString {
                append(stringResource(R.string.profile_by_studio_prefix))
                withStyle(SpanStyle(color = VintTheme.colors.ink, fontWeight = FontWeight.Bold)) {
                    append(stringResource(R.string.profile_by_studio_name))
                }
                append(stringResource(R.string.profile_by_studio_suffix))
            },
            color = Color(0xFF8E8E93),
            fontSize = TextSize.md,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing.xxxl)
                .clip(RoundedCornerShape(Radius.sm))
                .clickable(role = Role.Button, onClickLabel = stringResource(R.string.profile_by_studio_open)) {
                    uriHandler.openUri(STUDIO_URL)
                }
                .padding(vertical = Spacing.sm),
        )
    }
}

private const val STUDIO_URL = "https://ds-studio-ec.vercel.app"
