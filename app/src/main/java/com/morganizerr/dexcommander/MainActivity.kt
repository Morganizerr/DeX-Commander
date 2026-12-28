package com.morganizerr.dexcommander

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.VerticalSplit
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.ViewSidebar
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.morganizerr.dexcommander.core.Formatters
import com.morganizerr.dexcommander.model.ClipboardMode
import com.morganizerr.dexcommander.model.FileCategory
import com.morganizerr.dexcommander.model.PaneSide
import com.morganizerr.dexcommander.model.SortField
import com.morganizerr.dexcommander.model.ViewMode
import com.morganizerr.dexcommander.ui.components.CommandBarButton
import com.morganizerr.dexcommander.ui.components.EntryContextCallbacks
import com.morganizerr.dexcommander.ui.components.FilePanePanel
import com.morganizerr.dexcommander.ui.components.OperationProgressBar
import com.morganizerr.dexcommander.ui.components.PreviewInspectorPanel
import com.morganizerr.dexcommander.ui.components.SidebarNavigationPane
import com.morganizerr.dexcommander.ui.theme.AppTheme
import com.morganizerr.dexcommander.ui.theme.CommanderColors
import com.morganizerr.dexcommander.ui.theme.DeXCommanderTheme
import com.morganizerr.dexcommander.ui.viewmodel.CommanderViewModel
import java.io.File

private sealed class CommanderDialog {
    data object NewFolder : CommanderDialog()
    data object NewFile : CommanderDialog()
    data class Rename(val initialName: String) : CommanderDialog()
    data class DeleteConfirm(val count: Int, val firstName: String) : CommanderDialog()
    data class CreateZip(val defaultName: String) : CommanderDialog()
    data class ExtractZip(val zipName: String) : CommanderDialog()
}

class MainActivity : ComponentActivity() {
    private val viewModel: CommanderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val currentTheme by viewModel.appTheme.collectAsState()
            DeXCommanderTheme(appTheme = currentTheme) {
                CommanderRootScreen(viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val granted = checkStorageGranted()
        viewModel.setStoragePermission(granted)
    }

    private fun checkStorageGranted(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            val read = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
            val write = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            read == PackageManager.PERMISSION_GRANTED && write == PackageManager.PERMISSION_GRANTED
        }
    }
}

