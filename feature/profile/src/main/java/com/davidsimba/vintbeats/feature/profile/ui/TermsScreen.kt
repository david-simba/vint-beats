package com.davidsimba.vintbeats.feature.profile.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.davidsimba.vintbeats.feature.profile.R
import com.davidsimba.vintbeats.feature.profile.ui.components.LegalPage

@Composable
fun TermsScreen(onBack: () -> Unit) {
    LegalPage(
        title = stringResource(R.string.terms_title),
        lastUpdated = stringResource(R.string.terms_last_updated),
        sections = listOf(
            stringResource(R.string.terms_acceptance_title) to stringResource(R.string.terms_acceptance_body),
            stringResource(R.string.terms_service_title) to stringResource(R.string.terms_service_body),
            stringResource(R.string.terms_content_title) to stringResource(R.string.terms_content_body),
            stringResource(R.string.terms_data_title) to stringResource(R.string.terms_data_body),
            stringResource(R.string.terms_liability_title) to stringResource(R.string.terms_liability_body),
            stringResource(R.string.terms_changes_title) to stringResource(R.string.terms_changes_body),
            stringResource(R.string.terms_contact_title) to stringResource(R.string.terms_contact_body),
        ),
        onBack = onBack,
    )
}
