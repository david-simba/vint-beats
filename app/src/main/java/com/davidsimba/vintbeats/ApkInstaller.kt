package com.davidsimba.vintbeats

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File

/** Instalación del APK descargado. Android siempre pide confirmación al usuario. */
object ApkInstaller {
    /** `false` hasta que el usuario permita a Vint instalar apps. */
    fun canInstall(context: Context): Boolean = context.packageManager.canRequestPackageInstalls()

    /** Abre el instalador o, si falta el permiso, el ajuste donde se concede. */
    fun install(context: Context, apk: File) {
        val intent = if (canInstall(context)) {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", apk)
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } else {
            Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
        }
        // Sin NEW_TASK: así "atrás" en Ajustes o en el instalador vuelve a Vint. [context] es la Activity.
        runCatching { context.startActivity(intent) }
    }
}
