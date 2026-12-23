package com.davidsimba.vintbeats.feature.profile.ui

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davidsimba.vintbeats.feature.profile.R
import com.davidsimba.vintbeats.feature.profile.ui.components.PageCard
import com.davidsimba.vintbeats.feature.profile.ui.components.PageDim
import com.davidsimba.vintbeats.feature.profile.ui.components.PageLine
import com.davidsimba.vintbeats.feature.profile.ui.components.PageMuted
import com.davidsimba.vintbeats.feature.profile.ui.components.PageText
import com.davidsimba.vintbeats.feature.profile.ui.components.ProfilePage
import com.davidsimba.vintbeats.feature.profile.ui.components.ProfilePrimaryButton
import com.davidsimba.vintbeats.feature.profile.ui.components.VINT_LINK
import kotlinx.coroutines.delay

@Composable
fun ShareAppScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(2000)
            copied = false
        }
    }
    val message = stringResource(R.string.share_message, VINT_LINK)
    val chooserTitle = stringResource(R.string.share_chooser)
    val copyDescription = stringResource(R.string.share_copy)

    ProfilePage(title = stringResource(R.string.about_share_title), onBack = onBack) {
        LogoHero(size = 130.dp)
        Text(
            text = stringResource(R.string.share_heading),
            color = PageText,
            fontSize = TextSize.xxl,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(R.string.share_body),
            color = PageMuted,
            fontSize = TextSize.md,
            lineHeight = 21.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = Spacing.sm, start = Spacing.sm, end = Spacing.sm),
        )

        Spacer(Modifier.height(Spacing.xxxl))

        Text(
            text = stringResource(R.string.share_link_label).uppercase(),
            color = PageMuted,
            fontSize = TextSize.sm,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = Spacing.xs, bottom = Spacing.sm),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(Radius.lg))
                .background(PageCard)
                .border(1.dp, PageLine, RoundedCornerShape(Radius.lg))
                .padding(start = Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = VINT_LINK.removePrefix("https://"),
                color = PageText,
                fontSize = TextSize.md,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(role = Role.Button) {
                        clipboard.setText(AnnotatedString(VINT_LINK))
                        copied = true
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                    contentDescription = copyDescription,
                    tint = if (copied) VintTheme.colors.accent else PageMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Text(
            text = if (copied) stringResource(R.string.share_copied) else "",
            color = VintTheme.colors.accent,
            fontSize = TextSize.sm,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = Spacing.xs, top = Spacing.sm).height(16.dp),
        )

        Spacer(Modifier.height(Spacing.xl))

        ProfilePrimaryButton(
            text = stringResource(R.string.share_button),
            onClick = {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                }
                context.startActivity(Intent.createChooser(send, chooserTitle))
            },
        )
        Text(
            text = stringResource(R.string.share_footer),
            color = PageDim,
            fontSize = TextSize.sm,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = Spacing.lg),
        )
    }
}
