package com.davidsimba.vintbeats.feature.profile.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidsimba.vintbeats.core.data.preferences.OnboardingPreferences
import com.davidsimba.vintbeats.core.designsystem.components.avatar.AvatarRobot
import com.davidsimba.vintbeats.core.data.update.AppUpdateRepository
import com.davidsimba.vintbeats.core.data.update.UpdateState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val prefs: OnboardingPreferences,
    private val updates: AppUpdateRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    val update: StateFlow<UpdateState> = updates.state

    init { checkForUpdate() }

    /** Consulta al backend si hay una versión más nueva que la instalada. */
    fun checkForUpdate() {
        viewModelScope.launch { updates.check() }
    }

    fun showUpdate() = updates.showSheet()

    val name: StateFlow<String> = prefs.userName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val photoPath: StateFlow<String?> = prefs.photoUri
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val avatarRobot: StateFlow<String> = prefs.avatarRobot
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "bip")

    val photoVersion: StateFlow<Long> = prefs.photoVersion
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val autoDownloadFavorites: StateFlow<Boolean> = prefs.autoDownloadFavorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val styleId: StateFlow<String> = prefs.styleId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "vint")

    fun setStyle(id: String) {
        viewModelScope.launch { prefs.setStyleId(id) }
    }

    val analyticsEnabled: StateFlow<Boolean> = prefs.analyticsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setAnalyticsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setAnalyticsEnabled(enabled) }
    }

    val coverAsBackground: StateFlow<Boolean> = prefs.coverAsBackground
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setCoverAsBackground(enabled: Boolean) {
        viewModelScope.launch { prefs.setCoverAsBackground(enabled) }
    }

    fun setAutoDownloadFavorites(enabled: Boolean) {
        viewModelScope.launch { prefs.setAutoDownloadFavorites(enabled) }
    }

    /**
     * Cambios de avatar sin confirmar. Se guardan de verdad solo con [saveProfile];
     * si el usuario sale sin guardar, se descartan.
     */
    data class AvatarDraft(
        /** Foto recortada en un archivo temporal (aún no es la foto del perfil). */
        val photoPath: String? = null,
        val photoVersion: Long = 0L,
        /** Robot elegido; al elegirlo se descarta la foto. */
        val robot: AvatarRobot? = null,
    ) {
        val isEmpty get() = photoPath == null && robot == null
    }

    private val _avatarDraft = MutableStateFlow(AvatarDraft())
    val avatarDraft: StateFlow<AvatarDraft> = _avatarDraft.asStateFlow()

    private fun draftFile(name: String) = File(context.cacheDir, name)

    private fun deleteDraftPhoto() {
        _avatarDraft.value.photoPath?.let { File(it).delete() }
    }

    /** Elegir un robot lo deja como avatar en borrador y descarta la foto en borrador. */
    fun stageRobot(robot: AvatarRobot) {
        deleteDraftPhoto()
        _avatarDraft.value = AvatarDraft(robot = robot)
    }

    /** Copia la foto recortada a un archivo temporal; no toca la foto guardada del perfil. */
    fun stagePhoto(uri: Uri) {
        viewModelScope.launch {
            val version = System.currentTimeMillis()
            val path = withContext(Dispatchers.IO) {
                runCatching {
                    val file = draftFile("profile_photo_draft_$version.jpg")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        file.outputStream().use { input.copyTo(it) }
                    }
                    file.absolutePath
                }.getOrNull()
            }
            if (path != null) {
                deleteDraftPhoto()
                _avatarDraft.value = AvatarDraft(photoPath = path, photoVersion = version)
            }
        }
    }

    /** Guarda el nombre y el avatar en borrador, y avisa cuando todo quedó persistido. */
    fun saveProfile(name: String, onSaved: () -> Unit) {
        val draft = _avatarDraft.value
        viewModelScope.launch {
            prefs.setName(name.trim())
            when {
                draft.photoPath != null -> {
                    val saved = withContext(Dispatchers.IO) {
                        runCatching {
                            val file = File(context.filesDir, "profile_photo.jpg")
                            File(draft.photoPath).copyTo(file, overwrite = true)
                            File(draft.photoPath).delete()
                            file.absolutePath
                        }.getOrNull()
                    }
                    saved?.let { prefs.setPhotoUri(it) }
                }
                draft.robot != null -> {
                    prefs.setAvatarRobot(draft.robot.id)
                    prefs.setPhotoUri(null)
                }
            }
            _avatarDraft.value = AvatarDraft()
            onSaved()
        }
    }

    override fun onCleared() {
        // Salir sin guardar descarta la foto temporal.
        deleteDraftPhoto()
        super.onCleared()
    }
}
