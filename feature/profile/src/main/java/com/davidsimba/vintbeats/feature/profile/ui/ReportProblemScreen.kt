package com.davidsimba.vintbeats.feature.profile.ui

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidsimba.vintbeats.feature.profile.R
import com.davidsimba.vintbeats.feature.profile.ui.components.PageBg
import com.davidsimba.vintbeats.feature.profile.ui.components.PageCard
import com.davidsimba.vintbeats.feature.profile.ui.components.PageDim
import com.davidsimba.vintbeats.feature.profile.ui.components.PageLine
import com.davidsimba.vintbeats.feature.profile.ui.components.PageMuted
import com.davidsimba.vintbeats.feature.profile.ui.components.PageText
import com.davidsimba.vintbeats.feature.profile.ui.components.ProfilePage
import com.davidsimba.vintbeats.feature.profile.ui.components.ProfilePrimaryButton
import com.davidsimba.vintbeats.feature.profile.ui.components.VINT_EMAIL

@Composable
fun ReportProblemScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val versionName = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull()
            .orEmpty()
    }
    val categories = listOf(
        stringResource(R.string.report_cat_playback),
        stringResource(R.string.report_cat_downloads),
        stringResource(R.string.report_cat_dj),
        stringResource(R.string.report_cat_import),
        stringResource(R.string.report_cat_other),
    )
    var category by rememberSaveable { mutableIntStateOf(0) }
    var text by rememberSaveable { mutableStateOf("") }
    var noEmailApp by remember { mutableStateOf(false) }

    val subject = stringResource(R.string.report_subject)
    val bodyTemplate = stringResource(
        R.string.report_body_template,
        categories[category],
        text.trim(),
        versionName,
        Build.VERSION.RELEASE,
        "${Build.MANUFACTURER} ${Build.MODEL}",
    )

    ProfilePage(title = stringResource(R.string.about_report_title), onBack = onBack) {
        Text(
            text = stringResource(R.string.report_body),
            color = PageMuted,
            fontSize = TextSize.md,
            lineHeight = 21.sp,
        )

        Spacer(Modifier.height(Spacing.xxl))
        Text(
            text = stringResource(R.string.report_category_label).uppercase(),
            color = PageMuted,
            fontSize = TextSize.sm,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = Spacing.xs, bottom = Spacing.sm),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            categories.forEachIndexed { index, label ->
                val selected = index == category
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(CircleShape)
                        .background(if (selected) PageText else PageCard)
                        .border(1.dp, if (selected) PageText else PageLine, CircleShape)
                        .selectable(selected = selected, role = Role.RadioButton) { category = index }
                        .padding(horizontal = Spacing.xl),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = if (selected) PageBg else PageText,
                        fontSize = TextSize.md,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        Spacer(Modifier.height(Spacing.xl))
        BasicTextField(
            value = text,
            onValueChange = { text = it },
            textStyle = TextStyle(color = PageText, fontSize = TextSize.lg, lineHeight = 22.sp),
            cursorBrush = SolidColor(PageText),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 160.dp)
                        .clip(RoundedCornerShape(Radius.lg))
                        .background(PageCard)
                        .border(1.5.dp, if (text.isNotBlank()) PageText else Color.Transparent, RoundedCornerShape(Radius.lg))
                        .padding(Spacing.lg),
                ) {
                    if (text.isEmpty()) {
                        Text(text = stringResource(R.string.report_hint), color = PageDim, fontSize = TextSize.lg)
                    }
                    inner()
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(Spacing.lg))
        Row(verticalAlignment = Alignment.Top) {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = PageDim, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(Spacing.md))
            Text(
                text = stringResource(R.string.report_info),
                color = PageDim,
                fontSize = TextSize.sm,
                lineHeight = 18.sp,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(Spacing.xxl))
        ProfilePrimaryButton(
            text = stringResource(R.string.report_send),
            enabled = text.isNotBlank(),
            onClick = {
                val send = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:")
                    putExtra(Intent.EXTRA_EMAIL, arrayOf(VINT_EMAIL))
                    putExtra(Intent.EXTRA_SUBJECT, subject)
                    putExtra(Intent.EXTRA_TEXT, bodyTemplate)
                }
                try {
                    context.startActivity(send)
                    noEmailApp = false
                } catch (_: ActivityNotFoundException) {
                    noEmailApp = true
                }
            },
        )
        if (noEmailApp) {
            Text(
                text = stringResource(R.string.report_no_email, VINT_EMAIL),
                color = PageMuted,
                fontSize = TextSize.sm,
                modifier = Modifier.padding(top = Spacing.md),
            )
        }
    }
}
