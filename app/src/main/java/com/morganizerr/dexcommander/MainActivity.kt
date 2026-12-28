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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.morganizerr.dexcommander.core.Formatters
import com.morganizerr.dexcommander.model.ClipboardMode
import com.morganizerr.dexcommander.model.PaneSide
import com.morganizerr.dexcommander.ui.components.FilePanePanel
import com.morganizerr.dexcommander.ui.components.OperationProgressBar
import com.morganizerr.dexcommander.ui.components.PreviewInspectorPanel
import com.morganizerr.dexcommander.ui.components.RibbonButton
import com.morganizerr.dexcommander.ui.theme.CommanderColors
import com.morganizerr.dexcommander.ui.theme.DeXCommanderTheme
import com.morganizerr.dexcommander.ui.viewmodel.CommanderViewModel

private sealed class CommanderDialog {
    data object NewFolder : CommanderDialog()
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
            DeXCommanderTheme {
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
    val hasPermission by vm.hasStoragePermission.collectAsState()
    val leftPane by vm.leftPane.collectAsState()
    val rightPane by vm.rightPane.collectAsState()
    val activeSide by vm.activeSide.collectAsState()
    val dualPane by vm.dualPane.collectAsState()
    val showPreview by vm.showPreview.collectAsState()
    val showHidden by vm.showHidden.collectAsState()
    val clipboard by vm.clipboard.collectAsState()
    val preview by vm.preview.collectAsState()
    val operation by vm.operation.collectAsState()
    val storageStats by vm.storageStats.collectAsState()
    val pinnedPaths by vm.pinnedPaths.collectAsState()
    val statusBanner by vm.statusBanner.collectAsState()

    var activeDialog by remember { mutableStateOf<CommanderDialog?>(null) }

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
    }

