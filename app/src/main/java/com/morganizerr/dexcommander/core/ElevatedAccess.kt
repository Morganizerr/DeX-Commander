package com.morganizerr.dexcommander.core

import android.content.pm.PackageManager
import com.morganizerr.dexcommander.model.FileCategory
import com.morganizerr.dexcommander.model.FileEntry
import com.morganizerr.dexcommander.model.SortField
import rikka.shizuku.Shizuku
import java.io.File

enum class ElevatedMode(val label: String) {
    NONE("Normal"),
    SHIZUKU("Shizuku"),
    ROOT("Root (su)")
}

data class ShellResult(
    val exitCode: Int,
    val stdout: String,
    val stderr: String
) {
    val isSuccess: Boolean get() = exitCode == 0
}

data class ElevatedStatus(
    val shizukuRunning: Boolean,
    val shizukuGranted: Boolean,
    val rootAvailable: Boolean
)

object ElevatedAccess {

    const val ANDROID_DATA_PATH = "/storage/emulated/0/Android/data"
    const val ANDROID_OBB_PATH = "/storage/emulated/0/Android/obb"
    const val SHIZUKU_REQUEST_CODE = 1042

    private val shizukuNewProcessMethod by lazy {
        runCatching {
            Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            ).apply { isAccessible = true }
        }.getOrNull()
    }

    fun isRestrictedPath(path: String): Boolean {
        val norm = path.trimEnd('/')
        return norm == "/storage/emulated/0/Android/data" ||
            norm.startsWith("/storage/emulated/0/Android/data/") ||
            norm == "/storage/emulated/0/Android/obb" ||
            norm.startsWith("/storage/emulated/0/Android/obb/") ||
            norm == "/sdcard/Android/data" ||
            norm.startsWith("/sdcard/Android/data/") ||
            norm == "/sdcard/Android/obb" ||
            norm.startsWith("/sdcard/Android/obb/")
    }

    fun shellQuote(value: String): String {
        return "'" + value.replace("'", "'\\''") + "'"
    }

    fun isShizukuRunning(): Boolean = runCatching {
        Shizuku.pingBinder()
    }.getOrDefault(false)

    fun hasShizukuPermission(): Boolean = runCatching {
        isShizukuRunning() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    fun requestShizukuPermission(): Boolean = runCatching {
        if (!isShizukuRunning()) return false
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) return true
        if (Shizuku.shouldShowRequestPermissionRationale()) {
            Shizuku.requestPermission(SHIZUKU_REQUEST_CODE)
            return false
        }
        Shizuku.requestPermission(SHIZUKU_REQUEST_CODE)
        false
    }.getOrDefault(false)

    fun isRootAvailable(): Boolean {
        val res = runRootShell("id")
        return res.isSuccess && res.stdout.contains("uid=0")
    }

    fun checkStatus(): ElevatedStatus {
        val sRunning = isShizukuRunning()
        val sGranted = sRunning && hasShizukuPermission()
        val rAvail = isRootAvailable()
        return ElevatedStatus(
            shizukuRunning = sRunning,
            shizukuGranted = sGranted,
            rootAvailable = rAvail
        )
    }

    fun canExecute(mode: ElevatedMode): Boolean = when (mode) {
        ElevatedMode.ROOT -> isRootAvailable()
        ElevatedMode.SHIZUKU -> hasShizukuPermission()
        ElevatedMode.NONE -> false
    }

    fun runShell(command: String, mode: ElevatedMode): ShellResult {
        return when (mode) {
            ElevatedMode.ROOT -> runRootShell(command)
            ElevatedMode.SHIZUKU -> runShizukuShell(command)
            ElevatedMode.NONE -> ShellResult(-1, "", "Elevated mode is off")
        }
    }

    private fun runRootShell(command: String): ShellResult {
        return runCatching {
            val proc = ProcessBuilder("su", "-c", command).start()
            val out = proc.inputStream.bufferedReader().use { it.readText() }
            val err = proc.errorStream.bufferedReader().use { it.readText() }
            val code = proc.waitFor()
            ShellResult(code, out, err)
        }.getOrElse { e ->
            ShellResult(-1, "", e.message ?: "su failed")
        }
    }

    private fun runShizukuShell(command: String): ShellResult {
        val method = shizukuNewProcessMethod
            ?: return ShellResult(-1, "", "Shizuku newProcess unavailable")
        if (!hasShizukuPermission()) {
            return ShellResult(-1, "", "Shizuku permission not granted")
        }
        return runCatching {
            val proc = method.invoke(null, arrayOf("sh", "-c", command), null, null) as Process
            val out = proc.inputStream.bufferedReader().use { it.readText() }
            val err = proc.errorStream.bufferedReader().use { it.readText() }
            val code = proc.waitFor()
            ShellResult(code, out, err)
        }.getOrElse { e ->
            ShellResult(-1, "", e.cause?.message ?: e.message ?: "Shizuku shell failed")
        }
    }

    fun listDirectory(
        path: String,
        showHidden: Boolean,
        sortField: SortField,
        sortAscending: Boolean,
        mode: ElevatedMode
    ): Result<List<FileEntry>> {
        val qPath = shellQuote(path.trimEnd('/').ifEmpty { "/" })
        val cmd = buildString {
            append("for p in ")
            append(qPath).append("/* ")
            if (showHidden) {
                append(qPath).append("/.[!.]* ")
                append(qPath).append("/..?* ")
            }
            append("; do ")
            append("[ -e \"\$p\" ] || [ -L \"\$p\" ] || continue; ")
            append("if [ -d \"\$p\" ]; then t=d; else t=f; fi; ")
            append("s=\$(stat -c '%s' \"\$p\" 2>/dev/null || echo 0); ")
            append("m=\$(stat -c '%Y' \"\$p\" 2>/dev/null || echo 0); ")
            append("printf '%s\\t%s\\t%s\\t%s\\n' \"\$t\" \"\$s\" \"\$m\" \"\$p\"; ")
            append("done")
        }

        val res = runShell(cmd, mode)
        if (!res.isSuccess && res.stdout.isBlank()) {
            return Result.failure(
                IllegalStateException(
                    res.stderr.trim().ifBlank { "Cannot access $path via ${mode.label}" }
                )
            )
        }

        val dirFile = File(path)
        val entries = mutableListOf<FileEntry>()
        dirFile.parentFile?.let { parent ->
            entries += FileEntry(
                name = "..",
                path = parent.absolutePath,
                isDirectory = true,
                sizeBytes = 0L,
                lastModifiedMs = 0L,
                extension = "",
                category = FileCategory.PARENT,
                isHidden = false,
                isReadable = true,
                isWritable = true
            )
        }

        val rawItems = mutableListOf<FileEntry>()
        res.stdout.lineSequence().forEach { line ->
            if (line.isBlank()) return@forEach
            val parts = line.split('\t', limit = 4)
            if (parts.size < 4) return@forEach
            val isDir = parts[0] == "d"
            val size = parts[1].toLongOrNull() ?: 0L
            val modSec = parts[2].toLongOrNull() ?: 0L
            val fullPath = parts[3].trim()
            val name = fullPath.substringAfterLast('/')
            if (name.isBlank() || name == "." || name == "..") return@forEach
            if (!showHidden && name.startsWith(".")) return@forEach
            val ext = Formatters.extensionOf(name, isDir)
            val cat = Formatters.categoryOf(name, isDir)
            rawItems += FileEntry(
                name = name,
                path = fullPath,
                isDirectory = isDir,
                sizeBytes = if (isDir) 0L else size,
                lastModifiedMs = modSec * 1000L,
                extension = ext,
                category = cat,
                isHidden = name.startsWith("."),
                isReadable = true,
                isWritable = true
            )
        }

        val comparator: Comparator<FileEntry> = when (sortField) {
            SortField.NAME -> compareBy { it.name.lowercase() }
            SortField.DATE -> compareBy { it.lastModifiedMs }
            SortField.TYPE -> compareBy<FileEntry> { it.extension.lowercase() }.thenBy { it.name.lowercase() }
            SortField.SIZE -> compareBy<FileEntry> { it.sizeBytes }.thenBy { it.name.lowercase() }
        }
        val sorted = rawItems.sortedWith { a, b ->
            if (a.isDirectory != b.isDirectory) {
                if (a.isDirectory) -1 else 1
            } else {
                val c = comparator.compare(a, b)
                if (sortAscending) c else -c
            }
        }
        entries += sorted
        return Result.success(entries)
    }

    fun mkdir(path: String, mode: ElevatedMode): Boolean =
        runShell("mkdir -p ${shellQuote(path)}", mode).isSuccess

    fun rename(fromPath: String, toPath: String, mode: ElevatedMode): Boolean =
        runShell("mv -f ${shellQuote(fromPath)} ${shellQuote(toPath)}", mode).isSuccess

    fun delete(path: String, mode: ElevatedMode): Boolean =
        runShell("rm -rf ${shellQuote(path)}", mode).isSuccess

    fun copy(fromPath: String, toDir: String, mode: ElevatedMode): Boolean {
        val name = fromPath.trimEnd('/').substringAfterLast('/')
        val dest = "${toDir.trimEnd('/')}/$name"
        return runShell("cp -rf ${shellQuote(fromPath)} ${shellQuote(dest)}", mode).isSuccess
    }

    fun move(fromPath: String, toDir: String, mode: ElevatedMode): Boolean {
        val name = fromPath.trimEnd('/').substringAfterLast('/')
        val dest = "${toDir.trimEnd('/')}/$name"
        return runShell("mv -f ${shellQuote(fromPath)} ${shellQuote(dest)}", mode).isSuccess
    }
}
