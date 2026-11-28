package com.davidsimba.vintbeats.feature.library.ui.importer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.davidsimba.vintbeats.core.data.importer.ImportLinkValidator
import com.davidsimba.vintbeats.core.data.importer.ImportPreview
import com.davidsimba.vintbeats.core.data.importer.ImportItemState
import com.davidsimba.vintbeats.core.data.importer.ImportRepository
import com.davidsimba.vintbeats.core.data.importer.ImportResult
import com.davidsimba.vintbeats.core.data.importer.ImportSource
import com.davidsimba.vintbeats.core.data.importer.ImportTrackStatus
import com.davidsimba.vintbeats.core.data.importer.PlaylistImporter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class LinkError { InvalidLink, Unavailable }

data class ImportUiState(
    val link: String = "",
    val error: LinkError? = null,
    val isLoading: Boolean = false,
    val preview: ImportPreview? = null,
    val isImporting: Boolean = false,
    val progress: Int = 0,
    val items: List<ImportTrackStatus> = emptyList(),
    val importFailed: Boolean = false,
    val result: ImportResult? = null,
)

@HiltViewModel
class ImportViewModel @Inject constructor(
    private val repository: ImportRepository,
    private val importer: PlaylistImporter,
) : ViewModel() {

    private val _state = MutableStateFlow(ImportUiState())
    val state: StateFlow<ImportUiState> = _state.asStateFlow()

    fun onLinkChange(link: String) = _state.update { it.copy(link = link, error = null) }

    /** Cambiar de origen descarta el enlace escrito para el anterior. */
    fun onSourceChange() = _state.update { ImportUiState() }

    fun clearPreview() = _state.update { it.copy(preview = null, importFailed = false) }

    private var importJob: Job? = null

    /** Crea la playlist con la pantalla abierta; si el usuario sale, la importación se cancela. */
    fun startImport() {
        val preview = _state.value.preview ?: return
        if (importJob?.isActive == true) return
        _state.update { it.copy(isImporting = true, progress = 0, items = emptyList(), importFailed = false, result = null) }
        importJob = viewModelScope.launch {
            try {
                val result = importer.import(preview) { status -> _state.update { it.withStatus(status) } }
                _state.update { it.copy(isImporting = false, result = result) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _state.update { it.copy(isImporting = false, importFailed = true) }
            }
        }
    }

    fun cancelImport() {
        importJob?.cancel()
        _state.update { it.copy(isImporting = false, progress = 0, items = emptyList()) }
    }

    /** Vuelve al estado inicial para importar otra playlist. */
    fun reset() = _state.update { ImportUiState() }

    fun search(source: ImportSource) {
        val current = _state.value
        if (current.isLoading) return
        val link = current.link.trim()
        if (!ImportLinkValidator.isValid(source, link)) {
            _state.update { it.copy(error = LinkError.InvalidLink) }
            return
        }
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            runCatching { repository.fetchPlaylist(source, link) }
                .onSuccess { preview -> _state.update { it.copy(isLoading = false, preview = preview) } }
                .onFailure { e ->
                    if (e is CancellationException) throw e
                    _state.update { it.copy(isLoading = false, error = LinkError.Unavailable) }
                }
        }
    }
}

/** Guarda el estado de una canción (reemplaza el anterior de la misma posición) y recalcula cuántas van. */
private fun ImportUiState.withStatus(status: ImportTrackStatus): ImportUiState {
    val updated = (items.filterNot { it.index == status.index } + status).sortedBy { it.index }
    return copy(items = updated, progress = updated.count { it.state != ImportItemState.Searching })
}
