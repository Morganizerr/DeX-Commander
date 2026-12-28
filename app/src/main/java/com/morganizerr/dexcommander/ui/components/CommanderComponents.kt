package com.morganizerr.dexcommander.ui.components

import android.content.ClipData
import android.content.ClipDescription
import android.graphics.Bitmap
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.draganddrop.dragAndDropSource
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.DragAndDropTransferData
import androidx.compose.ui.draganddrop.mimeTypes
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.RestoreFromTrash
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SubdirectoryArrowLeft
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morganizerr.dexcommander.core.FileHashes
import com.morganizerr.dexcommander.core.FileOperations
import com.morganizerr.dexcommander.core.Formatters
import com.morganizerr.dexcommander.model.FileCategory
import com.morganizerr.dexcommander.model.FileEntry
import com.morganizerr.dexcommander.model.PaneState
import com.morganizerr.dexcommander.model.PreviewContent
import com.morganizerr.dexcommander.model.PreviewState
import com.morganizerr.dexcommander.model.QuickBookmark
import com.morganizerr.dexcommander.model.SortField
import com.morganizerr.dexcommander.model.ViewMode
import com.morganizerr.dexcommander.ui.theme.CommanderColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class EntryContextCallbacks(
    val onOpen: (FileEntry) -> Unit,
    val onEditText: (FileEntry) -> Unit,
    val onBrowseZip: (FileEntry) -> Unit,
    val onExtractHere: (FileEntry) -> Unit,
    val onCompressZip: (FileEntry) -> Unit,
    val onCopyPath: (FileEntry) -> Unit,
    val onCopy: (FileEntry) -> Unit,
    val onCut: (FileEntry) -> Unit,
    val onRename: (FileEntry) -> Unit,
    val onBatchRename: () -> Unit,
    val onRestore: (FileEntry) -> Unit,
    val onDelete: (FileEntry) -> Unit,
    val onPinToggle: (FileEntry) -> Unit
)

@Composable
fun CommandBarButton(
    icon: ImageVector,
    label: String? = null,
    tint: Color = CommanderColors.TextPrimary,
    active: Boolean = false,
    enabled: Boolean = true,
    trailingIcon: ImageVector? = null,
    onClick: () -> Unit
) {
    var hovered by remember { mutableStateOf(false) }
    val bg = when {
        active -> CommanderColors.BgRowSelected
        hovered && enabled -> CommanderColors.BgRowHover
        else -> Color.Transparent
    }
    val contentAlpha = if (enabled) 1f else 0.35f

    Row(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val ev = awaitPointerEvent()
                        when (ev.type) {
                            PointerEventType.Enter -> hovered = true
                            PointerEventType.Exit -> hovered = false
                        }
                    }
                }
            }
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = if (label == null) 9.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint.copy(alpha = contentAlpha),
            modifier = Modifier.size(18.dp)
        )
        if (label != null) {
            Text(
                text = label,
                color = (if (active) CommanderColors.TextPrimary else tint).copy(alpha = contentAlpha),
                fontSize = 12.sp,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1
            )
        }
        if (trailingIcon != null) {
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = CommanderColors.TextMuted.copy(alpha = contentAlpha),
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
fun SidebarNavigationPane(
    bookmarks: List<QuickBookmark>,
    currentPath: String,
    isInsideZip: Boolean,
    compact: Boolean = false,
    headerContent: (@Composable () -> Unit)? = null,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val defaultItems = remember(bookmarks) { bookmarks.filterNot { it.isPinned } }
    val pinnedItems = remember(bookmarks) { bookmarks.filter { it.isPinned } }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(CommanderColors.BgSidebar)
            .padding(horizontal = if (compact) 4.dp else 10.dp, vertical = 10.dp)
    ) {
        if (headerContent != null) {
            headerContent()
            Spacer(Modifier.height(10.dp))
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            defaultItems.forEach { bm ->
                val isSelected = !isInsideZip && currentPath == bm.path
                val dotColor = sidebarDotColorFor(bm.label)
                SidebarItemRow(
                    label = bm.label,
                    icon = sidebarIconFor(bm.label, false),
                    iconTint = if (isSelected) Color.White else CommanderColors.AccentCyan,
                    dotColor = dotColor,
                    showChevron = bm.label != "Trash" && bm.label != "Internal",
                    selected = isSelected,
                    compact = compact,
                    onClick = { onNavigate(bm.path) }
                )
            }

            if (pinnedItems.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(
                    color = CommanderColors.BorderSubtle,
                    modifier = Modifier.padding(horizontal = if (compact) 4.dp else 6.dp)
                )
                Spacer(Modifier.height(6.dp))
                if (!compact) {
                    Text(
                        text = "Pinned",
                        color = CommanderColors.TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                pinnedItems.forEach { bm ->
                    val isSelected = !isInsideZip && currentPath == bm.path
                    SidebarItemRow(
                        label = bm.label,
                        icon = Icons.Default.PushPin,
                        iconTint = if (isSelected) Color.White else CommanderColors.AccentAmber,
                        dotColor = null,
                        showChevron = false,
                        selected = isSelected,
                        compact = compact,
                        onClick = { onNavigate(bm.path) }
                    )
                }
            }
        }
    }
}

private fun sidebarDotColorFor(label: String): Color? = when (label) {
    "Documents" -> Color(0xFFFF5F57)
    "Pictures" -> Color(0xFF2E9DF7)
    "DCIM" -> Color(0xFFAF52DE)
    "Music" -> Color(0xFF34C759)
    "Trash" -> Color(0xFFFFB020)
    else -> null
}

@Composable
private fun SidebarItemRow(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    dotColor: Color?,
    showChevron: Boolean,
    selected: Boolean,
    compact: Boolean,
    onClick: () -> Unit
) {
    var hovered by remember { mutableStateOf(false) }
    val rowBg = when {
        selected -> CommanderColors.AccentCyan
        hovered -> CommanderColors.BgRowHover
        else -> Color.Transparent
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(rowBg)
            .pointerInput(label) {
                awaitPointerEventScope {
                    while (true) {
                        val ev = awaitPointerEvent()
                        when (ev.type) {
                            PointerEventType.Enter -> hovered = true
                            PointerEventType.Exit -> hovered = false
                        }
                    }
                }
            }
            .clickable(onClick = onClick)
            .padding(horizontal = if (compact) 0.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (compact) Arrangement.Center else Arrangement.Start
    ) {
        if (!compact) {
            if (showChevron) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = if (selected) Color.White.copy(alpha = 0.85f) else CommanderColors.TextMuted.copy(alpha = 0.7f),
                    modifier = Modifier.size(13.dp)
                )
            } else {
                Spacer(Modifier.width(13.dp))
            }
            Spacer(Modifier.width(3.dp))
        }
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(16.dp)
        )
        if (!compact) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                color = if (selected) Color.White else CommanderColors.TextPrimary,
                fontSize = 12.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (dotColor != null && !selected) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(dotColor)
                )
            }
        }
    }
}