@Composable
private fun CommanderRootScreen(vm: CommanderViewModel) {
    val context = LocalContext.current
    val leftPane by vm.leftPane.collectAsState()
    val rightPane by vm.rightPane.collectAsState()
    val activeSide by vm.activeSide.collectAsState()
    val dualPane by vm.dualPane.collectAsState()
    val showPreview by vm.showPreview.collectAsState()
    val showHidden by vm.showHidden.collectAsState()
    val viewMode by vm.viewMode.collectAsState()
    val currentTheme by vm.appTheme.collectAsState()
    val tabs by vm.tabs.collectAsState()
    val activeTabId by vm.activeTabId.collectAsState()
    val clipboard by vm.clipboard.collectAsState()
    val preview by vm.preview.collectAsState()
    val operation by vm.operation.collectAsState()
    val storageStats by vm.storageStats.collectAsState()
    val pinnedPaths by vm.pinnedPaths.collectAsState()
    val statusBanner by vm.statusBanner.collectAsState()

    var activeDialog by remember { mutableStateOf<CommanderDialog?>(null) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var newMenuExpanded by remember { mutableStateOf(false) }
    var themeMenuExpanded by remember { mutableStateOf(false) }
    var ctrlHeld by remember { mutableStateOf(false) }
    var shiftHeld by remember { mutableStateOf(false) }
    var previewWidthDp by remember { mutableStateOf(268f) }

    val legacyPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val ok = results.values.all { it }
        vm.setStoragePermission(ok)
    }

    LaunchedEffect(Unit) {
        val granted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
        vm.setStoragePermission(granted)
        if (!granted) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                runCatching {
                    val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    context.startActivity(intent)
                }
            } else {
                legacyPermLauncher.launch(
                    arrayOf(
                        Manifest.permission.READ_EXTERNAL_STORAGE,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    )
                )
            }
        }
    }

    val bookmarks = remember(pinnedPaths) { vm.getQuickBookmarks() }
    val activePaneState = if (activeSide == PaneSide.LEFT) leftPane else rightPane
    val leftLabel = if (leftPane.isInsideZip) File(leftPane.activeZipPath ?: "").name else File(leftPane.currentPath).name.ifBlank { "Internal" }.let { if (leftPane.currentPath == vm.rootPath) "Internal" else it }
    val rightLabel = if (rightPane.isInsideZip) File(rightPane.activeZipPath ?: "").name else File(rightPane.currentPath).name.ifBlank { "Internal" }.let { if (rightPane.currentPath == vm.rootPath) "Internal" else it }
    val activeFolderName = if (activeSide == PaneSide.LEFT) leftLabel else rightLabel

    val contextCallbacks = remember(vm) {
        EntryContextCallbacks(
            onOpen = { vm.smartOpen(it) },
            onBrowseZip = { vm.enterZip(activeSide, it.path, "") },
            onExtractHere = {
                val destName = Formatters.stripArchiveExtension(it.name).ifBlank { "extracted" }
                val dest = File(File(it.path).parent ?: vm.rootPath, destName).absolutePath
                vm.extractArchive(it.path, dest)
            },
            onCompressZip = {
                val targets = vm.getTargetEntries()
                val defaultName = if (targets.size > 1) "archive.zip" else "${it.name.substringBeforeLast('.')}.zip"
                activeDialog = CommanderDialog.CreateZip(defaultName)
            },
            onCopyPath = { vm.copyPathToClipboard(it.path) },
            onCopy = { vm.copyToClipboard(ClipboardMode.COPY) },
            onCut = { vm.copyToClipboard(ClipboardMode.CUT) },
            onRename = { activeDialog = CommanderDialog.Rename(it.name) },
            onDelete = {
                val targets = vm.getTargetEntries()
                val count = targets.size.coerceAtLeast(1)
                val first = targets.firstOrNull()?.name ?: it.name
                activeDialog = CommanderDialog.DeleteConfirm(count, first)
            },
            onPinToggle = { vm.togglePinPath(it.path) }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CommanderColors.BgRoot)
            .onPreviewKeyEvent { ev ->
                ctrlHeld = ev.isCtrlPressed
                shiftHeld = ev.isShiftPressed
                if (ev.type != KeyEventType.KeyDown || activeDialog != null) return@onPreviewKeyEvent false
                when {
                    ev.key == Key.Tab -> { vm.switchPane(); true }
                    ev.key == Key.DirectionDown -> { vm.moveCursor(1); true }
                    ev.key == Key.DirectionUp -> { vm.moveCursor(-1); true }
                    ev.key == Key.Enter || ev.key == Key.NumPadEnter -> { vm.activateCursor(); true }
                    ev.key == Key.Backspace -> { vm.goUp(activeSide); true }
                    ev.isCtrlPressed && ev.key == Key.A -> { vm.selectAll(); true }
                    ev.isCtrlPressed && ev.key == Key.C -> { vm.copyToClipboard(ClipboardMode.COPY); true }
                    ev.isCtrlPressed && ev.key == Key.X -> { vm.copyToClipboard(ClipboardMode.CUT); true }
                    ev.isCtrlPressed && ev.key == Key.V -> { vm.pasteClipboard(); true }
                    ev.isCtrlPressed && ev.key == Key.R -> { vm.refreshAll(); true }
                    ev.key == Key.F2 -> {
                        vm.getTargetEntries().firstOrNull()?.let {
                            activeDialog = CommanderDialog.Rename(it.name)
                        }
                        true
                    }
                    ev.key == Key.F3 -> { vm.togglePreview(); true }
                    ev.key == Key.F5 -> { vm.copyOrMoveToOpposite(isMove = false); true }
                    ev.key == Key.F6 -> { vm.copyOrMoveToOpposite(isMove = true); true }
                    ev.key == Key.F7 -> { activeDialog = CommanderDialog.NewFolder; true }
                    ev.key == Key.Delete -> {
                        val targets = vm.getTargetEntries()
                        if (targets.isNotEmpty()) {
                            activeDialog = CommanderDialog.DeleteConfirm(targets.size, targets.first().name)
                        }
                        true
                    }
                    else -> false
                }
            }
    ) {
        // 1. Title & Tab Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(CommanderColors.BgTitleBar)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 16.dp, bottom = 8.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.dx_archiver_logo),
                    contentDescription = "Dx Archiver",
                    modifier = Modifier.size(20.dp).clip(RoundedCornerShape(4.dp))
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Dx Archiver",
                    color = CommanderColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEach { tab ->
                    ExplorerTab(
                        title = tab.title,
                        selected = tab.id == activeTabId,
                        closable = tabs.size > 1,
                        onClick = { vm.selectTab(tab.id) },
                        onClose = { vm.closeTab(tab.id) }
                    )
                }
                IconButton(
                    onClick = { vm.addTab() },
                    modifier = Modifier.padding(bottom = 2.dp).size(30.dp)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "New Tab",
                        tint = CommanderColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 2. Command Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(CommanderColors.BgRibbon)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Box {
                CommandBarButton(
                    icon = Icons.Default.AddCircleOutline,
                    label = "New",
                    tint = CommanderColors.TextPrimary,
                    trailingIcon = Icons.Default.KeyboardArrowDown,
                    enabled = !activePaneState.isInsideZip,
                    onClick = { newMenuExpanded = true }
                )
                DropdownMenu(
                    expanded = newMenuExpanded,
                    onDismissRequest = { newMenuExpanded = false },
                    modifier = Modifier.background(CommanderColors.BgCard)
                ) {
                    DropdownMenuItem(
                        text = { Text("New Folder", color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            newMenuExpanded = false
                            activeDialog = CommanderDialog.NewFolder
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("New Text File", color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                        onClick = {
                            newMenuExpanded = false
                            activeDialog = CommanderDialog.NewFile
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                "Paste",
                                color = if (clipboard != null) CommanderColors.AccentCyan else CommanderColors.TextMuted,
                                fontSize = 13.sp
                            )
                        },
                        enabled = clipboard != null,
                        onClick = {
                            newMenuExpanded = false
                            vm.pasteClipboard()
                        }
                    )
                }
            }

            ToolbarDivider()

            CommandBarButton(
                icon = Icons.Default.ContentCut,
                enabled = !activePaneState.isInsideZip,
                onClick = { vm.copyToClipboard(ClipboardMode.CUT) }
            )
            CommandBarButton(
                icon = Icons.Default.ContentCopy,
                enabled = !activePaneState.isInsideZip,
                onClick = { vm.copyToClipboard(ClipboardMode.COPY) }
            )
            CommandBarButton(
                icon = Icons.Default.ContentPaste,
                tint = if (clipboard != null) CommanderColors.AccentCyan else CommanderColors.TextPrimary,
                enabled = clipboard != null && !activePaneState.isInsideZip,
                onClick = { vm.pasteClipboard() }
            )
            CommandBarButton(
                icon = Icons.Default.DriveFileRenameOutline,
                enabled = !activePaneState.isInsideZip,
                onClick = {
                    vm.getTargetEntries().firstOrNull()?.let {
                        activeDialog = CommanderDialog.Rename(it.name)
                    }
                }
            )
            CommandBarButton(
                icon = Icons.Default.Delete,
                enabled = !activePaneState.isInsideZip,
                onClick = {
                    val targets = vm.getTargetEntries()
                    if (targets.isNotEmpty()) {
                        activeDialog = CommanderDialog.DeleteConfirm(targets.size, targets.first().name)
                    }
                }
            )

            ToolbarDivider()

            CommandBarButton(
                icon = Icons.Default.Archive,
                label = "ZIP",
                tint = CommanderColors.TextPrimary,
                enabled = !activePaneState.isInsideZip,
                onClick = {
                    val targets = vm.getTargetEntries()
                    val defaultName = if (targets.size == 1) "${targets.first().name.substringBeforeLast('.')}.zip" else "archive.zip"
                    if (targets.isNotEmpty()) activeDialog = CommanderDialog.CreateZip(defaultName)
                }
            )
            CommandBarButton(
                icon = Icons.Default.Unarchive,
                label = "Extract",
                tint = CommanderColors.AccentGreen,
                onClick = {
                    val archiveName = if (activePaneState.isInsideZip) {
                        File(activePaneState.activeZipPath ?: "").name
                    } else {
                        vm.getTargetEntries().firstOrNull { Formatters.isSupportedArchive(it.name) }?.name
                    }
                    if (archiveName != null) activeDialog = CommanderDialog.ExtractZip(archiveName)
                }
            )

            ToolbarDivider()

            Box {
                CommandBarButton(
                    icon = Icons.Default.SwapVert,
                    label = "Sort",
                    trailingIcon = Icons.Default.KeyboardArrowDown,
                    onClick = { sortMenuExpanded = true }
                )
                DropdownMenu(
                    expanded = sortMenuExpanded,
                    onDismissRequest = { sortMenuExpanded = false },
                    modifier = Modifier.background(CommanderColors.BgCard)
                ) {
                    SortField.entries.forEach { field ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    field.label + if (activePaneState.sortField == field) {
                                        if (activePaneState.sortAscending) "  ▲" else "  ▼"
                                    } else "",
                                    color = if (activePaneState.sortField == field) CommanderColors.AccentCyan else CommanderColors.TextPrimary,
                                    fontSize = 13.sp
                                )
                            },
                            onClick = {
                                vm.setSort(field)
                                sortMenuExpanded = false
                            }
                        )
                    }
                }
            }

            CommandBarButton(
                icon = if (viewMode == ViewMode.GRID) Icons.Default.ViewList else Icons.Default.GridView,
                label = if (viewMode == ViewMode.GRID) "List" else "Grid",
                active = viewMode == ViewMode.GRID,
                onClick = { vm.toggleViewMode() }
            )

            ToolbarDivider()

            CommandBarButton(
                icon = Icons.Default.VerticalSplit,
                label = "Dual",
                active = dualPane,
                onClick = { vm.toggleDualPane() }
            )
            CommandBarButton(
                icon = Icons.Default.ViewSidebar,
                label = "Details",
                active = showPreview,
                onClick = { vm.togglePreview() }
            )

            ToolbarDivider()

            CommandBarButton(
                icon = Icons.Default.PushPin,
                tint = if (!activePaneState.isInsideZip && activePaneState.currentPath in pinnedPaths) CommanderColors.AccentAmber else CommanderColors.TextSecondary,
                active = !activePaneState.isInsideZip && activePaneState.currentPath in pinnedPaths,
                onClick = { vm.togglePinCurrentFolder() }
            )
            CommandBarButton(
                icon = if (showHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                tint = if (showHidden) CommanderColors.AccentCyan else CommanderColors.TextSecondary,
                active = showHidden,
                onClick = { vm.toggleShowHidden() }
            )

            ToolbarDivider()

            Box {
                CommandBarButton(
                    icon = Icons.Default.Palette,
                    onClick = { themeMenuExpanded = true }
                )
                DropdownMenu(
                    expanded = themeMenuExpanded,
                    onDismissRequest = { themeMenuExpanded = false },
                    modifier = Modifier.background(CommanderColors.BgCard)
                ) {
                    AppTheme.entries.forEach { theme ->
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(theme.swatch)
                                    )
                                    Text(
                                        text = theme.label + if (currentTheme == theme) "  ✓" else "",
                                        color = if (currentTheme == theme) CommanderColors.AccentCyan else CommanderColors.TextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = if (currentTheme == theme) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                }
                            },
                            onClick = {
                                vm.setAppTheme(theme)
                                themeMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = CommanderColors.BorderSubtle, thickness = 1.dp)

        // 3. Address Bar & Search
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(CommanderColors.BgAddressBar)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val canBack = activePaneState.historyBack.isNotEmpty() || activePaneState.isInsideZip
            val canForward = activePaneState.historyForward.isNotEmpty() && !activePaneState.isInsideZip

            IconButton(
                onClick = { vm.navigateBack(activeSide) },
                enabled = canBack,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = if (canBack) CommanderColors.TextPrimary else CommanderColors.TextMuted.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(
                onClick = { vm.navigateForward(activeSide) },
                enabled = canForward,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Forward",
                    tint = if (canForward) CommanderColors.TextPrimary else CommanderColors.TextMuted.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(
                onClick = { vm.goUp(activeSide) },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.Default.ArrowUpward,
                    contentDescription = "Up",
                    tint = CommanderColors.TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(
                onClick = { vm.refreshAll() },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Refresh",
                    tint = CommanderColors.TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.width(4.dp))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CommanderColors.BgInput)
                    .border(
                        width = 1.dp,
                        color = if (activePaneState.isInsideZip) CommanderColors.AccentAmber.copy(alpha = 0.7f) else CommanderColors.Border,
                        shape = RoundedCornerShape(6.dp)
                    )
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (activePaneState.isInsideZip) Icons.Default.Archive else Icons.Default.Folder,
                    contentDescription = null,
                    tint = if (activePaneState.isInsideZip) CommanderColors.AccentAmber else CommanderColors.AccentCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))

                if (activePaneState.isInsideZip) {
                    Text(
                        text = "${File(activePaneState.activeZipPath ?: "").name}${if (activePaneState.zipSubPath.isNotEmpty()) "  ›  ${activePaneState.zipSubPath}" else ""}",
                        color = CommanderColors.AccentAmber,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1
                    )
                } else {
                    val rel = activePaneState.currentPath.removePrefix(vm.rootPath)
                    val crumbs = if (activePaneState.currentPath.startsWith(vm.rootPath)) {
                        listOf("Internal" to vm.rootPath) + rel.split('/')
                            .filter { it.isNotEmpty() }
                            .runningFold("" to vm.rootPath) { acc, seg ->
                                seg to "${acc.second}/$seg"
                            }
                            .drop(1)
                    } else {
                        val parts = activePaneState.currentPath.split('/').filter { it.isNotEmpty() }
                        parts.runningFold("" to "") { acc, seg -> seg to "${acc.second}/$seg" }.drop(1)
                    }

                    crumbs.forEachIndexed { idx, (label, path) ->
                        if (idx > 0) {
                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = CommanderColors.TextMuted,
                                modifier = Modifier.padding(horizontal = 3.dp).size(14.dp)
                            )
                        }
                        Text(
                            text = label,
                            color = if (idx == crumbs.lastIndex) CommanderColors.TextPrimary else CommanderColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (idx == crumbs.lastIndex) FontWeight.Medium else FontWeight.Normal,
                            maxLines = 1,
                            modifier = Modifier.clickable { vm.navigateTo(activeSide, path) }
                        )
                    }
                }
            }

            Spacer(Modifier.width(6.dp))

            Row(
                modifier = Modifier
                    .width(210.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CommanderColors.BgInput)
                    .border(1.dp, CommanderColors.Border, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Search,
                    contentDescription = "Search",
                    tint = CommanderColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                BasicTextField(
                    value = activePaneState.searchQuery,
                    onValueChange = { vm.setSearchQuery(activeSide, it) },
                    singleLine = true,
                    textStyle = TextStyle(color = CommanderColors.TextPrimary, fontSize = 12.sp),
                    cursorBrush = SolidColor(CommanderColors.AccentCyan),
                    decorationBox = { inner ->
                        if (activePaneState.searchQuery.isEmpty()) {
                            Text(
                                "Search $activeFolderName",
                                color = CommanderColors.TextMuted,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        inner()
                    },
                    modifier = Modifier.weight(1f)
                )
                if (activePaneState.searchQuery.isNotEmpty()) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = CommanderColors.TextMuted,
                        modifier = Modifier
                            .size(14.dp)
                            .clickable { vm.setSearchQuery(activeSide, "") }
                    )
                }
            }
        }
        HorizontalDivider(color = CommanderColors.BorderSubtle, thickness = 1.dp)

        operation?.let { op ->
            OperationProgressBar(op.title, op.currentFile, op.done, op.total)
        }

        // 4. Main Workspace
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val compactSidebar = dualPane && showPreview
            val sidebarWidth by animateDpAsState(
                targetValue = if (compactSidebar) 50.dp else 164.dp,
                label = "sidebarWidth"
            )
            SidebarNavigationPane(
                bookmarks = bookmarks,
                currentPath = activePaneState.currentPath,
                isInsideZip = activePaneState.isInsideZip,
                compact = compactSidebar,
                onNavigate = { vm.navigateTo(activeSide, it) },
                modifier = Modifier.width(sidebarWidth)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(CommanderColors.BorderSubtle)
            )

            if (dualPane) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(CommanderColors.BgRoot)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilePanePanel(
                        pane = leftPane,
                        isActive = activeSide == PaneSide.LEFT,
                        showPaneLabel = true,
                        viewMode = viewMode,
                        pinnedPaths = pinnedPaths,
                        contextCallbacks = contextCallbacks,
                        onActivate = { vm.setActivePane(PaneSide.LEFT) },
                        onUp = { vm.goUp(PaneSide.LEFT) },
                        onSortClick = {
                            vm.setActivePane(PaneSide.LEFT)
                            vm.setSort(it)
                        },
                        onEntryClick = { entry, idx ->
                            vm.onEntryClicked(PaneSide.LEFT, entry, idx, ctrlHeld, shiftHeld)
                        },
                        onEntryDoubleClick = { entry -> vm.onEntryDoubleClicked(PaneSide.LEFT, entry) },
                        onToggleSelect = { entry, idx -> vm.toggleSelectEntry(PaneSide.LEFT, entry, idx) },
                        onContextFocus = { entry, idx -> vm.focusForContextMenu(PaneSide.LEFT, entry, idx) },
                        modifier = Modifier.weight(1f)
                    )
                    FilePanePanel(
                        pane = rightPane,
                        isActive = activeSide == PaneSide.RIGHT,
                        showPaneLabel = true,
                        viewMode = viewMode,
                        pinnedPaths = pinnedPaths,
                        contextCallbacks = contextCallbacks,
                        onActivate = { vm.setActivePane(PaneSide.RIGHT) },
                        onUp = { vm.goUp(PaneSide.RIGHT) },
                        onSortClick = {
                            vm.setActivePane(PaneSide.RIGHT)
                            vm.setSort(it)
                        },
                        onEntryClick = { entry, idx ->
                            vm.onEntryClicked(PaneSide.RIGHT, entry, idx, ctrlHeld, shiftHeld)
                        },
                        onEntryDoubleClick = { entry -> vm.onEntryDoubleClicked(PaneSide.RIGHT, entry) },
                        onToggleSelect = { entry, idx -> vm.toggleSelectEntry(PaneSide.RIGHT, entry, idx) },
                        onContextFocus = { entry, idx -> vm.focusForContextMenu(PaneSide.RIGHT, entry, idx) },
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                val singlePane = if (activeSide == PaneSide.LEFT) leftPane else rightPane
                FilePanePanel(
                    pane = singlePane,
                    isActive = true,
                    showPaneLabel = false,
                    viewMode = viewMode,
                    pinnedPaths = pinnedPaths,
                    contextCallbacks = contextCallbacks,
                    onActivate = { vm.setActivePane(singlePane.side) },
                    onUp = { vm.goUp(singlePane.side) },
                    onSortClick = { vm.setSort(it) },
                    onEntryClick = { entry, idx ->
                        vm.onEntryClicked(singlePane.side, entry, idx, ctrlHeld, shiftHeld)
                    },
                    onEntryDoubleClick = { entry -> vm.onEntryDoubleClicked(singlePane.side, entry) },
                    onToggleSelect = { entry, idx -> vm.toggleSelectEntry(singlePane.side, entry, idx) },
                    onContextFocus = { entry, idx -> vm.focusForContextMenu(singlePane.side, entry, idx) },
                    modifier = Modifier.weight(1f)
                )
            }

            val density = LocalDensity.current
            AnimatedVisibility(
                visible = showPreview,
                enter = fadeIn() + expandHorizontally(),
                exit = fadeOut() + shrinkHorizontally()
            ) {
                var isDraggingDivider by remember { mutableStateOf(false) }
                Row(modifier = Modifier.fillMaxHeight()) {
                    // Resizable drag divider
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .fillMaxHeight()
                            .background(if (isDraggingDivider) CommanderColors.AccentCyan.copy(alpha = 0.55f) else Color.Transparent)
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures(
                                    onDragStart = { isDraggingDivider = true },
                                    onDragEnd = { isDraggingDivider = false },
                                    onDragCancel = { isDraggingDivider = false },
                                    onHorizontalDrag = { _, dragAmount ->
                                        val deltaDp = with(density) { dragAmount.toDp().value }
                                        previewWidthDp = (previewWidthDp - deltaDp).coerceIn(210f, 440f)
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(if (isDraggingDivider) CommanderColors.AccentCyan else CommanderColors.BorderSubtle)
                        )
                    }
                    val folderEntries = activePaneState.entries.filter { it.category != FileCategory.PARENT }
                    PreviewInspectorPanel(
                        preview = preview,
                        folderName = activeFolderName,
                        folderItemCount = folderEntries.size,
                        folderTotalBytes = folderEntries.filterNot { it.isDirectory }.sumOf { it.sizeBytes },
                        onOpenExternal = { vm.smartOpen(it) },
                        onEnterZip = { vm.enterZip(activeSide, it.path, "") },
                        onExtractOpposite = {
                            vm.extractSelectedTo(toOpposite = dualPane)
                        },
                        onCopyPath = { vm.copyPathToClipboard(it.path) },
                        modifier = Modifier.width(previewWidthDp.dp)
                    )
                }
            }
        }

        // 5. Status Bar
        HorizontalDivider(color = CommanderColors.BorderSubtle, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .background(CommanderColors.BgRibbon)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val realCount = activePaneState.visibleEntries.count { it.category != FileCategory.PARENT }
            val selEntries = activePaneState.entries.filter { it.path in activePaneState.selectedPaths }
            val selCount = selEntries.size
            val selBytes = selEntries.sumOf { it.sizeBytes }

            val leftStatus = buildString {
                append("$realCount items")
                if (selCount > 0) {
                    append("   |   $selCount selected (${Formatters.formatSize(selBytes)})")
                } else if (statusBanner.isNotBlank() && statusBanner != "Ready") {
                    append("   |   $statusBanner")
                }
            }

            Text(
                text = leftStatus,
                color = CommanderColors.TextSecondary,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            clipboard?.let { clip ->
                val badgeColor = if (clip.mode == ClipboardMode.CUT) CommanderColors.AccentAmber else CommanderColors.AccentCyan
                Text(
                    text = "${clip.mode.name}: ${clip.sourcePaths.size}",
                    color = badgeColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(badgeColor.copy(alpha = 0.14f))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Internal: ${Formatters.formatSize(storageStats.freeBytes)} free of ${Formatters.formatSize(storageStats.totalBytes)}",
                    color = CommanderColors.TextSecondary,
                    fontSize = 11.sp
                )
                LinearProgressIndicator(
                    progress = { storageStats.usedFraction },
                    modifier = Modifier.width(68.dp).height(5.dp).clip(RoundedCornerShape(3.dp)),
                    color = if (storageStats.usedFraction > 0.9f) CommanderColors.AccentRed else CommanderColors.AccentCyan,
                    trackColor = CommanderColors.Border
                )
            }
        }
    }

    when (val dlg = activeDialog) {
        is CommanderDialog.NewFolder -> {
            InputDialog(
                title = "New Folder",
                placeholder = "Folder name",
                initialValue = "",
                confirmLabel = "Create",
                onDismiss = { activeDialog = null },
                onConfirm = {
                    vm.createFolder(it)
                    activeDialog = null
                }
            )
        }
        is CommanderDialog.NewFile -> {
            InputDialog(
                title = "New Text File",
                placeholder = "notes.txt",
                initialValue = "untitled.txt",
                confirmLabel = "Create",
                onDismiss = { activeDialog = null },
                onConfirm = {
                    vm.createTextFile(it)
                    activeDialog = null
                }
            )
        }
        is CommanderDialog.Rename -> {
            InputDialog(
                title = "Rename",
                placeholder = "New name",
                initialValue = dlg.initialName,
                confirmLabel = "Save",
                onDismiss = { activeDialog = null },
                onConfirm = {
                    vm.renameSelected(it)
                    activeDialog = null
                }
            )
        }
        is CommanderDialog.CreateZip -> {
            InputDialog(
                title = "Compress to ZIP Archive",
                placeholder = "archive-name.zip",
                initialValue = dlg.defaultName,
                confirmLabel = "Create ZIP",
                onDismiss = { activeDialog = null },
                onConfirm = {
                    vm.compressSelected(it)
                    activeDialog = null
                }
            )
        }
        is CommanderDialog.DeleteConfirm -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = CommanderColors.BgCard,
                title = { Text("Delete ${dlg.count} item(s)?", color = CommanderColors.TextPrimary) },
                text = {
                    Text(
                        if (dlg.count == 1) "Permanently delete \"${dlg.firstName}\"? This action cannot be undone."
                        else "Permanently delete ${dlg.count} selected item(s)? This action cannot be undone.",
                        color = CommanderColors.TextSecondary,
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            vm.deleteSelected()
                            activeDialog = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentRed)
                    ) { Text("Delete", color = Color.White) }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text("Cancel", color = CommanderColors.TextSecondary)
                    }
                }
            )
        }
        is CommanderDialog.ExtractZip -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = CommanderColors.BgCard,
                title = { Text("Extract ${dlg.zipName}", color = CommanderColors.TextPrimary, fontSize = 16.sp) },
                text = {
                    Text(
                        "Choose extraction destination:",
                        color = CommanderColors.TextSecondary,
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (dualPane) {
                            Button(
                                onClick = {
                                    vm.extractSelectedTo(toOpposite = true)
                                    activeDialog = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentGreen)
                            ) { Text("Other Pane", color = CommanderColors.BgRoot) }
                        }
                        OutlinedButton(
                            onClick = {
                                vm.extractSelectedTo(toOpposite = false)
                                activeDialog = null
                            }
                        ) { Text("Here", color = CommanderColors.AccentCyan) }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text("Cancel", color = CommanderColors.TextSecondary)
                    }
                }
            )
        }
        null -> Unit
    }
}

