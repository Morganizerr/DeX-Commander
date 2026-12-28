package com.morganizerr.dexcommander.core

import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorOutputStream
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest

data class FileHashes(
    val md5: String,
    val sha256: String
)

object PowerFeatures {

    const val TRASH_DIR_NAME = ".DxArchiverTrash"

    fun trashDir(rootPath: String): File {
        return File(rootPath, TRASH_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }
    }

    fun isInsideTrash(path: String, rootPath: String): Boolean {
        val trash = File(rootPath, TRASH_DIR_NAME).absolutePath
        return path == trash || path.startsWith("$trash${File.separator}")
    }

    fun moveToTrash(source: File, rootPath: String): Result<File> = runCatching {
        val dir = trashDir(rootPath)
        val stamp = System.currentTimeMillis()
        val destName = "${stamp}__${source.name}"
        val dest = File(dir, destName)
        val meta = File(dir, "$destName.meta")

        val moved = source.renameTo(dest)
        if (!moved) {
            if (source.isDirectory) {
                source.copyRecursively(dest, overwrite = true)
            } else {
                FileInputStream(source).use { input ->
                    FileOutputStream(dest).use { output -> input.copyTo(output, 64 * 1024) }
                }
            }
            source.deleteRecursively()
        }
        meta.writeText(source.absolutePath, Charsets.UTF_8)
        dest
    }

    fun restoreFromTrash(trashedFile: File, rootPath: String): Result<File> = runCatching {
        val dir = trashDir(rootPath)
        val meta = File(dir, "${trashedFile.name}.meta")
        val fallbackName = trashedFile.name.substringAfter("__", trashedFile.name)
        val originalPath = if (meta.exists()) {
            meta.readText(Charsets.UTF_8).trim().ifBlank { "$rootPath/Download/$fallbackName" }
        } else {
            "$rootPath/Download/$fallbackName"
        }
        val origFile = File(originalPath)
        val parent = origFile.parentFile ?: File("$rootPath/Download")
        if (!parent.exists()) parent.mkdirs()

        val target = FileOperations.resolveNonConflictingFile(parent, origFile.name)
        val moved = trashedFile.renameTo(target)
        if (!moved) {
            if (trashedFile.isDirectory) {
                trashedFile.copyRecursively(target, overwrite = true)
            } else {
                FileInputStream(trashedFile).use { input ->
                    FileOutputStream(target).use { output -> input.copyTo(output, 64 * 1024) }
                }
            }
            trashedFile.deleteRecursively()
        }
        if (meta.exists()) meta.delete()
        target
    }

    fun computeHashes(file: File): Result<FileHashes> = runCatching {
        val md5 = MessageDigest.getInstance("MD5")
        val sha256 = MessageDigest.getInstance("SHA-256")
        val buf = ByteArray(64 * 1024)
        BufferedInputStream(FileInputStream(file)).use { bis ->
            while (true) {
                val read = bis.read(buf)
                if (read <= 0) break
                md5.update(buf, 0, read)
                sha256.update(buf, 0, read)
            }
        }
        FileHashes(
            md5 = md5.digest().joinToString("") { "%02x".format(it) },
            sha256 = sha256.digest().joinToString("") { "%02x".format(it) }
        )
    }

    fun readEditableText(file: File, maxBytes: Int = 256 * 1024): Result<Pair<String, Boolean>> = runCatching {
        FileInputStream(file).use { fis ->
            val buf = ByteArray(maxBytes + 1)
            val read = fis.read(buf)
            if (read <= 0) return@runCatching "" to false
            val truncated = read > maxBytes
            val len = read.coerceAtMost(maxBytes)
            String(buf, 0, len, Charsets.UTF_8) to truncated
        }
    }

    fun writeEditableText(file: File, content: String): Result<Unit> = runCatching {
        file.writeText(content, Charsets.UTF_8)
    }

    fun searchRecursive(
        startDir: File,
        query: String,
        showHidden: Boolean,
        maxDepth: Int = 6,
        maxResults: Int = 250
    ): List<File> {
        val q = query.trim().lowercase()
        if (q.isEmpty() || !startDir.isDirectory) return emptyList()
        val results = mutableListOf<File>()

        fun walk(dir: File, depth: Int) {
            if (depth > maxDepth || results.size >= maxResults) return
            val children = try { dir.listFiles() } catch (_: Exception) { null } ?: return
            for (child in children) {
                if (!showHidden && child.name.startsWith(".")) continue
                if (child.name == TRASH_DIR_NAME) continue
                if (child.name.lowercase().contains(q)) {
                    results.add(child)
                    if (results.size >= maxResults) return
                }
                if (child.isDirectory) {
                    walk(child, depth + 1)
                }
            }
        }

        walk(startDir, 0)
        return results
    }

    fun computeBatchRenameName(
        originalName: String,
        isDirectory: Boolean,
        index: Int,
        prefix: String,
        suffix: String,
        findText: String,
        replaceText: String,
        addNumbering: Boolean
    ): String {
        val dot = if (isDirectory) -1 else originalName.lastIndexOf('.')
        var base = if (dot > 0) originalName.substring(0, dot) else originalName
        val ext = if (dot > 0) originalName.substring(dot) else ""

        if (findText.isNotEmpty()) {
            base = base.replace(findText, replaceText)
        }
        val num = if (addNumbering) "_${(index + 1).toString().padStart(2, '0')}" else ""
        return "$prefix$base$suffix$num$ext".trim().ifBlank { originalName }
    }

    fun createTarGz(
        sources: List<File>,
        outputFile: File,
        onProgress: (String, Int, Int) -> Unit = { _, _, _ -> }
    ): Result<File> = runCatching {
        val allItems = mutableListOf<Pair<File, String>>()
        sources.forEach { src ->
            if (src.isDirectory) {
                val baseParent = src.parentFile?.absolutePath ?: ""
                src.walkTopDown().forEach { f ->
                    val rel = f.absolutePath.removePrefix(baseParent).trimStart('/')
                    if (rel.isNotEmpty()) {
                        val entryName = if (f.isDirectory) "$rel/" else rel
                        allItems.add(f to entryName)
                    }
                }
            } else if (src.isFile) {
                allItems.add(src to src.name)
            }
        }
        val total = allItems.size.coerceAtLeast(1)
        FileOutputStream(outputFile).use { fos ->
            BufferedOutputStream(fos).use { bos ->
                GzipCompressorOutputStream(bos).use { gzos ->
                    TarArchiveOutputStream(gzos).use { tos ->
                        tos.setLongFileMode(TarArchiveOutputStream.LONGFILE_POSIX)
                        allItems.forEachIndexed { idx, (file, entryName) ->
                            onProgress(file.name, idx + 1, total)
                            val entry = TarArchiveEntry(file, entryName)
                            tos.putArchiveEntry(entry)
                            if (file.isFile) {
                                BufferedInputStream(FileInputStream(file)).use { bis ->
                                    bis.copyTo(tos, bufferSize = 64 * 1024)
                                }
                            }
                            tos.closeArchiveEntry()
                        }
                    }
                }
            }
        }
        outputFile
    }
}
