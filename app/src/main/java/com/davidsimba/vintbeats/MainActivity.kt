package com.davidsimba.vintbeats

import com.davidsimba.vintbeats.core.ui.LocalOpenProfile
import com.davidsimba.vintbeats.feature.player.ui.PlayerLaunch
import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import com.davidsimba.vintbeats.navigation.NavGraph
import com.davidsimba.vintbeats.navigation.Screen
import com.davidsimba.vintbeats.core.designsystem.theme.VintBeatsTheme
import com.davidsimba.vintbeats.core.designsystem.theme.vintStyleById
import androidx.compose.runtime.remember
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.davidsimba.vintbeats.core.common.Connectivity
import com.davidsimba.vintbeats.core.data.download.DownloadWorker
import com.davidsimba.vintbeats.core.designsystem.components.feedback.LocalIsOnline
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import androidx.lifecycle.lifecycleScope
import com.davidsimba.vintbeats.core.data.update.AppUpdateRepository
import com.davidsimba.vintbeats.core.data.update.DownloadState
import com.davidsimba.vintbeats.core.data.update.UpdateState
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var connectivity: Connectivity
    @Inject lateinit var appUpdates: AppUpdateRepository
    @Inject lateinit var prefs: com.davidsimba.vintbeats.core.data.preferences.OnboardingPreferences

    companion object {
        const val EXTRA_OPEN_PLAYER = PlayerLaunch.EXTRA_OPEN_PLAYER
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* no-op */ }

    private var pendingNavRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        // Una sola consulta por inicio; al rotar la pantalla no se repite.
        if (savedInstanceState == null) lifecycleScope.launch { appUpdates.check() }
        handleIntent(intent)
        enableEdgeToEdge()
        setContent {
            // Se lee una vez antes de pintar para que no se vea un instante el estilo de siempre.
            val styleId by prefs.styleId.collectAsStateWithLifecycle(
                initialValue = remember { kotlinx.coroutines.runBlocking { prefs.styleId.first() } },
            )
            VintBeatsTheme(style = vintStyleById(styleId)) {
                val navController = rememberNavController()
                val isOnline by connectivity.isOnline.collectAsStateWithLifecycle()
                val updateState by appUpdates.state.collectAsStateWithLifecycle()
                val showUpdateDialog by appUpdates.showDialog.collectAsStateWithLifecycle()
                val download by appUpdates.download.collectAsStateWithLifecycle()
                // Al terminar la descarga se abre el instalador, aunque la hoja ya esté cerrada.
                LaunchedEffect(download) {
                    val ready = download as? DownloadState.Ready ?: return@LaunchedEffect
                    if (ApkInstaller.canInstall(this@MainActivity) && appUpdates.consumeInstallPrompt()) {
                        ApkInstaller.install(this@MainActivity, ready.file)
                    }
                }
                (updateState as? UpdateState.Available)?.takeIf { showUpdateDialog }?.let {
                    UpdateDialog(
                        update = it,
                        download = download,
                        onDownload = { appUpdates.startDownload(it.url) },
                        onDismiss = appUpdates::dialogDismissed,
                    )
                }
                CompositionLocalProvider(
                    LocalIsOnline provides isOnline,
                    LocalOpenProfile provides { navController.navigate(Screen.Profile.route) { launchSingleTop = true } },
                ) {
                    NavGraph(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        pendingNavRoute = pendingNavRoute,
                        onPendingNavHandled = { pendingNavRoute = null }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(EXTRA_OPEN_PLAYER, false) == true) {
            pendingNavRoute = Screen.Player.route
        } else if (intent?.getBooleanExtra(DownloadWorker.EXTRA_OPEN_DOWNLOADS, false) == true) {
            pendingNavRoute = Screen.Downloads.route
        }
    }
}