private fun sidebarIconFor(label: String, isPinned: Boolean): ImageVector {
    if (isPinned) return Icons.Default.PushPin
    return when (label) {
        "Home" -> Icons.Default.Home
        "Internal" -> Icons.Default.Storage
        "Download" -> Icons.Default.Download
        "Documents" -> Icons.Default.Description
        "Pictures" -> Icons.Default.Image
        "DCIM" -> Icons.Default.CameraAlt
        "Music" -> Icons.Default.MusicNote
        "Trash" -> Icons.Default.DeleteOutline
        else -> Icons.Default.Folder
    }
}

private const val DX_DRAG_LABEL = "dx_archiver_paths"
private const val DRAG_HOLD_DELAY_MS = 220L

@OptIn(ExperimentalFoundationApi::class)
private fun Modifier.delayedMultiDragSource(
    enabled: Boolean,
    dragPathsState: State<List<String>>
): Modifier {
    if (!enabled) return this
    return this.dragAndDropSource {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val downTime = down.uptimeMillis
            val downPos = down.position
            val dragThresholdPx = viewConfiguration.touchSlop.coerceAtLeast(12f) * 2.5f
            while (true) {
                val event = awaitPointerEvent()
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (!change.pressed) break
                val elapsed = change.uptimeMillis - downTime
                val movedDistance = (change.position - downPos).getDistance()
                if (elapsed >= DRAG_HOLD_DELAY_MS && movedDistance >= dragThresholdPx) {
                    val paths = dragPathsState.value.distinct().filter { it.isNotBlank() }
                    if (paths.isNotEmpty()) {
                        change.consume()
                        startTransfer(
                            DragAndDropTransferData(
                                clipData = ClipData.newPlainText(DX_DRAG_LABEL, paths.joinToString("\n"))
                            )
                        )
                    }
                    break
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FilePanePanel(
    pane: PaneState,
    isActive: Boolean,
    showPaneLabel: Boolean,
    viewMode: ViewMode,
    pinnedPaths: Set<String>,
    isInsideTrash: Boolean = false,
    contextCallbacks: EntryContextCallbacks,
    onActivate: () -> Unit,
    onUp: () -> Unit,
    onSortClick: (SortField) -> Unit,
    onEntryClick: (FileEntry, Int) -> Unit,
    onEntryDoubleClick: (FileEntry) -> Unit,
    onToggleSelect: (FileEntry, Int) -> Unit,
    onContextFocus: (FileEntry, Int) -> Unit,
    onDropPaths: (List<String>) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val hasMultiSelect = pane.selectedPaths.isNotEmpty()
    var isDragTarget by remember { mutableStateOf(false) }

    val dropTarget = remember(pane.currentPath, pane.isInsideZip, onDropPaths) {
        object : DragAndDropTarget {
            override fun onEntered(event: DragAndDropEvent) {
                if (!pane.isInsideZip) isDragTarget = true
            }
            override fun onExited(event: DragAndDropEvent) {
                isDragTarget = false
            }
            override fun onEnded(event: DragAndDropEvent) {
                isDragTarget = false
            }
            override fun onDrop(event: DragAndDropEvent): Boolean {
                isDragTarget = false
                if (pane.isInsideZip) return false
                val clip = event.toAndroidDragEvent().clipData ?: return false
                val itemCount = clip.itemCount
                if (itemCount <= 0) return false
                val paths = buildList {
                    for (i in 0 until itemCount) {
                        val txt = clip.getItemAt(i).text?.toString().orEmpty()
                        txt.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.forEach(::add)
                    }
                }
                if (paths.isEmpty()) return false
                onDropPaths(paths)
                return true
            }
        }
    }

    val baseModifier = if (showPaneLabel) {
        modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isDragTarget) CommanderColors.AccentCyan.copy(alpha = 0.08f) else CommanderColors.BgPane)
            .border(
                width = if (isDragTarget) 2.dp else 1.dp,
                color = when {
                    isDragTarget -> CommanderColors.AccentCyan
                    isActive -> CommanderColors.BorderActive.copy(alpha = 0.50f)
                    else -> CommanderColors.BorderSubtle
                },
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onActivate)
    } else {
        modifier
            .fillMaxHeight()
            .background(if (isDragTarget) CommanderColors.AccentCyan.copy(alpha = 0.08f) else CommanderColors.BgPane)
            .border(
                width = if (isDragTarget) 2.dp else 0.dp,
                color = if (isDragTarget) CommanderColors.AccentCyan else Color.Transparent
            )
            .clickable(onClick = onActivate)
    }

    val containerModifier = baseModifier.dragAndDropTarget(
        shouldStartDragAndDrop = { event ->
            !pane.isInsideZip && event.mimeTypes().contains(ClipDescription.MIMETYPE_TEXT_PLAIN)
        },
        target = dropTarget
    )

    Column(modifier = containerModifier) {
        if (isDragTarget) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CommanderColors.AccentCyan.copy(alpha = 0.16f))
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                val destName = if (pane.currentPath == FileOperations.defaultRootPath) "Internal" else File(pane.currentPath).name
                Text(
                    text = "Drop to move to $destName",
                    color = CommanderColors.AccentCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        if (showPaneLabel) {
            val folderLabel = when {
                pane.isInsideZip -> File(pane.activeZipPath ?: "").name
                pane.currentPath == FileOperations.defaultRootPath -> "Internal"
                else -> File(pane.currentPath).name.ifBlank { "Internal" }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isActive) CommanderColors.BgRowSelected.copy(alpha = 0.55f) else CommanderColors.BgPaneHeader)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (pane.isInsideZip) Icons.Default.Archive else Icons.Default.Folder,
                        contentDescription = null,
                        tint = if (pane.isInsideZip) CommanderColors.AccentAmber else CommanderColors.AccentFolder,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = folderLabel,
                        color = CommanderColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = if (pane.side.name == "LEFT") "Panel 1" else "Panel 2",
                    color = if (isActive) CommanderColors.AccentCyan else CommanderColors.TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            HorizontalDivider(color = CommanderColors.BorderSubtle, thickness = 1.dp)
        }

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val showDate = maxWidth >= 560.dp
            val showType = maxWidth >= 420.dp

            Column(modifier = Modifier.fillMaxSize()) {
                if (viewMode == ViewMode.DETAILS) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (hasMultiSelect) {
                            Spacer(Modifier.width(28.dp))
                        }
                        SortHeaderCell("Name", SortField.NAME, pane, showDivider = showDate || showType, modifier = Modifier.weight(1f)) {
                            onSortClick(SortField.NAME)
                        }
                        if (showDate) {
                            SortHeaderCell("Date modified", SortField.DATE, pane, showDivider = showType, modifier = Modifier.width(138.dp)) {
                                onSortClick(SortField.DATE)
                            }
                        }
                        if (showType) {
                            SortHeaderCell("Type", SortField.TYPE, pane, showDivider = true, modifier = Modifier.width(94.dp)) {
                                onSortClick(SortField.TYPE)
                            }
                        }
                        SortHeaderCell("Size", SortField.SIZE, pane, showDivider = false, modifier = Modifier.width(72.dp), alignEnd = true) {
                            onSortClick(SortField.SIZE)
                        }
                    }
                    HorizontalDivider(color = CommanderColors.BorderSubtle, thickness = 1.dp)
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                pane.isLoading -> {
                    CircularProgressIndicator(
                        color = CommanderColors.AccentCyan,
                        modifier = Modifier.align(Alignment.Center).size(26.dp),
                        strokeWidth = 2.dp
                    )
                }
                pane.errorMessage != null -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = pane.errorMessage,
                            color = CommanderColors.AccentRed,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Go up one folder",
                            color = CommanderColors.AccentCyan,
                            fontSize = 12.sp,
                            modifier = Modifier.clickable { onUp() }
                        )
                    }
                }
                pane.visibleEntries.isEmpty() -> {
                    Text(
                        text = "This folder is empty",
                        color = CommanderColors.TextMuted,
                        fontSize = 13.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                viewMode == ViewMode.GRID -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 136.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(pane.visibleEntries, key = { _, it -> it.path }) { idx, entry ->
                            val isSelected = entry.path in pane.selectedPaths
                            val isCursor = isActive && idx == pane.cursorIndex
                            val dragPaths = if (isSelected) pane.selectedPaths.toList() else listOf(entry.path)
                            FileGridItem(
                                entry = entry,
                                isSelected = isSelected,
                                isCursor = isCursor,
                                isPinned = entry.path in pinnedPaths,
                                isInsideZip = pane.isInsideZip,
                                isInsideTrash = isInsideTrash,
                                multiCount = pane.selectedPaths.size,
                                dragPaths = dragPaths,
                                contextCallbacks = contextCallbacks,
                                onClick = { onEntryClick(entry, idx) },
                                onDoubleClick = { onEntryDoubleClick(entry) },
                                onLongClick = { onToggleSelect(entry, idx) },
                                onContextFocus = { onContextFocus(entry, idx) }
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        itemsIndexed(pane.visibleEntries, key = { _, it -> it.path }) { idx, entry ->
                            val isSelected = entry.path in pane.selectedPaths
                            val isCursor = isActive && idx == pane.cursorIndex
                            val dragPaths = if (isSelected) pane.selectedPaths.toList() else listOf(entry.path)
                            FileRow(
                                entry = entry,
                                isSelected = isSelected,
                                isCursor = isCursor,
                                showCheckbox = hasMultiSelect,
                                showDate = showDate,
                                showType = showType,
                                isPinned = entry.path in pinnedPaths,
                                isInsideZip = pane.isInsideZip,
                                isInsideTrash = isInsideTrash,
                                multiCount = pane.selectedPaths.size,
                                dragPaths = dragPaths,
                                contextCallbacks = contextCallbacks,
                                onClick = { onEntryClick(entry, idx) },
                                onDoubleClick = { onEntryDoubleClick(entry) },
                                onToggleSelect = { onToggleSelect(entry, idx) },
                                onContextFocus = { onContextFocus(entry, idx) }
                            )
                        }
                    }
                }
                }
            }
        }
        }
    }
}

