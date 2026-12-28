package com.morganizerr.dexcommander.core

import com.morganizerr.dexcommander.model.FileCategory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.log10
import kotlin.math.pow

object Formatters {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

    private val imageExts = setOf("png", "jpg", "jpeg", "webp", "gif", "bmp")
    private val videoExts = setOf("mp4", "mkv", "avi", "mov", "webm", "3gp", "flv")
    private val audioExts = setOf("mp3", "wav", "ogg", "flac", "m4a", "aac", "opus")
    private val zipExts = setOf("zip", "jar", "aar")
    private val archiveExts = setOf("zip", "jar", "aar", "tar", "tgz", "gz", "7z")
    private val codeExts = setOf(
        "kt", "kts", "java", "py", "js", "ts", "tsx", "jsx", "c", "cpp", "cc", "h", "hpp",
        "json", "xml", "yml", "yaml", "toml", "ini", "cfg", "conf", "properties", "sh", "bash",
        "gradle", "html", "css", "sql", "md", "txt", "log", "csv", "pro", "gitignore"
    )
    private val docExts = setOf("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "rtf", "epub")

    fun formatSize(bytes: Long): String {
        if (bytes < 0L) return "—"
        if (bytes < 1024L) return "$bytes B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (log10(bytes.toDouble()) / log10(1024.0)).toInt().coerceAtMost(units.lastIndex)
        val value = bytes / 1024.0.pow(digitGroups.toDouble())
        return if (value >= 100) String.format(Locale.US, "%.0f %s", value, units[digitGroups])
        else String.format(Locale.US, "%.1f %s", value, units[digitGroups])
    }

    fun formatDate(timestampMs: Long): String {
        if (timestampMs <= 0L) return "—"
        return synchronized(dateFormat) { dateFormat.format(Date(timestampMs)) }
    }

    fun extensionOf(name: String, isDirectory: Boolean): String {
        if (isDirectory) return "DIR"
        val lower = name.lowercase(Locale.US)
        if (lower.endsWith(".tar.gz")) return "tar.gz"
        val dot = name.lastIndexOf('.')
        if (dot <= 0 || dot == name.lastIndex) return ""
        return name.substring(dot + 1).lowercase(Locale.US)
    }

    fun categoryOf(name: String, isDirectory: Boolean): FileCategory {
        if (isDirectory) return FileCategory.DIR
        val ext = extensionOf(name, false)
        return when {
            ext in archiveExts || ext == "tar.gz" -> FileCategory.ZIP
            ext == "apk" -> FileCategory.APK
            ext in imageExts -> FileCategory.IMAGE
            ext in videoExts -> FileCategory.VIDEO
            ext in audioExts -> FileCategory.AUDIO
            ext in codeExts -> FileCategory.CODE
            ext in docExts -> FileCategory.DOC
            else -> FileCategory.OTHER
        }
    }

    fun isTextPreviewable(ext: String): Boolean {
        return ext.lowercase(Locale.US) in codeExts || ext.isBlank()
    }

    fun isImagePreviewable(ext: String): Boolean {
        return ext.lowercase(Locale.US) in imageExts
    }

    fun isZipArchive(name: String): Boolean {
        return extensionOf(name, false) in zipExts
    }

    fun isSupportedArchive(name: String): Boolean {
        val ext = extensionOf(name, false)
        return ext in archiveExts || ext == "tar.gz"
    }

    fun stripArchiveExtension(name: String): String {
        val lower = name.lowercase(Locale.US)
        return if (lower.endsWith(".tar.gz")) name.dropLast(7)
        else name.substringBeforeLast('.')
    }

    fun guessMimeType(ext: String): String = when (ext.lowercase(Locale.US)) {
        "png" -> "image/png"
        "jpg", "jpeg" -> "image/jpeg"
        "webp" -> "image/webp"
        "gif" -> "image/gif"
        "bmp" -> "image/bmp"
        "mp4" -> "video/mp4"
        "mkv" -> "video/x-matroska"
        "webm" -> "video/webm"
        "mp3" -> "audio/mpeg"
        "wav" -> "audio/wav"
        "ogg" -> "audio/ogg"
        "flac" -> "audio/flac"
        "pdf" -> "application/pdf"
        "zip", "jar", "aar" -> "application/zip"
        "7z" -> "application/x-7z-compressed"
        "tar" -> "application/x-tar"
        "gz", "tgz", "tar.gz" -> "application/gzip"
        "apk" -> "application/vnd.android.package-archive"
        "json" -> "application/json"
        "xml" -> "text/xml"
        "html" -> "text/html"
        "txt", "md", "log", "kt", "java", "py", "sh", "yml", "yaml", "csv", "c", "cpp", "h" -> "text/plain"
        else -> "*/*"
    }
}
