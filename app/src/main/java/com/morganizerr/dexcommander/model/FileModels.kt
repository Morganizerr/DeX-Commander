package com.morganizerr.dexcommander.model

import android.graphics.Bitmap

enum class PaneSide { LEFT, RIGHT }

enum class ViewMode { DETAILS, GRID }

data class ExplorerTabItem(
    val id: String,
    val path: String,
    val title: String
)

enum class SortField(val label: String) {
    NAME("Name"),
    DATE("Date modified"),
    TYPE("Type"),
    SIZE("Size")
}

enum class FileCategory {
    PARENT,
    DIR,
    ZIP,
    APK,
    IMAGE,
    VIDEO,
    AUDIO,
    CODE,
    DOC,
    OTHER
}

data class FileEntry(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModifiedMs: Long,
    val extension: String,
    val category: FileCategory,
    val isHidden: Boolean = name.startsWith("."),
    val isReadable: Boolean = true,
    val isWritable: Boolean = true,
    val childCount: Int? = null,
    val isVirtualZipEntry: Boolean = false,
    val zipContainerPath: String? = null,
    val zipInternalPath: String? = null,
    val compressedSizeBytes: Long = 0L
)

data class PaneState(
    val side: PaneSide,
    val currentPath: String,
    val activeZipPath: String? = null,
    val zipSubPath: String = "",
    val entries: List<FileEntry> = emptyList(),
    val selectedPaths: Set<String> = emptySet(),
    val cursorIndex: Int = 0,
    val anchorIndex: Int = 0,
    val searchQuery: String = "",
    val sortField: SortField = SortField.NAME,
    val sortAscending: Boolean = true,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val historyBack: List<String> = emptyList(),
    val historyForward: List<String> = emptyList()
) {
    val isInsideZip: Boolean get() = activeZipPath != null

    val displayPath: String
        get() = if (activeZipPath != null) {
            if (zipSubPath.isBlank()) activeZipPath else "$activeZipPath::$zipSubPath"
        } else currentPath

    val visibleEntries: List<FileEntry>
        get() {
            val base = if (isInsideZip) entries else entries.filter { it.category != FileCategory.PARENT }
            return if (searchQuery.isBlank()) base else {
                val q = searchQuery.trim().lowercase()
                base.filter { it.category == FileCategory.PARENT || it.name.lowercase().contains(q) }
            }
        }
}

enum class ClipboardMode { COPY, CUT }

data class ClipboardState(
    val mode: ClipboardMode,
    val sourcePaths: List<String>,
    val sourcePane: PaneSide
)

sealed class PreviewContent {
    data object Empty : PreviewContent()
    data object Directory : PreviewContent()
    data class Text(val content: String, val truncated: Boolean) : PreviewContent()
    data class Image(val bitmap: Bitmap, val width: Int, val height: Int) : PreviewContent()
    data class Archive(
        val formatLabel: String,
        val entryCount: Int,
        val totalUncompressed: Long,
        val totalCompressed: Long,
        val sampleEntries: List<String>
    ) : PreviewContent()
    data class ApkInfo(
        val appLabel: String,
        val packageName: String,
        val versionName: String,
        val versionCode: Long
    ) : PreviewContent()
    data class Binary(val description: String) : PreviewContent()
    data class Error(val message: String) : PreviewContent()
}

data class PreviewState(
    val entry: FileEntry? = null,
    val content: PreviewContent = PreviewContent.Empty,
    val isLoading: Boolean = false
)

data class OperationStatus(
    val title: String,
    val currentFile: String,
    val done: Int,
    val total: Int,
    val isActive: Boolean = true
)

data class QuickBookmark(
    val label: String,
    val path: String,
    val isPinned: Boolean = false
)

data class StorageStats(
    val totalBytes: Long,
    val freeBytes: Long
) {
    val usedBytes: Long get() = (totalBytes - freeBytes).coerceAtLeast(0L)
    val usedFraction: Float get() = if (totalBytes > 0L) (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
}
