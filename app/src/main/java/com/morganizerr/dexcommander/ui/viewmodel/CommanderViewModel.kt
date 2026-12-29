package com.morganizerr.dexcommander.ui.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.morganizerr.dexcommander.BuildConfig
import com.morganizerr.dexcommander.core.AppManager
import com.morganizerr.dexcommander.core.AppUpdater
import com.morganizerr.dexcommander.core.InstalledAppItem
import com.morganizerr.dexcommander.core.CommanderPrefs
import com.morganizerr.dexcommander.core.UpdateInfo
import com.morganizerr.dexcommander.core.CompareResult
import com.morganizerr.dexcommander.core.DiskUsageItem
import com.morganizerr.dexcommander.core.DuplicateGroup
import com.morganizerr.dexcommander.core.ElevatedAccess
import com.morganizerr.dexcommander.core.ElevatedMode
import com.morganizerr.dexcommander.core.ElevatedStatus
import com.morganizerr.dexcommander.core.FileHashes
import com.morganizerr.dexcommander.core.FileOperations
import com.morganizerr.dexcommander.core.Formatters
import com.morganizerr.dexcommander.core.PowerFeatures
import com.morganizerr.dexcommander.model.ClipboardMode
import com.morganizerr.dexcommander.model.ClipboardState
import com.morganizerr.dexcommander.model.ExplorerTabItem
import com.morganizerr.dexcommander.model.FileCategory
import com.morganizerr.dexcommander.model.FileEntry
import com.morganizerr.dexcommander.model.OperationStatus
import com.morganizerr.dexcommander.model.PaneSide
import com.morganizerr.dexcommander.model.PaneState
import com.morganizerr.dexcommander.model.PreviewContent
import com.morganizerr.dexcommander.model.PreviewState
import com.morganizerr.dexcommander.model.QuickBookmark
import com.morganizerr.dexcommander.model.SortField
import com.morganizerr.dexcommander.model.StorageStats
import com.morganizerr.dexcommander.model.ViewMode
import com.morganizerr.dexcommander.ui.theme.AppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

sealed class UndoAction(val label: String) {
    data class Trashed(val trashedPaths: List<String>) : UndoAction("Undo Trash")
    data class Moved(val moves: List<Pair<String, String>>) : UndoAction("Undo Move")
}

class CommanderViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = CommanderPrefs(application)
    val rootPath: String = FileOperations.defaultRootPath

    private val _leftPane = MutableStateFlow(
        PaneState(
            side = PaneSide.LEFT,
            currentPath = validStartPath(prefs.leftPath, "$rootPath/Download"),
            sortField = prefs.sortField,
            sortAscending = prefs.sortAscending
        )
    )
    val leftPane: StateFlow<PaneState> = _leftPane.asStateFlow()

    private val _elevatedMode = MutableStateFlow(prefs.elevatedMode)
    val elevatedMode: StateFlow<ElevatedMode> = _elevatedMode.asStateFlow()

    private val _elevatedStatus = MutableStateFlow(
        ElevatedStatus(shizukuRunning = false, shizukuGranted = false, rootAvailable = false)
    )
    val elevatedStatus: StateFlow<ElevatedStatus> = _elevatedStatus.asStateFlow()

    private val _availableUpdate = MutableStateFlow<UpdateInfo?>(null)
    val availableUpdate: StateFlow<UpdateInfo?> = _availableUpdate.asStateFlow()

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate.asStateFlow()

    private val _isDownloadingUpdate = MutableStateFlow(false)
    val isDownloadingUpdate: StateFlow<Boolean> = _isDownloadingUpdate.asStateFlow()

    private val _updateDownloadProgress = MutableStateFlow(0f)
    val updateDownloadProgress: StateFlow<Float> = _updateDownloadProgress.asStateFlow()

    private val _downloadedUpdateApk = MutableStateFlow<File?>(null)
    val downloadedUpdateApk: StateFlow<File?> = _downloadedUpdateApk.asStateFlow()

    private val _updateError = MutableStateFlow<String?>(null)
    val updateError: StateFlow<String?> = _updateError.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppItem>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppItem>> = _installedApps.asStateFlow()

    private val _isLoadingApps = MutableStateFlow(false)
    val isLoadingApps: StateFlow<Boolean> = _isLoadingApps.asStateFlow()

    private val _includeSystemApps = MutableStateFlow(false)
    val includeSystemApps: StateFlow<Boolean> = _includeSystemApps.asStateFlow()

    fun loadInstalledApps(includeSystem: Boolean = _includeSystemApps.value) {
        _includeSystemApps.value = includeSystem
        _isLoadingApps.value = true
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) {
                AppManager.listInstalledApps(getApplication(), includeSystem)
            }
            _installedApps.value = list
            _isLoadingApps.value = false
        }
    }

    fun backupAppApk(app: InstalledAppItem) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                AppManager.backupApk(app, rootPath)
            }
            res.onSuccess { dest ->
                notifyStatus("APK backed up: ${dest.name}")
                refreshAll()
            }.onFailure { err ->
                notifyStatus("Backup failed: ${err.message}")
            }
        }
    }

    fun checkForUpdates(silent: Boolean = false) {
        if (_isCheckingUpdate.value) return
        _isCheckingUpdate.value = true
        _updateError.value = null
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                AppUpdater.checkForUpdate(BuildConfig.VERSION_NAME)
            }
            _isCheckingUpdate.value = false
            res.onSuccess { info ->
                if (info != null) {
                    _availableUpdate.value = info
                    notifyStatus("Update available: ${info.tagName}")
                } else if (!silent) {
                    notifyStatus("You're on the latest version (v${BuildConfig.VERSION_NAME})")
                }
            }.onFailure { err ->
                if (!silent) {
                    val msg = err.message ?: "Failed to check updates"
                    _updateError.value = msg
                    notifyStatus(msg)
                }
            }
        }
    }

    fun downloadAndInstallUpdate() {
        val info = _availableUpdate.value ?: return
        if (info.apkUrl.isBlank()) {
            runCatching {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(info.htmlUrl)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                getApplication<Application>().startActivity(intent)
            }
            return
        }
        if (_isDownloadingUpdate.value) return
        _isDownloadingUpdate.value = true
        _updateDownloadProgress.value = 0f
        _updateError.value = null

        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                AppUpdater.downloadApk(
                    context = getApplication(),
                    apkUrl = info.apkUrl,
                    apkName = info.apkName
                ) { done, total ->
                    if (total > 0L) {
                        _updateDownloadProgress.value = (done.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    }
                }
            }
            _isDownloadingUpdate.value = false
            res.onSuccess { file ->
                _downloadedUpdateApk.value = file
                _updateDownloadProgress.value = 1f
                installDownloadedUpdate()
            }.onFailure { err ->
                val msg = err.message ?: "Download failed"
                _updateError.value = msg
                notifyStatus(msg)
            }
        }
    }

    fun installDownloadedUpdate() {
        val apk = _downloadedUpdateApk.value ?: return
        val res = AppUpdater.installApk(getApplication(), apk)
        res.onSuccess { started ->
            if (!started) {
                notifyStatus("Allow installing unknown apps, then tap Install")
            }
        }.onFailure { err ->
            val msg = err.message ?: "Failed to launch installer"
            _updateError.value = msg
            notifyStatus(msg)
        }
    }

    fun dismissUpdate() {
        _availableUpdate.value = null
        _updateError.value = null
    }

    fun refreshElevatedStatus() {
        viewModelScope.launch {
            val status = withContext(Dispatchers.IO) { ElevatedAccess.checkStatus() }
            _elevatedStatus.value = status
        }
    }

    fun setElevatedMode(mode: ElevatedMode) {
        _elevatedMode.value = mode
        prefs.elevatedMode = mode
        notifyStatus("Android/data mode: ${mode.label}")
        refreshAll()
    }

    fun requestShizukuPermission() {
        val granted = ElevatedAccess.requestShizukuPermission()
        if (granted) {
            _elevatedMode.value = ElevatedMode.SHIZUKU
            prefs.elevatedMode = ElevatedMode.SHIZUKU
            notifyStatus("Shizuku granted")
            refreshElevatedStatus()
            refreshAll()
        } else {
            notifyStatus("Grant Shizuku permission when prompted")
            refreshElevatedStatus()
        }
    }

    private val _rightPane = MutableStateFlow(
        PaneState(
            side = PaneSide.RIGHT,
            currentPath = validStartPath(prefs.rightPath, rootPath),
            sortField = prefs.sortField,
            sortAscending = prefs.sortAscending
        )
    )
    val rightPane: StateFlow<PaneState> = _rightPane.asStateFlow()

    private val _activeSide = MutableStateFlow(PaneSide.LEFT)
    val activeSide: StateFlow<PaneSide> = _activeSide.asStateFlow()

    private val _dualPane = MutableStateFlow(prefs.dualPane)
    val dualPane: StateFlow<Boolean> = _dualPane.asStateFlow()

    private val _showPreview = MutableStateFlow(prefs.showPreview)
    val showPreview: StateFlow<Boolean> = _showPreview.asStateFlow()

    private val _showHidden = MutableStateFlow(prefs.showHidden)
    val showHidden: StateFlow<Boolean> = _showHidden.asStateFlow()

    private val _viewMode = MutableStateFlow(prefs.viewMode)
    val viewMode: StateFlow<ViewMode> = _viewMode.asStateFlow()

    private val _appTheme = MutableStateFlow(prefs.appTheme)
    val appTheme: StateFlow<AppTheme> = _appTheme.asStateFlow()

    private var tabCounter = 2
    private val _tabs = MutableStateFlow(
        listOf(
            ExplorerTabItem("tab-1", _leftPane.value.currentPath, tabTitleFor(_leftPane.value.currentPath)),
            ExplorerTabItem("tab-2", _rightPane.value.currentPath, tabTitleFor(_rightPane.value.currentPath))
        )
    )
    val tabs: StateFlow<List<ExplorerTabItem>> = _tabs.asStateFlow()

    private val _activeTabId = MutableStateFlow("tab-1")
    val activeTabId: StateFlow<String> = _activeTabId.asStateFlow()

    private fun tabTitleFor(path: String): String {
        return if (path == rootPath) "Internal" else File(path).name.ifBlank { "Internal" }
    }

    private fun syncActiveTab(path: String) {
        val currentId = _activeTabId.value
        val title = tabTitleFor(path)
        _tabs.value = _tabs.value.map { tab ->
            if (tab.id == currentId) tab.copy(path = path, title = title) else tab
        }
    }

    fun selectTab(tabId: String) {
        val tab = _tabs.value.firstOrNull { it.id == tabId } ?: return
        _activeTabId.value = tabId
        navigateTo(_activeSide.value, tab.path)
    }

    fun addTab() {
        tabCounter++
        val targetPath = getActivePane().currentPath
        val newTab = ExplorerTabItem("tab-$tabCounter", targetPath, tabTitleFor(targetPath))
        _tabs.value = _tabs.value + newTab
        _activeTabId.value = newTab.id
    }

    fun closeTab(tabId: String) {
        val current = _tabs.value
        if (current.size <= 1) return
        val idx = current.indexOfFirst { it.id == tabId }
        val updated = current.filterNot { it.id == tabId }
        _tabs.value = updated
        if (_activeTabId.value == tabId) {
            val fallback = updated.getOrNull((idx - 1).coerceAtLeast(0)) ?: updated.first()
            _activeTabId.value = fallback.id
            navigateTo(_activeSide.value, fallback.path)
        }
    }

    private val _clipboard = MutableStateFlow<ClipboardState?>(null)
    val clipboard: StateFlow<ClipboardState?> = _clipboard.asStateFlow()

    private val _preview = MutableStateFlow(PreviewState())
    val preview: StateFlow<PreviewState> = _preview.asStateFlow()

    private val _operation = MutableStateFlow<OperationStatus?>(null)
    val operation: StateFlow<OperationStatus?> = _operation.asStateFlow()

    private val _storageStats = MutableStateFlow(FileOperations.getStorageStats(rootPath))
    val storageStats: StateFlow<StorageStats> = _storageStats.asStateFlow()

    private val _pinnedPaths = MutableStateFlow(prefs.pinnedPaths)
    val pinnedPaths: StateFlow<Set<String>> = _pinnedPaths.asStateFlow()

    private val _statusBanner = MutableStateFlow("Ready")
    val statusBanner: StateFlow<String> = _statusBanner.asStateFlow()

    private val _hasStoragePermission = MutableStateFlow(false)
    val hasStoragePermission: StateFlow<Boolean> = _hasStoragePermission.asStateFlow()

    private val _recursiveSearch = MutableStateFlow(false)
    val recursiveSearch: StateFlow<Boolean> = _recursiveSearch.asStateFlow()

    private val _fileHashes = MutableStateFlow<FileHashes?>(null)
    val fileHashes: StateFlow<FileHashes?> = _fileHashes.asStateFlow()

    private val _isComputingHash = MutableStateFlow(false)
    val isComputingHash: StateFlow<Boolean> = _isComputingHash.asStateFlow()

    private val _pendingExternalFile = MutableStateFlow<String?>(null)
    val pendingExternalFile: StateFlow<String?> = _pendingExternalFile.asStateFlow()

    private val _lastUndo = MutableStateFlow<UndoAction?>(null)
    val lastUndo: StateFlow<UndoAction?> = _lastUndo.asStateFlow()

    private val _duplicateGroups = MutableStateFlow<List<DuplicateGroup>>(emptyList())
    val duplicateGroups: StateFlow<List<DuplicateGroup>> = _duplicateGroups.asStateFlow()

    private val _isScanningDuplicates = MutableStateFlow(false)
    val isScanningDuplicates: StateFlow<Boolean> = _isScanningDuplicates.asStateFlow()

    private val _diskUsageItems = MutableStateFlow<List<DiskUsageItem>>(emptyList())
    val diskUsageItems: StateFlow<List<DiskUsageItem>> = _diskUsageItems.asStateFlow()

    private val _isAnalyzingDisk = MutableStateFlow(false)
    val isAnalyzingDisk: StateFlow<Boolean> = _isAnalyzingDisk.asStateFlow()

    private val _compareResult = MutableStateFlow<CompareResult?>(null)
    val compareResult: StateFlow<CompareResult?> = _compareResult.asStateFlow()

    fun setPendingExternalFile(path: String?) {
        _pendingExternalFile.value = path
    }

    private var previewJob: Job? = null
    private var searchJob: Job? = null
    private var hashJob: Job? = null

    fun isInsideTrash(path: String): Boolean = PowerFeatures.isInsideTrash(path, rootPath)

    fun setStoragePermission(granted: Boolean) {
        _hasStoragePermission.value = granted
        if (granted) {
            refreshAll()
        }
    }

    fun getQuickBookmarks(): List<QuickBookmark> {
        val defaults = listOf(
            QuickBookmark("Internal", rootPath),
            QuickBookmark("Download", "$rootPath/Download"),
            QuickBookmark("Documents", "$rootPath/Documents"),
            QuickBookmark("Pictures", "$rootPath/Pictures"),
            QuickBookmark("DCIM", "$rootPath/DCIM"),
            QuickBookmark("Music", "$rootPath/Music"),
            QuickBookmark("Trash", PowerFeatures.trashDir(rootPath).absolutePath)
        )
        val pinned = _pinnedPaths.value.sorted().map { path ->
            QuickBookmark(File(path).name.ifBlank { path }, path, isPinned = true)
        }
        return defaults + pinned
    }

    fun togglePinCurrentFolder() {
        val pane = activePaneFlow().value
        if (pane.isInsideZip) {
            notifyStatus("Cannot pin a folder inside an archive")
            return
        }
        togglePinPath(pane.currentPath)
    }

    fun togglePinPath(path: String) {
        val updated = _pinnedPaths.value.toMutableSet()
        if (updated.contains(path)) {
            updated.remove(path)
            notifyStatus("Unpinned: ${File(path).name}")
        } else {
            updated.add(path)
            notifyStatus("Pinned: ${File(path).name}")
        }
        _pinnedPaths.value = updated
        prefs.pinnedPaths = updated
    }

    fun copyPathToClipboard(path: String) {
        val ctx = getApplication<Application>()
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("Path", path))
        notifyStatus("Path copied: $path")
    }

    private fun paneFlow(side: PaneSide) = if (side == PaneSide.LEFT) _leftPane else _rightPane
    private fun activePaneFlow() = paneFlow(_activeSide.value)
    private fun oppositeSide(side: PaneSide) = if (side == PaneSide.LEFT) PaneSide.RIGHT else PaneSide.LEFT

    fun getActivePane(): PaneState = activePaneFlow().value
    fun getOppositePane(): PaneState = paneFlow(oppositeSide(_activeSide.value)).value

    fun setActivePane(side: PaneSide) {
        if (_activeSide.value != side) {
            _activeSide.value = side
            val pane = paneFlow(side).value
            val current = pane.visibleEntries.getOrNull(pane.cursorIndex)
            if (current != null && current.category != FileCategory.PARENT) {
                loadPreviewFor(current)
            }
        }
    }

    fun switchPane() {
        if (!_dualPane.value) return
        setActivePane(oppositeSide(_activeSide.value))
    }

    fun toggleDualPane() {
        val next = !_dualPane.value
        _dualPane.value = next
        prefs.dualPane = next
        if (!next) _activeSide.value = PaneSide.LEFT
    }

    fun togglePreview() {
        val next = !_showPreview.value
        _showPreview.value = next
        prefs.showPreview = next
        if (next) {
            val pane = getActivePane()
            pane.visibleEntries.getOrNull(pane.cursorIndex)?.let {
                if (it.category != FileCategory.PARENT) loadPreviewFor(it)
            }
        }
    }

    fun toggleViewMode() {
        val next = if (_viewMode.value == ViewMode.DETAILS) ViewMode.GRID else ViewMode.DETAILS
        _viewMode.value = next
        prefs.viewMode = next
        notifyStatus(if (next == ViewMode.GRID) "Grid view" else "Details view")
    }

    fun setAppTheme(theme: AppTheme) {
        _appTheme.value = theme
        prefs.appTheme = theme
        notifyStatus("Theme: ${theme.label}")
    }

    fun smartOpen(entry: FileEntry) {
        val side = _activeSide.value
        when {
            entry.category == FileCategory.PARENT -> goUp(side)
            entry.isVirtualZipEntry && entry.isDirectory && entry.zipContainerPath != null -> {
                enterZip(side, entry.zipContainerPath, entry.zipInternalPath ?: "")
            }
            entry.isDirectory -> navigateTo(side, entry.path)
            Formatters.isZipArchive(entry.name) -> enterZip(side, entry.path, "")
            else -> openExternally(entry)
        }
    }

    fun toggleShowHidden() {
        val next = !_showHidden.value
        _showHidden.value = next
        prefs.showHidden = next
        refreshAll()
        notifyStatus(if (next) "Showing hidden files" else "Hidden files hidden")
    }

    fun setSort(field: SortField, ascending: Boolean? = null) {
        val flow = activePaneFlow()
        val current = flow.value
        val nextAsc = ascending ?: if (current.sortField == field) !current.sortAscending else true
        flow.value = current.copy(sortField = field, sortAscending = nextAsc)
        prefs.sortField = field
        prefs.sortAscending = nextAsc
        reloadPane(current.side)
    }

    fun toggleRecursiveSearch() {
        val next = !_recursiveSearch.value
        _recursiveSearch.value = next
        val pane = getActivePane()
        if (!pane.isInsideZip && pane.searchQuery.isNotBlank()) {
            if (next) {
                runRecursiveSearch(pane.side, pane.searchQuery)
            } else {
                searchJob?.cancel()
                reloadPane(pane.side)
            }
        }
        notifyStatus(if (next) "Recursive subfolder search ON" else "Current folder search ON")
    }

    fun setSearchQuery(side: PaneSide, query: String) {
        val flow = paneFlow(side)
        val state = flow.value
        flow.value = state.copy(searchQuery = query, cursorIndex = 0)
        if (_recursiveSearch.value && !state.isInsideZip) {
            if (query.isNotBlank()) {
                runRecursiveSearch(side, query)
            } else {
                searchJob?.cancel()
                reloadPane(side)
            }
        }
    }

    private fun runRecursiveSearch(side: PaneSide, query: String) {
        val flow = paneFlow(side)
        val state = flow.value
        searchJob?.cancel()
        flow.value = state.copy(isLoading = true, errorMessage = null)
        searchJob = viewModelScope.launch {
            val found = withContext(Dispatchers.IO) {
                PowerFeatures.searchRecursive(
                    startDir = File(state.currentPath),
                    query = query,
                    showHidden = _showHidden.value
                ).map { file ->
                    val isDir = file.isDirectory
                    FileEntry(
                        name = file.name,
                        path = file.absolutePath,
                        isDirectory = isDir,
                        sizeBytes = if (isDir) 0L else file.length(),
                        lastModifiedMs = file.lastModified(),
                        extension = Formatters.extensionOf(file.name, isDir),
                        category = Formatters.categoryOf(file.name, isDir),
                        isReadable = file.canRead(),
                        isWritable = file.canWrite()
                    )
                }
            }
            flow.value = flow.value.copy(
                entries = found,
                selectedPaths = emptySet(),
                cursorIndex = 0,
                isLoading = false,
                errorMessage = null
            )
            notifyStatus("${found.size} match(es) in subfolders")
        }
    }

    fun refreshAll() {
        _storageStats.value = FileOperations.getStorageStats(rootPath)
        reloadPane(PaneSide.LEFT)
        reloadPane(PaneSide.RIGHT)
    }

    fun reloadPane(side: PaneSide) {
        val flow = paneFlow(side)
        val state = flow.value
        flow.value = state.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                if (state.activeZipPath != null) {
                    FileOperations.listZipEntries(
                        state.activeZipPath,
                        state.zipSubPath,
                        state.sortField,
                        state.sortAscending
                    )
                } else if (
                    _elevatedMode.value != ElevatedMode.NONE &&
                    ElevatedAccess.isRestrictedPath(state.currentPath)
                ) {
                    ElevatedAccess.listDirectory(
                        state.currentPath,
                        _showHidden.value,
                        state.sortField,
                        state.sortAscending,
                        _elevatedMode.value
                    )
                } else {
                    val normal = FileOperations.listDirectory(
                        state.currentPath,
                        _showHidden.value,
                        state.sortField,
                        state.sortAscending
                    )
                    if (
                        ElevatedAccess.isRestrictedPath(state.currentPath) &&
                        normal.getOrNull().orEmpty().none { it.category != FileCategory.PARENT } &&
                        _elevatedMode.value != ElevatedMode.NONE
                    ) {
                        ElevatedAccess.listDirectory(
                            state.currentPath,
                            _showHidden.value,
                            state.sortField,
                            state.sortAscending,
                            _elevatedMode.value
                        )
                    } else normal
                }
            }

            result.onSuccess { entries ->
                val validPaths = entries.map { it.path }.toSet()
                val keptSelection = state.selectedPaths.intersect(validPaths)
                val nextCursor = state.cursorIndex.coerceIn(0, (entries.size - 1).coerceAtLeast(0))
                flow.value = flow.value.copy(
                    entries = entries,
                    selectedPaths = keptSelection,
                    cursorIndex = nextCursor,
                    isLoading = false,
                    errorMessage = null
                )
            }.onFailure { err ->
                flow.value = flow.value.copy(
                    entries = emptyList(),
                    selectedPaths = emptySet(),
                    cursorIndex = 0,
                    isLoading = false,
                    errorMessage = err.message ?: "Failed to read folder"
                )
            }
        }
    }

    fun navigateTo(side: PaneSide, path: String) {
        setActivePane(side)
        val flow = paneFlow(side)
        val prev = flow.value
        val updatedHistory = if (prev.currentPath != path && !prev.isInsideZip) {
            (prev.historyBack + prev.currentPath).takeLast(30)
        } else prev.historyBack

        flow.value = prev.copy(
            currentPath = path,
            activeZipPath = null,
            zipSubPath = "",
            selectedPaths = emptySet(),
            cursorIndex = 0,
            anchorIndex = 0,
            searchQuery = "",
            historyBack = updatedHistory,
            historyForward = emptyList()
        )
        searchJob?.cancel()
        _fileHashes.value = null
        _preview.value = PreviewState()
        syncActiveTab(path)
        if (side == PaneSide.LEFT) prefs.leftPath = path else prefs.rightPath = path
        reloadPane(side)
    }

    fun navigateBack(side: PaneSide) {
        val flow = paneFlow(side)
        val state = flow.value
        if (state.isInsideZip) {
            goUp(side)
            return
        }
        val prev = state.historyBack.lastOrNull() ?: return
        flow.value = state.copy(
            currentPath = prev,
            historyBack = state.historyBack.dropLast(1),
            historyForward = (state.historyForward + state.currentPath).takeLast(30),
            selectedPaths = emptySet(),
            cursorIndex = 0,
            anchorIndex = 0,
            searchQuery = ""
        )
        if (side == PaneSide.LEFT) prefs.leftPath = prev else prefs.rightPath = prev
        reloadPane(side)
    }

    fun navigateForward(side: PaneSide) {
        val flow = paneFlow(side)
        val state = flow.value
        if (state.isInsideZip) return
        val next = state.historyForward.lastOrNull() ?: return
        flow.value = state.copy(
            currentPath = next,
            historyBack = (state.historyBack + state.currentPath).takeLast(30),
            historyForward = state.historyForward.dropLast(1),
            selectedPaths = emptySet(),
            cursorIndex = 0,
            anchorIndex = 0,
            searchQuery = ""
        )
        if (side == PaneSide.LEFT) prefs.leftPath = next else prefs.rightPath = next
        reloadPane(side)
    }

    fun goUp(side: PaneSide) {
        setActivePane(side)
        val flow = paneFlow(side)
        val state = flow.value
        if (state.activeZipPath != null) {
            if (state.zipSubPath.isBlank()) {
                val exitPath = File(state.activeZipPath).parent ?: rootPath
                navigateTo(side, exitPath)
            } else {
                val parentSub = state.zipSubPath.trimEnd('/').substringBeforeLast('/', "")
                flow.value = state.copy(
                    zipSubPath = parentSub,
                    selectedPaths = emptySet(),
                    cursorIndex = 0,
                    anchorIndex = 0,
                    searchQuery = ""
                )
                reloadPane(side)
            }
            return
        }

        val parent = File(state.currentPath).parentFile
        if (parent != null && parent.canRead()) {
            navigateTo(side, parent.absolutePath)
        }
    }

    fun enterZip(side: PaneSide, zipPath: String, subPath: String = "") {
        setActivePane(side)
        val flow = paneFlow(side)
        flow.value = flow.value.copy(
            activeZipPath = zipPath,
            zipSubPath = subPath.trim('/'),
            selectedPaths = emptySet(),
            cursorIndex = 0,
            anchorIndex = 0,
            searchQuery = ""
        )
        reloadPane(side)
        notifyStatus("Browsing ZIP: ${File(zipPath).name}")
    }

    fun onEntryClicked(
        side: PaneSide,
        entry: FileEntry,
        index: Int,
        isCtrl: Boolean = false,
        isShift: Boolean = false
    ) {
        setActivePane(side)
        val flow = paneFlow(side)
        val state = flow.value

        when {
            isShift && entry.category != FileCategory.PARENT -> {
                val list = state.visibleEntries
                val start = state.anchorIndex.coerceIn(0, (list.size - 1).coerceAtLeast(0))
                val end = index.coerceIn(0, (list.size - 1).coerceAtLeast(0))
                val range = if (start <= end) start..end else end..start
                val rangePaths = range
                    .mapNotNull { list.getOrNull(it) }
                    .filter { it.category != FileCategory.PARENT }
                    .map { it.path }
                    .toSet()
                flow.value = state.copy(
                    selectedPaths = if (isCtrl) state.selectedPaths + rangePaths else rangePaths,
                    cursorIndex = index
                )
            }
            isCtrl && entry.category != FileCategory.PARENT -> {
                val next = state.selectedPaths.toMutableSet()
                if (next.contains(entry.path)) next.remove(entry.path) else next.add(entry.path)
                flow.value = state.copy(
                    selectedPaths = next,
                    cursorIndex = index,
                    anchorIndex = index
                )
            }
            state.selectedPaths.isNotEmpty() && entry.category != FileCategory.PARENT -> {
                // Sticky multi-select: once selection mode is active, single-click toggles items
                val next = state.selectedPaths.toMutableSet()
                if (next.contains(entry.path)) next.remove(entry.path) else next.add(entry.path)
                flow.value = state.copy(
                    selectedPaths = next,
                    cursorIndex = index,
                    anchorIndex = index
                )
            }
            else -> {
                flow.value = state.copy(
                    cursorIndex = index,
                    anchorIndex = index
                )
            }
        }

        if (entry.category != FileCategory.PARENT) {
            loadPreviewFor(entry)
        } else {
            _preview.value = PreviewState()
        }
    }

    fun onEntryDoubleClicked(side: PaneSide, entry: FileEntry) {
        setActivePane(side)
        when {
            entry.category == FileCategory.PARENT -> goUp(side)
            entry.isVirtualZipEntry && entry.isDirectory && entry.zipContainerPath != null -> {
                enterZip(side, entry.zipContainerPath, entry.zipInternalPath ?: "")
            }
            entry.isVirtualZipEntry && !entry.isDirectory -> {
                loadPreviewFor(entry)
                if (!_showPreview.value) togglePreview()
            }
            entry.isDirectory -> navigateTo(side, entry.path)
            Formatters.isZipArchive(entry.name) -> enterZip(side, entry.path, "")
            Formatters.isTextPreviewable(entry.extension) || Formatters.isImagePreviewable(entry.extension) -> {
                loadPreviewFor(entry)
                if (!_showPreview.value) togglePreview()
            }
            else -> openExternally(entry)
        }
    }

    fun toggleSelectEntry(side: PaneSide, entry: FileEntry, index: Int) {
        if (entry.category == FileCategory.PARENT) return
        setActivePane(side)
        val flow = paneFlow(side)
        val next = flow.value.selectedPaths.toMutableSet()
        if (next.contains(entry.path)) next.remove(entry.path) else next.add(entry.path)
        flow.value = flow.value.copy(selectedPaths = next, cursorIndex = index, anchorIndex = index)
        loadPreviewFor(entry)
    }

    fun focusForContextMenu(side: PaneSide, entry: FileEntry, index: Int) {
        setActivePane(side)
        val flow = paneFlow(side)
        val state = flow.value
        val nextSelected = if (entry.path in state.selectedPaths) state.selectedPaths else emptySet()
        flow.value = state.copy(cursorIndex = index, anchorIndex = index, selectedPaths = nextSelected)
        if (entry.category != FileCategory.PARENT) loadPreviewFor(entry)
    }

    fun clearSelection(side: PaneSide = _activeSide.value) {
        val flow = paneFlow(side)
        flow.value = flow.value.copy(selectedPaths = emptySet())
    }

    fun movePathsToDirectory(sourcePaths: List<String>, destDirPath: String) {
        val destDir = File(destDirPath)
        if (!destDir.exists() || !destDir.isDirectory) {
            notifyStatus("Destination folder is not writable")
            return
        }
        val validSources = sourcePaths
            .map { File(it) }
            .filter { src ->
                src.exists() &&
                    src.parentFile?.absolutePath != destDir.absolutePath &&
                    src.absolutePath != destDir.absolutePath &&
                    !(src.isDirectory && destDir.absolutePath.startsWith(src.absolutePath + File.separator))
            }
        if (validSources.isEmpty()) {
            notifyStatus("Already in ${destDir.name}")
            return
        }
        runBatchOperation(
            title = "Moving → ${destDir.name}",
            total = validSources.size
        ) { onProgress ->
            val recordedMoves = mutableListOf<Pair<String, String>>()
            validSources.forEachIndexed { i, src ->
                val origParent = src.parentFile?.absolutePath
                onProgress(src.name, i + 1)
                val movedFile = runCatching { FileOperations.moveRecursive(src, destDir, overwrite = false) }.getOrNull()
                if (movedFile != null && origParent != null) {
                    recordedMoves.add(movedFile.absolutePath to origParent)
                }
            }
            if (recordedMoves.isNotEmpty()) {
                _lastUndo.value = UndoAction.Moved(recordedMoves)
            }
            "${recordedMoves.size} item(s) moved to ${destDir.name}"
        }
    }

    fun selectAll(side: PaneSide = _activeSide.value) {
        val flow = paneFlow(side)
        val state = flow.value
        val allPaths = state.visibleEntries
            .filter { it.category != FileCategory.PARENT }
            .map { it.path }
            .toSet()
        val next = if (state.selectedPaths.size == allPaths.size && allPaths.isNotEmpty()) emptySet() else allPaths
        flow.value = state.copy(selectedPaths = next)
    }

    fun moveCursor(delta: Int) {
        val flow = activePaneFlow()
        val state = flow.value
        val list = state.visibleEntries
        if (list.isEmpty()) return
        val next = (state.cursorIndex + delta).coerceIn(0, list.lastIndex)
        flow.value = state.copy(cursorIndex = next, anchorIndex = next)
        val item = list[next]
        if (item.category != FileCategory.PARENT) loadPreviewFor(item)
    }

    fun activateCursor() {
        val state = getActivePane()
        val item = state.visibleEntries.getOrNull(state.cursorIndex) ?: return
        onEntryDoubleClicked(state.side, item)
    }

    fun getTargetEntries(side: PaneSide = _activeSide.value): List<FileEntry> {
        val state = paneFlow(side).value
        if (state.selectedPaths.isNotEmpty()) {
            return state.entries.filter { it.path in state.selectedPaths && it.category != FileCategory.PARENT }
        }
        val cursor = state.visibleEntries.getOrNull(state.cursorIndex)
        return if (cursor != null && cursor.category != FileCategory.PARENT) listOf(cursor) else emptyList()
    }

    fun copyToClipboard(mode: ClipboardMode) {
        val pane = getActivePane()
        if (pane.isInsideZip) {
            notifyStatus("Use Extract to copy files out of a ZIP")
            return
        }
        val targets = getTargetEntries(pane.side)
        if (targets.isEmpty()) {
            notifyStatus("Select a file or folder first")
            return
        }
        _clipboard.value = ClipboardState(
            mode = mode,
            sourcePaths = targets.map { it.path },
            sourcePane = pane.side
        )
        val label = if (mode == ClipboardMode.COPY) "copied to clipboard" else "ready to move (Cut)"
        notifyStatus("${targets.size} item(s) $label")
    }

    fun pasteClipboard() {
        val clip = _clipboard.value ?: run {
            notifyStatus("Clipboard is empty")
            return
        }
        val targetPane = getActivePane()
        if (targetPane.isInsideZip) {
            notifyStatus("Cannot paste inside a ZIP archive")
            return
        }
        val destDir = File(targetPane.currentPath)
        val sources = clip.sourcePaths.map { File(it) }.filter { it.exists() || (_elevatedMode.value != ElevatedMode.NONE && ElevatedAccess.isRestrictedPath(it.absolutePath)) }
        if (sources.isEmpty()) {
            notifyStatus("Source files no longer exist")
            _clipboard.value = null
            return
        }

        val isMove = clip.mode == ClipboardMode.CUT
        runBatchOperation(
            title = if (isMove) "Moving" else "Copying",
            total = sources.size
        ) { onProgress ->
            var ok = 0
            val mode = _elevatedMode.value
            val useElevated = mode != ElevatedMode.NONE && (
                ElevatedAccess.isRestrictedPath(destDir.absolutePath) ||
                    sources.any { ElevatedAccess.isRestrictedPath(it.absolutePath) }
                )
            sources.forEachIndexed { i, src ->
                onProgress(src.name, i + 1)
                val success = if (useElevated) {
                    if (isMove) ElevatedAccess.move(src.absolutePath, destDir.absolutePath, mode)
                    else ElevatedAccess.copy(src.absolutePath, destDir.absolutePath, mode)
                } else {
                    runCatching {
                        if (isMove) FileOperations.moveRecursive(src, destDir, overwrite = false)
                        else FileOperations.copyRecursive(src, destDir, overwrite = false)
                    }.isSuccess
                }
                if (success) ok++
            }
            if (isMove) _clipboard.value = null
            "$ok item(s) ${if (isMove) "moved" else "copied"}"
        }
    }

    fun copyOrMoveToOpposite(isMove: Boolean) {
        val srcPane = getActivePane()
        val dstPane = getOppositePane()
        if (srcPane.isInsideZip) {
            if (!isMove && srcPane.activeZipPath != null) {
                extractArchive(srcPane.activeZipPath, dstPane.currentPath)
            } else {
                notifyStatus("Cannot move directly out of a ZIP")
            }
            return
        }
        if (dstPane.isInsideZip) {
            notifyStatus("Target pane is inside a ZIP — exit it first")
            return
        }
        val targets = getTargetEntries(srcPane.side)
        if (targets.isEmpty()) {
            notifyStatus("Select a file or folder first")
            return
        }
        val destDir = File(dstPane.currentPath)
        runBatchOperation(
            title = if (isMove) "Move → ${destDir.name}" else "Copy → ${destDir.name}",
            total = targets.size
        ) { onProgress ->
            var ok = 0
            val mode = _elevatedMode.value
            val useElevated = mode != ElevatedMode.NONE && (
                ElevatedAccess.isRestrictedPath(destDir.absolutePath) ||
                    targets.any { ElevatedAccess.isRestrictedPath(it.path) }
                )
            targets.forEachIndexed { i, entry ->
                onProgress(entry.name, i + 1)
                val f = File(entry.path)
                val success = if (useElevated) {
                    if (isMove) ElevatedAccess.move(entry.path, destDir.absolutePath, mode)
                    else ElevatedAccess.copy(entry.path, destDir.absolutePath, mode)
                } else {
                    runCatching {
                        if (isMove) FileOperations.moveRecursive(f, destDir, overwrite = false)
                        else FileOperations.copyRecursive(f, destDir, overwrite = false)
                    }.isSuccess
                }
                if (success) ok++
            }
            "$ok item(s) ${if (isMove) "moved" else "copied"} to ${destDir.name}"
        }
    }

    fun createFolder(name: String) {
        val pane = getActivePane()
        if (pane.isInsideZip) {
            notifyStatus("Cannot create a folder inside a ZIP")
            return
        }
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                val mode = _elevatedMode.value
                if (mode != ElevatedMode.NONE && ElevatedAccess.isRestrictedPath(pane.currentPath)) {
                    val target = File(pane.currentPath, name.trim())
                    if (ElevatedAccess.mkdir(target.absolutePath, mode)) Result.success(target)
                    else Result.failure(IllegalStateException("Failed via ${mode.label}"))
                } else {
                    FileOperations.createDirectory(pane.currentPath, name)
                }
            }
            res.onSuccess {
                refreshAll()
                notifyStatus("Folder created: ${it.name}")
            }.onFailure {
                notifyStatus("Failed: ${it.message}")
            }
        }
    }

    fun createTextFile(name: String) {
        val pane = getActivePane()
        if (pane.isInsideZip) {
            notifyStatus("Cannot create a file inside a ZIP")
            return
        }
        val safeName = name.trim().replace('/', '_').replace('\\', '_')
        if (safeName.isBlank()) return
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                runCatching {
                    val file = File(pane.currentPath, safeName)
                    if (file.exists()) error("File already exists")
                    file.createNewFile()
                    file
                }
            }
            res.onSuccess {
                refreshAll()
                notifyStatus("File created: ${it.name}")
            }.onFailure {
                notifyStatus("Failed: ${it.message}")
            }
        }
    }

    fun batchRenameSelected(
        prefix: String,
        suffix: String,
        findText: String,
        replaceText: String,
        addNumbering: Boolean
    ) {
        val pane = getActivePane()
        if (pane.isInsideZip) return
        val targets = getTargetEntries(pane.side)
        if (targets.isEmpty()) return
        runBatchOperation(title = "Batch renaming", total = targets.size) { onProgress ->
            var renamed = 0
            targets.forEachIndexed { i, entry ->
                val newName = PowerFeatures.computeBatchRenameName(
                    originalName = entry.name,
                    isDirectory = entry.isDirectory,
                    index = i,
                    prefix = prefix,
                    suffix = suffix,
                    findText = findText,
                    replaceText = replaceText,
                    addNumbering = addNumbering
                )
                onProgress(newName, i + 1)
                if (newName != entry.name && FileOperations.renameEntry(entry.path, newName).isSuccess) {
                    renamed++
                }
            }
            "$renamed item(s) renamed"
        }
    }

    fun renameSelected(newName: String) {
        val pane = getActivePane()
        if (pane.isInsideZip) return
        val target = getTargetEntries(pane.side).firstOrNull() ?: return
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                val mode = _elevatedMode.value
                if (mode != ElevatedMode.NONE && ElevatedAccess.isRestrictedPath(target.path)) {
                    val src = File(target.path)
                    val dst = File(src.parentFile ?: src, newName.trim())
                    if (ElevatedAccess.rename(src.absolutePath, dst.absolutePath, mode)) Result.success(dst)
                    else Result.failure(IllegalStateException("Failed via ${mode.label}"))
                } else {
                    FileOperations.renameEntry(target.path, newName)
                }
            }
            res.onSuccess {
                refreshAll()
                notifyStatus("Renamed to: ${it.name}")
            }.onFailure {
                notifyStatus("Rename failed: ${it.message}")
            }
        }
    }

    fun moveSelectedToTrash() {
        val pane = getActivePane()
        if (pane.isInsideZip) {
            notifyStatus("Cannot move files inside a ZIP to Trash")
            return
        }
        val targets = getTargetEntries(pane.side)
        if (targets.isEmpty()) return
        runBatchOperation(title = "Moving to Trash", total = targets.size) { onProgress ->
            val trashedPaths = mutableListOf<String>()
            targets.forEachIndexed { i, entry ->
                onProgress(entry.name, i + 1)
                PowerFeatures.moveToTrash(File(entry.path), rootPath).onSuccess { dest ->
                    trashedPaths.add(dest.absolutePath)
                }
            }
            if (trashedPaths.isNotEmpty()) {
                _lastUndo.value = UndoAction.Trashed(trashedPaths)
            }
            "${trashedPaths.size} item(s) moved to Trash"
        }
    }

    fun undoLastAction() {
        val action = _lastUndo.value ?: return
        _lastUndo.value = null
        when (action) {
            is UndoAction.Trashed -> {
                runBatchOperation(title = "Undo Trash", total = action.trashedPaths.size) { onProgress ->
                    var ok = 0
                    action.trashedPaths.forEachIndexed { i, p ->
                        val f = File(p)
                        onProgress(f.name.substringAfter("__", f.name), i + 1)
                        if (f.exists() && PowerFeatures.restoreFromTrash(f, rootPath).isSuccess) ok++
                    }
                    "$ok item(s) restored"
                }
            }
            is UndoAction.Moved -> {
                runBatchOperation(title = "Undo Move", total = action.moves.size) { onProgress ->
                    var ok = 0
                    action.moves.forEachIndexed { i, (currentPath, origParent) ->
                        val f = File(currentPath)
                        onProgress(f.name, i + 1)
                        if (f.exists() && runCatching { FileOperations.moveRecursive(f, File(origParent), overwrite = false) }.isSuccess) {
                            ok++
                        }
                    }
                    "$ok item(s) moved back"
                }
            }
        }
    }

    fun dismissUndo() {
        _lastUndo.value = null
    }

    fun emptyTrash() {
        runBatchOperation(title = "Emptying Trash", total = 1) { _ ->
            val count = PowerFeatures.emptyTrash(rootPath).getOrThrow()
            _lastUndo.value = null
            "Trash emptied ($count item(s))"
        }
    }

    fun scanDuplicatesInActivePane() {
        val pane = getActivePane()
        if (pane.isInsideZip) return
        _isScanningDuplicates.value = true
        _duplicateGroups.value = emptyList()
        viewModelScope.launch {
            val found = withContext(Dispatchers.IO) {
                PowerFeatures.findDuplicates(File(pane.currentPath), showHidden = _showHidden.value)
            }
            _duplicateGroups.value = found
            _isScanningDuplicates.value = false
        }
    }

    fun trashExtraDuplicates() {
        val extras = _duplicateGroups.value.flatMap { it.files.drop(1) }.filter { it.exists() }
        if (extras.isEmpty()) return
        runBatchOperation(title = "Removing duplicates", total = extras.size) { onProgress ->
            val trashedPaths = mutableListOf<String>()
            extras.forEachIndexed { i, file ->
                onProgress(file.name, i + 1)
                PowerFeatures.moveToTrash(file, rootPath).onSuccess { dest ->
                    trashedPaths.add(dest.absolutePath)
                }
            }
            if (trashedPaths.isNotEmpty()) _lastUndo.value = UndoAction.Trashed(trashedPaths)
            _duplicateGroups.value = emptyList()
            "${trashedPaths.size} duplicate(s) moved to Trash"
        }
    }

    fun analyzeDiskUsageInActivePane() {
        val pane = getActivePane()
        if (pane.isInsideZip) return
        _isAnalyzingDisk.value = true
        _diskUsageItems.value = emptyList()
        viewModelScope.launch {
            val items = withContext(Dispatchers.IO) {
                PowerFeatures.analyzeDiskUsage(File(pane.currentPath), showHidden = _showHidden.value)
            }
            _diskUsageItems.value = items
            _isAnalyzingDisk.value = false
        }
    }

    fun compareDualPanels() {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                PowerFeatures.compareDirectories(
                    leftDir = File(_leftPane.value.currentPath),
                    rightDir = File(_rightPane.value.currentPath),
                    showHidden = _showHidden.value
                )
            }
            _compareResult.value = res
        }
    }

    fun extractSelectedWithPassword(toOpposite: Boolean, password: String) {
        val srcPane = getActivePane()
        val archivePath = if (srcPane.isInsideZip) {
            srcPane.activeZipPath
        } else {
            getTargetEntries(srcPane.side).firstOrNull { Formatters.isSupportedArchive(it.name) }?.path
        } ?: return
        val targetBase = if (toOpposite && !getOppositePane().isInsideZip) {
            getOppositePane().currentPath
        } else if (srcPane.isInsideZip) {
            File(archivePath).parent ?: rootPath
        } else {
            srcPane.currentPath
        }
        val archiveFile = File(archivePath)
        val folderName = Formatters.stripArchiveExtension(archiveFile.name).ifBlank { "extracted" }
        val destDir = File(targetBase, folderName)

        if (archiveFile.name.lowercase().endsWith(".7z") && password.isNotEmpty()) {
            runBatchOperation(title = "Extracting .7z", total = 1) { _ ->
                val count = PowerFeatures.extract7zWithPassword(archiveFile, destDir, password) { name, done, total ->
                    _operation.value = OperationStatus("Extract ${archiveFile.name}", name, done, total.coerceAtLeast(1), true)
                }.getOrThrow()
                "$count item(s) extracted to ${destDir.name}"
            }
        } else {
            extractArchive(archivePath, destDir.absolutePath)
        }
    }

    fun restoreSelectedFromTrash(explicitEntry: FileEntry? = null) {
        val pane = getActivePane()
        val targets = if (explicitEntry != null) listOf(explicitEntry) else getTargetEntries(pane.side)
        if (targets.isEmpty()) return
        runBatchOperation(title = "Restoring", total = targets.size) { onProgress ->
            var restored = 0
            targets.forEachIndexed { i, entry ->
                onProgress(entry.name, i + 1)
                if (PowerFeatures.restoreFromTrash(File(entry.path), rootPath).isSuccess) restored++
            }
            "$restored item(s) restored"
        }
    }

    fun deleteSelected() {
        val pane = getActivePane()
        if (pane.isInsideZip) {
            notifyStatus("Cannot delete files inside a ZIP")
            return
        }
        val targets = getTargetEntries(pane.side)
        if (targets.isEmpty()) return
        runBatchOperation(title = "Deleting", total = targets.size) { onProgress ->
            var deleted = 0
            val mode = _elevatedMode.value
            targets.forEachIndexed { i, entry ->
                onProgress(entry.name, i + 1)
                val ok = if (mode != ElevatedMode.NONE && ElevatedAccess.isRestrictedPath(entry.path)) {
                    ElevatedAccess.delete(entry.path, mode)
                } else {
                    FileOperations.deleteRecursive(File(entry.path))
                }
                if (ok) deleted++
            }
            "$deleted item(s) deleted"
        }
    }

    fun compressSelected(archiveName: String) = compressSelectedAs(archiveName, isTarGz = false)

    fun compressSelectedAs(archiveName: String, isTarGz: Boolean) {
        val pane = getActivePane()
        if (pane.isInsideZip) return
        val targets = getTargetEntries(pane.side).map { File(it.path) }.filter { it.exists() }
        if (targets.isEmpty()) {
            notifyStatus("Select files or folders to compress")
            return
        }
        val ext = if (isTarGz) ".tar.gz" else ".zip"
        val cleanBase = archiveName.trim()
            .removeSuffix(".tar.gz")
            .removeSuffix(".tgz")
            .removeSuffix(".zip")
            .ifBlank { "archive" }
        val outputFile = File(pane.currentPath, "$cleanBase$ext")
        val label = if (isTarGz) "Creating TAR.GZ" else "Creating ZIP"
        runBatchOperation(title = label, total = targets.size) { _ ->
            val res = if (isTarGz) {
                PowerFeatures.createTarGz(targets, outputFile) { fileName, done, total ->
                    _operation.value = OperationStatus(label, fileName, done, total, true)
                }
            } else {
                FileOperations.createZip(targets, outputFile) { fileName, done, total ->
                    _operation.value = OperationStatus(label, fileName, done, total, true)
                }
            }
            res.getOrThrow()
            "Archive created: ${outputFile.name}"
        }
    }

    suspend fun loadEditableText(path: String): Result<Pair<String, Boolean>> =
        withContext(Dispatchers.IO) { PowerFeatures.readEditableText(File(path)) }

    fun saveEditableText(path: String, content: String) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                PowerFeatures.writeEditableText(File(path), content)
            }
            res.onSuccess {
                notifyStatus("Saved: ${File(path).name}")
                refreshAll()
            }.onFailure { err ->
                notifyStatus("Save failed: ${err.message}")
            }
        }
    }

    fun computeHashesFor(entry: FileEntry) {
        if (entry.isDirectory || entry.isVirtualZipEntry) return
        hashJob?.cancel()
        _isComputingHash.value = true
        _fileHashes.value = null
        hashJob = viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                PowerFeatures.computeHashes(File(entry.path))
            }
            _isComputingHash.value = false
            res.onSuccess { hashes ->
                _fileHashes.value = hashes
            }.onFailure { err ->
                notifyStatus("Hash failed: ${err.message}")
            }
        }
    }

    fun copyTextToClipboard(label: String, value: String) {
        val ctx = getApplication<Application>()
        val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, value))
        notifyStatus("$label copied")
    }

    fun extractSelectedTo(toOpposite: Boolean) {
        val srcPane = getActivePane()
        val archivePath = if (srcPane.isInsideZip) {
            srcPane.activeZipPath
        } else {
            getTargetEntries(srcPane.side).firstOrNull { Formatters.isSupportedArchive(it.name) }?.path
        }
        if (archivePath == null) {
            notifyStatus("Select a supported archive (.zip, .7z, .tar, .tar.gz, .gz)")
            return
        }
        val targetBase = if (toOpposite && !getOppositePane().isInsideZip) {
            getOppositePane().currentPath
        } else if (srcPane.isInsideZip) {
            File(archivePath).parent ?: rootPath
        } else {
            srcPane.currentPath
        }
        val folderName = Formatters.stripArchiveExtension(File(archivePath).name).ifBlank { "extracted" }
        val destDir = File(targetBase, folderName).absolutePath
        extractArchive(archivePath, destDir)
    }

    fun extractZip(zipPath: String, destDirPath: String) = extractArchive(zipPath, destDirPath)

    fun extractArchive(archivePath: String, destDirPath: String) {
        val archiveFile = File(archivePath)
        val destDir = File(destDirPath)
        runBatchOperation(title = "Extracting", total = 1) { _ ->
            val res = FileOperations.extractArchive(archiveFile, destDir) { entryName, done, total ->
                _operation.value = OperationStatus("Extract ${archiveFile.name}", entryName, done, total, true)
            }
            val count = res.getOrThrow()
            "$count item(s) extracted to ${destDir.name}"
        }
    }

    fun openExternally(entry: FileEntry) {
        if (entry.isVirtualZipEntry) {
            notifyStatus("Extract first to open with another app")
            return
        }
        try {
            val ctx = getApplication<Application>()
            val file = File(entry.path)
            val uri: Uri = FileProvider.getUriForFile(
                ctx,
                "${ctx.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, Formatters.guessMimeType(entry.extension))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(
                Intent.createChooser(intent, if (entry.category == FileCategory.APK) "Install APK" else "Open with...")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Exception) {
            Toast.makeText(getApplication(), "No app available to open this file", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadPreviewFor(entry: FileEntry) {
        if (!_showPreview.value) {
            _preview.value = PreviewState(entry = entry, content = PreviewContent.Empty, isLoading = false)
            return
        }
        previewJob?.cancel()
        hashJob?.cancel()
        _fileHashes.value = null
        _isComputingHash.value = false
        _preview.value = PreviewState(entry = entry, content = PreviewContent.Empty, isLoading = true)
        previewJob = viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                if (entry.category == FileCategory.APK && !entry.isVirtualZipEntry) {
                    loadApkInfo(entry.path)
                } else {
                    FileOperations.loadPreview(entry)
                }
            }
            _preview.value = PreviewState(entry = entry, content = loaded, isLoading = false)
        }
    }

    @Suppress("DEPRECATION")
    private fun loadApkInfo(apkPath: String): PreviewContent {
        return try {
            val pm = getApplication<Application>().packageManager
            val info = pm.getPackageArchiveInfo(apkPath, 0)
                ?: return PreviewContent.Binary("APK package (unable to read metadata)")
            val appInfo = info.applicationInfo?.apply {
                sourceDir = apkPath
                publicSourceDir = apkPath
            }
            val label = appInfo?.let { pm.getApplicationLabel(it).toString() } ?: File(apkPath).nameWithoutExtension
            val vCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else info.versionCode.toLong()
            PreviewContent.ApkInfo(
                appLabel = label,
                packageName = info.packageName ?: "unknown",
                versionName = info.versionName ?: "—",
                versionCode = vCode
            )
        } catch (e: Exception) {
            PreviewContent.Binary("APK package • ${e.message ?: "error"}")
        }
    }

    private fun runBatchOperation(
        title: String,
        total: Int,
        block: suspend (onProgress: (String, Int) -> Unit) -> String
    ) {
        if (_operation.value?.isActive == true) {
            notifyStatus("Another operation is running...")
            return
        }
        _operation.value = OperationStatus(title, "Preparing...", 0, total.coerceAtLeast(1), true)
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    block { name, done ->
                        _operation.value = OperationStatus(title, name, done, total.coerceAtLeast(1), true)
                    }
                }
            }
            _operation.value = null
            result.onSuccess { msg ->
                notifyStatus(msg)
                refreshAll()
            }.onFailure { err ->
                notifyStatus("Error: ${err.message}")
                refreshAll()
            }
        }
    }

    private fun notifyStatus(msg: String) {
        _statusBanner.value = msg
    }

    private fun validStartPath(saved: String, fallback: String): String {
        val f = File(saved)
        return if (f.exists() && f.isDirectory && f.canRead()) saved else fallback
    }
}
