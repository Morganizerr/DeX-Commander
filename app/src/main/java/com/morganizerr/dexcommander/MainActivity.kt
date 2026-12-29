package com.morganizerr.dexcommander

import android.Manifest
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.OpenableColumns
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.focusable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.filled.Undo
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.morganizerr.dexcommander.core.ElevatedAccess
import com.morganizerr.dexcommander.core.ElevatedMode
import com.morganizerr.dexcommander.core.ElevatedStatus
import com.morganizerr.dexcommander.core.Formatters
import android.media.MediaPlayer
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Slider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.viewinterop.AndroidView
import com.morganizerr.dexcommander.core.AppManager
import com.morganizerr.dexcommander.core.InstalledAppItem
import com.morganizerr.dexcommander.core.UpdateInfo
import kotlinx.coroutines.delay
import rikka.shizuku.Shizuku
import com.morganizerr.dexcommander.core.PowerFeatures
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
    data object ElevatedAccess : CommanderDialog()
    data object AppManager : CommanderDialog()
    data class MediaPlayer(val mediaPaths: List<String>, val startIndex: Int, val isVideo: Boolean) : CommanderDialog()
    data object NewFolder : CommanderDialog()
    data object NewFile : CommanderDialog()
    data class Rename(val initialName: String) : CommanderDialog()
    data class BatchRename(val count: Int, val sampleName: String, val isDirectory: Boolean) : CommanderDialog()
    data class TextEditor(val filePath: String, val fileName: String) : CommanderDialog()
    data class DeleteConfirm(val count: Int, val firstName: String, val insideTrash: Boolean) : CommanderDialog()
    data class CreateZip(val defaultName: String) : CommanderDialog()
    data class ExtractZip(val zipName: String) : CommanderDialog()
    data object About : CommanderDialog()
    data object Duplicates : CommanderDialog()
    data object DiskUsage : CommanderDialog()
    data object Compare : CommanderDialog()
    data object EmptyTrashConfirm : CommanderDialog()
    data class ImageViewer(val imagePaths: List<String>, val startIndex: Int) : CommanderDialog()
}

