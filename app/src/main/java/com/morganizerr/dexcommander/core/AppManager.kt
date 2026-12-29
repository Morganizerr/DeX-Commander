package com.morganizerr.dexcommander.core

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import java.io.File

data class InstalledAppItem(
    val appName: String,
    val packageName: String,
    val versionName: String,
    val apkPath: String,
    val apkSizeBytes: Long,
    val isSystemApp: Boolean
)

object AppManager {

    fun listInstalledApps(context: Context, includeSystem: Boolean = false): List<InstalledAppItem> {
        val pm = context.packageManager
        val packages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledPackages(0)
        }
        return packages.mapNotNull { pkg ->
            val appInfo = pkg.applicationInfo ?: return@mapNotNull null
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            if (!includeSystem && isSystem) return@mapNotNull null
            val label = runCatching { pm.getApplicationLabel(appInfo).toString() }
                .getOrDefault(pkg.packageName)
            val apkPath = appInfo.sourceDir.orEmpty()
            val apkSize = if (apkPath.isNotBlank()) runCatching { File(apkPath).length() }.getOrDefault(0L) else 0L
            InstalledAppItem(
                appName = label,
                packageName = pkg.packageName,
                versionName = pkg.versionName.orEmpty().ifBlank { "?" },
                apkPath = apkPath,
                apkSizeBytes = apkSize,
                isSystemApp = isSystem
            )
        }.sortedBy { it.appName.lowercase() }
    }

    fun backupApk(app: InstalledAppItem, rootPath: String): Result<File> = runCatching {
        val src = File(app.apkPath)
        if (!src.exists() || !src.canRead()) {
            throw IllegalStateException("APK not readable: ${app.packageName}")
        }
        val backupDir = File(rootPath, "Download/DxBackup").apply { mkdirs() }
        val safeLabel = app.appName.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { app.packageName }
        val safeVer = app.versionName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val dest = File(backupDir, "${safeLabel}-v${safeVer}.apk")
        src.inputStream().use { input ->
            dest.outputStream().use { output -> input.copyTo(output, 64 * 1024) }
        }
        dest
    }

    fun openAppInfo(context: Context, packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun uninstallApp(context: Context, packageName: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}
