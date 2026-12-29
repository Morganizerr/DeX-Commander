package com.morganizerr.dexcommander.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val tagName: String,
    val versionName: String,
    val releaseNotes: String,
    val apkName: String,
    val apkUrl: String,
    val apkSizeBytes: Long,
    val htmlUrl: String
)

object AppUpdater {
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/Morganizerr/DeX-Commander/releases/latest"

    fun compareVersions(remote: String, current: String): Int {
        val rParts = remote.trim().removePrefix("v").removePrefix("V")
            .substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }
        val cParts = current.trim().removePrefix("v").removePrefix("V")
            .substringBefore('-').split('.').map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(rParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (r != c) return r.compareTo(c)
        }
        return 0
    }

    fun checkForUpdate(currentVersion: String): Result<UpdateInfo?> = runCatching {
        val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "DxArchiver/$currentVersion")
        }
        val code = conn.responseCode
        if (code == HttpURLConnection.HTTP_NOT_FOUND) {
            conn.disconnect()
            return@runCatching null
        }
        if (code !in 200..299) {
            conn.disconnect()
            throw IllegalStateException("GitHub API returned HTTP $code")
        }
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()

        val json = JSONObject(body)
        val tagName = json.optString("tag_name").trim()
        val versionName = tagName.removePrefix("v").removePrefix("V")
        if (tagName.isBlank() || compareVersions(versionName, currentVersion) <= 0) {
            return@runCatching null
        }

        val assets = json.optJSONArray("assets")
        var apkName = ""
        var apkUrl = ""
        var apkSize = 0L
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val a = assets.optJSONObject(i) ?: continue
                val name = a.optString("name")
                val url = a.optString("browser_download_url")
                if (name.lowercase().endsWith(".apk") && url.isNotBlank()) {
                    apkName = name
                    apkUrl = url
                    apkSize = a.optLong("size", 0L)
                    break
                }
            }
        }

        UpdateInfo(
            tagName = tagName,
            versionName = versionName,
            releaseNotes = json.optString("body").trim().ifBlank { "New version available on GitHub Releases." },
            apkName = apkName,
            apkUrl = apkUrl,
            apkSizeBytes = apkSize,
            htmlUrl = json.optString("html_url").ifBlank { "https://github.com/Morganizerr/DeX-Commander/releases/latest" }
        )
    }

    fun downloadApk(
        context: Context,
        apkUrl: String,
        apkName: String,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = runCatching {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val safeName = apkName.replace(Regex("[^a-zA-Z0-9._-]"), "_").ifBlank { "dx-archiver-update.apk" }
        val partFile = File(dir, "$safeName.part")
        val finalFile = File(dir, safeName)
        if (partFile.exists()) partFile.delete()

        val conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            instanceFollowRedirects = true
            connectTimeout = 15_000
            readTimeout = 30_000
            setRequestProperty("User-Agent", "DxArchiver-Updater")
        }
        if (conn.responseCode !in 200..299) {
            conn.disconnect()
            throw IllegalStateException("Download failed: HTTP ${conn.responseCode}")
        }
        val total = conn.contentLengthLong.coerceAtLeast(0L)
        var downloaded = 0L
        conn.inputStream.use { input ->
            partFile.outputStream().use { output ->
                val buf = ByteArray(16 * 1024)
                while (true) {
                    val read = input.read(buf)
                    if (read <= 0) break
                    output.write(buf, 0, read)
                    downloaded += read
                    onProgress(downloaded, total)
                }
            }
        }
        conn.disconnect()
        if (finalFile.exists()) finalFile.delete()
        if (!partFile.renameTo(finalFile)) {
            partFile.copyTo(finalFile, overwrite = true)
            partFile.delete()
        }
        finalFile
    }

    fun installApk(context: Context, apkFile: File): Result<Boolean> = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val permIntent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(permIntent)
            return@runCatching false
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }
}
