package com.morganizerr.dexcommander.core

import org.apache.commons.compress.archivers.sevenz.SevenZFile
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

data class DuplicateGroup(
    val hash: String,
    val sizeBytes: Long,
    val files: List<File>
)

data class DiskUsageItem(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val itemCount: Int
)

data class CompareResult(
    val onlyInLeft: List<String>,
    val onlyInRight: List<String>,
    val differentSize: List<Triple<String, Long, Long>>,
    val identicalCount: Int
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

    fun emptyTrash(rootPath: String): Result<Int> = runCatching {
        val dir = trashDir(rootPath)
        val children = dir.listFiles() ?: return@runCatching 0
        var removed = 0
        children.forEach { child ->
            if (child.deleteRecursively()) {
                if (!child.name.endsWith(".meta")) removed++
            }
        }
        removed
    }

    fun findDuplicates(
        startDir: File,
        showHidden: Boolean = false,
        maxDepth: Int = 5,
        maxFiles: Int = 1000
    ): List<DuplicateGroup> {
        if (!startDir.isDirectory) return emptyList()
        val allFiles = mutableListOf<File>()

        fun collect(dir: File, depth: Int) {
            if (depth > maxDepth || allFiles.size >= maxFiles) return
            val children = try { dir.listFiles() } catch (_: Exception) { null } ?: return
            for (child in children) {
                if (!showHidden && child.name.startsWith(".")) continue
                if (child.name == TRASH_DIR_NAME) continue
                if (child.isDirectory) {
                    collect(child, depth + 1)
                } else if (child.isFile && child.length() > 0L) {
                    allFiles.add(child)
                    if (allFiles.size >= maxFiles) return
                }
            }
        }

        collect(startDir, 0)
        val bySize = allFiles.groupBy { it.length() }.filterValues { it.size > 1 }
        val groups = mutableListOf<DuplicateGroup>()

        for ((size, candidates) in bySize) {
            val byHash = mutableMapOf<String, MutableList<File>>()
            for (f in candidates) {
                val md5 = runCatching {
                    val digest = MessageDigest.getInstance("MD5")
                    BufferedInputStream(FileInputStream(f)).use { bis ->
                        val buf = ByteArray(32 * 1024)
                        while (true) {
                            val read = bis.read(buf)
                            if (read <= 0) break
                            digest.update(buf, 0, read)
                        }
                    }
                    digest.digest().joinToString("") { "%02x".format(it) }
                }.getOrNull() ?: continue
                byHash.getOrPut(md5) { mutableListOf() }.add(f)
            }
            for ((hash, dupes) in byHash) {
                if (dupes.size > 1) {
                    groups.add(DuplicateGroup(hash = hash, sizeBytes = size, files = dupes.sortedBy { it.lastModified() }))
                }
            }
        }
        return groups.sortedByDescending { it.sizeBytes * (it.files.size - 1) }
    }

    fun analyzeDiskUsage(dir: File, showHidden: Boolean = false): List<DiskUsageItem> {
        if (!dir.isDirectory) return emptyList()
        val children = try { dir.listFiles() } catch (_: Exception) { null } ?: return emptyList()
        val items = mutableListOf<DiskUsageItem>()

        for (child in children) {
            if (!showHidden && child.name.startsWith(".")) continue
            if (child.name == TRASH_DIR_NAME) continue
            if (child.isDirectory) {
                var total = 0L
                var count = 0
                try {
                    child.walkTopDown().forEach { f ->
                        if (f.isFile) {
                            total += f.length()
                            count++
                        }
                    }
                } catch (_: Exception) {}
                items.add(DiskUsageItem(child.name, child.absolutePath, true, total, count))
            } else if (child.isFile) {
                items.add(DiskUsageItem(child.name, child.absolutePath, false, child.length(), 1))
            }
        }
        return items.sortedByDescending { it.sizeBytes }
    }

    fun compareDirectories(leftDir: File, rightDir: File, showHidden: Boolean = false): CompareResult {
        fun snapshot(dir: File): Map<String, Long> {
            if (!dir.isDirectory) return emptyMap()
            val list = try { dir.listFiles() } catch (_: Exception) { null } ?: return emptyMap()
            return list
                .filter { showHidden || !it.name.startsWith(".") }
                .filter { it.name != TRASH_DIR_NAME }
                .associate { it.name to (if (it.isDirectory) -1L else it.length()) }
        }

        val leftMap = snapshot(leftDir)
        val rightMap = snapshot(rightDir)
        val onlyLeft = leftMap.keys.filter { it !in rightMap }.sorted()
        val onlyRight = rightMap.keys.filter { it !in leftMap }.sorted()
        val diff = mutableListOf<Triple<String, Long, Long>>()
        var same = 0

        for ((name, lSize) in leftMap) {
            val rSize = rightMap[name] ?: continue
            if (lSize != rSize) diff.add(Triple(name, lSize, rSize)) else same++
        }
        return CompareResult(onlyLeft, onlyRight, diff.sortedBy { it.first }, same)
    }

    fun extract7zWithPassword(
        archiveFile: File,
        destDir: File,
        password: String,
        onProgress: (String, Int, Int) -> Unit = { _, _, _ -> }
    ): Result<Int> = runCatching {
        if (!destDir.exists()) destDir.mkdirs()
        val destCanonical = destDir.canonicalPath
        val builder = SevenZFile.builder().setFile(archiveFile)
        if (password.isNotEmpty()) {
            builder.setPassword(password.toCharArray())
        }
        var extracted = 0
        builder.get().use { sz ->
            val buf = ByteArray(64 * 1024)
            while (true) {
                val entry = sz.nextEntry ?: break
                val outFile = File(destDir, entry.name)
                if (!outFile.canonicalPath.startsWith(destCanonical + File.separator) &&
                    outFile.canonicalPath != destCanonical
                ) {
                    continue
                }
                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    FileOutputStream(outFile).use { fos ->
                        while (true) {
                            val read = sz.read(buf)
                            if (read <= 0) break
                            fos.write(buf, 0, read)
                        }
                    }
                    extracted++
                    onProgress(entry.name, extracted, extracted)
                }
            }
        }
        extracted
    }
}
