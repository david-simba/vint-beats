package com.davidsimba.vintbeats.core.data.update

import android.content.Context
import com.davidsimba.vintbeats.core.network.BackendService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Inject
import javax.inject.Singleton

sealed interface UpdateState {
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data object Failed : UpdateState
    data class Available(
        val version: String,
        val url: String,
        val notes: String?,
        val force: Boolean,
    ) : UpdateState
}

/**
 * Última versión publicada en el backend. Es un singleton para que el modal de inicio, el punto rojo
 * del Home y la fila de Perfil compartan el mismo resultado.
 */
@Singleton
class AppUpdateRepository @Inject constructor(
    private val backend: BackendService,
    @ApplicationContext private val context: Context,
) {
    private val _state = MutableStateFlow<UpdateState>(UpdateState.Checking)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    // El modal se muestra una sola vez por inicio de la app (vive lo que vive el proceso).
    private val _dialogShown = MutableStateFlow(false)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** `true` cuando hay que enseñar el modal: hay actualización y aún no se mostró en este inicio. */
    val showDialog: StateFlow<Boolean> = combine(_state, _dialogShown) { state, shown ->
        state is UpdateState.Available && !shown
    }.stateIn(scope, SharingStarted.Eagerly, false)

    /** `true` cuando hay una versión nueva (punto rojo). */
    val hasUpdate: StateFlow<Boolean> = _state
        .map { it is UpdateState.Available }
        .stateIn(scope, SharingStarted.Eagerly, false)

    fun dialogDismissed() { _dialogShown.value = true }

    suspend fun check() {
        _state.value = UpdateState.Checking
        val current = runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull().orEmpty()
        val info = backend.getAppVersion(current)
        _state.value = when {
            info == null -> UpdateState.Failed
            info.updateAvailable && !info.updateUrl.isNullOrBlank() -> UpdateState.Available(
                version = info.latestVersion,
                url = info.updateUrl!!,
                notes = info.releaseNotes?.takeIf { it.isNotBlank() },
                force = info.forceUpdate,
            )
            else -> UpdateState.UpToDate
        }
    }
}