@Composable
private fun EntryContextMenu(
    expanded: Boolean,
    entry: FileEntry,
    isPinned: Boolean,
    isInsideZip: Boolean,
    isInsideTrash: Boolean,
    multiCount: Int,
    callbacks: EntryContextCallbacks,
    onDismiss: () -> Unit
) {
    if (entry.category == FileCategory.PARENT) return
    val isArchive = !entry.isDirectory && Formatters.isSupportedArchive(entry.name) && !entry.isVirtualZipEntry
    val isZip = !entry.isDirectory && Formatters.isZipArchive(entry.name) && !entry.isVirtualZipEntry
    val isText = !entry.isDirectory && Formatters.isTextPreviewable(entry.extension) && !entry.isVirtualZipEntry

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = Modifier.background(CommanderColors.BgCard)
    ) {
        if (!entry.isVirtualZipEntry) {
            DropdownMenuItem(
                text = {
                    Text(
                        if (entry.category == FileCategory.APK) "Install APK" else "Open",
                        color = CommanderColors.TextPrimary,
                        fontSize = 13.sp
                    )
                },
                onClick = { onDismiss(); callbacks.onOpen(entry) }
            )
        }
        if (isText) {
            DropdownMenuItem(
                text = { Text("Edit Text", color = CommanderColors.AccentCyan, fontSize = 13.sp) },
                onClick = { onDismiss(); callbacks.onEditText(entry) }
            )
        }
        if (isZip) {
            DropdownMenuItem(
                text = { Text("Browse Archive", color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                onClick = { onDismiss(); callbacks.onBrowseZip(entry) }
            )
        }
        if (isArchive) {
            DropdownMenuItem(
                text = { Text("Extract Here", color = CommanderColors.AccentGreen, fontSize = 13.sp) },
                onClick = { onDismiss(); callbacks.onExtractHere(entry) }
            )
        }
        if (!entry.isVirtualZipEntry) {
            DropdownMenuItem(
                text = { Text("Copy Path", color = CommanderColors.AccentCyan, fontSize = 13.sp) },
                onClick = { onDismiss(); callbacks.onCopyPath(entry) }
            )
        }
        if (!isInsideZip) {
            HorizontalDivider(color = CommanderColors.BorderSubtle)
            if (isInsideTrash) {
                DropdownMenuItem(
                    text = { Text("Restore from Trash", color = CommanderColors.AccentGreen, fontSize = 13.sp) },
                    onClick = { onDismiss(); callbacks.onRestore(entry) }
                )
            }
            DropdownMenuItem(
                text = { Text("Copy", color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                onClick = { onDismiss(); callbacks.onCopy(entry) }
            )
            DropdownMenuItem(
                text = { Text("Cut", color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                onClick = { onDismiss(); callbacks.onCut(entry) }
            )
            DropdownMenuItem(
                text = { Text("Compress Archive", color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                onClick = { onDismiss(); callbacks.onCompressZip(entry) }
            )
            if (multiCount > 1) {
                DropdownMenuItem(
                    text = { Text("Batch Rename ($multiCount)", color = CommanderColors.AccentAmber, fontSize = 13.sp) },
                    onClick = { onDismiss(); callbacks.onBatchRename() }
                )
            } else {
                DropdownMenuItem(
                    text = { Text("Rename", color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                    onClick = { onDismiss(); callbacks.onRename(entry) }
                )
            }
            if (entry.isDirectory) {
                DropdownMenuItem(
                    text = {
                        Text(
                            if (isPinned) "Unpin from Sidebar" else "Pin to Sidebar",
                            color = CommanderColors.AccentAmber,
                            fontSize = 13.sp
                        )
                    },
                    onClick = { onDismiss(); callbacks.onPinToggle(entry) }
                )
            }
            HorizontalDivider(color = CommanderColors.BorderSubtle)
            DropdownMenuItem(
                text = { Text("Delete", color = CommanderColors.AccentRed, fontSize = 13.sp) },
                onClick = { onDismiss(); callbacks.onDelete(entry) }
            )
        }
    }
}

@Composable
private fun SortHeaderCell(
    label: String,
    field: SortField,
    pane: PaneState,
    showDivider: Boolean,
    modifier: Modifier,
    alignEnd: Boolean = false,
    onClick: () -> Unit
) {
    val active = pane.sortField == field
    Row(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start
    ) {
        Text(
            text = label,
            color = if (active) CommanderColors.TextPrimary else CommanderColors.TextMuted,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (active) {
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = if (pane.sortAscending) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = CommanderColors.TextSecondary,
                modifier = Modifier.size(14.dp)
            )
        }
        if (showDivider) {
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(14.dp)
                    .background(CommanderColors.Border)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileRow(
    entry: FileEntry,
    isSelected: Boolean,
    isCursor: Boolean,
    showCheckbox: Boolean,
    showDate: Boolean,
    showType: Boolean,
    isPinned: Boolean,
    isInsideZip: Boolean,
    isInsideTrash: Boolean,
    multiCount: Int,
    dragPaths: List<String>,
    contextCallbacks: EntryContextCallbacks,
    onClick: () -> Unit,
    onDoubleClick: () -> Unit,
    onToggleSelect: () -> Unit,
    onContextFocus: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val canDrag = !isInsideZip && entry.category != FileCategory.PARENT && !entry.isVirtualZipEntry
    val dragPathsState = rememberUpdatedState(dragPaths)
    var hovered by remember { mutableStateOf(false) }

    val bg = when {
        isSelected -> CommanderColors.BgRowSelected
        hovered -> CommanderColors.BgRowHover
        isCursor -> CommanderColors.BgRowCursor
        else -> Color.Transparent
    }
    val (icon, tint) = iconForCategory(entry.category)

    val typeLabel = when {
        entry.category == FileCategory.PARENT -> ""
        entry.isDirectory -> "Folder"
        entry.category == FileCategory.ZIP -> "${entry.extension.uppercase().ifBlank { "ZIP" }} Archive"
        entry.category == FileCategory.APK -> "APK"
        entry.extension.isNotBlank() -> "${entry.extension.uppercase()} File"
        else -> "File"
    }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(bg)
                .delayedMultiDragSource(enabled = canDrag, dragPathsState = dragPathsState)
                .pointerInput(entry.path) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            when {
                                event.type == PointerEventType.Enter -> hovered = true
                                event.type == PointerEventType.Exit -> hovered = false
                                event.type == PointerEventType.Press && event.buttons.isSecondaryPressed -> {
                                    onContextFocus()
                                    menuExpanded = true
                                }
                            }
                        }
                    }
                }
                .combinedClickable(
                    onClick = onClick,
                    onDoubleClick = onDoubleClick,
                    onLongClick = onToggleSelect
                )
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showCheckbox) {
                if (entry.category == FileCategory.PARENT) {
                    Spacer(Modifier.width(28.dp))
                } else {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onToggleSelect() },
                        modifier = Modifier.size(20.dp).padding(end = 8.dp),
                        colors = CheckboxDefaults.colors(
                            checkedColor = CommanderColors.AccentCyan,
                            uncheckedColor = CommanderColors.TextMuted,
                            checkmarkColor = CommanderColors.BgRoot
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = entry.name,
                    color = if (entry.isHidden && entry.category != FileCategory.PARENT) CommanderColors.TextSecondary else CommanderColors.TextPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = if (entry.isDirectory) FontWeight.Medium else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (showDate) {
                Text(
                    text = if (entry.category == FileCategory.PARENT) "" else Formatters.formatDate(entry.lastModifiedMs),
                    color = CommanderColors.TextSecondary,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    modifier = Modifier.width(138.dp).padding(end = 8.dp)
                )
            }

            if (showType) {
                Text(
                    text = typeLabel,
                    color = CommanderColors.TextSecondary,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(94.dp).padding(end = 8.dp)
                )
            }

            Text(
                text = when {
                    entry.category == FileCategory.PARENT -> ""
                    entry.isDirectory -> ""
                    else -> Formatters.formatSize(entry.sizeBytes)
                },
                color = CommanderColors.TextSecondary,
                fontSize = 11.5.sp,
                maxLines = 1,
                modifier = Modifier.width(72.dp),
                textAlign = TextAlign.End
            )
        }

        EntryContextMenu(
            expanded = menuExpanded,
            entry = entry,
            isPinned = isPinned,
            isInsideZip = isInsideZip,
            isInsideTrash = isInsideTrash,
            multiCount = multiCount,
            callbacks = contextCallbacks,
            onDismiss = { menuExpanded = false }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileGridItem(
    entry: FileEntry,
    isSelected: Boolean,
    isCursor: Boolean,
    isPinned: Boolean,
    isInsideZip: Boolean,
    isInsideTrash: Boolean,
    multiCount: Int,
    dragPaths: List<String>,
    contextCallbacks: EntryContextCallbacks,
    onClick: () -> Unit,
    onDoubleClick: () -> Unit,
    onLongClick: () -> Unit,
    onContextFocus: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val canDrag = !isInsideZip && entry.category != FileCategory.PARENT && !entry.isVirtualZipEntry
    val dragPathsState = rememberUpdatedState(dragPaths)
    var hovered by remember { mutableStateOf(false) }
    val bg = when {
        isSelected -> CommanderColors.BgRowSelected
        hovered -> CommanderColors.BgRowHover.copy(alpha = 0.7f)
        isCursor -> CommanderColors.BgRowCursor.copy(alpha = 0.55f)
        else -> Color.Transparent
    }
    val (icon, tint) = iconForCategory(entry.category)

    val thumbnail by produceState<Bitmap?>(initialValue = null, entry.path) {
        if (!entry.isVirtualZipEntry && Formatters.isImagePreviewable(entry.extension)) {
            value = withContext(Dispatchers.IO) { FileOperations.loadThumbnail(entry.path, 200) }
        }
    }

    Box {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(bg)
                .border(
                    width = if (isSelected) 1.5.dp else 0.dp,
                    color = if (isSelected) CommanderColors.AccentCyan.copy(alpha = 0.75f) else Color.Transparent,
                    shape = RoundedCornerShape(10.dp)
                )
                .delayedMultiDragSource(enabled = canDrag, dragPathsState = dragPathsState)
                .pointerInput(entry.path) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            when {
                                event.type == PointerEventType.Enter -> hovered = true
                                event.type == PointerEventType.Exit -> hovered = false
                                event.type == PointerEventType.Press && event.buttons.isSecondaryPressed -> {
                                    onContextFocus()
                                    menuExpanded = true
                                }
                            }
                        }
                    }
                }
                .combinedClickable(
                    onClick = onClick,
                    onDoubleClick = onDoubleClick,
                    onLongClick = onLongClick
                )
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val bmp = thumbnail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    bmp != null -> {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = entry.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, CommanderColors.BorderSubtle, RoundedCornerShape(8.dp))
                        )
                    }
                    entry.isDirectory -> {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(60.dp)
                        )
                    }
                    else -> {
                        Column(
                            modifier = Modifier
                                .width(50.dp)
                                .height(60.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(CommanderColors.BgCard)
                                .border(1.dp, CommanderColors.Border, RoundedCornerShape(7.dp))
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(26.dp)
                            )
                            if (entry.extension.isNotBlank() && entry.category != FileCategory.PARENT) {
                                Text(
                                    text = entry.extension.uppercase().take(4),
                                    color = tint,
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = entry.name,
                color = CommanderColors.TextPrimary,
                fontSize = 10.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                lineHeight = 13.sp,
                modifier = Modifier.fillMaxWidth()
            )
            if (!entry.isDirectory && entry.category != FileCategory.PARENT) {
                Text(
                    text = Formatters.formatSize(entry.sizeBytes),
                    color = CommanderColors.TextMuted,
                    fontSize = 10.sp,
                    maxLines = 1
                )
            }
        }

        EntryContextMenu(
            expanded = menuExpanded,
            entry = entry,
            isPinned = isPinned,
            isInsideZip = isInsideZip,
            isInsideTrash = isInsideTrash,
            multiCount = multiCount,
            callbacks = contextCallbacks,
            onDismiss = { menuExpanded = false }
        )
    }
}

private fun iconForCategory(category: FileCategory): Pair<ImageVector, Color> = when (category) {
    FileCategory.PARENT -> Icons.Default.SubdirectoryArrowLeft to CommanderColors.TextMuted
    FileCategory.DIR -> Icons.Default.Folder to CommanderColors.AccentFolder
    FileCategory.ZIP -> Icons.Default.Archive to CommanderColors.AccentAmber
    FileCategory.APK -> Icons.Default.Android to CommanderColors.AccentGreen
    FileCategory.IMAGE -> Icons.Default.Image to CommanderColors.AccentPurple
    FileCategory.VIDEO -> Icons.Default.VideoFile to CommanderColors.AccentPink
    FileCategory.AUDIO -> Icons.Default.AudioFile to CommanderColors.AccentBlue
    FileCategory.CODE -> Icons.Default.Code to Color(0xFF5EEAD4)
    FileCategory.DOC -> Icons.Default.Description to Color(0xFFFCA5A5)
    FileCategory.OTHER -> Icons.Default.InsertDriveFile to CommanderColors.TextSecondary
}

@Composable
fun PreviewInspectorPanel(
    preview: PreviewState,
    folderName: String,
    folderItemCount: Int,
    folderTotalBytes: Long,
    isInsideTrash: Boolean,
    fileHashes: FileHashes?,
    isComputingHash: Boolean,
    onOpenExternal: (FileEntry) -> Unit,
    onEditText: (FileEntry) -> Unit,
    onRestore: (FileEntry) -> Unit,
    onComputeHash: (FileEntry) -> Unit,
    onCopyText: (String, String) -> Unit,
    onEnterZip: (FileEntry) -> Unit,
    onExtractOpposite: (FileEntry) -> Unit,
    onCopyPath: (FileEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    var contentsExpanded by remember { mutableStateOf(true) }

    val entry = preview.entry
    if (entry == null) {
        Column(
            modifier = modifier
                .fillMaxHeight()
                .background(CommanderColors.BgPreview)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CommanderColors.AccentFolder.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FolderOpen,
                    contentDescription = null,
                    tint = CommanderColors.AccentFolder,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = folderName,
                color = CommanderColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "$folderItemCount item${if (folderItemCount == 1) "" else "s"} · ${Formatters.formatSize(folderTotalBytes)}",
                color = CommanderColors.TextSecondary,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Select a file to view details & preview",
                color = CommanderColors.TextMuted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(CommanderColors.BgPreview)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        val (icon, tint) = iconForCategory(entry.category)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(28.dp))
            }
            Text(
                text = entry.name,
                color = CommanderColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 19.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(10.dp))

        val typeText = when {
            entry.isDirectory -> "Folder"
            entry.category == FileCategory.ZIP -> "${entry.extension.uppercase().ifBlank { "ZIP" }} archive"
            entry.category == FileCategory.APK -> "APK package"
            else -> entry.extension.uppercase().ifBlank { "File" }
        }
        MetaLine("Type", typeText)
        if (!entry.isDirectory) {
            MetaLine("Size", Formatters.formatSize(entry.sizeBytes))
        }
        if (entry.lastModifiedMs > 0L) {
            MetaLine("Modified", Formatters.formatDate(entry.lastModifiedMs))
        }
        val accessText = buildString {
            if (entry.isReadable) append("Read")
            if (entry.isWritable) {
                if (isNotEmpty()) append(" / ")
                append("Write")
            }
            if (isEmpty()) append("—")
        }
        MetaLine("Access", accessText)

        val canOpen = !entry.isDirectory && !entry.isVirtualZipEntry
        val isApk = entry.category == FileCategory.APK && !entry.isVirtualZipEntry
        val isArchive = !entry.isDirectory && Formatters.isSupportedArchive(entry.name) && !entry.isVirtualZipEntry
        val isZip = !entry.isDirectory && Formatters.isZipArchive(entry.name) && !entry.isVirtualZipEntry
        val isTextEditable = !entry.isDirectory && Formatters.isTextPreviewable(entry.extension) && !entry.isVirtualZipEntry

        if (canOpen || isArchive) {
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (canOpen) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isApk) CommanderColors.AccentGreen else CommanderColors.AccentCyan)
                            .clickable { onOpenExternal(entry) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isApk) "Install APK" else "Open",
                            color = if (CommanderColors.BgRoot.red + CommanderColors.BgRoot.green + CommanderColors.BgRoot.blue > 1.5f) Color.White else Color(0xFF0A0A0A),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
                if (isArchive) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CommanderColors.BgCard)
                            .border(1.dp, CommanderColors.Border, RoundedCornerShape(6.dp))
                            .clickable { onExtractOpposite(entry) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Extract",
                            color = CommanderColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (isZip) {
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CommanderColors.BgInput)
                    .border(1.dp, CommanderColors.BorderSubtle, RoundedCornerShape(6.dp))
                    .clickable { onEnterZip(entry) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Browse archive",
                    color = CommanderColors.TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }

        if (isInsideTrash && !entry.isVirtualZipEntry) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CommanderColors.AccentGreen.copy(alpha = 0.16f))
                    .border(1.dp, CommanderColors.AccentGreen.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                    .clickable { onRestore(entry) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.RestoreFromTrash, contentDescription = null, tint = CommanderColors.AccentGreen, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text("Restore", color = CommanderColors.AccentGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        if (isTextEditable) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CommanderColors.BgInput)
                    .border(1.dp, CommanderColors.AccentCyan.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                    .clickable { onEditText(entry) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Edit, contentDescription = null, tint = CommanderColors.AccentCyan, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("Edit Text", color = CommanderColors.AccentCyan, fontSize = 12.sp, maxLines = 1)
            }
        }

        if (!entry.isVirtualZipEntry) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CommanderColors.BgInput)
                    .border(1.dp, CommanderColors.BorderSubtle, RoundedCornerShape(6.dp))
                    .clickable { onCopyPath(entry) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = null,
                    tint = CommanderColors.TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Copy Path",
                    color = CommanderColors.TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }

        if (!entry.isDirectory && !entry.isVirtualZipEntry) {
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CommanderColors.BgInput)
                    .border(1.dp, CommanderColors.BorderSubtle, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (fileHashes == null && !isComputingHash) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onComputeHash(entry) },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Fingerprint, contentDescription = null, tint = CommanderColors.TextSecondary, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Compute Hash (MD5 / SHA-256)", color = CommanderColors.TextSecondary, fontSize = 11.5.sp, maxLines = 1)
                    }
                } else if (isComputingHash) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = CommanderColors.AccentCyan, modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Hashing file...", color = CommanderColors.TextMuted, fontSize = 11.sp)
                    }
                } else if (fileHashes != null) {
                    Text(
                        text = "MD5 (tap to copy)",
                        color = CommanderColors.TextMuted,
                        fontSize = 10.sp
                    )
                    Text(
                        text = fileHashes.md5,
                        color = CommanderColors.AccentCyan,
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 2,
                        modifier = Modifier.clickable { onCopyText("MD5", fileHashes.md5) }
                    )
                    Text(
                        text = "SHA-256 (tap to copy)",
                        color = CommanderColors.TextMuted,
                        fontSize = 10.sp
                    )
                    Text(
                        text = fileHashes.sha256,
                        color = CommanderColors.AccentGreen,
                        fontSize = 9.5.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 3,
                        modifier = Modifier.clickable { onCopyText("SHA-256", fileHashes.sha256) }
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Contents / Preview / APK Info Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CommanderColors.BgCard)
                .border(1.dp, CommanderColors.Border, RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            when {
                preview.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = CommanderColors.AccentCyan,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }
                preview.content is PreviewContent.ApkInfo -> {
                    val apk = preview.content
                    Text(
                        text = "APK Details",
                        color = CommanderColors.AccentGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    MetaLine("App", apk.appLabel)
                    MetaLine("Version", "${apk.versionName} (${apk.versionCode})")
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = apk.packageName,
                        color = CommanderColors.TextMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                preview.content is PreviewContent.Archive -> {
                    val arc = preview.content
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { contentsExpanded = !contentsExpanded },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "${arc.formatLabel} Contents",
                                color = CommanderColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${arc.entryCount} item · ${Formatters.formatSize(arc.totalUncompressed)} uncompressed",
                                color = CommanderColors.TextMuted,
                                fontSize = 10.sp
                            )
                        }
                        Icon(
                            imageVector = if (contentsExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = CommanderColors.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (contentsExpanded) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = CommanderColors.BorderSubtle)
                        Spacer(Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            arc.sampleEntries.take(12).forEach { line ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.InsertDriveFile,
                                        contentDescription = null,
                                        tint = CommanderColors.TextSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = line,
                                        color = CommanderColors.TextPrimary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (arc.entryCount > 12) {
                                Text(
                                    text = "+${arc.entryCount - 12} more items",
                                    color = CommanderColors.TextMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
                preview.content is PreviewContent.Image -> {
                    val img = preview.content
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            bitmap = img.bitmap.asImageBitmap(),
                            contentDescription = entry.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(6.dp))
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${img.width} × ${img.height} px",
                            color = CommanderColors.TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }
                preview.content is PreviewContent.Text -> {
                    val txt = preview.content
                    Text(
                        text = "Preview",
                        color = CommanderColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = txt.content.ifEmpty { "(empty file)" },
                        color = CommanderColors.TextSecondary,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 14.sp,
                        maxLines = 24,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (txt.truncated) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "… truncated at 64 KB",
                            color = CommanderColors.AccentAmber,
                            fontSize = 10.sp
                        )
                    }
                }
                preview.content is PreviewContent.Directory -> {
                    Text(
                        text = "Folder info",
                        color = CommanderColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = entry.childCount?.let { "$it item inside" } ?: "Directory",
                        color = CommanderColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }
                preview.content is PreviewContent.Binary -> {
                    Text(
                        text = preview.content.description,
                        color = CommanderColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }
                preview.content is PreviewContent.Error -> {
                    Text(
                        text = preview.content.message,
                        color = CommanderColors.AccentRed,
                        fontSize = 11.sp
                    )
                }
                else -> {
                    Text("No preview available", color = CommanderColors.TextMuted, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun MetaLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = CommanderColors.TextMuted, fontSize = 12.sp)
        Text(
            value,
            color = CommanderColors.TextPrimary,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun OperationProgressBar(
    title: String,
    currentFile: String,
    done: Int,
    total: Int
) {
    val progress = if (total > 0) (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CommanderColors.BgRowSelected)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "$title: $currentFile",
                color = CommanderColors.AccentCyan,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                "$done / $total",
                color = CommanderColors.TextSecondary,
                fontSize = 11.sp
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)),
            color = CommanderColors.AccentCyan,
            trackColor = CommanderColors.BgInput,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )
    }
}
