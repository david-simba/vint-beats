package com.davidsimba.vintbeats.feature.profile.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.davidsimba.vintbeats.feature.profile.R
import com.davidsimba.vintbeats.feature.profile.ui.components.LegalPage

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    LegalPage(
        title = stringResource(R.string.privacy_title),
        lastUpdated = stringResource(R.string.privacy_last_updated),
        sections = listOf(
            stringResource(R.string.privacy_collect_title) to stringResource(R.string.privacy_collect_body),
            stringResource(R.string.privacy_device_title) to stringResource(R.string.privacy_device_body),
            stringResource(R.string.privacy_servers_title) to stringResource(R.string.privacy_servers_body),
            stringResource(R.string.privacy_third_title) to stringResource(R.string.privacy_third_body),
            stringResource(R.string.privacy_tracking_title) to stringResource(R.string.privacy_tracking_body),
            stringResource(R.string.privacy_permissions_title) to stringResource(R.string.privacy_permissions_body),
            stringResource(R.string.privacy_contact_title) to stringResource(R.string.privacy_contact_body),
        ),
        onBack = onBack,
    )
}
