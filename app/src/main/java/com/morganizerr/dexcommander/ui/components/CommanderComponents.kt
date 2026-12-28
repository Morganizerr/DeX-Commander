package com.morganizerr.dexcommander.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SubdirectoryArrowLeft
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morganizerr.dexcommander.core.Formatters
import com.morganizerr.dexcommander.model.FileCategory
import com.morganizerr.dexcommander.model.FileEntry
import com.morganizerr.dexcommander.model.PaneState
import com.morganizerr.dexcommander.model.PreviewContent
import com.morganizerr.dexcommander.model.PreviewState
import com.morganizerr.dexcommander.model.QuickBookmark
import com.morganizerr.dexcommander.model.SortField
import com.morganizerr.dexcommander.ui.theme.CommanderColors
import java.io.File

@Composable
fun RibbonButton(
    icon: ImageVector,
    label: String,
    shortcut: String? = null,
    tint: Color = CommanderColors.TextPrimary,
    active: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val bg = when {
        active -> CommanderColors.AccentCyan.copy(alpha = 0.2f)
        else -> CommanderColors.BgPaneHeader
    }
    val borderColor = if (active) CommanderColors.AccentCyan else CommanderColors.Border
    val contentAlpha = if (enabled) 1f else 0.4f

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(6.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint.copy(alpha = contentAlpha),
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = label,
            color = tint.copy(alpha = contentAlpha),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
        if (shortcut != null) {
            Text(
                text = shortcut,
                color = CommanderColors.TextMuted.copy(alpha = contentAlpha),
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun FilePanePanel(
    pane: PaneState,
    isActive: Boolean,
    bookmarks: List<QuickBookmark>,
    pinnedPaths: Set<String>,
    onActivate: () -> Unit,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit,
    onUp: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSortClick: (SortField) -> Unit,
    onEntryClick: (FileEntry, Int) -> Unit,
    onEntryDoubleClick: (FileEntry) -> Unit,
    onToggleSelect: (FileEntry, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isActive) CommanderColors.BorderActive else CommanderColors.BorderInactive
    val borderWidth = if (isActive) 1.5.dp else 1.dp

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .background(CommanderColors.BgPane)
            .border(borderWidth, borderColor, RoundedCornerShape(8.dp))
            .clickable(onClick = onActivate)
    ) {
        // Active accent bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(if (isActive) CommanderColors.AccentCyan else CommanderColors.BorderInactive)
        )

        // Quick bookmarks row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CommanderColors.BgPaneHeader)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (pane.side.name == "LEFT") "PANEL A" else "PANEL B",
                color = if (isActive) CommanderColors.AccentCyan else CommanderColors.TextMuted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 4.dp)
            )
            bookmarks.forEach { bm ->
                val isCurrent = !pane.isInsideZip && pane.currentPath == bm.path
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (isCurrent) CommanderColors.AccentCyan.copy(alpha = 0.2f)
                            else CommanderColors.BgInput
                        )
                        .border(
                            1.dp,
                            if (isCurrent) CommanderColors.AccentCyan else CommanderColors.Border,
                            RoundedCornerShape(4.dp)
                        )
                        .clickable { onNavigate(bm.path) }
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (bm.isPinned) {
                        Icon(
                            Icons.Default.PushPin,
                            contentDescription = null,
                            tint = CommanderColors.AccentAmber,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                    Text(
                        text = bm.label,
                        color = if (isCurrent) CommanderColors.AccentCyan else CommanderColors.TextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
        }

        // Address / Path + Search bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CommanderColors.BgPaneHeader)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = onBack,
                enabled = pane.historyBack.isNotEmpty() || pane.isInsideZip,
                modifier = Modifier.size(26.dp)
            ) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = if (pane.historyBack.isNotEmpty() || pane.isInsideZip) CommanderColors.TextPrimary else CommanderColors.TextMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
            IconButton(
                onClick = onUp,
                modifier = Modifier.size(26.dp)
            ) {
                Icon(
                    Icons.Default.ArrowUpward,
                    contentDescription = "Up",
                    tint = CommanderColors.TextPrimary,
                    modifier = Modifier.size(14.dp)
                )
            }

            // Breadcrumb bar
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(26.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(CommanderColors.BgInput)
                    .border(
                        1.dp,
                        if (pane.isInsideZip) CommanderColors.AccentAmber else CommanderColors.Border,
                        RoundedCornerShape(4.dp)
                    )
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (pane.isInsideZip) {
                    Icon(
                        Icons.Default.Archive,
                        contentDescription = null,
                        tint = CommanderColors.AccentAmber,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${File(pane.activeZipPath ?: "").name}${if (pane.zipSubPath.isNotEmpty()) " / ${pane.zipSubPath}" else ""}",
                        color = CommanderColors.AccentAmber,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1
                    )
                } else {
                    val parts = pane.currentPath.split('/').filter { it.isNotEmpty() }
                    if (parts.isEmpty()) {
                        Text("/", color = CommanderColors.TextPrimary, fontSize = 11.sp)
                    } else {
                        var acc = ""
                        parts.forEachIndexed { i, segment ->
                            acc += "/$segment"
                            val target = acc
                            if (i > 0) {
                                Text(" › ", color = CommanderColors.TextMuted, fontSize = 10.sp)
                            }
                            Text(
                                text = segment,
                                color = if (i == parts.lastIndex) CommanderColors.TextPrimary else CommanderColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (i == parts.lastIndex) FontWeight.SemiBold else FontWeight.Normal,
                                modifier = Modifier.clickable { onNavigate(target) },
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Search box
            Row(
                modifier = Modifier
                    .width(120.dp)
                    .height(26.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(CommanderColors.BgInput)
                    .border(1.dp, CommanderColors.Border, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = "Filter",
                    tint = CommanderColors.TextMuted,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(Modifier.width(4.dp))
                BasicTextField(
                    value = pane.searchQuery,
                    onValueChange = onSearchChange,
                    singleLine = true,
                    textStyle = TextStyle(color = CommanderColors.TextPrimary, fontSize = 11.sp),
                    cursorBrush = SolidColor(CommanderColors.AccentCyan),
                    decorationBox = { inner ->
                        if (pane.searchQuery.isEmpty()) {
                            Text("Filter...", color = CommanderColors.TextMuted, fontSize = 10.sp)
                        }
                        inner()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Column headers (Windows Explorer style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0E1522))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.width(24.dp))
            SortHeaderCell("Name", SortField.NAME, pane, Modifier.weight(1f)) { onSortClick(SortField.NAME) }
            SortHeaderCell("Type", SortField.TYPE, pane, Modifier.width(52.dp)) { onSortClick(SortField.TYPE) }
            SortHeaderCell("Size", SortField.SIZE, pane, Modifier.width(70.dp)) { onSortClick(SortField.SIZE) }
            SortHeaderCell("Modified", SortField.DATE, pane, Modifier.width(106.dp)) { onSortClick(SortField.DATE) }
        }
        HorizontalDivider(color = CommanderColors.Border, thickness = 1.dp)

        // File list body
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
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Kembali ke folder atas",
                            color = CommanderColors.AccentCyan,
                            fontSize = 11.sp,
                            modifier = Modifier.clickable { onUp() }
                        )
                    }
                }
                pane.visibleEntries.isEmpty() -> {
                    Text(
                        text = "Folder kosong",
                        color = CommanderColors.TextMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        itemsIndexed(pane.visibleEntries, key = { _, it -> it.path }) { idx, entry ->
                            val isSelected = entry.path in pane.selectedPaths
                            val isCursor = isActive && idx == pane.cursorIndex
                            FileRow(
                                entry = entry,
                                isSelected = isSelected,
                                isCursor = isCursor,
                                isAlt = idx % 2 == 1,
                                onClick = { onEntryClick(entry, idx) },
                                onDoubleClick = { onEntryDoubleClick(entry) },
                                onToggleSelect = { onToggleSelect(entry, idx) }
                            )
                        }
                    }
                }
            }
        }

        // Pane status strip
        HorizontalDivider(color = CommanderColors.Border, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CommanderColors.BgPaneHeader)
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val realCount = pane.visibleEntries.count { it.category != FileCategory.PARENT }
            val selCount = pane.selectedPaths.size
            val selBytes = pane.entries.filter { it.path in pane.selectedPaths }.sumOf { it.sizeBytes }
            Text(
                text = buildString {
                    append("$realCount item")
                    if (selCount > 0) append(" • $selCount dipilih (${Formatters.formatSize(selBytes)})")
                    if (pane.isInsideZip) append(" • ZIP Read-Only")
                },
                color = CommanderColors.TextSecondary,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!pane.isInsideZip && pane.currentPath in pinnedPaths) {
                Text("PINNED", color = CommanderColors.AccentAmber, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SortHeaderCell(
    label: String,
    field: SortField,
    pane: PaneState,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val active = pane.sortField == field
    val arrow = if (active) (if (pane.sortAscending) " ▲" else " ▼") else ""
    Text(
        text = "$label$arrow",
        color = if (active) CommanderColors.AccentCyan else CommanderColors.TextMuted,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier.clickable(onClick = onClick),
        maxLines = 1
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileRow(
    entry: FileEntry,
    isSelected: Boolean,
    isCursor: Boolean,
    isAlt: Boolean,
    onClick: () -> Unit,
    onDoubleClick: () -> Unit,
    onToggleSelect: () -> Unit
) {
    val bg = when {
        isSelected -> CommanderColors.BgRowSelected
        isCursor -> CommanderColors.BgRowCursor
        isAlt -> CommanderColors.BgRowAlt
        else -> Color.Transparent
    }
    val (icon, tint) = iconForCategory(entry.category)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg)
            .combinedClickable(
                onClick = onClick,
                onDoubleClick = onDoubleClick,
                onLongClick = onToggleSelect
            )
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (entry.category == FileCategory.PARENT) {
            Spacer(Modifier.width(24.dp))
        } else {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggleSelect() },
                modifier = Modifier.size(20.dp).padding(end = 4.dp),
                colors = CheckboxDefaults.colors(
                    checkedColor = CommanderColors.AccentCyan,
                    uncheckedColor = CommanderColors.TextMuted,
                    checkmarkColor = CommanderColors.BgRoot
                )
            )
        }

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))

        Text(
            text = entry.name,
            color = if (entry.isHidden && entry.category != FileCategory.PARENT) CommanderColors.TextSecondary else CommanderColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = if (entry.isDirectory) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 6.dp)
        )

        Text(
            text = if (entry.category == FileCategory.PARENT) "" else entry.extension.uppercase().take(6),
            color = CommanderColors.TextMuted,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            modifier = Modifier.width(52.dp)
        )

        Text(
            text = when {
                entry.category == FileCategory.PARENT -> ""
                entry.isDirectory -> if (entry.childCount != null) "<${entry.childCount}>" else "<DIR>"
                else -> Formatters.formatSize(entry.sizeBytes)
            },
            color = if (entry.isDirectory) CommanderColors.AccentCyan.copy(alpha = 0.8f) else CommanderColors.TextSecondary,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            modifier = Modifier.width(70.dp)
        )

        Text(
            text = if (entry.category == FileCategory.PARENT) "" else Formatters.formatDate(entry.lastModifiedMs),
            color = CommanderColors.TextMuted,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            maxLines = 1,
            modifier = Modifier.width(106.dp)
        )
    }
}

private fun iconForCategory(category: FileCategory): Pair<ImageVector, Color> = when (category) {
    FileCategory.PARENT -> Icons.Default.SubdirectoryArrowLeft to CommanderColors.TextMuted
    FileCategory.DIR -> Icons.Default.Folder to CommanderColors.AccentCyan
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
    onOpenExternal: (FileEntry) -> Unit,
    onEnterZip: (FileEntry) -> Unit,
    onExtractOpposite: (FileEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .background(CommanderColors.BgPreview)
            .border(1.dp, CommanderColors.Border, RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Text(
            text = "PREVIEW INSPECTOR",
            color = CommanderColors.AccentCyan,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(6.dp))
        HorizontalDivider(color = CommanderColors.Border)
        Spacer(Modifier.height(8.dp))

        val entry = preview.entry
        if (entry == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "Pilih file untuk melihat preview & metadata",
                    color = CommanderColors.TextMuted,
                    fontSize = 11.sp
                )
            }
            return@Column
        }

        // Header info
        val (icon, tint) = iconForCategory(entry.category)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Text(
                text = entry.name,
                color = CommanderColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(6.dp))

        MetaLine("Tipe", if (entry.isDirectory) "Folder" else entry.extension.uppercase().ifBlank { "File" })
        if (!entry.isDirectory) {
            MetaLine("Ukuran", "${Formatters.formatSize(entry.sizeBytes)} (${entry.sizeBytes} B)")
        }
        if (entry.lastModifiedMs > 0L) {
            MetaLine("Diubah", Formatters.formatDate(entry.lastModifiedMs))
        }
        val perms = buildString {
            if (entry.isReadable) append("R")
            if (entry.isWritable) append("W")
            if (entry.isHidden) append("H")
            if (isEmpty()) append("—")
        }
        MetaLine("Akses", perms)

        Spacer(Modifier.height(8.dp))
        // Action buttons
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            if (!entry.isDirectory && !entry.isVirtualZipEntry) {
                RibbonButton(
                    icon = Icons.Default.FolderOpen,
                    label = "Open",
                    tint = CommanderColors.AccentCyan,
                    onClick = { onOpenExternal(entry) }
                )
            }
            if (!entry.isDirectory && Formatters.isZipArchive(entry.name) && !entry.isVirtualZipEntry) {
                RibbonButton(
                    icon = Icons.Default.Archive,
                    label = "Browse",
                    tint = CommanderColors.AccentAmber,
                    onClick = { onEnterZip(entry) }
                )
                RibbonButton(
                    icon = Icons.Default.Archive,
                    label = "Extract →",
                    tint = CommanderColors.AccentGreen,
                    onClick = { onExtractOpposite(entry) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        HorizontalDivider(color = CommanderColors.Border)
        Spacer(Modifier.height(8.dp))

        // Content viewer
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(CommanderColors.BgInput)
                .border(1.dp, CommanderColors.Border, RoundedCornerShape(6.dp))
                .padding(8.dp)
        ) {
            when {
                preview.isLoading -> {
                    CircularProgressIndicator(
                        color = CommanderColors.AccentCyan,
                        modifier = Modifier.align(Alignment.Center).size(22.dp),
                        strokeWidth = 2.dp
                    )
                }
                preview.content is PreviewContent.Image -> {
                    val img = preview.content
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            bitmap = img.bitmap.asImageBitmap(),
                            contentDescription = entry.name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${img.width} × ${img.height} px",
                            color = CommanderColors.TextMuted,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
                preview.content is PreviewContent.Text -> {
                    val txt = preview.content
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        Text(
                            text = txt.content.ifEmpty { "(file kosong)" },
                            color = CommanderColors.TextPrimary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 14.sp
                        )
                        if (txt.truncated) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "… terpotong pada 64 KB pertama",
                                color = CommanderColors.AccentAmber,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
                preview.content is PreviewContent.Archive -> {
                    val zip = preview.content
                    val ratio = if (zip.totalUncompressed > 0) {
                        (100 - (zip.totalCompressed * 100 / zip.totalUncompressed)).coerceIn(0, 99)
                    } else 0
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        Text(
                            "Arsip ZIP: ${zip.entryCount} entri",
                            color = CommanderColors.AccentAmber,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Asli: ${Formatters.formatSize(zip.totalUncompressed)} • Hemat ~$ratio%",
                            color = CommanderColors.TextSecondary,
                            fontSize = 10.sp
                        )
                        Spacer(Modifier.height(6.dp))
                        zip.sampleEntries.forEach { line ->
                            Text(
                                text = "• $line",
                                color = CommanderColors.TextSecondary,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (zip.entryCount > zip.sampleEntries.size) {
                            Text(
                                "… +${zip.entryCount - zip.sampleEntries.size} lainnya",
                                color = CommanderColors.TextMuted,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
                preview.content is PreviewContent.Directory -> {
                    Text(
                        "Folder: ${entry.childCount?.let { "$it item" } ?: "—"}",
                        color = CommanderColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }
                preview.content is PreviewContent.Binary -> {
                    Text(
                        preview.content.description,
                        color = CommanderColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }
                preview.content is PreviewContent.Error -> {
                    Text(
                        preview.content.message,
                        color = CommanderColors.AccentRed,
                        fontSize = 11.sp
                    )
                }
                else -> {
                    Text("Tidak ada preview", color = CommanderColors.TextMuted, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun MetaLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = CommanderColors.TextMuted, fontSize = 10.sp)
        Text(
            value,
            color = CommanderColors.TextSecondary,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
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
            .background(Color(0xFF132238))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("$title: $currentFile", color = CommanderColors.AccentCyan, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("$done / $total", color = CommanderColors.TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
        }
        Spacer(Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(3.dp),
            color = CommanderColors.AccentCyan,
            trackColor = CommanderColors.BgInput
        )
    }
}
