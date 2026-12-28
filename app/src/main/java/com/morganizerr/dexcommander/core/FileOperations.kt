package com.morganizerr.dexcommander.core

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Environment
import android.os.StatFs
import com.morganizerr.dexcommander.model.FileCategory
import com.morganizerr.dexcommander.model.FileEntry
import com.morganizerr.dexcommander.model.PreviewContent
import com.morganizerr.dexcommander.model.SortField
import com.morganizerr.dexcommander.model.StorageStats
import org.apache.commons.compress.archivers.sevenz.SevenZFile
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream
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

    fun loadThumbnail(path: String, maxSizePx: Int = 180): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            var sample = 1
            while (bounds.outWidth / sample > maxSizePx || bounds.outHeight / sample > maxSizePx) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeFile(path, opts)
        } catch (_: Exception) {
            null
        }
    }

    fun listDirectory(
        path: String,
        showHidden: Boolean,
        sortField: SortField,
        sortAscending: Boolean
    ): Result<List<FileEntry>> = runCatching {
        val dir = File(path)
        if (!dir.exists()) error("Folder not found: $path")
        if (!dir.isDirectory) error("Not a folder: $path")
        val raw = dir.listFiles() ?: error("Access denied by Android: $path")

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
            val srcCanonical = source.canonicalPath
            val dstCanonical = targetDir.canonicalPath
            if (dstCanonical == srcCanonical || dstCanonical.startsWith("$srcCanonical${File.separator}")) {
                throw IllegalArgumentException("Cannot copy a folder into itself")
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
                throw IllegalArgumentException("Cannot move a folder into itself")
            }
        }

        if (source.renameTo(dest)) return dest
        copyRecursive(source, targetDir, overwrite)
        if (!deleteRecursive(source)) {
            throw IllegalStateException("Copied but failed to remove source: ${source.name}")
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
            "Invalid folder name"
        }
        val target = File(parentPath, clean)
        require(!target.exists()) { "Already exists: $clean" }
        if (!target.mkdirs()) error("Failed to create folder: $clean")
        target
    }

    fun renameEntry(sourcePath: String, newName: String): Result<File> = runCatching {
        val clean = newName.trim()
        require(clean.isNotEmpty() && !clean.contains('/') && !clean.contains('\\')) {
            "Invalid name"
        }
        val src = File(sourcePath)
        require(src.exists()) { "File not found" }
        val dst = File(src.parentFile, clean)
        require(!dst.exists() || src.canonicalPath == dst.canonicalPath) {
            "Name already in use: $clean"
        }
        if (!src.renameTo(dst)) error("Failed to rename to $clean")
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
    ): Result<Int> = extractArchive(zipFile, destDir, onProgress)

    fun extractArchive(
        archiveFile: File,
        destDir: File,
        onProgress: (String, Int, Int) -> Unit = { _, _, _ -> }
    ): Result<Int> = runCatching {
        if (!destDir.exists()) destDir.mkdirs()
        val destCanonical = destDir.canonicalPath + File.separator
        val ext = Formatters.extensionOf(archiveFile.name, false)

        when (ext) {
            "zip", "jar", "aar" -> extractZipImpl(archiveFile, destDir, destCanonical, onProgress)
            "tar" -> extractTarStream(BufferedInputStream(FileInputStream(archiveFile)), destDir, destCanonical, onProgress)
            "tar.gz", "tgz" -> GzipCompressorInputStream(BufferedInputStream(FileInputStream(archiveFile))).use { gzis ->
                extractTarStream(gzis, destDir, destCanonical, onProgress)
            }
            "gz" -> {
                val outName = archiveFile.name.removeSuffix(".gz").ifBlank { "extracted" }
                val outFile = File(destDir, outName)
                if (!outFile.canonicalPath.startsWith(destCanonical)) {
                    throw SecurityException("Unsafe archive path blocked: $outName")
                }
                onProgress(outName, 1, 1)
                GzipCompressorInputStream(BufferedInputStream(FileInputStream(archiveFile))).use { gzis ->
                    BufferedOutputStream(FileOutputStream(outFile)).use { bos ->
                        gzis.copyTo(bos, bufferSize = 64 * 1024)
                    }
                }
                1
            }
            "7z" -> extract7zImpl(archiveFile, destDir, destCanonical, onProgress)
            else -> error("Unsupported archive format: $ext")
        }
    }

    private fun extractZipImpl(
        zipFile: File,
        destDir: File,
        destCanonical: String,
        onProgress: (String, Int, Int) -> Unit
    ): Int {
        val totalEntries = try {
            ZipFile(zipFile).use { it.size() }
        } catch (_: Exception) { 1 }.coerceAtLeast(1)

        var extracted = 0
        ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val outFile = File(destDir, entry.name)
                if (!outFile.canonicalPath.startsWith(destCanonical)) {
                    throw SecurityException("Unsafe archive entry blocked: ${entry.name}")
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
        return extracted
    }

    private fun extractTarStream(
        inputStream: java.io.InputStream,
        destDir: File,
        destCanonical: String,
        onProgress: (String, Int, Int) -> Unit
    ): Int {
        var extracted = 0
        TarArchiveInputStream(inputStream).use { tis ->
            var entry = tis.nextEntry
            while (entry != null) {
                val outFile = File(destDir, entry.name)
                if (!outFile.canonicalPath.startsWith(destCanonical)) {
                    throw SecurityException("Unsafe archive entry blocked: ${entry.name}")
                }
                extracted++
                onProgress(entry.name, extracted, extracted)
                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else if (entry.isFile) {
                    outFile.parentFile?.mkdirs()
                    BufferedOutputStream(FileOutputStream(outFile)).use { bos ->
                        tis.copyTo(bos, bufferSize = 64 * 1024)
                    }
                }
                entry = tis.nextEntry
            }
        }
        return extracted
    }

    private fun extract7zImpl(
        archiveFile: File,
        destDir: File,
        destCanonical: String,
        onProgress: (String, Int, Int) -> Unit
    ): Int {
        var extracted = 0
        SevenZFile.Builder().setFile(archiveFile).get().use { sz ->
            var entry = sz.nextEntry
            while (entry != null) {
                val outFile = File(destDir, entry.name)
                if (!outFile.canonicalPath.startsWith(destCanonical)) {
                    throw SecurityException("Unsafe archive entry blocked: ${entry.name}")
                }
                extracted++
                onProgress(entry.name, extracted, extracted)
                if (entry.isDirectory) {
                    outFile.mkdirs()
                } else {
                    outFile.parentFile?.mkdirs()
                    BufferedOutputStream(FileOutputStream(outFile)).use { bos ->
                        val buf = ByteArray(64 * 1024)
                        while (true) {
                            val read = sz.read(buf)
                            if (read <= 0) break
                            bos.write(buf, 0, read)
                        }
                    }
                }
                entry = sz.nextEntry
            }
        }
        return extracted
    }

    fun loadPreview(entry: FileEntry): PreviewContent {
        return try {
            if (entry.isVirtualZipEntry && entry.zipContainerPath != null && entry.zipInternalPath != null) {
                if (entry.isDirectory) return PreviewContent.Directory
                if (Formatters.isTextPreviewable(entry.extension)) {
                    ZipFile(entry.zipContainerPath).use { zf ->
                        val ze = zf.getEntry(entry.zipInternalPath)
                            ?: return PreviewContent.Error("ZIP entry not found")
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
                    "Inside ZIP • ${Formatters.formatSize(entry.sizeBytes)} (compressed ${Formatters.formatSize(entry.compressedSizeBytes)})"
                )
            }

            if (entry.isDirectory) return PreviewContent.Directory
            val file = File(entry.path)
            if (!file.exists() || !file.canRead()) {
                return PreviewContent.Error("Cannot read file")
            }

            val ext = Formatters.extensionOf(entry.name, false)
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
                    return PreviewContent.Archive("ZIP", count, uncomp, comp, samples)
                }
            }

            if (ext == "7z") {
                SevenZFile.Builder().setFile(file).get().use { sz ->
                    var count = 0
                    var uncomp = 0L
                    val samples = mutableListOf<String>()
                    var e = sz.nextEntry
                    while (e != null) {
                        count++
                        if (e.size > 0) uncomp += e.size
                        if (samples.size < 18) samples.add(e.name)
                        e = sz.nextEntry
                    }
                    return PreviewContent.Archive("7Z", count, uncomp, file.length(), samples)
                }
            }

            if (ext == "tar" || ext == "tar.gz" || ext == "tgz") {
                val rawStream: java.io.InputStream = if (ext == "tar") {
                    BufferedInputStream(FileInputStream(file))
                } else {
                    GzipCompressorInputStream(BufferedInputStream(FileInputStream(file)))
                }
                TarArchiveInputStream(rawStream).use { tis ->
                    var count = 0
                    var uncomp = 0L
                    val samples = mutableListOf<String>()
                    var e = tis.nextEntry
                    while (e != null) {
                        count++
                        if (e.size > 0) uncomp += e.size
                        if (samples.size < 18) samples.add(e.name)
                        e = tis.nextEntry
                    }
                    val fmt = if (ext == "tar") "TAR" else "TAR.GZ"
                    return PreviewContent.Archive(fmt, count, uncomp, file.length(), samples)
                }
            }

            if (ext == "gz") {
                return PreviewContent.Archive(
                    formatLabel = "GZ",
                    entryCount = 1,
                    totalUncompressed = file.length(),
                    totalCompressed = file.length(),
                    sampleEntries = listOf(file.name.removeSuffix(".gz").ifBlank { file.name })
                )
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
                    ?: return PreviewContent.Error("Failed to decode image")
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
            PreviewContent.Binary("MIME: $mime • Size: ${Formatters.formatSize(entry.sizeBytes)}")
        } catch (e: Exception) {
            PreviewContent.Error(e.message ?: "Failed to load preview")
        }
    }
}