class MainActivity : ComponentActivity() {
    private val viewModel: CommanderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIncomingIntent(intent)
        setContent {
            val currentTheme by viewModel.appTheme.collectAsState()
            DeXCommanderTheme(appTheme = currentTheme) {
                CommanderRootScreen(viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(incoming: Intent?) {
        if (incoming?.action != Intent.ACTION_VIEW) return
        val uri = incoming.data ?: return
        val resolved = resolveIncomingFile(uri) ?: return
        viewModel.setPendingExternalFile(resolved.absolutePath)
    }

    private fun resolveIncomingFile(uri: Uri): File? {
        return try {
            when (uri.scheme?.lowercase()) {
                "file" -> uri.path?.let(::File)?.takeIf { it.exists() }
                "content" -> {
                    // Direct mapping for own FileProvider & common storage document URIs
                    val rawPath = uri.path.orEmpty()
                    val directCandidate = when {
                        rawPath.startsWith("/external_storage/") ->
                            File(Environment.getExternalStorageDirectory(), rawPath.removePrefix("/external_storage/"))
                        rawPath.contains("/document/primary:") ->
                            File(Environment.getExternalStorageDirectory(), rawPath.substringAfter("/document/primary:"))
                        else -> null
                    }
                    if (directCandidate != null && directCandidate.exists()) {
                        return directCandidate
                    }

                    // Fallback: copy stream into app cache so ZIP/text can still be opened
                    val displayName = contentResolver.query(
                        uri,
                        arrayOf(OpenableColumns.DISPLAY_NAME),
                        null,
                        null,
                        null
                    )?.use { cursor ->
                        if (cursor.moveToFirst()) cursor.getString(0) else null
                    } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "opened_file"

                    val safeName = displayName.replace('/', '_').replace('\\', '_')
                    val outDir = File(cacheDir, "opened").apply { mkdirs() }
                    val dest = File(outDir, safeName)
                    contentResolver.openInputStream(uri)?.use { input ->
                        dest.outputStream().use { output -> input.copyTo(output, 64 * 1024) }
                    }
                    dest.takeIf { it.exists() }
                }
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    private val shizukuPermissionListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == ElevatedAccess.SHIZUKU_REQUEST_CODE) {
                viewModel.refreshElevatedStatus()
                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    viewModel.setElevatedMode(ElevatedMode.SHIZUKU)
                }
            }
        }

    override fun onStart() {
        super.onStart()
        runCatching { Shizuku.addRequestPermissionResultListener(shizukuPermissionListener) }
    }

    override fun onStop() {
        runCatching { Shizuku.removeRequestPermissionResultListener(shizukuPermissionListener) }
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        val granted = checkStorageGranted()
        viewModel.setStoragePermission(granted)
        viewModel.refreshElevatedStatus()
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
    val elevatedMode by vm.elevatedMode.collectAsState()
    val elevatedStatus by vm.elevatedStatus.collectAsState()
    val availableUpdate by vm.availableUpdate.collectAsState()
    val isCheckingUpdate by vm.isCheckingUpdate.collectAsState()
    val isDownloadingUpdate by vm.isDownloadingUpdate.collectAsState()
    val updateDownloadProgress by vm.updateDownloadProgress.collectAsState()
    val downloadedUpdateApk by vm.downloadedUpdateApk.collectAsState()
    val updateError by vm.updateError.collectAsState()
    val installedApps by vm.installedApps.collectAsState()
    val isLoadingApps by vm.isLoadingApps.collectAsState()
    val includeSystemApps by vm.includeSystemApps.collectAsState()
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
    val recursiveSearch by vm.recursiveSearch.collectAsState()
    val fileHashes by vm.fileHashes.collectAsState()
    val isComputingHash by vm.isComputingHash.collectAsState()
    val pendingExternalFile by vm.pendingExternalFile.collectAsState()
    val lastUndo by vm.lastUndo.collectAsState()
    val duplicateGroups by vm.duplicateGroups.collectAsState()
    val isScanningDuplicates by vm.isScanningDuplicates.collectAsState()
    val diskUsageItems by vm.diskUsageItems.collectAsState()
    val isAnalyzingDisk by vm.isAnalyzingDisk.collectAsState()
    val compareResult by vm.compareResult.collectAsState()

    var activeDialog by remember { mutableStateOf<CommanderDialog?>(null) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var newMenuExpanded by remember { mutableStateOf(false) }
    var themeMenuExpanded by remember { mutableStateOf(false) }
    var moreMenuExpanded by remember { mutableStateOf(false) }
    var ctrlHeld by remember { mutableStateOf(false) }
    var shiftHeld by remember { mutableStateOf(false) }
    var previewWidthDp by remember { mutableStateOf(268f) }

    val legacyPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val ok = results.values.all { it }
        vm.setStoragePermission(ok)
    }

    LaunchedEffect(pendingExternalFile) {
        val extPath = pendingExternalFile ?: return@LaunchedEffect
        val file = File(extPath)
        if (file.exists()) {
            val ext = Formatters.extensionOf(file.name, isDirectory = false)
            when {
                Formatters.isZipArchive(file.name) -> {
                    vm.enterZip(activeSide, file.absolutePath, "")
                }
                Formatters.isSupportedArchive(file.name) -> {
                    file.parent?.let { vm.navigateTo(activeSide, it) }
                    activeDialog = CommanderDialog.ExtractZip(file.name)
                }
                Formatters.isTextPreviewable(ext) -> {
                    activeDialog = CommanderDialog.TextEditor(file.absolutePath, file.name)
                }
                else -> {
                    file.parent?.let { vm.navigateTo(activeSide, it) }
                }
            }
        }
        vm.setPendingExternalFile(null)
    }

    LaunchedEffect(Unit) {
        val granted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
        vm.setStoragePermission(granted)
        vm.checkForUpdates(silent = true)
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

    val rootFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var isSearchFocused by remember { mutableStateOf(false) }

    LaunchedEffect(activeDialog) {
        if (activeDialog == null && !isSearchFocused) {
            runCatching { rootFocusRequester.requestFocus() }
        }
    }

    val bookmarks = remember(pinnedPaths) { vm.getQuickBookmarks() }
    val activePaneState = if (activeSide == PaneSide.LEFT) leftPane else rightPane
    val leftLabel = if (leftPane.isInsideZip) File(leftPane.activeZipPath ?: "").name else File(leftPane.currentPath).name.ifBlank { "Internal" }.let { if (leftPane.currentPath == vm.rootPath) "Internal" else it }
    val rightLabel = if (rightPane.isInsideZip) File(rightPane.activeZipPath ?: "").name else File(rightPane.currentPath).name.ifBlank { "Internal" }.let { if (rightPane.currentPath == vm.rootPath) "Internal" else it }
    val activeFolderName = if (activeSide == PaneSide.LEFT) leftLabel else rightLabel

    val contextCallbacks = remember(vm, activeSide) {
        EntryContextCallbacks(
            onOpen = { vm.smartOpen(it) },
            onEditText = { activeDialog = CommanderDialog.TextEditor(it.path, it.name) },
            onBrowseZip = { vm.enterZip(activeSide, it.path, "") },
            onExtractHere = {
                val destName = Formatters.stripArchiveExtension(it.name).ifBlank { "extracted" }
                val dest = File(File(it.path).parent ?: vm.rootPath, destName).absolutePath
                vm.extractArchive(it.path, dest)
            },
            onCompressZip = {
                val targets = vm.getTargetEntries()
                val defaultName = if (targets.size > 1) "archive" else it.name.substringBeforeLast('.')
                activeDialog = CommanderDialog.CreateZip(defaultName)
            },
            onCopyPath = { vm.copyPathToClipboard(it.path) },
            onCopy = { vm.copyToClipboard(ClipboardMode.COPY) },
            onCut = { vm.copyToClipboard(ClipboardMode.CUT) },
            onRename = { activeDialog = CommanderDialog.Rename(it.name) },
            onBatchRename = {
                val targets = vm.getTargetEntries()
                val first = targets.firstOrNull()
                if (first != null && targets.size > 1) {
                    activeDialog = CommanderDialog.BatchRename(targets.size, first.name, first.isDirectory)
                }
            },
            onRestore = { vm.restoreSelectedFromTrash(it) },
            onDelete = {
                val targets = vm.getTargetEntries()
                val count = targets.size.coerceAtLeast(1)
                val first = targets.firstOrNull()?.name ?: it.name
                val insideTrash = vm.isInsideTrash(vm.getActivePane().currentPath)
                activeDialog = CommanderDialog.DeleteConfirm(count, first, insideTrash)
            },
            onPinToggle = { vm.togglePinPath(it.path) }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CommanderColors.BgRoot)
            .focusRequester(rootFocusRequester)
            .focusable()
            .onPreviewKeyEvent { ev ->
                ctrlHeld = ev.isCtrlPressed
                shiftHeld = ev.isShiftPressed
                if (ev.type != KeyEventType.KeyDown || activeDialog != null) return@onPreviewKeyEvent false
                if (isSearchFocused) {
                    if (ev.key == Key.Escape) {
                        focusManager.clearFocus()
                        runCatching { rootFocusRequester.requestFocus() }
                        return@onPreviewKeyEvent true
                    }
                    return@onPreviewKeyEvent false
                }
                when {
                    ev.key == Key.Tab -> { vm.switchPane(); true }
                    ev.key == Key.DirectionDown -> { vm.moveCursor(1); true }
                    ev.key == Key.DirectionUp -> { vm.moveCursor(-1); true }
                    ev.key == Key.Enter || ev.key == Key.NumPadEnter -> { vm.activateCursor(); true }
                    ev.key == Key.Escape -> { vm.clearSelection(activeSide); true }
                    ev.key == Key.Backspace -> { vm.goUp(activeSide); true }
                    ev.isCtrlPressed && ev.key == Key.A -> { vm.selectAll(); true }
                    ev.isCtrlPressed && ev.key == Key.C -> { vm.copyToClipboard(ClipboardMode.COPY); true }
                    ev.isCtrlPressed && ev.key == Key.X -> { vm.copyToClipboard(ClipboardMode.CUT); true }
                    ev.isCtrlPressed && ev.key == Key.V -> { vm.pasteClipboard(); true }
                    ev.isCtrlPressed && ev.key == Key.R -> { vm.refreshAll(); true }
                    ev.key == Key.F2 -> {
                        val targets = vm.getTargetEntries()
                        when {
                            targets.size > 1 -> activeDialog = CommanderDialog.BatchRename(targets.size, targets.first().name, targets.first().isDirectory)
                            targets.size == 1 -> activeDialog = CommanderDialog.Rename(targets.first().name)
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
                            activeDialog = CommanderDialog.DeleteConfirm(
                                targets.size,
                                targets.first().name,
                                vm.isInsideTrash(activePaneState.currentPath)
                            )
                        }
                        true
                    }
                    else -> false
                }
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(CommanderColors.BgRoot)
        ) {
            val compactSidebar = dualPane && showPreview
            val sidebarWidth by animateDpAsState(
                targetValue = if (compactSidebar) 52.dp else 200.dp,
                label = "sidebarWidth"
            )

            // Full-height macOS Finder-style Sidebar
            SidebarNavigationPane(
                bookmarks = bookmarks,
                currentPath = activePaneState.currentPath,
                isInsideZip = activePaneState.isInsideZip,
                compact = compactSidebar,
                headerContent = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (compactSidebar) Arrangement.Center else Arrangement.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (compactSidebar) 0.dp else 4.dp, vertical = 4.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.dx_archiver_logo),
                            contentDescription = "Dx Archiver",
                            modifier = Modifier.size(24.dp).clip(RoundedCornerShape(6.dp))
                        )
                        if (!compactSidebar) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Dx Archiver",
                                color = CommanderColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                },
                onNavigate = { vm.navigateTo(activeSide, it) },
                modifier = Modifier.width(sidebarWidth)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(CommanderColors.Border)
            )

            // Right Main Area: Finder Toolbar + Segmented Tabs + Content + Bottom Path Bar
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(CommanderColors.BgPane)
            ) {
                // 1. Clean Finder Top Toolbar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(CommanderColors.BgRibbon)
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val canBack = activePaneState.historyBack.isNotEmpty() || activePaneState.isInsideZip
                    val canForward = activePaneState.historyForward.isNotEmpty() && !activePaneState.isInsideZip

                    IconButton(
                        onClick = { vm.navigateBack(activeSide) },
                        enabled = canBack,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = if (canBack) CommanderColors.TextPrimary else CommanderColors.TextMuted.copy(alpha = 0.45f),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(
                        onClick = { vm.navigateForward(activeSide) },
                        enabled = canForward,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Forward",
                            tint = if (canForward) CommanderColors.TextPrimary else CommanderColors.TextMuted.copy(alpha = 0.45f),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    IconButton(
                        onClick = { vm.goUp(activeSide) },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            Icons.Default.ArrowUpward,
                            contentDescription = "Up",
                            tint = CommanderColors.TextPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (activePaneState.isInsideZip) File(activePaneState.activeZipPath ?: "").name else activeFolderName,
                        color = if (activePaneState.isInsideZip) CommanderColors.AccentAmber else CommanderColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        Box {
                            CommandBarButton(
                                icon = Icons.Default.CreateNewFolder,
                                tint = CommanderColors.TextSecondary,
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
                                    onClick = { newMenuExpanded = false; activeDialog = CommanderDialog.NewFolder }
                                )
                                DropdownMenuItem(
                                    text = { Text("New Text File", color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                                    onClick = { newMenuExpanded = false; activeDialog = CommanderDialog.NewFile }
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
                                    onClick = { newMenuExpanded = false; vm.pasteClipboard() }
                                )
                            }
                        }

                        CommandBarButton(
                            icon = if (viewMode == ViewMode.GRID) Icons.Default.GridView else Icons.Default.ViewList,
                            tint = CommanderColors.TextPrimary,
                            active = false,
                            onClick = { vm.toggleViewMode() }
                        )

                        Box {
                            CommandBarButton(
                                icon = Icons.Default.SwapVert,
                                tint = CommanderColors.TextSecondary,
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
                            icon = Icons.Default.VerticalSplit,
                            tint = if (dualPane) CommanderColors.AccentCyan else CommanderColors.TextSecondary,
                            active = dualPane,
                            onClick = { vm.toggleDualPane() }
                        )
                        CommandBarButton(
                            icon = Icons.Default.ViewSidebar,
                            tint = if (showPreview) CommanderColors.AccentCyan else CommanderColors.TextSecondary,
                            active = showPreview,
                            onClick = { vm.togglePreview() }
                        )

                        Box {
                            CommandBarButton(
                                icon = Icons.Default.Palette,
                                tint = CommanderColors.TextSecondary,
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

                        Box {
                            CommandBarButton(
                                icon = Icons.Default.MoreVert,
                                tint = CommanderColors.TextSecondary,
                                onClick = { moreMenuExpanded = true }
                            )
                            DropdownMenu(
                                expanded = moreMenuExpanded,
                                onDismissRequest = { moreMenuExpanded = false },
                                modifier = Modifier.background(CommanderColors.BgCard)
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_copy), color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                                    enabled = !activePaneState.isInsideZip,
                                    onClick = { moreMenuExpanded = false; vm.copyToClipboard(ClipboardMode.COPY) }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_cut), color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                                    enabled = !activePaneState.isInsideZip,
                                    onClick = { moreMenuExpanded = false; vm.copyToClipboard(ClipboardMode.CUT) }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_paste), color = if (clipboard != null) CommanderColors.AccentCyan else CommanderColors.TextMuted, fontSize = 13.sp) },
                                    enabled = clipboard != null && !activePaneState.isInsideZip,
                                    onClick = { moreMenuExpanded = false; vm.pasteClipboard() }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_rename), color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                                    enabled = !activePaneState.isInsideZip,
                                    onClick = {
                                        moreMenuExpanded = false
                                        val targets = vm.getTargetEntries()
                                        when {
                                            targets.size > 1 -> activeDialog = CommanderDialog.BatchRename(targets.size, targets.first().name, targets.first().isDirectory)
                                            targets.size == 1 -> activeDialog = CommanderDialog.Rename(targets.first().name)
                                        }
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_delete), color = CommanderColors.AccentRed, fontSize = 13.sp) },
                                    enabled = !activePaneState.isInsideZip,
                                    onClick = {
                                        moreMenuExpanded = false
                                        val targets = vm.getTargetEntries()
                                        if (targets.isNotEmpty()) {
                                            activeDialog = CommanderDialog.DeleteConfirm(targets.size, targets.first().name, vm.isInsideTrash(activePaneState.currentPath))
                                        }
                                    }
                                )
                                HorizontalDivider(color = CommanderColors.BorderSubtle)
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_create_archive), color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                                    enabled = !activePaneState.isInsideZip,
                                    onClick = {
                                        moreMenuExpanded = false
                                        val targets = vm.getTargetEntries()
                                        if (targets.isNotEmpty()) {
                                            val defaultName = if (targets.size == 1) targets.first().name.substringBeforeLast('.') else "archive"
                                            activeDialog = CommanderDialog.CreateZip(defaultName)
                                        }
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_extract_archive), color = CommanderColors.AccentGreen, fontSize = 13.sp) },
                                    onClick = {
                                        moreMenuExpanded = false
                                        val archiveName = if (activePaneState.isInsideZip) {
                                            File(activePaneState.activeZipPath ?: "").name
                                        } else {
                                            vm.getTargetEntries().firstOrNull { Formatters.isSupportedArchive(it.name) }?.name
                                        }
                                        if (archiveName != null) activeDialog = CommanderDialog.ExtractZip(archiveName)
                                    }
                                )
                                HorizontalDivider(color = CommanderColors.BorderSubtle)
                                DropdownMenuItem(
                                    text = { Text(stringResource(if (!activePaneState.isInsideZip && activePaneState.currentPath in pinnedPaths) R.string.menu_unpin else R.string.menu_pin), color = CommanderColors.AccentAmber, fontSize = 13.sp) },
                                    enabled = !activePaneState.isInsideZip,
                                    onClick = { moreMenuExpanded = false; vm.togglePinCurrentFolder() }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(if (showHidden) R.string.menu_hide_hidden else R.string.menu_show_hidden), color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                                    onClick = { moreMenuExpanded = false; vm.toggleShowHidden() }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_refresh), color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                                    onClick = { moreMenuExpanded = false; vm.refreshAll() }
                                )
                                HorizontalDivider(color = CommanderColors.BorderSubtle)
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_duplicates), color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                                    enabled = !activePaneState.isInsideZip,
                                    onClick = {
                                        moreMenuExpanded = false
                                        vm.scanDuplicatesInActivePane()
                                        activeDialog = CommanderDialog.Duplicates
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_disk_usage), color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                                    enabled = !activePaneState.isInsideZip,
                                    onClick = {
                                        moreMenuExpanded = false
                                        vm.analyzeDiskUsageInActivePane()
                                        activeDialog = CommanderDialog.DiskUsage
                                    }
                                )
                                if (dualPane) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.menu_compare_panels), color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                                        enabled = !leftPane.isInsideZip && !rightPane.isInsideZip,
                                        onClick = {
                                            moreMenuExpanded = false
                                            vm.compareDualPanels()
                                            activeDialog = CommanderDialog.Compare
                                        }
                                    )
                                }
                                if (vm.isInsideTrash(activePaneState.currentPath)) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.menu_empty_trash), color = CommanderColors.AccentRed, fontSize = 13.sp) },
                                        onClick = {
                                            moreMenuExpanded = false
                                            activeDialog = CommanderDialog.EmptyTrashConfirm
                                        }
                                    )
                                }
                                HorizontalDivider(color = CommanderColors.BorderSubtle)
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_app_manager), color = CommanderColors.TextPrimary, fontSize = 13.sp) },
                                    onClick = {
                                        moreMenuExpanded = false
                                        vm.loadInstalledApps()
                                        activeDialog = CommanderDialog.AppManager
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.menu_elevated_access), color = CommanderColors.AccentAmber, fontSize = 13.sp) },
                                    onClick = {
                                        moreMenuExpanded = false
                                        vm.refreshElevatedStatus()
                                        activeDialog = CommanderDialog.ElevatedAccess
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (isCheckingUpdate) "Checking updates..." else stringResource(R.string.menu_check_updates),
                                            color = CommanderColors.AccentGreen,
                                            fontSize = 13.sp
                                        )
                                    },
                                    enabled = !isCheckingUpdate,
                                    onClick = {
                                        moreMenuExpanded = false
                                        vm.checkForUpdates(silent = false)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.action_about), color = CommanderColors.AccentCyan, fontSize = 13.sp) },
                                    onClick = { moreMenuExpanded = false; activeDialog = CommanderDialog.About }
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(6.dp))

                    // Finder-style rounded search box with recursive subfolder toggle
                    Row(
                        modifier = Modifier
                            .width(178.dp)
                            .height(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CommanderColors.BgInput)
                            .border(1.dp, CommanderColors.BorderSubtle, RoundedCornerShape(8.dp))
                            .padding(horizontal = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            tint = CommanderColors.TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        BasicTextField(
                            value = activePaneState.searchQuery,
                            onValueChange = { vm.setSearchQuery(activeSide, it) },
                            singleLine = true,
                            textStyle = TextStyle(color = CommanderColors.TextPrimary, fontSize = 12.sp),
                            cursorBrush = SolidColor(CommanderColors.AccentCyan),
                            decorationBox = { inner ->
                                if (activePaneState.searchQuery.isEmpty()) {
                                    Text(
                                        stringResource(R.string.search_hint),
                                        color = CommanderColors.TextMuted,
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                }
                                inner()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { isSearchFocused = it.isFocused }
                        )
                        if (activePaneState.searchQuery.isNotEmpty()) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Clear search",
                                tint = CommanderColors.TextMuted,
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .size(13.dp)
                                    .clickable { vm.setSearchQuery(activeSide, "") }
                            )
                        }
                        Icon(
                            Icons.Default.AccountTree,
                            contentDescription = "Search subfolders",
                            tint = if (recursiveSearch) CommanderColors.AccentCyan else CommanderColors.TextMuted,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { vm.toggleRecursiveSearch() }
                        )
                    }
                }

                HorizontalDivider(color = CommanderColors.Border, thickness = 1.dp)

                // 2. Full-width macOS Finder Segmented Tab Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(CommanderColors.BgTabInactive),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { idx, tab ->
                        val selected = tab.id == activeTabId
                        if (idx > 0) {
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .fillMaxHeight()
                                    .background(CommanderColors.Border)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (selected) CommanderColors.BgTabActive else CommanderColors.BgTabInactive)
                                .clickable { vm.selectTab(tab.id) }
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = tab.title,
                                color = if (selected) CommanderColors.TextPrimary else CommanderColors.TextSecondary,
                                fontSize = 11.5.sp,
                                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (tabs.size > 1 && selected) {
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Close tab",
                                    tint = CommanderColors.TextMuted,
                                    modifier = Modifier
                                        .size(13.dp)
                                        .clickable { vm.closeTab(tab.id) }
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(CommanderColors.Border)
                    )
                    Box(
                        modifier = Modifier
                            .width(30.dp)
                            .fillMaxHeight()
                            .background(CommanderColors.BgTabInactive)
                            .clickable { vm.addTab() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "New Tab",
                            tint = CommanderColors.TextSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                HorizontalDivider(color = CommanderColors.BorderSubtle, thickness = 1.dp)

                operation?.let { op ->
                    OperationProgressBar(op.title, op.currentFile, op.done, op.total)
                }

                // 3. Main Content Workspace
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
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
                                isInsideTrash = vm.isInsideTrash(leftPane.currentPath),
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
                                onEntryDoubleClick = { entry ->
                                    when {
                                        !entry.isDirectory && !entry.isVirtualZipEntry && Formatters.isImagePreviewable(entry.extension) -> {
                                            val imgs = leftPane.visibleEntries.filter { !it.isDirectory && !it.isVirtualZipEntry && Formatters.isImagePreviewable(it.extension) }.map { it.path }
                                            val idx = imgs.indexOf(entry.path).coerceAtLeast(0)
                                            activeDialog = CommanderDialog.ImageViewer(imgs, idx)
                                        }
                                        !entry.isDirectory && !entry.isVirtualZipEntry && entry.category == FileCategory.AUDIO -> {
                                            val tracks = leftPane.visibleEntries.filter { !it.isDirectory && !it.isVirtualZipEntry && it.category == FileCategory.AUDIO }.map { it.path }
                                            val idx = tracks.indexOf(entry.path).coerceAtLeast(0)
                                            activeDialog = CommanderDialog.MediaPlayer(tracks, idx, isVideo = false)
                                        }
                                        !entry.isDirectory && !entry.isVirtualZipEntry && entry.category == FileCategory.VIDEO -> {
                                            val vids = leftPane.visibleEntries.filter { !it.isDirectory && !it.isVirtualZipEntry && it.category == FileCategory.VIDEO }.map { it.path }
                                            val idx = vids.indexOf(entry.path).coerceAtLeast(0)
                                            activeDialog = CommanderDialog.MediaPlayer(vids, idx, isVideo = true)
                                        }
                                        else -> vm.onEntryDoubleClicked(leftPane.side, entry)
                                    }
                                },
                                onToggleSelect = { entry, idx -> vm.toggleSelectEntry(PaneSide.LEFT, entry, idx) },
                                onContextFocus = { entry, idx -> vm.focusForContextMenu(PaneSide.LEFT, entry, idx) },
                                onDropPaths = { paths -> vm.movePathsToDirectory(paths, leftPane.currentPath) },
                                modifier = Modifier.weight(1f)
                            )
                            FilePanePanel(
                                pane = rightPane,
                                isActive = activeSide == PaneSide.RIGHT,
                                showPaneLabel = true,
                                viewMode = viewMode,
                                pinnedPaths = pinnedPaths,
                                isInsideTrash = vm.isInsideTrash(rightPane.currentPath),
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
                                onEntryDoubleClick = { entry ->
                                    when {
                                        !entry.isDirectory && !entry.isVirtualZipEntry && Formatters.isImagePreviewable(entry.extension) -> {
                                            val imgs = rightPane.visibleEntries.filter { !it.isDirectory && !it.isVirtualZipEntry && Formatters.isImagePreviewable(it.extension) }.map { it.path }
                                            val idx = imgs.indexOf(entry.path).coerceAtLeast(0)
                                            activeDialog = CommanderDialog.ImageViewer(imgs, idx)
                                        }
                                        !entry.isDirectory && !entry.isVirtualZipEntry && entry.category == FileCategory.AUDIO -> {
                                            val tracks = rightPane.visibleEntries.filter { !it.isDirectory && !it.isVirtualZipEntry && it.category == FileCategory.AUDIO }.map { it.path }
                                            val idx = tracks.indexOf(entry.path).coerceAtLeast(0)
                                            activeDialog = CommanderDialog.MediaPlayer(tracks, idx, isVideo = false)
                                        }
                                        !entry.isDirectory && !entry.isVirtualZipEntry && entry.category == FileCategory.VIDEO -> {
                                            val vids = rightPane.visibleEntries.filter { !it.isDirectory && !it.isVirtualZipEntry && it.category == FileCategory.VIDEO }.map { it.path }
                                            val idx = vids.indexOf(entry.path).coerceAtLeast(0)
                                            activeDialog = CommanderDialog.MediaPlayer(vids, idx, isVideo = true)
                                        }
                                        else -> vm.onEntryDoubleClicked(rightPane.side, entry)
                                    }
                                },
                                onToggleSelect = { entry, idx -> vm.toggleSelectEntry(PaneSide.RIGHT, entry, idx) },
                                onContextFocus = { entry, idx -> vm.focusForContextMenu(PaneSide.RIGHT, entry, idx) },
                                onDropPaths = { paths -> vm.movePathsToDirectory(paths, rightPane.currentPath) },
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
                            isInsideTrash = vm.isInsideTrash(singlePane.currentPath),
                            contextCallbacks = contextCallbacks,
                            onActivate = { vm.setActivePane(singlePane.side) },
                            onUp = { vm.goUp(singlePane.side) },
                            onSortClick = { vm.setSort(it) },
                            onEntryClick = { entry, idx ->
                                vm.onEntryClicked(singlePane.side, entry, idx, ctrlHeld, shiftHeld)
                            },
                            onEntryDoubleClick = { entry ->
                                    when {
                                        !entry.isDirectory && !entry.isVirtualZipEntry && Formatters.isImagePreviewable(entry.extension) -> {
                                            val imgs = singlePane.visibleEntries.filter { !it.isDirectory && !it.isVirtualZipEntry && Formatters.isImagePreviewable(it.extension) }.map { it.path }
                                            val idx = imgs.indexOf(entry.path).coerceAtLeast(0)
                                            activeDialog = CommanderDialog.ImageViewer(imgs, idx)
                                        }
                                        !entry.isDirectory && !entry.isVirtualZipEntry && entry.category == FileCategory.AUDIO -> {
                                            val tracks = singlePane.visibleEntries.filter { !it.isDirectory && !it.isVirtualZipEntry && it.category == FileCategory.AUDIO }.map { it.path }
                                            val idx = tracks.indexOf(entry.path).coerceAtLeast(0)
                                            activeDialog = CommanderDialog.MediaPlayer(tracks, idx, isVideo = false)
                                        }
                                        !entry.isDirectory && !entry.isVirtualZipEntry && entry.category == FileCategory.VIDEO -> {
                                            val vids = singlePane.visibleEntries.filter { !it.isDirectory && !it.isVirtualZipEntry && it.category == FileCategory.VIDEO }.map { it.path }
                                            val idx = vids.indexOf(entry.path).coerceAtLeast(0)
                                            activeDialog = CommanderDialog.MediaPlayer(vids, idx, isVideo = true)
                                        }
                                        else -> vm.onEntryDoubleClicked(singlePane.side, entry)
                                    }
                                },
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
                                isInsideTrash = vm.isInsideTrash(activePaneState.currentPath),
                                fileHashes = fileHashes,
                                isComputingHash = isComputingHash,
                                onOpenExternal = { vm.smartOpen(it) },
                                onEditText = { activeDialog = CommanderDialog.TextEditor(it.path, it.name) },
                                onRestore = { vm.restoreSelectedFromTrash(it) },
                                onComputeHash = { vm.computeHashesFor(it) },
                                onCopyText = { label, value -> vm.copyTextToClipboard(label, value) },
                                onEnterZip = { vm.enterZip(activeSide, it.path, "") },
                                onExtractOpposite = { vm.extractSelectedTo(toOpposite = dualPane) },
                                onCopyPath = { vm.copyPathToClipboard(it.path) },
                                modifier = Modifier.width(previewWidthDp.dp)
                            )
                        }
                    }
                }

                // 4. Finder Bottom Status & Path Bar
                HorizontalDivider(color = CommanderColors.BorderSubtle, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(CommanderColors.BgAddressBar)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Default.Visibility,
                        contentDescription = "Toggle details preview",
                        tint = if (showPreview) CommanderColors.AccentCyan else CommanderColors.TextMuted,
                        modifier = Modifier.size(15.dp).clickable { vm.togglePreview() }
                    )
                    Icon(
                        Icons.Default.Fingerprint,
                        contentDescription = "Compute hash",
                        tint = CommanderColors.TextMuted,
                        modifier = Modifier.size(15.dp).clickable {
                            vm.getTargetEntries().firstOrNull()?.let {
                                if (!showPreview) vm.togglePreview()
                                vm.computeHashesFor(it)
                            }
                        }
                    )
                    Icon(
                        Icons.Default.Info,
                        contentDescription = stringResource(R.string.about_title),
                        tint = CommanderColors.TextMuted,
                        modifier = Modifier.size(15.dp).clickable { activeDialog = CommanderDialog.About }
                    )

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (activePaneState.isInsideZip) {
                            Text(
                                text = "${File(activePaneState.activeZipPath ?: "").name}${if (activePaneState.zipSubPath.isNotEmpty()) " › ${activePaneState.zipSubPath}" else ""}",
                                color = CommanderColors.AccentAmber,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        } else {
                            val rel = activePaneState.currentPath.removePrefix(vm.rootPath)
                            val crumbs = if (activePaneState.currentPath.startsWith(vm.rootPath)) {
                                listOf("Internal" to vm.rootPath) + rel.split('/')
                                    .filter { it.isNotEmpty() }
                                    .runningFold("" to vm.rootPath) { acc, seg -> seg to "${acc.second}/$seg" }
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
                                        modifier = Modifier.padding(horizontal = 2.dp).size(12.dp)
                                    )
                                }
                                Text(
                                    text = label,
                                    color = if (idx == crumbs.lastIndex) CommanderColors.TextPrimary else CommanderColors.TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    modifier = Modifier.clickable { vm.navigateTo(activeSide, path) }
                                )
                            }
                        }
                    }

                    val realCount = activePaneState.visibleEntries.count { it.category != FileCategory.PARENT }
                    val selCount = activePaneState.selectedPaths.size
                    val infoText = buildString {
                        append("$realCount items")
                        if (selCount > 0) append(" ($selCount selected)")
                        else if (statusBanner.isNotBlank() && statusBanner != "Ready") append(" · $statusBanner")
                        append(" · ${Formatters.formatSize(storageStats.freeBytes)} ${context.getString(R.string.status_free)}")
                    }
                    if (vm.isInsideTrash(activePaneState.currentPath) && realCount > 0) {
                        Text(
                            text = stringResource(R.string.menu_empty_trash),
                            color = CommanderColors.AccentRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(CommanderColors.AccentRed.copy(alpha = 0.12f))
                                .clickable { activeDialog = CommanderDialog.EmptyTrashConfirm }
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    lastUndo?.let { undo ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(CommanderColors.AccentAmber.copy(alpha = 0.18f))
                                .clickable { vm.undoLastAction() }
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Icon(Icons.Default.Undo, contentDescription = null, tint = CommanderColors.AccentAmber, modifier = Modifier.size(12.dp))
                            Text(
                                text = stringResource(R.string.action_undo),
                                color = CommanderColors.AccentAmber,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    if (selCount > 0) {
                        Text(
                            text = stringResource(R.string.status_clear_selection),
                            color = CommanderColors.AccentCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(CommanderColors.AccentCyan.copy(alpha = 0.12f))
                                .clickable { vm.clearSelection(activeSide) }
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = infoText,
                        color = CommanderColors.TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    LinearProgressIndicator(
                        progress = { storageStats.usedFraction },
                        modifier = Modifier.width(56.dp).height(5.dp).clip(RoundedCornerShape(3.dp)),
                        color = if (storageStats.usedFraction > 0.9f) CommanderColors.AccentRed else CommanderColors.AccentCyan,
                        trackColor = CommanderColors.Border,
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )
                }
            }
        }
    }

    val upd = availableUpdate
    if (upd != null && activeDialog == null) {
        UpdateDialog(
            info = upd,
            isDownloading = isDownloadingUpdate,
            progress = updateDownloadProgress,
            hasDownloadedApk = downloadedUpdateApk != null,
            errorMessage = updateError,
            onDownloadAndInstall = { vm.downloadAndInstallUpdate() },
            onInstallNow = { vm.installDownloadedUpdate() },
            onDismiss = { vm.dismissUpdate() }
        )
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
        is CommanderDialog.BatchRename -> {
            BatchRenameDialog(
                count = dlg.count,
                sampleName = dlg.sampleName,
                sampleIsDir = dlg.isDirectory,
                onDismiss = { activeDialog = null },
                onConfirm = { prefix, suffix, findText, replaceText, addNum ->
                    vm.batchRenameSelected(prefix, suffix, findText, replaceText, addNum)
                    activeDialog = null
                }
            )
        }
        is CommanderDialog.TextEditor -> {
            TextEditorDialog(
                filePath = dlg.filePath,
                fileName = dlg.fileName,
                vm = vm,
                onDismiss = { activeDialog = null }
            )
        }
        is CommanderDialog.CreateZip -> {
            CompressArchiveDialog(
                defaultName = dlg.defaultName,
                onDismiss = { activeDialog = null },
                onConfirm = { name, isTarGz ->
                    vm.compressSelectedAs(name, isTarGz)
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
                        when {
                            dlg.insideTrash && dlg.count == 1 -> "Permanently delete \"${dlg.firstName}\" from Trash? This cannot be undone."
                            dlg.insideTrash -> "Permanently delete ${dlg.count} item(s) from Trash? This cannot be undone."
                            dlg.count == 1 -> "Move \"${dlg.firstName}\" to Trash, or delete it permanently?"
                            else -> "Move ${dlg.count} selected item(s) to Trash, or delete permanently?"
                        },
                        color = CommanderColors.TextSecondary,
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!dlg.insideTrash) {
                            Button(
                                onClick = {
                                    vm.moveSelectedToTrash()
                                    activeDialog = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentCyan)
                            ) { Text("Move to Trash", color = CommanderColors.BgRoot) }
                        }
                        Button(
                            onClick = {
                                vm.deleteSelected()
                                activeDialog = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentRed)
                        ) { Text("Delete Forever", color = Color.White) }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text("Cancel", color = CommanderColors.TextSecondary)
                    }
                }
            )
        }
        is CommanderDialog.ExtractZip -> {
            var password by remember { mutableStateOf("") }
            val is7z = dlg.zipName.lowercase().endsWith(".7z")
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = CommanderColors.BgCard,
                title = { Text("Extract ${dlg.zipName}", color = CommanderColors.TextPrimary, fontSize = 16.sp) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Choose extraction destination:",
                            color = CommanderColors.TextSecondary,
                            fontSize = 13.sp
                        )
                        if (is7z) {
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                singleLine = true,
                                label = { Text("Password (optional for encrypted .7z)", color = CommanderColors.TextMuted, fontSize = 11.sp) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = CommanderColors.TextPrimary,
                                    unfocusedTextColor = CommanderColors.TextPrimary,
                                    focusedBorderColor = CommanderColors.AccentCyan,
                                    unfocusedBorderColor = CommanderColors.Border
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                },
                confirmButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (dualPane) {
                            Button(
                                onClick = {
                                    vm.extractSelectedWithPassword(toOpposite = true, password = password)
                                    activeDialog = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentGreen)
                            ) { Text("Other Pane", color = CommanderColors.BgRoot) }
                        }
                        OutlinedButton(
                            onClick = {
                                vm.extractSelectedWithPassword(toOpposite = false, password = password)
                                activeDialog = null
                            }
                        ) { Text("Here", color = CommanderColors.AccentCyan) }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text(stringResource(R.string.action_cancel), color = CommanderColors.TextSecondary)
                    }
                }
            )
        }
        is CommanderDialog.AppManager -> {
            AppManagerDialog(
                apps = installedApps,
                isLoading = isLoadingApps,
                includeSystem = includeSystemApps,
                onToggleSystem = { vm.loadInstalledApps(it) },
                onBackup = { vm.backupAppApk(it) },
                onInfo = { AppManager.openAppInfo(context, it.packageName) },
                onUninstall = { AppManager.uninstallApp(context, it.packageName) },
                onDismiss = { activeDialog = null }
            )
        }
        is CommanderDialog.MediaPlayer -> {
            MediaPlayerDialog(
                mediaPaths = dlg.mediaPaths,
                startIndex = dlg.startIndex,
                isVideo = dlg.isVideo,
                onDismiss = { activeDialog = null }
            )
        }
        is CommanderDialog.ElevatedAccess -> {
            ElevatedAccessDialog(
                currentMode = elevatedMode,
                status = elevatedStatus,
                onRefresh = { vm.refreshElevatedStatus() },
                onSelectMode = { mode ->
                    if (mode == ElevatedMode.SHIZUKU && !elevatedStatus.shizukuGranted) {
                        vm.requestShizukuPermission()
                    } else {
                        vm.setElevatedMode(mode)
                    }
                },
                onOpenPath = { path ->
                    vm.navigateTo(activeSide, path)
                    activeDialog = null
                },
                onDismiss = { activeDialog = null }
            )
        }
        is CommanderDialog.About -> {
            AboutDialog(onDismiss = { activeDialog = null })
        }
        is CommanderDialog.Duplicates -> {
            DuplicatesDialog(
                groups = duplicateGroups,
                isScanning = isScanningDuplicates,
                onTrashExtras = {
                    vm.trashExtraDuplicates()
                    activeDialog = null
                },
                onDismiss = { activeDialog = null }
            )
        }
        is CommanderDialog.DiskUsage -> {
            DiskUsageDialog(
                items = diskUsageItems,
                isAnalyzing = isAnalyzingDisk,
                onOpenFolder = { path ->
                    vm.navigateTo(activeSide, path)
                    activeDialog = null
                },
                onDismiss = { activeDialog = null }
            )
        }
        is CommanderDialog.Compare -> {
            ComparePanelsDialog(
                result = compareResult,
                leftLabel = leftLabel,
                rightLabel = rightLabel,
                onDismiss = { activeDialog = null }
            )
        }
        is CommanderDialog.EmptyTrashConfirm -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = CommanderColors.BgCard,
                title = { Text(stringResource(R.string.menu_empty_trash), color = CommanderColors.TextPrimary) },
                text = {
                    Text(
                        "Permanently delete all items inside Trash? This cannot be undone.",
                        color = CommanderColors.TextSecondary,
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            vm.emptyTrash()
                            activeDialog = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentRed)
                    ) { Text("Delete All", color = Color.White) }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text(stringResource(R.string.action_cancel), color = CommanderColors.TextSecondary)
                    }
                }
            )
        }
        is CommanderDialog.ImageViewer -> {
            ImageViewerDialog(
                imagePaths = dlg.imagePaths,
                startIndex = dlg.startIndex,
                onDismiss = { activeDialog = null }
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

@Composable
private fun CompressArchiveDialog(
    defaultName: String,
    onDismiss: () -> Unit,
    onConfirm: (String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf(defaultName.removeSuffix(".zip").removeSuffix(".tar.gz")) }
    var isTarGz by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommanderColors.BgCard,
        title = { Text("Create Archive", color = CommanderColors.TextPrimary, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FormatChip("ZIP", selected = !isTarGz) { isTarGz = false }
                    FormatChip("TAR.GZ", selected = isTarGz) { isTarGz = true }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    placeholder = { Text("archive-name", color = CommanderColors.TextMuted) },
                    suffix = { Text(if (isTarGz) ".tar.gz" else ".zip", color = CommanderColors.TextMuted, fontSize = 12.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CommanderColors.TextPrimary,
                        unfocusedTextColor = CommanderColors.TextPrimary,
                        focusedBorderColor = CommanderColors.AccentCyan,
                        unfocusedBorderColor = CommanderColors.Border
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onConfirm(name.trim(), isTarGz) },
                colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentCyan)
            ) { Text(if (isTarGz) "Create TAR.GZ" else "Create ZIP", color = CommanderColors.BgRoot) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = CommanderColors.TextSecondary)
            }
        }
    )
}

