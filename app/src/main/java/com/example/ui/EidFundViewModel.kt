package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.AutoBackupManager
import com.example.data.EidFundRepository
import com.example.data.ExportManager
import com.example.data.NetworkMonitor
import com.example.domain.AccountingSummary
import com.example.domain.AppTab
import com.example.domain.BackupEidBundle
import com.example.domain.BackupRecordItem
import com.example.domain.BackupSettingsState
import com.example.domain.ContributionRecord
import com.example.domain.CurrencyMath
import com.example.domain.EidLedger
import com.example.domain.SortOption
import com.example.domain.SyncStatus
import com.example.domain.ValidatedBackup
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AppEvent {
    data class Message(val text: String, val isError: Boolean = false) : AppEvent
    data object RecordSaved : AppEvent
    data object AutoBackupCompleted : AppEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class EidFundViewModel(
    private val appContext: Context,
    private val repository: EidFundRepository,
    private val preferences: AppPreferences,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _activeTab = MutableStateFlow(AppTab.DASHBOARD)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _selectedEidId = MutableStateFlow<String?>(null)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.RECENT)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _editingRecord = MutableStateFlow<ContributionRecord?>(null)
    val editingRecord: StateFlow<ContributionRecord?> = _editingRecord.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()
    private val saveLock = AtomicBoolean(false)

    private val _isBackingUp = MutableStateFlow(false)
    val isBackingUp: StateFlow<Boolean> = _isBackingUp.asStateFlow()
    private val backupLock = AtomicBoolean(false)

    private val _dbErrorFlag = MutableStateFlow(false)
    private val _events = MutableSharedFlow<AppEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<AppEvent> = _events.asSharedFlow()

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    val backupSettings: StateFlow<BackupSettingsState> = preferences.backupSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), BackupSettingsState())

    val eidsState: StateFlow<UiState<List<EidLedger>>> =
        repository.observeEids()
            .map<List<EidLedger>, UiState<List<EidLedger>>> { list ->
                _dbErrorFlag.value = false
                UiState.Success(list)
            }
            .catch { error ->
                if (error is CancellationException) throw error
                _dbErrorFlag.value = true
                emit(UiState.Error(error.message ?: "Failed to load Eid ledgers"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val selectedEid: StateFlow<EidLedger?> = combine(eidsState, _selectedEidId) { state, selectedId ->
        val list = (state as? UiState.Success)?.data ?: return@combine null
        if (list.isEmpty()) return@combine null
        list.firstOrNull { it.id == selectedId } ?: list.first()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val recordsState: StateFlow<UiState<List<ContributionRecord>>> =
        selectedEid
            .map { it?.id }
            .flatMapLatest { eidId ->
                if (eidId.isNullOrBlank()) {
                    flowOf(UiState.Success(emptyList()))
                } else {
                    repository.observeRecords(eidId)
                        .map<List<ContributionRecord>, UiState<List<ContributionRecord>>> { list ->
                            _dbErrorFlag.value = false
                            UiState.Success(list)
                        }
                        .catch { error ->
                            if (error is CancellationException) throw error
                            _dbErrorFlag.value = true
                            emit(UiState.Error(error.message ?: "Failed to load records"))
                        }
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val filteredRecords: StateFlow<List<ContributionRecord>> =
        combine(recordsState, _searchQuery, _sortOption) { state, query, sort ->
            val all = (state as? UiState.Success)?.data ?: emptyList()
            val trimmed = query.trim().lowercase()
            val filtered = if (trimmed.isEmpty()) {
                all
            } else {
                all.filter { it.personName.lowercase().contains(trimmed) }
            }
            when (sort) {
                SortOption.RECENT -> filtered.sortedByDescending { it.createdAtMillis }
                SortOption.NAME_ASC -> filtered.sortedBy { it.personName.lowercase() }
                SortOption.AMOUNT_DESC -> filtered.sortedByDescending { it.computedTotalPaisa() }
                SortOption.AMOUNT_ASC -> filtered.sortedBy { it.computedTotalPaisa() }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val summary: StateFlow<AccountingSummary> = recordsState
        .map { state ->
            val all = (state as? UiState.Success)?.data ?: emptyList()
            CurrencyMath.calculateSummary(all)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AccountingSummary())

    val dbStatus: StateFlow<SyncStatus> = combine(
        _isSaving,
        _isBackingUp,
        _dbErrorFlag,
        networkMonitor.isOnline,
        backupSettings
    ) { saving, backingUp, error, online, settings ->
        when {
            error -> SyncStatus.ERROR
            saving || backingUp -> SyncStatus.SAVING
            !online -> SyncStatus.OFFLINE_LOCAL
            settings.pendingAutoBackup -> SyncStatus.BACKUP_PENDING
            else -> SyncStatus.SAVED_LOCALLY
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SyncStatus.SAVED_LOCALLY)

    init {
        viewModelScope.launch {
            preferences.lastSelectedEidIdFlow.collect { savedId ->
                if (_selectedEidId.value == null && !savedId.isNullOrBlank()) {
                    _selectedEidId.value = savedId
                }
            }
        }

        // Automatically run queued backup whenever internet connectivity returns.
        viewModelScope.launch {
            combine(networkMonitor.isOnline, preferences.backupSettingsFlow) { online, settings ->
                Triple(online, settings.autoBackupEnabled, settings.pendingAutoBackup)
            }
                .distinctUntilChanged()
                .collect { (online, autoEnabled, pending) ->
                    if (online && autoEnabled && pending) {
                        executeBackupInternal(
                            emitAutoEvent = true,
                            linkedFolderUri = backupSettings.value.linkedFolderUri,
                            triggerSystemCloud = true
                        )
                    }
                }
        }
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun selectEid(eidId: String) {
        _selectedEidId.value = eidId
        _editingRecord.value = null
        _searchQuery.value = ""
        viewModelScope.launch {
            preferences.setLastSelectedEidId(eidId)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun startEditRecord(record: ContributionRecord) {
        _editingRecord.value = record
        _activeTab.value = AppTab.ENTRY
    }

    fun cancelEditRecord() {
        _editingRecord.value = null
    }

    fun hasDuplicateNameInCurrentEid(name: String, excludeRecordId: String? = null): Boolean {
        val target = name.trim().lowercase()
        if (target.isEmpty()) return false
        val records = (recordsState.value as? UiState.Success)?.data ?: return false
        return records.any { it.id != excludeRecordId && it.personName.trim().lowercase() == target }
    }

    fun setAutoBackupEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setAutoBackupEnabled(enabled)
            if (enabled && networkMonitor.isOnline.value && backupSettings.value.pendingAutoBackup) {
                executeBackupInternal(
                    emitAutoEvent = true,
                    linkedFolderUri = backupSettings.value.linkedFolderUri,
                    triggerSystemCloud = true
                )
            }
        }
    }

    fun setLinkedBackupFolder(uri: String?, successToast: String? = null) {
        viewModelScope.launch {
            preferences.setLinkedBackupFolderUri(uri)
            if (!uri.isNullOrBlank()) {
                if (!successToast.isNullOrBlank()) {
                    _events.tryEmit(AppEvent.Message(successToast))
                }
                executeBackupInternal(
                    emitAutoEvent = false,
                    linkedFolderUri = uri,
                    triggerSystemCloud = networkMonitor.isOnline.value
                )
            }
        }
    }

    fun runManualBackupNow(
        successMsg: String,
        offlineMsg: String,
        errorPrefix: String
    ) {
        viewModelScope.launch {
            val online = networkMonitor.isOnline.value
            val result = executeBackupInternal(
                emitAutoEvent = false,
                linkedFolderUri = backupSettings.value.linkedFolderUri,
                triggerSystemCloud = online
            )
            result.onSuccess {
                _events.tryEmit(AppEvent.Message(if (online) successMsg else offlineMsg))
            }.onFailure { err ->
                _events.tryEmit(AppEvent.Message("$errorPrefix: ${err.localizedMessage ?: "Backup failed"}", true))
            }
        }
    }

    fun loadLocalSnapshotForRestore(
        emptyMsg: String,
        onLoaded: (ValidatedBackup) -> Unit
    ) {
        viewModelScope.launch {
            val result = AutoBackupManager.readLocalSnapshot(appContext)
                .mapCatching { raw -> ExportManager.parseAndValidateBackup(raw).getOrThrow() }
            result.onSuccess(onLoaded)
                .onFailure { _events.tryEmit(AppEvent.Message(emptyMsg, true)) }
        }
    }

    private fun scheduleSnapshotAfterMutation() {
        viewModelScope.launch {
            val settings = backupSettings.value
            val online = networkMonitor.isOnline.value
            if (online && settings.autoBackupEnabled) {
                executeBackupInternal(
                    emitAutoEvent = false,
                    linkedFolderUri = settings.linkedFolderUri,
                    triggerSystemCloud = true
                )
            } else {
                // Save verified local JSON snapshot right away and queue cloud/folder backup for when online.
                repository.fetchAllEidBundles().onSuccess { bundles ->
                    val json = ExportManager.buildBackupJson(bundles)
                    AutoBackupManager.saveLocalSnapshot(appContext, json)
                }
                preferences.markBackupPending()
            }
        }
    }

    private suspend fun executeBackupInternal(
        emitAutoEvent: Boolean,
        linkedFolderUri: String?,
        triggerSystemCloud: Boolean
    ): Result<Unit> {
        if (!backupLock.compareAndSet(false, true)) return Result.success(Unit)
        _isBackingUp.value = true
        return try {
            val bundles = repository.fetchAllEidBundles().getOrThrow()
            val totalRecords = bundles.sumOf { it.records.size }
            val json = ExportManager.buildBackupJson(bundles)
            val res = AutoBackupManager.performBackup(
                context = appContext,
                json = json,
                totalRecords = totalRecords,
                linkedFolderUri = linkedFolderUri,
                triggerSystemCloudBackup = triggerSystemCloud
            ).getOrThrow()
            if (triggerSystemCloud) {
                preferences.recordBackupCompleted(res.timestampMillis, res.totalRecords)
                if (emitAutoEvent) {
                    _events.tryEmit(AppEvent.AutoBackupCompleted)
                }
            } else {
                preferences.markBackupPending()
            }
            Result.success(Unit)
        } catch (err: Exception) {
            if (err is CancellationException) throw err
            Result.failure(err)
        } finally {
            _isBackingUp.value = false
            backupLock.set(false)
        }
    }

    fun createEid(name: String, successMsg: String, errorPrefix: String) {
        if (!saveLock.compareAndSet(false, true)) return
        _isSaving.value = true
        viewModelScope.launch {
            try {
                repository.createEid(name)
                    .onSuccess { newId ->
                        _selectedEidId.value = newId
                        preferences.setLastSelectedEidId(newId)
                        _events.tryEmit(AppEvent.Message(successMsg))
                        scheduleSnapshotAfterMutation()
                    }
                    .onFailure { err ->
                        _events.tryEmit(AppEvent.Message("$errorPrefix: ${err.localizedMessage ?: "Failed"}", true))
                    }
            } finally {
                _isSaving.value = false
                saveLock.set(false)
            }
        }
    }

    fun renameEid(eidId: String, newName: String, successMsg: String, errorPrefix: String) {
        if (!saveLock.compareAndSet(false, true)) return
        _isSaving.value = true
        viewModelScope.launch {
            try {
                repository.renameEid(eidId, newName)
                    .onSuccess {
                        _events.tryEmit(AppEvent.Message(successMsg))
                        scheduleSnapshotAfterMutation()
                    }
                    .onFailure { err ->
                        _events.tryEmit(AppEvent.Message("$errorPrefix: ${err.localizedMessage ?: "Failed"}", true))
                    }
            } finally {
                _isSaving.value = false
                saveLock.set(false)
            }
        }
    }

    fun deleteEid(eidId: String, successMsg: String, errorPrefix: String) {
        if (!saveLock.compareAndSet(false, true)) return
        _isSaving.value = true
        viewModelScope.launch {
            try {
                repository.deleteEidAndRecords(eidId)
                    .onSuccess {
                        if (_selectedEidId.value == eidId) {
                            _selectedEidId.value = null
                            preferences.setLastSelectedEidId(null)
                        }
                        _editingRecord.value = null
                        _events.tryEmit(AppEvent.Message(successMsg))
                        scheduleSnapshotAfterMutation()
                    }
                    .onFailure { err ->
                        _events.tryEmit(AppEvent.Message("$errorPrefix: ${err.localizedMessage ?: "Failed"}", true))
                    }
            } finally {
                _isSaving.value = false
                saveLock.set(false)
            }
        }
    }

    fun saveOrUpdateRecord(
        personName: String,
        masjidPaisa: Long,
        qariPaisa: Long,
        sufiRafiqPaisa: Long,
        niamatPaisa: Long,
        savedMsg: String,
        updatedMsg: String,
        errorPrefix: String
    ) {
        val eid = selectedEid.value ?: run {
            _events.tryEmit(AppEvent.Message(errorPrefix, true))
            return
        }
        if (!saveLock.compareAndSet(false, true)) return
        _isSaving.value = true
        val existing = _editingRecord.value
        viewModelScope.launch {
            try {
                val res = if (existing == null) {
                    repository.addRecord(
                        eidId = eid.id,
                        rawPersonName = personName,
                        masjidPaisa = masjidPaisa,
                        qariPaisa = qariPaisa,
                        sufiRafiqPaisa = sufiRafiqPaisa,
                        niamatPaisa = niamatPaisa
                    ).map { Unit }
                } else {
                    repository.updateRecord(
                        eidId = eid.id,
                        recordId = existing.id,
                        rawPersonName = personName,
                        masjidPaisa = masjidPaisa,
                        qariPaisa = qariPaisa,
                        sufiRafiqPaisa = sufiRafiqPaisa,
                        niamatPaisa = niamatPaisa
                    )
                }
                res.onSuccess {
                    _editingRecord.value = null
                    _events.tryEmit(AppEvent.RecordSaved)
                    _events.tryEmit(AppEvent.Message(if (existing == null) savedMsg else updatedMsg))
                    scheduleSnapshotAfterMutation()
                }.onFailure { err ->
                    _events.tryEmit(AppEvent.Message("$errorPrefix: ${err.localizedMessage ?: "Failed"}", true))
                }
            } finally {
                _isSaving.value = false
                saveLock.set(false)
            }
        }
    }

    fun deleteRecord(record: ContributionRecord, deletedMsg: String, errorPrefix: String) {
        val eidId = selectedEid.value?.id ?: record.eidId
        if (!saveLock.compareAndSet(false, true)) return
        _isSaving.value = true
        viewModelScope.launch {
            try {
                repository.deleteRecord(eidId, record.id)
                    .onSuccess {
                        if (_editingRecord.value?.id == record.id) {
                            _editingRecord.value = null
                        }
                        _events.tryEmit(AppEvent.Message(deletedMsg))
                        scheduleSnapshotAfterMutation()
                    }
                    .onFailure { err ->
                        _events.tryEmit(AppEvent.Message("$errorPrefix: ${err.localizedMessage ?: "Failed"}", true))
                    }
            } finally {
                _isSaving.value = false
                saveLock.set(false)
            }
        }
    }

    fun buildCurrentEidBackupJson(onResult: (Result<String>) -> Unit) {
        val eid = selectedEid.value ?: run {
            onResult(Result.failure(IllegalStateException("No Eid selected")))
            return
        }
        val records = (recordsState.value as? UiState.Success)?.data ?: emptyList()
        val bundle = BackupEidBundle(
            name = eid.name,
            records = records.map { rec ->
                BackupRecordItem(
                    personName = rec.personName,
                    masjidPaisa = rec.masjidPaisa,
                    qariPaisa = rec.qariPaisa,
                    sufiRafiqPaisa = rec.sufiRafiqPaisa,
                    niamatPaisa = rec.niamatPaisa,
                    totalPaisa = rec.computedTotalPaisa()
                )
            }
        )
        onResult(Result.success(ExportManager.buildBackupJson(listOf(bundle))))
    }

    fun buildAllEidsBackupJson(onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val res = repository.fetchAllEidBundles()
            onResult(res.map { ExportManager.buildBackupJson(it) })
        }
    }

    fun restoreBackup(
        backup: ValidatedBackup,
        replaceExisting: Boolean,
        successMsg: String,
        errorPrefix: String
    ) {
        if (!saveLock.compareAndSet(false, true)) return
        _isSaving.value = true
        viewModelScope.launch {
            try {
                repository.restoreBackup(backup, replaceExisting)
                    .onSuccess { firstEidId ->
                        if (!firstEidId.isNullOrBlank()) {
                            _selectedEidId.value = firstEidId
                            preferences.setLastSelectedEidId(firstEidId)
                        }
                        _editingRecord.value = null
                        _events.tryEmit(AppEvent.Message(successMsg))
                        scheduleSnapshotAfterMutation()
                    }
                    .onFailure { err ->
                        _events.tryEmit(AppEvent.Message("$errorPrefix: ${err.localizedMessage ?: "Restore failed"}", true))
                    }
            } finally {
                _isSaving.value = false
                saveLock.set(false)
            }
        }
    }

    fun emitMessage(text: String, isError: Boolean = false) {
        _events.tryEmit(AppEvent.Message(text, isError))
    }
}