    if (!hasPermission) {
        PermissionGateScreen(
            onGrantClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    context.startActivity(intent)
                } else {
                    legacyPermLauncher.launch(
                        arrayOf(
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                        )
                    )
                }
            }
        )
        return
    }

    val bookmarks = remember(pinnedPaths) { vm.getQuickBookmarks() }
    val activePaneState = if (activeSide == PaneSide.LEFT) leftPane else rightPane

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CommanderColors.BgRoot)
            .onPreviewKeyEvent { ev ->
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
        // Top Command Ribbon (Windows Explorer / Total Commander style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CommanderColors.BgRibbon)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // App Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Icon(
                    Icons.Default.FolderOpen,
                    contentDescription = null,
                    tint = CommanderColors.AccentCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    "DeX Commander",
                    color = CommanderColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            RibbonButton(
                icon = Icons.Default.CreateNewFolder,
                label = "New Folder",
                shortcut = "F7",
                enabled = !activePaneState.isInsideZip,
                onClick = { activeDialog = CommanderDialog.NewFolder }
            )
            RibbonButton(
                icon = Icons.Default.ContentCopy,
                label = "Copy",
                shortcut = "C",
                enabled = !activePaneState.isInsideZip,
                onClick = { vm.copyToClipboard(ClipboardMode.COPY) }
            )
            RibbonButton(
                icon = Icons.Default.ContentCut,
                label = "Cut",
                shortcut = "X",
                enabled = !activePaneState.isInsideZip,
                onClick = { vm.copyToClipboard(ClipboardMode.CUT) }
            )
            RibbonButton(
                icon = Icons.Default.ContentPaste,
                label = "Paste",
                shortcut = "V",
                active = clipboard != null,
                enabled = clipboard != null && !activePaneState.isInsideZip,
                onClick = { vm.pasteClipboard() }
            )
            RibbonButton(
                icon = Icons.Default.DriveFileMove,
                label = if (activeSide == PaneSide.LEFT) "Copy →" else "← Copy",
                shortcut = "F5",
                tint = CommanderColors.AccentCyan,
                enabled = dualPane,
                onClick = { vm.copyOrMoveToOpposite(isMove = false) }
            )
            RibbonButton(
                icon = Icons.Default.DriveFileMove,
                label = if (activeSide == PaneSide.LEFT) "Move →" else "← Move",
                shortcut = "F6",
                tint = CommanderColors.AccentAmber,
                enabled = dualPane && !activePaneState.isInsideZip,
                onClick = { vm.copyOrMoveToOpposite(isMove = true) }
            )
            RibbonButton(
                icon = Icons.Default.DriveFileRenameOutline,
                label = "Rename",
                shortcut = "F2",
                enabled = !activePaneState.isInsideZip,
                onClick = {
                    vm.getTargetEntries().firstOrNull()?.let {
                        activeDialog = CommanderDialog.Rename(it.name)
                    }
                }
            )
            RibbonButton(
                icon = Icons.Default.Delete,
                label = "Delete",
                shortcut = "Del",
                tint = CommanderColors.AccentRed,
                enabled = !activePaneState.isInsideZip,
                onClick = {
                    val targets = vm.getTargetEntries()
                    if (targets.isNotEmpty()) {
                        activeDialog = CommanderDialog.DeleteConfirm(targets.size, targets.first().name)
                    }
                }
            )
            RibbonButton(
                icon = Icons.Default.Archive,
                label = "ZIP",
                tint = CommanderColors.AccentAmber,
                enabled = !activePaneState.isInsideZip,
                onClick = {
                    val targets = vm.getTargetEntries()
                    val defaultName = if (targets.size == 1) "${targets.first().name.substringBeforeLast('.')}.zip" else "archive.zip"
                    if (targets.isNotEmpty()) activeDialog = CommanderDialog.CreateZip(defaultName)
                }
            )
            RibbonButton(
                icon = Icons.Default.Unarchive,
                label = "Extract",
                tint = CommanderColors.AccentGreen,
                onClick = {
                    val zipName = if (activePaneState.isInsideZip) {
                        java.io.File(activePaneState.activeZipPath ?: "").name
                    } else {
                        vm.getTargetEntries().firstOrNull { Formatters.isZipArchive(it.name) }?.name
                    }
                    if (zipName != null) activeDialog = CommanderDialog.ExtractZip(zipName)
                }
            )
            RibbonButton(
                icon = Icons.Default.SelectAll,
                label = "All",
                onClick = { vm.selectAll() }
            )
            RibbonButton(
                icon = Icons.Default.PushPin,
                label = "Pin",
                active = !activePaneState.isInsideZip && activePaneState.currentPath in pinnedPaths,
                onClick = { vm.togglePinCurrentFolder() }
            )
            RibbonButton(
                icon = if (showHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                label = "Hidden",
                active = showHidden,
                onClick = { vm.toggleShowHidden() }
            )
            RibbonButton(
                icon = Icons.Default.ViewColumn,
                label = "Dual",
                active = dualPane,
                onClick = { vm.toggleDualPane() }
            )
            RibbonButton(
                icon = Icons.Default.Preview,
                label = "Preview",
                shortcut = "F3",
                active = showPreview,
                onClick = { vm.togglePreview() }
            )
            RibbonButton(
                icon = Icons.Default.Refresh,
                label = "Refresh",
                onClick = { vm.refreshAll() }
            )
        }
        HorizontalDivider(color = CommanderColors.Border, thickness = 1.dp)

        // Progress bar when file op active
        operation?.let { op ->
            OperationProgressBar(op.title, op.currentFile, op.done, op.total)
        }

        // Main workspace: Left Pane | Right Pane | Preview Inspector
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilePanePanel(
                pane = leftPane,
                isActive = activeSide == PaneSide.LEFT,
                bookmarks = bookmarks,
                pinnedPaths = pinnedPaths,
                onActivate = { vm.setActivePane(PaneSide.LEFT) },
                onNavigate = { vm.navigateTo(PaneSide.LEFT, it) },
                onBack = { vm.navigateBack(PaneSide.LEFT) },
                onUp = { vm.goUp(PaneSide.LEFT) },
                onSearchChange = { vm.setSearchQuery(PaneSide.LEFT, it) },
                onSortClick = {
                    vm.setActivePane(PaneSide.LEFT)
                    vm.setSort(it)
                },
                onEntryClick = { entry, idx -> vm.onEntryClicked(PaneSide.LEFT, entry, idx) },
                onEntryDoubleClick = { entry -> vm.onEntryDoubleClicked(PaneSide.LEFT, entry) },
                onToggleSelect = { entry, idx -> vm.toggleSelectEntry(PaneSide.LEFT, entry, idx) },
                modifier = Modifier.weight(1f)
            )

            if (dualPane) {
                FilePanePanel(
                    pane = rightPane,
                    isActive = activeSide == PaneSide.RIGHT,
                    bookmarks = bookmarks,
                    pinnedPaths = pinnedPaths,
                    onActivate = { vm.setActivePane(PaneSide.RIGHT) },
                    onNavigate = { vm.navigateTo(PaneSide.RIGHT, it) },
                    onBack = { vm.navigateBack(PaneSide.RIGHT) },
                    onUp = { vm.goUp(PaneSide.RIGHT) },
                    onSearchChange = { vm.setSearchQuery(PaneSide.RIGHT, it) },
                    onSortClick = {
                        vm.setActivePane(PaneSide.RIGHT)
                        vm.setSort(it)
                    },
                    onEntryClick = { entry, idx -> vm.onEntryClicked(PaneSide.RIGHT, entry, idx) },
                    onEntryDoubleClick = { entry -> vm.onEntryDoubleClicked(PaneSide.RIGHT, entry) },
                    onToggleSelect = { entry, idx -> vm.toggleSelectEntry(PaneSide.RIGHT, entry, idx) },
                    modifier = Modifier.weight(1f)
                )
            }

            if (showPreview) {
                PreviewInspectorPanel(
                    preview = preview,
                    onOpenExternal = { vm.openExternally(it) },
                    onEnterZip = { vm.enterZip(activeSide, it.path, "") },
                    onExtractOpposite = {
                        vm.extractSelectedTo(toOpposite = dualPane)
                    },
                    modifier = Modifier.width(260.dp)
                )
            }
        }

        // Bottom global status bar
        HorizontalDivider(color = CommanderColors.Border, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CommanderColors.BgRibbon)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = statusBanner,
                color = CommanderColors.TextSecondary,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            clipboard?.let { clip ->
                val badgeColor = if (clip.mode == ClipboardMode.CUT) CommanderColors.AccentAmber else CommanderColors.AccentCyan
                Text(
                    text = "${clip.mode.name}: ${clip.sourcePaths.size} item",
                    color = badgeColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(badgeColor.copy(alpha = 0.14f))
                        .border(1.dp, badgeColor.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Internal: ${Formatters.formatSize(storageStats.freeBytes)} bebas / ${Formatters.formatSize(storageStats.totalBytes)}",
                    color = CommanderColors.TextMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                LinearProgressIndicator(
                    progress = { storageStats.usedFraction },
                    modifier = Modifier.width(72.dp).height(5.dp).clip(RoundedCornerShape(3.dp)),
                    color = if (storageStats.usedFraction > 0.9f) CommanderColors.AccentRed else CommanderColors.AccentCyan,
                    trackColor = CommanderColors.BgInput
                )
            }
        }
    }

    // Dialogs
    when (val dlg = activeDialog) {
        is CommanderDialog.NewFolder -> {
            InputDialog(
                title = "Buat Folder Baru",
                placeholder = "Nama folder",
                initialValue = "",
                confirmLabel = "Buat",
                onDismiss = { activeDialog = null },
                onConfirm = {
                    vm.createFolder(it)
                    activeDialog = null
                }
            )
        }
        is CommanderDialog.Rename -> {
            InputDialog(
                title = "Ganti Nama",
                placeholder = "Nama baru",
                initialValue = dlg.initialName,
                confirmLabel = "Simpan",
                onDismiss = { activeDialog = null },
                onConfirm = {
                    vm.renameSelected(it)
                    activeDialog = null
                }
            )
        }
        is CommanderDialog.CreateZip -> {
            InputDialog(
                title = "Kompres ke Arsip ZIP",
                placeholder = "nama-arsip.zip",
                initialValue = dlg.defaultName,
                confirmLabel = "Buat ZIP",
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
                containerColor = CommanderColors.BgPaneHeader,
                title = { Text("Hapus ${dlg.count} item?", color = CommanderColors.TextPrimary) },
                text = {
                    Text(
                        if (dlg.count == 1) "Hapus permanen \"${dlg.firstName}\"? Tindakan ini tidak bisa dibatalkan."
                        else "Hapus permanen ${dlg.count} file/folder yang dipilih? Tindakan ini tidak bisa dibatalkan.",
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
                    ) { Text("Hapus", color = Color.White) }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text("Batal", color = CommanderColors.TextSecondary)
                    }
                }
            )
        }
        is CommanderDialog.ExtractZip -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = CommanderColors.BgPaneHeader,
                title = { Text("Ekstrak ${dlg.zipName}", color = CommanderColors.TextPrimary, fontSize = 16.sp) },
                text = {
                    Text(
                        "Pilih tujuan ekstraksi arsip ZIP:",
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
                            ) { Text("Panel Sebelah", color = CommanderColors.BgRoot) }
                        }
                        OutlinedButton(
                            onClick = {
                                vm.extractSelectedTo(toOpposite = false)
                                activeDialog = null
                            }
                        ) { Text("Folder Ini", color = CommanderColors.AccentCyan) }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text("Batal", color = CommanderColors.TextSecondary)
                    }
                }
            )
        }
        null -> Unit
    }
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
        containerColor = CommanderColors.BgPaneHeader,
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
                Text("Batal", color = CommanderColors.TextSecondary)
            }
        }
    )
}

@Composable
private fun PermissionGateScreen(onGrantClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().background(CommanderColors.BgRoot),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(420.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CommanderColors.BgPane)
                .border(1.dp, CommanderColors.BorderActive, RoundedCornerShape(12.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.FolderOpen,
                contentDescription = null,
                tint = CommanderColors.AccentCyan,
                modifier = Modifier.size(44.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "DeX Commander",
                color = CommanderColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Dual-pane File & Archive Manager ala Windows Explorer untuk Samsung DeX.",
                color = CommanderColors.TextSecondary,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onGrantClick,
                colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentCyan)
            ) {
                Text("Izinkan Akses Penyimpanan", color = CommanderColors.BgRoot, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
