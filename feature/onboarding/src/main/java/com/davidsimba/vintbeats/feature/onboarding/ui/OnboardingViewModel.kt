package com.davidsimba.vintbeats.feature.onboarding.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidsimba.vintbeats.core.designsystem.components.avatar.AvatarRobot
import com.davidsimba.vintbeats.core.model.Artist
import com.davidsimba.vintbeats.core.data.library.SavedArtistRepository
import com.davidsimba.vintbeats.core.data.preferences.OnboardingPreferences
import com.davidsimba.vintbeats.core.data.search.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

private const val NAME_MAX_LENGTH = 30

@OptIn(FlowPreview::class)
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val searchRepository: SearchRepository,
    private val artistRepository: SavedArtistRepository,
    private val onboardingPreferences: OnboardingPreferences,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _results = MutableStateFlow<List<Artist>>(emptyList())
    val results: StateFlow<List<Artist>> = _results.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    private val _step = MutableStateFlow(0)
    val step: StateFlow<Int> = _step.asStateFlow()

    private val _selected = MutableStateFlow<List<Artist>>(emptyList())
    val selected: StateFlow<List<Artist>> = _selected.asStateFlow()

    private val _photoPath = MutableStateFlow<String?>(null)
    val photoPath: StateFlow<String?> = _photoPath.asStateFlow()

    private val _robot = MutableStateFlow(AvatarRobot.Default)
    val robot: StateFlow<AvatarRobot> = _robot.asStateFlow()

    /** true si el avatar elegido es la foto propia; false si es un robot. */
    private val _usePhoto = MutableStateFlow(false)
    val usePhoto: StateFlow<Boolean> = _usePhoto.asStateFlow()

    init {
        _query
            .debounce(400)
            .distinctUntilChanged()
            .filter { it.length >= 2 }
            .onEach { search(it) }
            .launchIn(viewModelScope)
    }

    fun onNameChange(name: String) { _name.value = name.take(NAME_MAX_LENGTH) }

    fun selectRobot(robot: AvatarRobot) {
        _robot.value = robot
        _usePhoto.value = false
    }

    fun goToArtists() { if (_name.value.isNotBlank()) _step.value = 1 }
    fun goNext() { _step.value = (_step.value + 1).coerceAtMost(ONBOARDING_STEPS - 1) }
    fun goBack() { _step.value = (_step.value - 1).coerceAtLeast(0) }

    fun onQueryChange(query: String) {
        _query.value = query
        if (query.isEmpty()) _results.value = emptyList()
    }

    fun toggleArtist(artist: Artist) {
        _selected.value = _selected.value.toMutableList().apply {
            if (any { it.id == artist.id }) removeAll { it.id == artist.id }
            else add(artist)
        }
    }

    fun isSelected(artistId: String) = _selected.value.any { it.id == artistId }

    fun onPhotoSelected(uri: Uri) {
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(context.filesDir, "profile_photo.jpg")
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        file.outputStream().use { input.copyTo(it) }
                    }
                    file.absolutePath
                }.getOrNull()
            }
            _photoPath.value = path
            // Si falló la copia se mantiene el avatar anterior.
            if (path != null) _usePhoto.value = true
        }
    }

    fun complete(onDone: () -> Unit) {
        val artists = _selected.value
        if (artists.size < 3 || _name.value.isBlank()) return
        viewModelScope.launch {
            onboardingPreferences.setName(_name.value.trim())
            onboardingPreferences.setAvatarRobot(_robot.value.id)
            // Con foto se guarda la ruta; con robot se limpia, porque la foto tiene prioridad sobre el robot.
            onboardingPreferences.setPhotoUri(if (_usePhoto.value) _photoPath.value else null)
            artists.forEach { artistRepository.saveArtist(it.id, it.name, it.thumbnailUrl) }
            onboardingPreferences.setComplete(true)
            onDone()
        }
    }

    private fun search(query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            runCatching { searchRepository.searchArtists(query) }
                .onSuccess { _results.value = it }
                .onFailure { _results.value = emptyList() }
            _isLoading.value = false
        }
    }
}