@Composable
private fun FormatChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) CommanderColors.AccentCyan.copy(alpha = 0.2f) else CommanderColors.BgInput)
            .border(
                width = 1.dp,
                color = if (selected) CommanderColors.AccentCyan else CommanderColors.Border,
                shape = RoundedCornerShape(6.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (selected) CommanderColors.AccentCyan else CommanderColors.TextSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun BatchRenameDialog(
    count: Int,
    sampleName: String,
    sampleIsDir: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, Boolean) -> Unit
) {
    var prefix by remember { mutableStateOf("") }
    var suffix by remember { mutableStateOf("") }
    var findText by remember { mutableStateOf("") }
    var replaceText by remember { mutableStateOf("") }
    var addNumbering by remember { mutableStateOf(true) }

    val previewName = remember(prefix, suffix, findText, replaceText, addNumbering, sampleName) {
        PowerFeatures.computeBatchRenameName(
            originalName = sampleName,
            isDirectory = sampleIsDir,
            index = 0,
            prefix = prefix,
            suffix = suffix,
            findText = findText,
            replaceText = replaceText,
            addNumbering = addNumbering
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommanderColors.BgCard,
        title = { Text("Batch Rename ($count items)", color = CommanderColors.TextPrimary, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = prefix,
                    onValueChange = { prefix = it },
                    singleLine = true,
                    label = { Text("Prefix", color = CommanderColors.TextMuted, fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CommanderColors.TextPrimary,
                        unfocusedTextColor = CommanderColors.TextPrimary,
                        focusedBorderColor = CommanderColors.AccentCyan,
                        unfocusedBorderColor = CommanderColors.Border
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = suffix,
                    onValueChange = { suffix = it },
                    singleLine = true,
                    label = { Text("Suffix (before extension)", color = CommanderColors.TextMuted, fontSize = 11.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = CommanderColors.TextPrimary,
                        unfocusedTextColor = CommanderColors.TextPrimary,
                        focusedBorderColor = CommanderColors.AccentCyan,
                        unfocusedBorderColor = CommanderColors.Border
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = findText,
                        onValueChange = { findText = it },
                        singleLine = true,
                        label = { Text("Find", color = CommanderColors.TextMuted, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CommanderColors.TextPrimary,
                            unfocusedTextColor = CommanderColors.TextPrimary,
                            focusedBorderColor = CommanderColors.AccentCyan,
                            unfocusedBorderColor = CommanderColors.Border
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = replaceText,
                        onValueChange = { replaceText = it },
                        singleLine = true,
                        label = { Text("Replace", color = CommanderColors.TextMuted, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CommanderColors.TextPrimary,
                            unfocusedTextColor = CommanderColors.TextPrimary,
                            focusedBorderColor = CommanderColors.AccentCyan,
                            unfocusedBorderColor = CommanderColors.Border
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = addNumbering,
                        onCheckedChange = { addNumbering = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = CommanderColors.AccentCyan,
                            uncheckedColor = CommanderColors.TextMuted,
                            checkmarkColor = CommanderColors.BgRoot
                        )
                    )
                    Text("Auto-number (_01, _02, ...)", color = CommanderColors.TextPrimary, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(CommanderColors.BgInput)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Preview: $previewName",
                        color = CommanderColors.AccentCyan,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(prefix, suffix, findText, replaceText, addNumbering) },
                colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentCyan)
            ) { Text("Rename All", color = CommanderColors.BgRoot) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = CommanderColors.TextSecondary)
            }
        }
    )
}

@Composable
private fun TextEditorDialog(
    filePath: String,
    fileName: String,
    vm: CommanderViewModel,
    onDismiss: () -> Unit
) {
    var content by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var truncated by remember { mutableStateOf(false) }
    var loadError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(filePath) {
        val res = vm.loadEditableText(filePath)
        loading = false
        res.onSuccess { (text, isTruncated) ->
            content = text
            truncated = isTruncated
        }.onFailure { err ->
            loadError = err.message ?: "Failed to read file"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommanderColors.BgCard,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = fileName,
                    color = CommanderColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (!loading && loadError == null) {
                    Text(
                        text = "${content.lines().size} lines · ${content.length} chars",
                        color = CommanderColors.TextMuted,
                        fontSize = 10.sp
                    )
                }
            }
        },
        text = {
            when {
                loading -> Text("Loading...", color = CommanderColors.TextSecondary, fontSize = 12.sp)
                loadError != null -> Text(loadError!!, color = CommanderColors.AccentRed, fontSize = 12.sp)
                else -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (truncated) {
                        Text(
                            "File exceeds 256 KB — opened read-only to prevent data loss.",
                            color = CommanderColors.AccentAmber,
                            fontSize = 11.sp
                        )
                    }
                    OutlinedTextField(
                        value = content,
                        onValueChange = { if (!truncated) content = it },
                        readOnly = truncated,
                        textStyle = TextStyle(
                            color = CommanderColors.TextPrimary,
                            fontSize = 11.5.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 16.sp
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = CommanderColors.TextPrimary,
                            unfocusedTextColor = CommanderColors.TextPrimary,
                            focusedBorderColor = CommanderColors.AccentCyan,
                            unfocusedBorderColor = CommanderColors.Border
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    )
                }
            }
        },
        confirmButton = {
            if (!truncated && !loading && loadError == null) {
                Button(
                    onClick = {
                        vm.saveEditableText(filePath, content)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentCyan)
                ) { Text("Save", color = CommanderColors.BgRoot) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (truncated) "Close" else "Cancel", color = CommanderColors.TextSecondary)
            }
        }
    )
}

@Composable
private fun AboutDialog(onDismiss: () -> Unit) {
    val features = listOf(
        stringResource(R.string.about_feat_ui_title) to stringResource(R.string.about_feat_ui_desc),
        stringResource(R.string.about_feat_dual_title) to stringResource(R.string.about_feat_dual_desc),
        stringResource(R.string.about_feat_archive_title) to stringResource(R.string.about_feat_archive_desc),
        stringResource(R.string.about_feat_editor_title) to stringResource(R.string.about_feat_editor_desc),
        stringResource(R.string.about_feat_power_title) to stringResource(R.string.about_feat_power_desc),
        stringResource(R.string.about_feat_sys_title) to stringResource(R.string.about_feat_sys_desc)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommanderColors.BgCard,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.dx_archiver_logo),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(38.dp).clip(RoundedCornerShape(9.dp))
                )
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        color = CommanderColors.TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "v${BuildConfig.VERSION_NAME} · ${stringResource(R.string.about_subtitle)}",
                        color = CommanderColors.TextMuted,
                        fontSize = 11.5.sp
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CommanderColors.BgInput)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.about_developer_label),
                        color = CommanderColors.TextMuted,
                        fontSize = 12.sp
                    )
                    Text(
                        text = stringResource(R.string.about_developer_name),
                        color = CommanderColors.AccentCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.about_features_heading),
                    color = CommanderColors.TextPrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                features.forEach { (title, desc) ->
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "• $title",
                            color = CommanderColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = desc,
                            color = CommanderColors.TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(start = 10.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentCyan)
            ) {
                Text(stringResource(R.string.action_close), color = Color.White)
            }
        }
    )
}

