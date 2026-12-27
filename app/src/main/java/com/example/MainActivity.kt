package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppPreferences
import com.example.data.EidFundRepository
import com.example.data.ExportManager
import com.example.data.NetworkMonitor
import com.example.data.local.EidFundDatabase
import com.example.domain.AppLanguage
import com.example.domain.AppStrings
import com.example.domain.AppTab
import com.example.domain.ValidatedBackup
import com.example.ui.AppEvent
import com.example.ui.EidFundViewModel
import com.example.ui.UiState
import com.example.ui.components.BackupRestoreSheet
import com.example.ui.components.BrandHeader
import com.example.ui.components.BrandedSplashOverlay
import com.example.ui.components.EidBottomNavigationBar
import com.example.ui.components.EidNameDialog
import com.example.ui.components.EidNavigationRail
import com.example.ui.components.EidSelectorSheet
import com.example.ui.components.RestoreConfirmDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.EntryScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.PinMode
import com.example.ui.screens.RecordsScreen
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.EidFundManagerTheme
import com.example.ui.theme.MutedText
import com.example.ui.theme.SubtleDivider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#032D22")),
            navigationBarStyle = SystemBarStyle.light(
                Color.parseColor("#FFFFFF"),
                Color.parseColor("#FFFFFF")
            )
        )
        setContent {
            EidFundManagerRoot()
        }
    }
}

@Composable
private fun EidFundManagerRoot() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var language by remember { mutableStateOf(AppLanguage.URDU) }
    var preferences by remember { mutableStateOf<AppPreferences?>(null) }
    var repository by remember { mutableStateOf<EidFundRepository?>(null) }
    var networkMonitor by remember { mutableStateOf<NetworkMonitor?>(null) }
    var isPinEnabled by remember { mutableStateOf(false) }
    var isAppLocked by remember { mutableStateOf(false) }
    var activePinModal by remember { mutableStateOf<PinMode?>(null) }
    var skipNextAutoLock by remember { mutableStateOf(false) }
    var showSplash by remember { mutableStateOf(true) }

    val snackbarHostState = remember { SnackbarHostState() }
    val strings = remember(language) { AppStrings.forLanguage(language) }
    val layoutDirection = if (language.isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr

    // Defer Room database, NetworkMonitor, and DataStore initialization until after frame 1
    // commits so SurfaceSyncGroup never times out on cold start.
    LaunchedEffect(Unit) {
        withFrameNanos { }

        val (prefs, repo, monitor, pinOn) = withContext(Dispatchers.IO) {
            val appCtx = context.applicationContext
            val appPrefs = AppPreferences(appCtx)
            val db = EidFundDatabase.getInstance(appCtx)
            val appRepo = EidFundRepository(db.eidFundDao())
            val netMon = NetworkMonitor(appCtx)
            val enabled = appPrefs.isPinEnabledOnce()
            QuadInit(appPrefs, appRepo, netMon, enabled)
        }

        monitor.start()
        preferences = prefs
        repository = repo
        networkMonitor = monitor
        isPinEnabled = pinOn
        isAppLocked = pinOn

        launch {
            prefs.languageFlow.collect { saved ->
                language = saved
            }
        }
        launch {
            prefs.pinEnabledFlow.collect { enabled ->
                isPinEnabled = enabled
                if (!enabled) {
                    isAppLocked = false
                }
            }
        }

        delay(350L)
        showSplash = false
    }

    DisposableEffect(networkMonitor) {
        onDispose { networkMonitor?.stop() }
    }

    // Auto-lock when the user leaves the app, unless an in-app SAF picker or share sheet was launched.
    val currentPinEnabled by rememberUpdatedState(isPinEnabled)
    val currentPinModal by rememberUpdatedState(activePinModal)
    val currentSkipAutoLock by rememberUpdatedState(skipNextAutoLock)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                if (currentSkipAutoLock) {
                    skipNextAutoLock = false
                } else if (currentPinEnabled && currentPinModal == null) {
                    isAppLocked = true
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = activePinModal != null) {
        activePinModal = null
    }

    val toggleLanguage: () -> Unit = {
        val next = if (language == AppLanguage.URDU) AppLanguage.ENGLISH else AppLanguage.URDU
        language = next
        preferences?.let { prefs ->
            scope.launch { prefs.setLanguage(next) }
        }
    }

    EidFundManagerTheme(isUrdu = language.isUrdu) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            Box(modifier = Modifier.fillMaxSize()) {
                val prefs = preferences
                val repo = repository
                val netMon = networkMonitor
                val pinModal = activePinModal

                when {
                    showSplash || prefs == null || repo == null || netMon == null -> {
                        BrandedSplashOverlay(strings = strings)
                    }

                    isAppLocked && isPinEnabled -> {
                        PinLockScreen(
                            mode = PinMode.UNLOCK,
                            strings = strings,
                            onVerifyPin = prefs::verifyPin,
                            onSaveNewPin = prefs::setPin,
                            onDisablePin = prefs::disablePin,
                            onCompleted = {
                                isAppLocked = false
                            }
                        )
                    }

                    pinModal != null -> {
                        PinLockScreen(
                            mode = pinModal,
                            strings = strings,
                            onVerifyPin = prefs::verifyPin,
                            onSaveNewPin = prefs::setPin,
                            onDisablePin = prefs::disablePin,
                            onCompleted = { completedMode ->
                                val feedback = when (completedMode) {
                                    PinMode.SETUP_CONFIRM -> {
                                        if (pinModal == PinMode.VERIFY_TO_CHANGE) {
                                            strings.lockChangedSuccess
                                        } else {
                                            strings.lockEnabledSuccess
                                        }
                                    }
                                    PinMode.VERIFY_TO_DISABLE -> strings.lockDisabledSuccess
                                    else -> null
                                }
                                if (completedMode == PinMode.SETUP_CONFIRM) {
                                    isPinEnabled = true
                                } else if (completedMode == PinMode.VERIFY_TO_DISABLE) {
                                    isPinEnabled = false
                                    isAppLocked = false
                                }
                                activePinModal = null
                                feedback?.let { msg ->
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            message = msg,
                                            duration = SnackbarDuration.Short
                                        )
                                    }
                                }
                            },
                            onCancel = { activePinModal = null }
                        )
                    }

                    else -> {
                        MainEidFundApp(
                            repository = repo,
                            preferences = prefs,
                            networkMonitor = netMon,
                            strings = strings,
                            isPinEnabled = isPinEnabled,
                            snackbarHostState = snackbarHostState,
                            onToggleLanguage = toggleLanguage,
                            onLockNow = {
                                if (isPinEnabled) {
                                    isAppLocked = true
                                } else {
                                    activePinModal = PinMode.SETUP_FIRST
                                }
                            },
                            onSetupPin = { activePinModal = PinMode.SETUP_FIRST },
                            onChangePin = { activePinModal = PinMode.VERIFY_TO_CHANGE },
                            onDisablePin = { activePinModal = PinMode.VERIFY_TO_DISABLE },
                            onSuppressNextAutoLock = { skipNextAutoLock = true }
                        )
                    }
                }
            }
        }
    }
}