@Composable
private fun ExplorerTab(
    title: String,
    selected: Boolean,
    closable: Boolean,
    onClick: () -> Unit,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier
            .height(34.dp)
            .width(160.dp)
            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
            .background(if (selected) CommanderColors.BgTabActive else CommanderColors.BgTabInactive)
            .clickable(onClick = onClick)
            .padding(start = 10.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            Icons.Default.Folder,
            contentDescription = null,
            tint = CommanderColors.AccentCyan,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = title,
            color = if (selected) CommanderColors.TextPrimary else CommanderColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (closable) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Close tab",
                tint = CommanderColors.TextMuted,
                modifier = Modifier
                    .size(14.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .clickable(onClick = onClose)
            )
        }
    }
}

@Composable
private fun ToolbarDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 3.dp)
            .width(1.dp)
            .height(20.dp)
            .background(CommanderColors.Border)
    )
}

@Composable
private fun InputDialog(
    title: String,
    placeholder: String,
    initialValue: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommanderColors.BgCard,
        title = { Text(title, color = CommanderColors.TextPrimary, fontSize = 16.sp) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                placeholder = { Text(placeholder, color = CommanderColors.TextMuted) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = CommanderColors.TextPrimary,
                    unfocusedTextColor = CommanderColors.TextPrimary,
                    focusedBorderColor = CommanderColors.AccentCyan,
                    unfocusedBorderColor = CommanderColors.Border
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { if (text.isNotBlank()) onConfirm(text.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentCyan)
            ) { Text(confirmLabel, color = CommanderColors.BgRoot) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = CommanderColors.TextSecondary)
            }
        }
    )
}