@Composable
private fun DuplicatesDialog(
    groups: List<com.morganizerr.dexcommander.core.DuplicateGroup>,
    isScanning: Boolean,
    onTrashExtras: () -> Unit,
    onDismiss: () -> Unit
) {
    val wasted = groups.sumOf { it.sizeBytes * (it.files.size - 1) }
    val extraCount = groups.sumOf { it.files.size - 1 }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommanderColors.BgCard,
        title = {
            Text(
                stringResource(R.string.menu_duplicates),
                color = CommanderColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            when {
                isScanning -> Text("Scanning files by size & MD5...", color = CommanderColors.TextSecondary, fontSize = 12.sp)
                groups.isEmpty() -> Text("No duplicate files found in this folder.", color = CommanderColors.TextSecondary, fontSize = 13.sp)
                else -> Column(
                    modifier = Modifier.fillMaxWidth().height(280.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "${groups.size} group(s) · $extraCount extra file(s) · ${Formatters.formatSize(wasted)} wasted",
                        color = CommanderColors.AccentAmber,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    groups.forEach { g ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(CommanderColors.BgInput)
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                "${Formatters.formatSize(g.sizeBytes)} × ${g.files.size}",
                                color = CommanderColors.AccentCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            g.files.forEachIndexed { idx, file ->
                                Text(
                                    text = (if (idx == 0) "Keep: " else "Dup:  ") + file.name,
                                    color = if (idx == 0) CommanderColors.AccentGreen else CommanderColors.TextSecondary,
                                    fontSize = 10.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (!isScanning && extraCount > 0) {
                Button(
                    onClick = onTrashExtras,
                    colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentRed)
                ) { Text("Trash $extraCount Extras", color = Color.White) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close), color = CommanderColors.TextSecondary)
            }
        }
    )
}

@Composable
private fun DiskUsageDialog(
    items: List<com.morganizerr.dexcommander.core.DiskUsageItem>,
    isAnalyzing: Boolean,
    onOpenFolder: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val total = items.sumOf { it.sizeBytes }.coerceAtLeast(1L)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommanderColors.BgCard,
        title = {
            Text(
                stringResource(R.string.menu_disk_usage),
                color = CommanderColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            when {
                isAnalyzing -> Text("Calculating folder sizes...", color = CommanderColors.TextSecondary, fontSize = 12.sp)
                items.isEmpty() -> Text("This folder is empty.", color = CommanderColors.TextSecondary, fontSize = 13.sp)
                else -> Column(
                    modifier = Modifier.fillMaxWidth().height(300.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Total: ${Formatters.formatSize(items.sumOf { it.sizeBytes })}",
                        color = CommanderColors.TextMuted,
                        fontSize = 11.sp
                    )
                    items.take(40).forEach { item ->
                        val frac = (item.sizeBytes.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(CommanderColors.BgInput)
                                .clickable(enabled = item.isDirectory) { onOpenFolder(item.path) }
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = item.name,
                                    color = if (item.isDirectory) CommanderColors.AccentCyan else CommanderColors.TextPrimary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${Formatters.formatSize(item.sizeBytes)} (${(frac * 100).toInt()}%)",
                                    color = CommanderColors.TextSecondary,
                                    fontSize = 10.5.sp
                                )
                            }
                            LinearProgressIndicator(
                                progress = { frac },
                                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                                color = if (item.isDirectory) CommanderColors.AccentCyan else CommanderColors.AccentAmber,
                                trackColor = CommanderColors.Border,
                                gapSize = 0.dp,
                                drawStopIndicator = {}
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentCyan)
            ) { Text(stringResource(R.string.action_close), color = Color.White) }
        }
    )
}

@Composable
private fun ComparePanelsDialog(
    result: com.morganizerr.dexcommander.core.CompareResult?,
    leftLabel: String,
    rightLabel: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommanderColors.BgCard,
        title = {
            Text(
                "$leftLabel ↔ $rightLabel",
                color = CommanderColors.TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            if (result == null) {
                Text("Comparing...", color = CommanderColors.TextSecondary, fontSize = 12.sp)
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth().height(280.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Identical: ${result.identicalCount} · Only in $leftLabel: ${result.onlyInLeft.size} · Only in $rightLabel: ${result.onlyInRight.size} · Different size: ${result.differentSize.size}",
                        color = CommanderColors.TextMuted,
                        fontSize = 11.sp
                    )
                    if (result.onlyInLeft.isNotEmpty()) {
                        Text("Only in $leftLabel", color = CommanderColors.AccentCyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        result.onlyInLeft.take(20).forEach {
                            Text("• $it", color = CommanderColors.TextPrimary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (result.onlyInRight.isNotEmpty()) {
                        Text("Only in $rightLabel", color = CommanderColors.AccentPurple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        result.onlyInRight.take(20).forEach {
                            Text("• $it", color = CommanderColors.TextPrimary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    if (result.differentSize.isNotEmpty()) {
                        Text("Different Size", color = CommanderColors.AccentAmber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        result.differentSize.take(20).forEach { (name, lSize, rSize) ->
                            Text(
                                "• $name (${Formatters.formatSize(lSize)} vs ${Formatters.formatSize(rSize)})",
                                color = CommanderColors.TextPrimary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentCyan)
            ) { Text(stringResource(R.string.action_close), color = Color.White) }
        }
    )
}

@Composable
private fun ImageViewerDialog(
    imagePaths: List<String>,
    startIndex: Int,
    onDismiss: () -> Unit
) {
    var currentIndex by remember { mutableStateOf(startIndex.coerceIn(0, (imagePaths.size - 1).coerceAtLeast(0))) }
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    val path = imagePaths.getOrNull(currentIndex) ?: return
    val bitmap by produceState<Bitmap?>(initialValue = null, path) {
        value = withContext(Dispatchers.IO) {
            runCatching { BitmapFactory.decodeFile(path) }.getOrNull()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF121214),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = File(path).name,
                    color = Color.White,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${currentIndex + 1} / ${imagePaths.size}",
                    color = Color(0xFF9E9EA6),
                    fontSize = 11.sp
                )
            }
        },
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black)
                    .pointerInput(path) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 4f)
                            scale = newScale
                            if (newScale > 1f) {
                                offsetX += pan.x
                                offsetY += pan.y
                            } else {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                val bmp = bitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = File(path).name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offsetX,
                                translationY = offsetY
                            )
                    )
                } else {
                    Text("Loading image...", color = Color(0xFF9E9EA6), fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = { scale = (scale - 0.5f).coerceAtLeast(1f); if (scale == 1f) { offsetX = 0f; offsetY = 0f } }) {
                    Icon(Icons.Default.ZoomOut, contentDescription = "Zoom out", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { scale = (scale + 0.5f).coerceAtMost(4f) }) {
                    Icon(Icons.Default.ZoomIn, contentDescription = "Zoom in", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    enabled = currentIndex > 0,
                    onClick = { currentIndex--; scale = 1f; offsetX = 0f; offsetY = 0f }
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous", tint = if (currentIndex > 0) Color.White else Color.Gray, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    enabled = currentIndex < imagePaths.lastIndex,
                    onClick = { currentIndex++; scale = 1f; offsetX = 0f; offsetY = 0f }
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next", tint = if (currentIndex < imagePaths.lastIndex) Color.White else Color.Gray, modifier = Modifier.size(18.dp))
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_close), color = CommanderColors.AccentCyan)
                }
            }
        }
    )
}


@Composable
private fun ElevatedAccessDialog(
    currentMode: ElevatedMode,
    status: ElevatedStatus,
    onRefresh: () -> Unit,
    onSelectMode: (ElevatedMode) -> Unit,
    onOpenPath: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommanderColors.BgCard,
        titleContentColor = CommanderColors.TextPrimary,
        textContentColor = CommanderColors.TextSecondary,
        title = {
            Text(
                text = stringResource(R.string.menu_elevated_access),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = CommanderColors.TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Active mode: ${currentMode.label}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CommanderColors.AccentCyan
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(CommanderColors.BgPane)
                        .border(1.dp, CommanderColors.BorderSubtle, RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Shizuku: ${when {
                            status.shizukuGranted -> "Running & Granted"
                            status.shizukuRunning -> "Running (Needs Permission)"
                            else -> "Not Running"
                        }}",
                        fontSize = 12.sp,
                        color = if (status.shizukuGranted) CommanderColors.AccentGreen else CommanderColors.TextPrimary
                    )
                    Text(
                        text = "Root (su): ${if (status.rootAvailable) "Available" else "Not Found"}",
                        fontSize = 12.sp,
                        color = if (status.rootAvailable) CommanderColors.AccentGreen else CommanderColors.TextMuted
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = { onSelectMode(ElevatedMode.NONE) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Normal", fontSize = 11.sp, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onSelectMode(ElevatedMode.SHIZUKU) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            if (status.shizukuGranted) "Shizuku" else "Grant Shizuku",
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = { onSelectMode(ElevatedMode.ROOT) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Root", fontSize = 11.sp, maxLines = 1)
                    }
                }

                HorizontalDivider(color = CommanderColors.BorderSubtle)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onOpenPath(ElevatedAccess.ANDROID_DATA_PATH) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentCyan)
                    ) {
                        Text("Android/data", fontSize = 11.sp, color = Color.White, maxLines = 1)
                    }
                    Button(
                        onClick = { onOpenPath(ElevatedAccess.ANDROID_OBB_PATH) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentCyan)
                    ) {
                        Text("Android/obb", fontSize = 11.sp, color = Color.White, maxLines = 1)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onRefresh) {
                Text("Refresh", color = CommanderColors.AccentCyan)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close), color = CommanderColors.TextPrimary)
            }
        }
    )
}


@Composable
private fun UpdateDialog(
    info: UpdateInfo,
    isDownloading: Boolean,
    progress: Float,
    hasDownloadedApk: Boolean,
    errorMessage: String?,
    onDownloadAndInstall: () -> Unit,
    onInstallNow: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isDownloading) onDismiss() },
        containerColor = CommanderColors.BgCard,
        titleContentColor = CommanderColors.TextPrimary,
        textContentColor = CommanderColors.TextSecondary,
        title = {
            Text(
                text = "Update Available (${info.tagName})",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = CommanderColors.TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Current: v${BuildConfig.VERSION_NAME} → New: ${info.tagName}",
                    fontSize = 12.sp,
                    color = CommanderColors.AccentCyan,
                    fontWeight = FontWeight.SemiBold
                )
                if (info.apkSizeBytes > 0L) {
                    Text(
                        text = "APK Size: ${Formatters.formatSize(info.apkSizeBytes)}",
                        fontSize = 11.sp,
                        color = CommanderColors.TextMuted
                    )
                }
                Text(
                    text = info.releaseNotes.take(600),
                    fontSize = 12.sp,
                    color = CommanderColors.TextSecondary,
                    lineHeight = 16.sp
                )
                if (isDownloading) {
                    val pct = (progress * 100f).toInt().coerceIn(0, 100)
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = CommanderColors.AccentGreen,
                        trackColor = CommanderColors.BorderSubtle,
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )
                    Text(
                        text = "Downloading update... $pct%",
                        fontSize = 11.sp,
                        color = CommanderColors.AccentGreen
                    )
                }
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        fontSize = 11.sp,
                        color = CommanderColors.AccentRed
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDownloading) {
                Text("Later", color = CommanderColors.TextMuted)
            }
        },
        confirmButton = {
            if (hasDownloadedApk && !isDownloading) {
                Button(
                    onClick = onInstallNow,
                    colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentGreen)
                ) {
                    Text("Install Update", color = Color.White)
                }
            } else {
                Button(
                    onClick = onDownloadAndInstall,
                    enabled = !isDownloading,
                    colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentCyan)
                ) {
                    Text(
                        if (isDownloading) "Downloading..." else "Download & Install",
                        color = Color.White
                    )
                }
            }
        }
    )
}