private data class QuadInit(
    val prefs: AppPreferences,
    val repo: EidFundRepository,
    val monitor: NetworkMonitor,
    val pinEnabled: Boolean
)

@Composable
private fun MainEidFundApp(
    repository: EidFundRepository,
    preferences: AppPreferences,
    networkMonitor: NetworkMonitor,
    strings: AppStrings,
    isPinEnabled: Boolean,
    snackbarHostState: SnackbarHostState,
    onToggleLanguage: () -> Unit,
    onLockNow: () -> Unit,
    onSetupPin: () -> Unit,
    onChangePin: () -> Unit,
    onDisablePin: () -> Unit,
    onSuppressNextAutoLock: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val viewModel: EidFundViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                EidFundViewModel(
                    appContext = context.applicationContext,
                    repository = repository,
                    preferences = preferences,
                    networkMonitor = networkMonitor
                )
            }
        }
    )

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val eidsState by viewModel.eidsState.collectAsStateWithLifecycle()
    val selectedEid by viewModel.selectedEid.collectAsStateWithLifecycle()
    val recordsState by viewModel.recordsState.collectAsStateWithLifecycle()
    val filteredRecords by viewModel.filteredRecords.collectAsStateWithLifecycle()
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val editingRecord by viewModel.editingRecord.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val isBackingUp by viewModel.isBackingUp.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val backupSettings by viewModel.backupSettings.collectAsStateWithLifecycle()
    val dbStatus by viewModel.dbStatus.collectAsStateWithLifecycle()

    var showEidSelector by remember { mutableStateOf(false) }
    var showCreateFirstEidDialog by remember { mutableStateOf(false) }
    var showBackupSheet by remember { mutableStateOf(false) }
    var pendingRestoreBackup by remember { mutableStateOf<ValidatedBackup?>(null) }
    var clearFormSignal by remember { mutableIntStateOf(0) }
    var pendingExportJson by remember { mutableStateOf<String?>(null) }

    // One-shot events from ViewModel
    LaunchedEffect(viewModel, strings.autoBackupSuccessToast) {
        viewModel.events.collect { event ->
            when (event) {
                is AppEvent.Message -> {
                    snackbarHostState.showSnackbar(
                        message = event.text,
                        duration = SnackbarDuration.Short
                    )
                }
                AppEvent.RecordSaved -> {
                    clearFormSignal++
                }
                AppEvent.AutoBackupCompleted -> {
                    snackbarHostState.showSnackbar(
                        message = strings.autoBackupSuccessToast,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    // Android hardware/gesture back handling for sub-tabs & edit mode
    BackHandler(enabled = activeTab != AppTab.DASHBOARD || editingRecord != null) {
        if (editingRecord != null) {
            viewModel.cancelEditRecord()
        } else {
            viewModel.selectTab(AppTab.DASHBOARD)
        }
    }

    // SAF Launcher: Optional persistent folder link for automatic online backups
    val linkBackupFolderLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            runCatching {
                val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                context.contentResolver.takePersistableUriPermission(treeUri, flags)
            }
            viewModel.setLinkedBackupFolder(
                uri = treeUri.toString(),
                successToast = strings.autoBackupFolderLinkedToast
            )
        }
    }

    // SAF Launchers: JSON Backup, CSV Export, PDF Export, Restore JSON
    val saveJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingExportJson
        pendingExportJson = null
        if (uri != null && json != null) {
            scope.launch {
                val res = withContext(Dispatchers.IO) { ExportManager.writeTextToUri(context, uri, json) }
                if (res.isSuccess) viewModel.emitMessage(strings.backupSuccess)
                else viewModel.emitMessage(strings.exportFailed, isError = true)
            }
        }
    }

    val openJsonRestoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    ExportManager.readTextFromUri(context, uri)
                        .mapCatching { raw -> ExportManager.parseAndValidateBackup(raw).getOrThrow() }
                }
                result.onSuccess { validated ->
                    pendingRestoreBackup = validated
                }.onFailure {
                    viewModel.emitMessage(strings.restoreInvalidError, isError = true)
                }
            }
        }
    }

    val saveCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        val eid = selectedEid
        val records = (recordsState as? UiState.Success)?.data ?: emptyList()
        if (uri != null && eid != null) {
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    val csv = ExportManager.buildCsv(eid.name, records, summary)
                    ExportManager.writeTextToUri(context, uri, csv)
                }
                if (res.isSuccess) viewModel.emitMessage(strings.csvExportSuccess)
                else viewModel.emitMessage(strings.exportFailed, isError = true)
            }
        }
    }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val eid = selectedEid
        val records = (recordsState as? UiState.Success)?.data ?: emptyList()
        if (uri != null && eid != null) {
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    ExportManager.generatePdfBytes(context, eid.name, records, summary, strings)
                        .mapCatching { file -> ExportManager.copyFileToUri(context, file, uri).getOrThrow() }
                }
                if (res.isSuccess) viewModel.emitMessage(strings.pdfExportSuccess)
                else viewModel.emitMessage(strings.exportFailed, isError = true)
            }
        }
    }

    val triggerSharePdfWhatsApp: () -> Unit = {
        val eid = selectedEid
        if (eid == null) {
            viewModel.emitMessage(strings.backupRequiresEid, isError = true)
        } else {
            val records = (recordsState as? UiState.Success)?.data ?: emptyList()
            scope.launch {
                val pdfRes = withContext(Dispatchers.IO) {
                    ExportManager.generatePdfBytes(context, eid.name, records, summary, strings)
                }
                pdfRes.onSuccess { pdfFile ->
                    onSuppressNextAutoLock()
                    val openedDirect = ExportManager.sharePdfViaWhatsApp(context, pdfFile, eid.name, summary)
                    if (!openedDirect) {
                        viewModel.emitMessage(strings.whatsappMissingFallback)
                    }
                }.onFailure {
                    viewModel.emitMessage(strings.exportFailed, isError = true)
                }
            }
        }
    }

    val eidsList = (eidsState as? UiState.Success)?.data ?: emptyList()
    val totalRecordsCount = (recordsState as? UiState.Success)?.data?.size ?: 0

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            containerColor = AppBackground,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = DeepIslamicGreen,
                        contentColor = CardWhite,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            bottomBar = {
                if (!isWideScreen) {
                    EidBottomNavigationBar(
                        activeTab = activeTab,
                        strings = strings,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                BrandHeader(
                    strings = strings,
                    selectedEid = selectedEid,
                    syncStatus = dbStatus,
                    isPinEnabled = isPinEnabled,
                    onToggleLanguage = onToggleLanguage,
                    onLockClick = onLockNow,
                    onOpenEidSelector = { showEidSelector = true },
                    onOpenBackupSheet = { showBackupSheet = true }
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    if (isWideScreen) {
                        EidNavigationRail(
                            activeTab = activeTab,
                            strings = strings,
                            onSelectTab = viewModel::selectTab
                        )
                        VerticalDivider(
                            color = SubtleDivider,
                            modifier = Modifier.fillMaxHeight()
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        if (eidsState is UiState.Loading) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(
                                        color = DeepIslamicGreen,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = strings.loadingData,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedText,
                                        modifier = Modifier.padding(top = 12.dp)
                                    )
                                }
                            }
                        } else if (eidsState is UiState.Error) {
                            val err = (eidsState as UiState.Error).message
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${strings.errorPrefix}: $err",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DangerRed
                                )
                            }
                        } else {
                            Crossfade(targetState = activeTab, label = "tabCrossfade") { tab ->
                                when (tab) {
                                    AppTab.DASHBOARD -> DashboardScreen(
                                        selectedEid = selectedEid,
                                        summary = summary,
                                        syncStatus = dbStatus,
                                        strings = strings,
                                        onCreateFirstEid = { showCreateFirstEidDialog = true },
                                        onQuickAddRecord = {
                                            viewModel.cancelEditRecord()
                                            viewModel.selectTab(AppTab.ENTRY)
                                        },
                                        onViewAllRecords = { viewModel.selectTab(AppTab.RECORDS) },
                                        onSharePdfWhatsApp = triggerSharePdfWhatsApp,
                                        onOpenBackupSheet = { showBackupSheet = true }
                                    )

                                    AppTab.RECORDS -> RecordsScreen(
                                        records = filteredRecords,
                                        totalRecordsCount = totalRecordsCount,
                                        hasSelectedEid = selectedEid != null,
                                        searchQuery = searchQuery,
                                        sortOption = sortOption,
                                        strings = strings,
                                        onSearchChange = viewModel::updateSearchQuery,
                                        onSortChange = viewModel::updateSortOption,
                                        onEditRecord = viewModel::startEditRecord,
                                        onDeleteRecord = { rec ->
                                            viewModel.deleteRecord(
                                                record = rec,
                                                deletedMsg = strings.recordDeletedToast,
                                                errorPrefix = strings.errorPrefix
                                            )
                                        },
                                        onGoToEntry = {
                                            viewModel.cancelEditRecord()
                                            viewModel.selectTab(AppTab.ENTRY)
                                        },
                                        onCreateFirstEid = { showCreateFirstEidDialog = true }
                                    )

                                    AppTab.ENTRY -> EntryScreen(
                                        hasSelectedEid = selectedEid != null,
                                        editingRecord = editingRecord,
                                        isSaving = isSaving,
                                        clearFormSignal = clearFormSignal,
                                        strings = strings,
                                        hasDuplicateName = viewModel::hasDuplicateNameInCurrentEid,
                                        onSave = { name, masjid, qari, sufi, niamat ->
                                            viewModel.saveOrUpdateRecord(
                                                personName = name,
                                                masjidPaisa = masjid,
                                                qariPaisa = qari,
                                                sufiRafiqPaisa = sufi,
                                                niamatPaisa = niamat,
                                                savedMsg = strings.recordSavedToast,
                                                updatedMsg = strings.recordUpdatedToast,
                                                errorPrefix = strings.errorPrefix
                                            )
                                        },
                                        onCancelEdit = viewModel::cancelEditRecord,
                                        onCreateFirstEid = { showCreateFirstEidDialog = true }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEidSelector) {
        EidSelectorSheet(
            eids = eidsList,
            selectedEidId = selectedEid?.id,
            strings = strings,
            onSelectEid = viewModel::selectEid,
            onAddEid = { name ->
                viewModel.createEid(
                    name = name,
                    successMsg = name,
                    errorPrefix = strings.errorPrefix
                )
            },
            onRenameEid = { id, newName ->
                viewModel.renameEid(
                    eidId = id,
                    newName = newName,
                    successMsg = newName,
                    errorPrefix = strings.errorPrefix
                )
            },
            onDeleteEid = { id ->
                viewModel.deleteEid(
                    eidId = id,
                    successMsg = strings.recordDeletedToast,
                    errorPrefix = strings.errorPrefix
                )
            },
            onDismiss = { showEidSelector = false }
        )
    }

    if (showCreateFirstEidDialog) {
        EidNameDialog(
            title = strings.addNewEid,
            initialName = strings.defaultEidSuggestion,
            strings = strings,
            onConfirm = { name ->
                showCreateFirstEidDialog = false
                viewModel.createEid(
                    name = name,
                    successMsg = name,
                    errorPrefix = strings.errorPrefix
                )
            },
            onDismiss = { showCreateFirstEidDialog = false }
        )
    }

    if (showBackupSheet) {
        BackupRestoreSheet(
            strings = strings,
            isPinEnabled = isPinEnabled,
            isOnline = isOnline,
            isBackingUp = isBackingUp,
            backupSettings = backupSettings,
            hasSelectedEid = selectedEid != null,
            onSetupPin = onSetupPin,
            onChangePin = onChangePin,
            onDisablePin = onDisablePin,
            onLockNow = onLockNow,
            onToggleAutoBackup = viewModel::setAutoBackupEnabled,
            onLinkBackupFolder = {
                onSuppressNextAutoLock()
                linkBackupFolderLauncher.launch(null)
            },
            onUnlinkBackupFolder = {
                viewModel.setLinkedBackupFolder(null)
            },
            onBackupNow = {
                viewModel.runManualBackupNow(
                    successMsg = strings.autoBackupSuccessToast,
                    offlineMsg = strings.autoBackupSavedOfflineToast,
                    errorPrefix = strings.errorPrefix
                )
            },
            onRestoreLocalAutoBackup = {
                viewModel.loadLocalSnapshotForRestore(
                    emptyMsg = strings.autoBackupNoLocalSnapshot,
                    onLoaded = { validated -> pendingRestoreBackup = validated }
                )
            },
            onBackupCurrentEid = {
                val eid = selectedEid
                if (eid == null) {
                    viewModel.emitMessage(strings.backupRequiresEid, isError = true)
                } else {
                    viewModel.buildCurrentEidBackupJson { res ->
                        res.onSuccess { json ->
                            pendingExportJson = json
                            val slug = eid.name.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "eid" }
                            onSuppressNextAutoLock()
                            saveJsonLauncher.launch("${slug}_backup.json")
                        }.onFailure {
                            viewModel.emitMessage(strings.exportFailed, isError = true)
                        }
                    }
                }
            },
            onBackupAllEids = {
                viewModel.buildAllEidsBackupJson { res ->
                    res.onSuccess { json ->
                        pendingExportJson = json
                        onSuppressNextAutoLock()
                        saveJsonLauncher.launch("eid_fund_all_backup.json")
                    }.onFailure {
                        viewModel.emitMessage(strings.exportFailed, isError = true)
                    }
                }
            },
            onRestoreBackup = {
                onSuppressNextAutoLock()
                openJsonRestoreLauncher.launch(arrayOf("application/json", "*/*"))
            },
            onExportCsv = {
                val eid = selectedEid
                if (eid == null) {
                    viewModel.emitMessage(strings.backupRequiresEid, isError = true)
                } else {
                    val slug = eid.name.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "eid" }
                    onSuppressNextAutoLock()
                    saveCsvLauncher.launch("${slug}_records.csv")
                }
            },
            onExportPdf = {
                val eid = selectedEid
                if (eid == null) {
                    viewModel.emitMessage(strings.backupRequiresEid, isError = true)
                } else {
                    val slug = eid.name.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "eid" }
                    onSuppressNextAutoLock()
                    savePdfLauncher.launch("${slug}_report.pdf")
                }
            },
            onSharePdfWhatsApp = triggerSharePdfWhatsApp,
            onDismiss = { showBackupSheet = false }
        )
    }

    pendingRestoreBackup?.let { backup ->
        RestoreConfirmDialog(
            backup = backup,
            strings = strings,
            onMerge = {
                pendingRestoreBackup = null
                viewModel.restoreBackup(
                    backup = backup,
                    replaceExisting = false,
                    successMsg = strings.restoreSuccess(backup.eids.size, backup.totalRecords),
                    errorPrefix = strings.errorPrefix
                )
            },
            onReplace = {
                pendingRestoreBackup = null
                viewModel.restoreBackup(
                    backup = backup,
                    replaceExisting = true,
                    successMsg = strings.restoreSuccess(backup.eids.size, backup.totalRecords),
                    errorPrefix = strings.errorPrefix
                )
            },
            onDismiss = { pendingRestoreBackup = null }
        )
    }
}
