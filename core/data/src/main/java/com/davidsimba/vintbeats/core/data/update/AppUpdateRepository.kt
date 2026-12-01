package com.davidsimba.vintbeats.core.data.update

import android.content.Context
import android.util.Log
import java.io.File
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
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

/** Descarga del APK de la actualización. */
sealed interface DownloadState {
    data object Idle : DownloadState
    /** [total] es 0 si el servidor no dice el tamaño. */
    data class Downloading(val bytes: Long, val total: Long) : DownloadState
    data class Ready(val file: File) : DownloadState
    data object Failed : DownloadState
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

    /** Vuelve a abrir la hoja (desde Perfil). */
    fun showSheet() { _dialogShown.value = false }

    private val _download = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val download: StateFlow<DownloadState> = _download.asStateFlow()

    private var downloadJob: Job? = null
    private var installPrompted = false

    // No sigue redirecciones de https a http.
    private val client by lazy { OkHttpClient.Builder().followSslRedirects(false).build() }

    /** `true` solo la primera vez tras cada descarga: el instalador se abre solo una vez. */
    fun consumeInstallPrompt(): Boolean {
        if (installPrompted) return false
        installPrompted = true
        return true
    }

    /** Baja el APK a la caché. Sigue aunque se cierre la hoja; si ya hay una en marcha, no hace nada. */
    fun startDownload(url: String) {
        if (downloadJob?.isActive == true) return
        installPrompted = false
        _download.value = DownloadState.Downloading(0, 0)
        downloadJob = scope.launch(Dispatchers.IO) {
            _download.value = runCatching { fetch(url) }
                .fold({ DownloadState.Ready(it) }, { Log.w(TAG, "Update download failed", it); DownloadState.Failed })
        }
    }

    private fun fetch(url: String): File {
        require(url.startsWith("https://")) { "Update url must be https" }
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val part = File(dir, "vint.apk.part")
        val apk = File(dir, "vint.apk")
        client.newCall(Request.Builder().url(url).build()).execute().use { response ->
            check(response.isSuccessful) { "HTTP ${response.code}" }
            val body = checkNotNull(response.body)
            val total = body.contentLength().coerceAtLeast(0)
            var copied = 0L
            var reported = 0L
            body.byteStream().use { input ->
                part.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        copied += read
                        if (copied - reported >= PROGRESS_STEP_BYTES) {
                            reported = copied
                            _download.value = DownloadState.Downloading(copied, total)
                        }
                    }
                }
            }
            check(total == 0L || copied == total) { "Incomplete download: $copied of $total" }
        }
        checkIsNewerVint(part)
        apk.delete()
        check(part.renameTo(apk)) { "Could not save the apk" }
        return apk
    }

    /** Evita abrir el instalador con otro paquete o con una versión que no sea más nueva. */
    @Suppress("DEPRECATION")
    private fun checkIsNewerVint(file: File) {
        val pm = context.packageManager
        val downloaded = checkNotNull(pm.getPackageArchiveInfo(file.path, 0)) { "Not a valid apk" }
        val installed = pm.getPackageInfo(context.packageName, 0)
        check(downloaded.packageName == context.packageName) { "Unexpected package ${downloaded.packageName}" }
        check(downloaded.versionCode > installed.versionCode) {
            "versionCode ${downloaded.versionCode} is not newer than ${installed.versionCode}"
        }
    }

    suspend fun check() {
        // Con una descarga en marcha o lista no se vuelve a consultar: ocultaría la hoja.
        if (_download.value is DownloadState.Downloading || _download.value is DownloadState.Ready) return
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

    private companion object {
        const val TAG = "AppUpdate"
        const val PROGRESS_STEP_BYTES = 256 * 1024L
    }
}