@Composable
private fun AppManagerDialog(
    apps: List<InstalledAppItem>,
    isLoading: Boolean,
    includeSystem: Boolean,
    onToggleSystem: (Boolean) -> Unit,
    onBackup: (InstalledAppItem) -> Unit,
    onInfo: (InstalledAppItem) -> Unit,
    onUninstall: (InstalledAppItem) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(apps, query) {
        if (query.isBlank()) apps else {
            val q = query.trim().lowercase()
            apps.filter { it.appName.lowercase().contains(q) || it.packageName.lowercase().contains(q) }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CommanderColors.BgCard,
        titleContentColor = CommanderColors.TextPrimary,
        textContentColor = CommanderColors.TextSecondary,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "App Manager (${filtered.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CommanderColors.TextPrimary
                )
                TextButton(onClick = { onToggleSystem(!includeSystem) }) {
                    Text(
                        if (includeSystem) "Hide System" else "Show System",
                        fontSize = 11.sp,
                        color = CommanderColors.AccentCyan
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Filter app name or package...", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = CommanderColors.AccentCyan)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(340.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(filtered, key = { _, it -> it.packageName }) { _, app ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CommanderColors.BgPane)
                                    .border(1.dp, CommanderColors.BorderSubtle, RoundedCornerShape(8.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${app.appName} (v${app.versionName})",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CommanderColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${app.packageName} · ${Formatters.formatSize(app.apkSizeBytes)}",
                                    fontSize = 11.sp,
                                    color = CommanderColors.TextMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TextButton(onClick = { onBackup(app) }) {
                                        Text("Backup APK", fontSize = 11.sp, color = CommanderColors.AccentCyan)
                                    }
                                    TextButton(onClick = { onInfo(app) }) {
                                        Text("Info", fontSize = 11.sp, color = CommanderColors.TextSecondary)
                                    }
                                    if (!app.isSystemApp) {
                                        TextButton(onClick = { onUninstall(app) }) {
                                            Text("Uninstall", fontSize = 11.sp, color = CommanderColors.AccentRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_close), color = CommanderColors.TextPrimary)
            }
        }
    )
}

private fun formatMediaMs(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%d:%02d".format(min, sec)
}

@Composable
private fun MediaPlayerDialog(
    mediaPaths: List<String>,
    startIndex: Int,
    isVideo: Boolean,
    onDismiss: () -> Unit
) {
    if (mediaPaths.isEmpty()) {
        onDismiss()
        return
    }
    var currentIndex by remember { mutableStateOf(startIndex.coerceIn(0, mediaPaths.lastIndex)) }
    val currentPath = mediaPaths[currentIndex]
    val fileName = File(currentPath).name

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF141418),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFDDDDDD),
        title = {
            Column {
                Text(
                    text = fileName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${if (isVideo) "Video" else "Audio"} · ${currentIndex + 1} / ${mediaPaths.size}",
                    fontSize = 11.sp,
                    color = Color(0xFFAAAAAA)
                )
            }
        },
        text = {
            if (isVideo) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            val controller = MediaController(ctx)
                            controller.setAnchorView(this)
                            setMediaController(controller)
                            setVideoPath(currentPath)
                            setOnPreparedListener { start() }
                        }
                    },
                    update = { vv ->
                        val tagPath = vv.tag as? String
                        if (tagPath != currentPath) {
                            vv.tag = currentPath
                            vv.setVideoPath(currentPath)
                            vv.start()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            } else {
                var isPlaying by remember(currentPath) { mutableStateOf(false) }
                var positionMs by remember(currentPath) { mutableStateOf(0) }
                var durationMs by remember(currentPath) { mutableStateOf(1) }
                val player = remember(currentPath) {
                    MediaPlayer().apply {
                        runCatching {
                            setDataSource(currentPath)
                            prepare()
                            durationMs = duration.coerceAtLeast(1)
                            start()
                            isPlaying = true
                        }
                    }
                }
                DisposableEffect(player) {
                    onDispose {
                        runCatching {
                            if (player.isPlaying) player.stop()
                            player.release()
                        }
                    }
                }
                LaunchedEffect(player, isPlaying) {
                    while (isPlaying) {
                        positionMs = runCatching { player.currentPosition }.getOrDefault(0)
                        if (runCatching { !player.isPlaying }.getOrDefault(true)) {
                            isPlaying = false
                        }
                        delay(250)
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Slider(
                        value = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f),
                        onValueChange = { frac ->
                            val target = (frac * durationMs).toInt()
                            runCatching { player.seekTo(target) }
                            positionMs = target
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(formatMediaMs(positionMs), fontSize = 11.sp, color = Color(0xFFBBBBBB))
                        Text(formatMediaMs(durationMs), fontSize = 11.sp, color = Color(0xFFBBBBBB))
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            enabled = currentIndex > 0,
                            onClick = { if (currentIndex > 0) currentIndex-- }
                        ) {
                            Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = Color.White)
                        }
                        Button(
                            onClick = {
                                runCatching {
                                    if (player.isPlaying) {
                                        player.pause()
                                        isPlaying = false
                                    } else {
                                        player.start()
                                        isPlaying = true
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CommanderColors.AccentCyan)
                        ) {
                            Icon(
                                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            enabled = currentIndex < mediaPaths.lastIndex,
                            onClick = { if (currentIndex < mediaPaths.lastIndex) currentIndex++ }
                        ) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = Color.White)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (isVideo && mediaPaths.size > 1) {
                    TextButton(
                        enabled = currentIndex > 0,
                        onClick = { if (currentIndex > 0) currentIndex-- }
                    ) {
                        Text("Prev", color = Color(0xFFCCCCCC))
                    }
                    TextButton(
                        enabled = currentIndex < mediaPaths.lastIndex,
                        onClick = { if (currentIndex < mediaPaths.lastIndex) currentIndex++ }
                    ) {
                        Text("Next", color = Color(0xFFCCCCCC))
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.action_close), color = Color.White)
                }
            }
        }
    )
}
