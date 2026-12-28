package com.morganizerr.dexcommander.core

import android.graphics.BitmapFactory
import android.os.Environment
import android.os.StatFs
import com.morganizerr.dexcommander.model.FileCategory
import com.morganizerr.dexcommander.model.FileEntry
import com.morganizerr.dexcommander.model.PreviewContent
import com.morganizerr.dexcommander.model.SortField
import com.morganizerr.dexcommander.model.StorageStats
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object FileOperations {

    val defaultRootPath: String
        get() = Environment.getExternalStorageDirectory().absolutePath

    fun getStorageStats(path: String = defaultRootPath): StorageStats {
        return try {
            val stat = StatFs(path)
            StorageStats(
                totalBytes = stat.totalBytes,
                freeBytes = stat.availableBytes
            )
        } catch (_: Exception) {
            StorageStats(0L, 0L)
        }
    }

    fun listDirectory(
        path: String,
        showHidden: Boolean,
        sortField: SortField,
        sortAscending: Boolean
    ): Result<List<FileEntry>> = runCatching {
        val dir = File(path)
        if (!dir.exists()) error("Folder tidak ditemukan: $path")
        if (!dir.isDirectory) error("Bukan folder: $path")
        val raw = dir.listFiles() ?: error("Akses ditolak oleh Android: $path")

        val items = raw
            .filter { showHidden || !it.name.startsWith(".") }
            .map { file ->
                val isDir = file.isDirectory
                val ext = Formatters.extensionOf(file.name, isDir)
                val count = if (isDir) {
                    try { file.list()?.size } catch (_: Exception) { null }
                } else null
                FileEntry(
                    name = file.name,
                    path = file.absolutePath,
                    isDirectory = isDir,
                    sizeBytes = if (isDir) 0L else file.length(),
                    lastModifiedMs = file.lastModified(),
                    extension = ext,
                    category = Formatters.categoryOf(file.name, isDir),
                    isReadable = file.canRead(),
                    isWritable = file.canWrite(),
                    childCount = count
                )
            }

        val sorted = sortEntries(items, sortField, sortAscending)
        val parent = dir.parentFile
        if (parent != null && dir.absolutePath != "/" && parent.canRead()) {
            val parentEntry = FileEntry(
                name = "..",
                path = parent.absolutePath,
                isDirectory = true,
                sizeBytes = 0L,
                lastModifiedMs = 0L,
                extension = "DIR",
                category = FileCategory.PARENT
            )
            listOf(parentEntry) + sorted
        } else {
            sorted
        }
    }

    fun listZipEntries(
        zipPath: String,
        subPath: String,
        sortField: SortField,
        sortAscending: Boolean
    ): Result<List<FileEntry>> = runCatching {
        val normalizedSub = subPath.trim('/').let { if (it.isEmpty()) "" else "$it/" }
        val dirs = linkedMapOf<String, FileEntry>()
        val files = mutableListOf<FileEntry>()

        ZipFile(zipPath).use { zf ->
            val enum = zf.entries()
            while (enum.hasMoreElements()) {
                val entry = enum.nextElement()
                val rawName = entry.name.replace('\\', '/')
                if (normalizedSub.isNotEmpty() && !rawName.startsWith(normalizedSub)) continue
                val remainder = rawName.removePrefix(normalizedSub)
                if (remainder.isEmpty()) continue

                val slashIdx = remainder.indexOf('/')
                if (slashIdx >= 0) {
                    val folderName = remainder.substring(0, slashIdx)
                    if (folderName.isNotEmpty() && !dirs.containsKey(folderName)) {
                        val internalPath = "$normalizedSub$folderName"
                        dirs[folderName] = FileEntry(
                            name = folderName,
                            path = "$zipPath::$internalPath",
                            isDirectory = true,
                            sizeBytes = 0L,
                            lastModifiedMs = entry.time.coerceAtLeast(0L),
                            extension = "DIR",
                            category = FileCategory.DIR,
                            isWritable = false,
                            isVirtualZipEntry = true,
                            zipContainerPath = zipPath,
                            zipInternalPath = internalPath
                        )
                    }
                } else {
                    val ext = Formatters.extensionOf(remainder, false)
                    files.add(
                        FileEntry(
                            name = remainder,
                            path = "$zipPath::$rawName",
                            isDirectory = false,
                            sizeBytes = entry.size.coerceAtLeast(0L),
                            lastModifiedMs = entry.time.coerceAtLeast(0L),
                            extension = ext,
                            category = Formatters.categoryOf(remainder, false),
                            isWritable = false,
                            isVirtualZipEntry = true,
                            zipContainerPath = zipPath,
                            zipInternalPath = rawName,
                            compressedSizeBytes = entry.compressedSize.coerceAtLeast(0L)
                        )
                    )
                }
            }
        }

        val sorted = sortEntries(dirs.values + files, sortField, sortAscending)
        val parentInternal = if (normalizedSub.isEmpty()) null else {
            normalizedSub.trimEnd('/').substringBeforeLast('/', "")
        }
        val parentEntry = FileEntry(
            name = "..",
            path = if (parentInternal == null) File(zipPath).parent ?: defaultRootPath else "$zipPath::$parentInternal",
            isDirectory = true,
            sizeBytes = 0L,
            lastModifiedMs = 0L,
            extension = "DIR",
            category = FileCategory.PARENT,
            isVirtualZipEntry = parentInternal != null,
            zipContainerPath = if (parentInternal != null) zipPath else null,
            zipInternalPath = parentInternal
        )
        listOf(parentEntry) + sorted
    }

    fun sortEntries(
        items: Collection<FileEntry>,
        sortField: SortField,
        sortAscending: Boolean
    ): List<FileEntry> {
        val comparator = when (sortField) {
            SortField.NAME -> compareBy<FileEntry> { it.name.lowercase() }
            SortField.SIZE -> compareBy<FileEntry> { it.sizeBytes }.thenBy { it.name.lowercase() }
            SortField.DATE -> compareBy<FileEntry> { it.lastModifiedMs }.thenBy { it.name.lowercase() }
            SortField.TYPE -> compareBy<FileEntry> { it.extension.lowercase() }.thenBy { it.name.lowercase() }
        }
        val finalComparator = if (sortAscending) comparator else comparator.reversed()
        return items.sortedWith(
            compareByDescending<FileEntry> { it.isDirectory }.then(finalComparator)
        )
    }

    fun resolveNonConflictingFile(targetDir: File, desiredName: String): File {
        var candidate = File(targetDir, desiredName)
        if (!candidate.exists()) return candidate
        val dot = desiredName.lastIndexOf('.')
        val base = if (dot > 0) desiredName.substring(0, dot) else desiredName
        val ext = if (dot > 0) desiredName.substring(dot) else ""
        var i = 1
        while (candidate.exists()) {
            candidate = File(targetDir, "$base ($i)$ext")
            i++
        }
        return candidate
    }

    fun copyRecursive(source: File, targetDir: File, overwrite: Boolean = false): File {
        if (!targetDir.exists()) targetDir.mkdirs()
        val dest = if (overwrite) File(targetDir, source.name)
        else resolveNonConflictingFile(targetDir, source.name)

        if (source.isDirectory) {
            // Prevent copying a directory into itself
            val srcCanonical = source.canonicalPath
            val dstCanonical = targetDir.canonicalPath
            if (dstCanonical == srcCanonical || dstCanonical.startsWith("$srcCanonical${File.separator}")) {
                throw IllegalArgumentException("Tidak bisa menyalin folder ke dalam dirinya sendiri")
            }
            dest.mkdirs()
            source.listFiles()?.forEach { child ->
                copyRecursive(child, dest, overwrite)
            }
        } else {
            FileInputStream(source).use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                }
            }
        }
        return dest
    }

    fun moveRecursive(source: File, targetDir: File, overwrite: Boolean = false): File {
        if (!targetDir.exists()) targetDir.mkdirs()
        val dest = if (overwrite) File(targetDir, source.name)
        else resolveNonConflictingFile(targetDir, source.name)

        if (source.canonicalPath == dest.canonicalPath) return dest
        if (source.isDirectory) {
            val srcCanonical = source.canonicalPath
            val dstCanonical = targetDir.canonicalPath
            if (dstCanonical == srcCanonical || dstCanonical.startsWith("$srcCanonical${File.separator}")) {
                throw IllegalArgumentException("Tidak bisa memindahkan folder ke dalam dirinya sendiri")
            }
        }

        if (source.renameTo(dest)) return dest
        copyRecursive(source, targetDir, overwrite)
        if (!deleteRecursive(source)) {
            throw IllegalStateException("File tersalin tapi sumber gagal dihapus: ${source.name}")
        }
        return dest
    }

    fun deleteRecursive(target: File): Boolean {
        if (!target.exists()) return true
        return target.deleteRecursively()
    }

    fun createDirectory(parentPath: String, name: String): Result<File> = runCatching {
        val clean = name.trim()
        require(clean.isNotEmpty() && !clean.contains('/') && !clean.contains('\\')) {
            "Nama folder tidak valid"
        }
        val target = File(parentPath, clean)
        require(!target.exists()) { "Folder atau file sudah ada: $clean" }
        if (!target.mkdirs()) error("Gagal membuat folder: $clean")
        target
    }

    fun renameEntry(sourcePath: String, newName: String): Result<File> = runCatching {
        val clean = newName.trim()
        require(clean.isNotEmpty() && !clean.contains('/') && !clean.contains('\\')) {
            "Nama tidak valid"
        }
        val src = File(sourcePath)
        require(src.exists()) { "File tidak ditemukan" }
        val dst = File(src.parentFile, clean)
        require(!dst.exists() || src.canonicalPath == dst.canonicalPath) {
            "Nama sudah dipakai: $clean"
        }
        if (!src.renameTo(dst)) error("Gagal mengganti nama menjadi $clean")
        dst
    }

    fun createZip(
        sources: List<File>,
        outputZip: File,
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
        ZipOutputStream(BufferedOutputStream(FileOutputStream(outputZip))).use { zos ->
            allItems.forEachIndexed { idx, (file, entryName) ->
                onProgress(file.name, idx + 1, total)
                val entry = ZipEntry(entryName)
                zos.putNextEntry(entry)
                if (file.isFile) {
                    BufferedInputStream(FileInputStream(file)).use { bis ->
                        bis.copyTo(zos, bufferSize = 64 * 1024)
                    }
                }
                zos.closeEntry()
            }
        }
        outputZip
    }

    fun extractZip(
        zipFile: File,
        destDir: File,
        onProgress: (String, Int, Int) -> Unit = { _, _, _ -> }
    ): Result<Int> = runCatching {
        if (!destDir.exists()) destDir.mkdirs()
        val destCanonical = destDir.canonicalPath + File.separator

        val totalEntries = try {
            ZipFile(zipFile).use { it.size() }
        } catch (_: Exception) {
            1
        }.coerceAtLeast(1)

        var extracted = 0
        ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val outFile = File(destDir, entry.name)
                // Zip Slip protection
                if (!outFile.canonicalPath.startsWith(destCanonical)) {
                    throw SecurityException("Entri arsip berbahaya diblokir: ${entry.name}")
                }
                extracted++
                onProgress(entry.name, extracted, totalEntries)
                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    BufferedOutputStream(FileOutputStream(outFile)).use { bos ->
                        zis.copyTo(bos, bufferSize = 64 * 1024)
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        extracted
    }

    fun loadPreview(entry: FileEntry): PreviewContent {
        return try {
            if (entry.isVirtualZipEntry && entry.zipContainerPath != null && entry.zipInternalPath != null) {
                if (entry.isDirectory) return PreviewContent.Directory
                if (Formatters.isTextPreviewable(entry.extension)) {
                    ZipFile(entry.zipContainerPath).use { zf ->
                        val ze = zf.getEntry(entry.zipInternalPath)
                            ?: return PreviewContent.Error("Entri ZIP tidak ditemukan")
                        zf.getInputStream(ze).use { input ->
                            val maxBytes = 64 * 1024
                            val buf = ByteArray(maxBytes + 1)
                            val read = input.read(buf)
                            if (read <= 0) return PreviewContent.Text("", false)
                            val truncated = read > maxBytes
                            val len = read.coerceAtMost(maxBytes)
                            return PreviewContent.Text(String(buf, 0, len, Charsets.UTF_8), truncated)
                        }
                    }
                }
                return PreviewContent.Binary(
                    "File dalam arsip ZIP • ${Formatters.formatSize(entry.sizeBytes)} (terkompresi ${Formatters.formatSize(entry.compressedSizeBytes)})"
                )
            }

            if (entry.isDirectory) return PreviewContent.Directory
            val file = File(entry.path)
            if (!file.exists() || !file.canRead()) {
                return PreviewContent.Error("File tidak dapat dibaca")
            }

            if (Formatters.isZipArchive(entry.name)) {
                ZipFile(file).use { zf ->
                    var count = 0
                    var uncomp = 0L
                    var comp = 0L
                    val samples = mutableListOf<String>()
                    val en = zf.entries()
                    while (en.hasMoreElements()) {
                        val ze = en.nextElement()
                        count++
                        if (ze.size > 0) uncomp += ze.size
                        if (ze.compressedSize > 0) comp += ze.compressedSize
                        if (samples.size < 18) samples.add(ze.name)
                    }
                    return PreviewContent.Archive(count, uncomp, comp, samples)
                }
            }

            if (Formatters.isImagePreviewable(entry.extension)) {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, bounds)
                val targetMax = 720
                var sample = 1
                while (bounds.outWidth / sample > targetMax || bounds.outHeight / sample > targetMax) {
                    sample *= 2
                }
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                val bmp = BitmapFactory.decodeFile(file.absolutePath, opts)
                    ?: return PreviewContent.Error("Gagal mendekode gambar")
                return PreviewContent.Image(bmp, bounds.outWidth, bounds.outHeight)
            }

            if (Formatters.isTextPreviewable(entry.extension)) {
                val maxBytes = 64 * 1024
                FileInputStream(file).use { fis ->
                    val buf = ByteArray(maxBytes + 1)
                    val read = fis.read(buf)
                    if (read <= 0) return PreviewContent.Text("", false)
                    val truncated = read > maxBytes
                    val len = read.coerceAtMost(maxBytes)
                    return PreviewContent.Text(String(buf, 0, len, Charsets.UTF_8), truncated)
                }
            }

            val mime = Formatters.guessMimeType(entry.extension)
            PreviewContent.Binary("MIME: $mime • Ukuran: ${Formatters.formatSize(entry.sizeBytes)}")
        } catch (e: Exception) {
            PreviewContent.Error(e.message ?: "Gagal memuat preview")
        }
    }
}
