package com.davidsimba.vintbeats.core.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidsimba.vintbeats.core.data.preferences.OnboardingPreferences
import com.davidsimba.vintbeats.core.data.update.AppUpdateRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Datos del avatar de perfil que se muestra junto al título de las pestañas principales. */
@HiltViewModel
class ProfileAvatarViewModel @Inject constructor(
    preferences: OnboardingPreferences,
    appUpdates: AppUpdateRepository,
) : ViewModel() {
    val photoPath: StateFlow<String?> = preferences.photoUri
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val photoVersion: StateFlow<Long> = preferences.photoVersion
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)
    val avatarRobot: StateFlow<String> = preferences.avatarRobot
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "bip")
    val hasUpdate: StateFlow<Boolean> = appUpdates.hasUpdate
}
