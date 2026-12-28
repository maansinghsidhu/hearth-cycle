package com.northfield.hearthcycle.ui.viewmodel

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.hearthcycle.data.ai.NameplateScannerRepository
import com.northfield.hearthcycle.data.billing.BillingRepository
import com.northfield.hearthcycle.data.billing.BillingUiState
import com.northfield.hearthcycle.data.local.PreferencesRepository
import com.northfield.hearthcycle.data.local.SeedCatalog
import com.northfield.hearthcycle.data.local.UserPreferences
import com.northfield.hearthcycle.data.repository.HomeRepository
import com.northfield.hearthcycle.data.sync.CloudSyncRepository
import com.northfield.hearthcycle.domain.engine.LifecycleScheduler
import com.northfield.hearthcycle.domain.model.AppTier
import com.northfield.hearthcycle.domain.model.CapExForecastItem
import com.northfield.hearthcycle.domain.model.HomeSystem
import com.northfield.hearthcycle.domain.model.MaintenanceTask
import com.northfield.hearthcycle.domain.model.NameplateScanResult
import com.northfield.hearthcycle.domain.model.PropertyProfile
import com.northfield.hearthcycle.domain.model.Season
import com.northfield.hearthcycle.domain.model.ServiceEvent
import com.northfield.hearthcycle.domain.model.SyncState
import com.northfield.hearthcycle.domain.model.SystemZone
import com.northfield.hearthcycle.notifications.MaintenanceNotifier
import com.northfield.hearthcycle.widget.HearthCycleWidget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class HearthTab {
    ALMANAC,
    SYSTEMS,
    BINDER,
}

enum class ExportFormat {
    CSV,
    JSON,
    PDF,
}

enum class CloudAction {
    SIGN_IN,
    SIGN_OUT,
    SYNC,
}

data class HearthCycleUiState(
    val isLoading: Boolean = true,
    val activeTab: HearthTab = HearthTab.ALMANAC,
    val selectedSeason: Season = LifecycleScheduler.seasonForMonth(LocalDate.now().monthValue),
    val selectedZone: SystemZone? = null,
    val binderQuery: String = "",
    val properties: List<PropertyProfile> = emptyList(),
    val activePropertyId: String = SeedCatalog.DEFAULT_PROPERTY_ID,
    val systems: List<HomeSystem> = emptyList(),
    val allSystems: List<HomeSystem> = emptyList(),
    val tasks: List<MaintenanceTask> = emptyList(),
    val serviceEvents: List<ServiceEvent> = emptyList(),
    val capExTimeline: List<CapExForecastItem> = emptyList(),
    val billingState: BillingUiState = BillingUiState(),
    val preferences: UserPreferences = UserPreferences(),
    val effectiveTier: AppTier = AppTier.FREE,
    val syncState: SyncState = SyncState.OFFLINE_LOCAL,
    val isScanningPlate: Boolean = false,
    val latestScanResult: NameplateScanResult? = null,
    val pendingShareUri: Uri? = null,
    val pendingShareMime: String? = null,
    val statusMessage: String? = null,
)

private data class LocalNavState(
    val isLoading: Boolean = true,
    val activeTab: HearthTab = HearthTab.ALMANAC,
    val selectedSeason: Season = LifecycleScheduler.seasonForMonth(LocalDate.now().monthValue),
    val selectedZone: SystemZone? = null,
    val binderQuery: String = "",
    val syncState: SyncState = SyncState.OFFLINE_LOCAL,
    val isScanningPlate: Boolean = false,
    val latestScanResult: NameplateScanResult? = null,
    val pendingShareUri: Uri? = null,
    val pendingShareMime: String? = null,
    val statusMessage: String? = null,
)

class HearthCycleViewModel
    @JvmOverloads
    constructor(
        application: Application,
        private val homeRepository: HomeRepository = HomeRepository(application),
        private val preferencesRepository: PreferencesRepository = PreferencesRepository(application),
        private val billingRepository: BillingRepository = BillingRepository(application),
        private val scannerRepository: NameplateScannerRepository = NameplateScannerRepository(application),
        private val cloudSyncRepository: CloudSyncRepository = CloudSyncRepository(application),
    ) : AndroidViewModel(application) {
        private val navState =
            MutableStateFlow(
                LocalNavState(syncState = cloudSyncRepository.initialSyncState()),
            )

        val uiState: StateFlow<HearthCycleUiState> =
            combine(
                navState,
                preferencesRepository.preferencesFlow,
                homeRepository.observeProperties(),
                homeRepository.observeAllSystems(),
                homeRepository.observeAllTasks(),
                billingRepository.state,
            ) { values ->
                val nav = values[0] as LocalNavState
                val prefs = values[1] as UserPreferences
                @Suppress("UNCHECKED_CAST")
                val properties = values[2] as List<PropertyProfile>
                @Suppress("UNCHECKED_CAST")
                val allSystems = values[3] as List<HomeSystem>
                @Suppress("UNCHECKED_CAST")
                val allTasks = values[4] as List<MaintenanceTask>
                val billing = values[5] as BillingUiState

                val resolvedPropertyId =
                    properties.firstOrNull { it.id == prefs.activePropertyId }?.id
                        ?: properties.firstOrNull()?.id
                        ?: SeedCatalog.DEFAULT_PROPERTY_ID

                val propSystems = allSystems.filter { it.propertyId == resolvedPropertyId }
                val propTasks = allTasks.filter { it.propertyId == resolvedPropertyId }
                val tier =
                    BillingRepository.resolveEffectiveTier(
                        hasPlayProEntitlement = billing.hasPlayProEntitlement,
                        debugProPreview = prefs.debugProPreview,
                    )
                val capExSource = if (tier == AppTier.PRO) allSystems else propSystems

                HearthCycleUiState(
                    isLoading = nav.isLoading,
                    activeTab = nav.activeTab,
                    selectedSeason = nav.selectedSeason,
                    selectedZone = nav.selectedZone,
                    binderQuery = nav.binderQuery,
                    properties = properties,
                    activePropertyId = resolvedPropertyId,
                    systems = propSystems,
                    allSystems = allSystems,
                    tasks = propTasks,
                    capExTimeline = LifecycleScheduler.buildCapExTimeline(capExSource),
                    billingState = billing,
                    preferences = prefs,
                    effectiveTier = tier,
                    syncState = nav.syncState,
                    isScanningPlate = nav.isScanningPlate,
                    latestScanResult = nav.latestScanResult,
                    pendingShareUri = nav.pendingShareUri,
                    pendingShareMime = nav.pendingShareMime,
                    statusMessage = nav.statusMessage,
                )
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = HearthCycleUiState(),
            )

        init {
            viewModelScope.launch {
                homeRepository.ensureSeeded()
                HearthCycleWidget.refreshAll(getApplication())
                navState.update { it.copy(isLoading = false) }
            }
            billingRepository.connectAndRefresh()
        }

        fun onResume() {
            billingRepository.reconcileOnResume()
        }

        fun selectTab(tab: HearthTab) {
            navState.update { it.copy(activeTab = tab) }
        }

        fun selectSeason(season: Season) {
            navState.update { it.copy(selectedSeason = season) }
        }

        fun selectZone(zone: SystemZone?) {
            navState.update { it.copy(selectedZone = zone) }
        }

        fun updateBinderQuery(query: String) {
            navState.update { it.copy(binderQuery = query) }
        }

        fun clearTransient(
            status: Boolean = false,
            share: Boolean = false,
            scan: Boolean = false,
        ) {
            navState.update { cur ->
                cur.copy(
                    statusMessage = if (status) null else cur.statusMessage,
                    pendingShareUri = if (share) null else cur.pendingShareUri,
                    pendingShareMime = if (share) null else cur.pendingShareMime,
                    latestScanResult = if (scan) null else cur.latestScanResult,
                )
            }
        }

        fun completeTask(taskId: String) {
            viewModelScope.launch {
                val updated = homeRepository.completeTask(taskId)
                if (updated != null) {
                    HearthCycleWidget.refreshAll(getApplication())
                    navState.update { it.copy(statusMessage = "Completed: ${updated.title}") }
                }
            }
        }

        fun snoozeTask(
            taskId: String,
            days: Int = 7,
        ) {
            viewModelScope.launch {
                val updated = homeRepository.snoozeTask(taskId, days)
                if (updated != null) {
                    HearthCycleWidget.refreshAll(getApplication())
                    navState.update { it.copy(statusMessage = "Snoozed 7d: ${updated.title}") }
                }
            }
        }

        fun saveTask(
            existingId: String?,
            title: String,
            zone: SystemZone,
            season: Season,
            consumableSpec: String,
            intervalMonths: Int,
            systemId: String? = null,
        ) {
            if (title.isBlank()) return
            viewModelScope.launch {
                val propId = uiState.value.activePropertyId
                val safeMonths = intervalMonths.coerceIn(1, 120)
                val today = LocalDate.now()
                val task =
                    MaintenanceTask(
                        id = existingId ?: "task-${System.currentTimeMillis()}",
                        propertyId = propId,
                        systemId = systemId,
                        title = title.trim(),
                        zone = zone,
                        season = season,
                        consumableSpec = consumableSpec.trim(),
                        intervalMonths = safeMonths,
                        nextDueEpochDay = today.plusMonths(safeMonths.toLong()).toEpochDay(),
                        lastCompletedEpochDay = null,
                        completedCount = 0,
                        reminderEnabled = true,
                    )
                homeRepository.upsertTask(task)
                HearthCycleWidget.refreshAll(getApplication())
                navState.update { it.copy(selectedSeason = season, statusMessage = "Saved ${task.title}") }
            }
        }

        fun deleteRecord(
            isTask: Boolean,
            id: String,
        ) {
            viewModelScope.launch {
                if (isTask) {
                    homeRepository.deleteTask(id)
                    HearthCycleWidget.refreshAll(getApplication())
                } else {
                    homeRepository.deleteSystem(id)
                }
            }
        }

        fun saveSystem(
            existingId: String?,
            name: String,
            zone: SystemZone,
            manufacturer: String,
            modelNumber: String,
            serialNumber: String,
            consumableSpec: String,
            installYear: Int,
            expectedLifespanYears: Int,
            replacementCostUsd: Int,
            warrantyNote: String = "",
            notes: String = "",
        ) {
            if (name.isBlank()) return
            viewModelScope.launch {
                val propId = uiState.value.activePropertyId
                val system =
                    HomeSystem(
                        id = existingId ?: "sys-${System.currentTimeMillis()}",
                        propertyId = propId,
                        name = name.trim(),
                        zone = zone,
                        manufacturer = manufacturer.trim(),
                        modelNumber = modelNumber.trim(),
                        serialNumber = serialNumber.trim(),
                        consumableSpec = consumableSpec.trim(),
                        installYear = installYear.coerceIn(1950, LocalDate.now().year + 1),
                        expectedLifespanYears = expectedLifespanYears.coerceIn(1, 80),
                        replacementCostUsd = replacementCostUsd.coerceAtLeast(0),
                        warrantyNote = warrantyNote.trim(),
                        lastServicedEpochDay = LocalDate.now().toEpochDay(),
                        notes = notes.trim(),
                    )
                homeRepository.upsertSystem(system)
                navState.update { it.copy(statusMessage = "Saved ${system.name}") }
            }
        }

        fun logSystemService(
            systemId: String,
            title: String,
            costUsd: Int,
            notes: String,
        ) {
            viewModelScope.launch {
                val updated = homeRepository.logSystemService(systemId, title, costUsd, notes)
                if (updated != null) {
                    navState.update { it.copy(statusMessage = "Logged service for ${updated.name}") }
                }
            }
        }

        fun addProperty(
            name: String,
            addressLabel: String,
            yearBuilt: Int,
        ) {
            if (name.isBlank()) return
            viewModelScope.launch {
                val prop =
                    PropertyProfile(
                        id = "prop-${System.currentTimeMillis()}",
                        name = name.trim(),
                        addressLabel = addressLabel.trim().ifBlank { "Residence" },
                        yearBuilt = yearBuilt.coerceIn(1800, LocalDate.now().year + 1),
                        createdEpochDay = LocalDate.now().toEpochDay(),
                    )
                homeRepository.upsertProperty(prop)
                preferencesRepository.setActivePropertyId(prop.id)
                navState.update { it.copy(statusMessage = "Switched to ${prop.name}") }
            }
        }

        fun selectProperty(propertyId: String) {
            viewModelScope.launch {
                preferencesRepository.setActivePropertyId(propertyId)
            }
        }

        fun analyzeNameplate(
            bitmap: Bitmap?,
            samplePreset: String = "FURNACE",
        ) {
            viewModelScope.launch {
                navState.update { it.copy(isScanningPlate = true) }
                val result = scannerRepository.analyzePlateBitmap(bitmap, samplePreset)
                navState.update {
                    it.copy(
                        isScanningPlate = false,
                        latestScanResult = result,
                        statusMessage = result.confidenceNote,
                    )
                }
            }
        }

        fun saveScannedPlateToBinder(scan: NameplateScanResult) {
            val currentYear = LocalDate.now().year
            saveSystem(
                existingId = null,
                name = scan.equipmentType,
                zone = scan.zone,
                manufacturer = scan.manufacturer,
                modelNumber = scan.modelNumber,
                serialNumber = scan.serialNumber,
                consumableSpec = scan.consumableSpec,
                installYear = scan.manufactureYear ?: currentYear,
                expectedLifespanYears =
                    when (scan.zone) {
                        SystemZone.HVAC -> 16
                        SystemZone.PLUMBING -> 12
                        SystemZone.EXTERIOR -> 25
                        SystemZone.SAFETY -> 12
                    },
                replacementCostUsd =
                    when (scan.zone) {
                        SystemZone.HVAC -> 5800
                        SystemZone.PLUMBING -> 2100
                        SystemZone.EXTERIOR -> 12000
                        SystemZone.SAFETY -> 1400
                    },
                warrantyNote = scan.confidenceNote,
            )
            navState.update { it.copy(latestScanResult = null, activeTab = HearthTab.BINDER) }
        }

        fun exportData(format: ExportFormat) {
            viewModelScope.launch {
                when (format) {
                    ExportFormat.CSV -> {
                        val uri = homeRepository.exportCsvToShareUri(uiState.value.activePropertyId)
                        navState.update {
                            it.copy(
                                pendingShareUri = uri,
                                pendingShareMime = "text/csv",
                                statusMessage = "CSV binder export ready",
                            )
                        }
                    }
                    ExportFormat.JSON -> {
                        val uri = homeRepository.exportJsonBackupToShareUri()
                        navState.update {
                            it.copy(
                                pendingShareUri = uri,
                                pendingShareMime = "application/json",
                                statusMessage = "JSON backup ready",
                            )
                        }
                    }
                    ExportFormat.PDF -> {
                        if (uiState.value.effectiveTier != AppTier.PRO) {
                            navState.update { it.copy(statusMessage = "PDF Dossier requires HearthCycle Pro") }
                        } else {
                            val uri = homeRepository.exportPdfDossierToShareUri(uiState.value.activePropertyId)
                            navState.update {
                                it.copy(
                                    pendingShareUri = uri,
                                    pendingShareMime = "application/pdf",
                                    statusMessage = "Home Service PDF Dossier ready",
                                )
                            }
                        }
                    }
                }
            }
        }

        fun importJsonBackup(bytes: ByteArray) {
            viewModelScope.launch {
                homeRepository.importJsonBackup(bytes).fold(
                    onSuccess = { (sysCount, taskCount) ->
                        HearthCycleWidget.refreshAll(getApplication())
                        navState.update {
                            it.copy(statusMessage = "Restored $sysCount systems & $taskCount tasks")
                        }
                    },
                    onFailure = { err ->
                        navState.update {
                            it.copy(statusMessage = err.message ?: "Backup import failed")
                        }
                    },
                )
            }
        }

        fun updateToggle(
            notifications: Boolean? = null,
            dynamicColor: Boolean? = null,
            debugProPreview: Boolean? = null,
        ) {
            viewModelScope.launch {
                notifications?.let { preferencesRepository.setNotificationsEnabled(it) }
                dynamicColor?.let { preferencesRepository.setDynamicColorEnabled(it) }
                debugProPreview?.let { preferencesRepository.setDebugProPreview(it) }
            }
        }

        fun triggerTestReminderNotification() {
            val task = uiState.value.tasks.firstOrNull() ?: return
            val posted = MaintenanceNotifier.postTaskReminder(getApplication(), task)
            navState.update {
                it.copy(
                    statusMessage =
                        if (posted) {
                            "Posted reminder with Mark Done & Snooze 7d"
                        } else {
                            "Enable notification permission to display reminders"
                        },
                )
            }
        }

        fun purchasePro(
            activity: Activity,
            productId: String,
        ) {
            billingRepository.launchPurchase(activity, productId)
        }

        fun restorePurchases() {
            billingRepository.restorePurchases()
        }

        fun performCloudAction(
            action: CloudAction,
            activity: Activity? = null,
        ) {
            viewModelScope.launch {
                when (action) {
                    CloudAction.SIGN_IN -> {
                        val hostActivity = activity ?: return@launch
                        navState.update { it.copy(syncState = SyncState.SYNCING) }
                        cloudSyncRepository.signInWithGoogle(hostActivity).fold(
                            onSuccess = { acct ->
                                preferencesRepository.setCloudAccount(acct.uid, acct.email)
                                navState.update {
                                    it.copy(
                                        syncState = SyncState.SYNCED,
                                        statusMessage = "Signed in as ${acct.email ?: acct.uid}",
                                    )
                                }
                            },
                            onFailure = { err ->
                                navState.update {
                                    it.copy(
                                        syncState = cloudSyncRepository.initialSyncState(),
                                        statusMessage = err.message ?: "Google sign-in unavailable",
                                    )
                                }
                            },
                        )
                    }
                    CloudAction.SIGN_OUT -> {
                        cloudSyncRepository.signOut()
                        preferencesRepository.setCloudAccount(null, null)
                        navState.update {
                            it.copy(
                                syncState = cloudSyncRepository.initialSyncState(),
                                statusMessage = "Signed out of cloud sync",
                            )
                        }
                    }
                    CloudAction.SYNC -> {
                        navState.update { it.copy(syncState = SyncState.SYNCING) }
                        val bundle = homeRepository.buildBackupBundle()
                        cloudSyncRepository.syncBundle(bundle, uiState.value.latestScanResult).fold(
                            onSuccess = { ts ->
                                preferencesRepository.setLastSyncEpochMs(ts)
                                navState.update {
                                    it.copy(
                                        syncState = SyncState.SYNCED,
                                        statusMessage = "Synced ${bundle.systems.size} systems to household cloud",
                                    )
                                }
                            },
                            onFailure = { err ->
                                navState.update {
                                    it.copy(
                                        syncState = SyncState.ERROR,
                                        statusMessage = err.message ?: "Cloud sync unavailable offline",
                                    )
                                }
                            },
                        )
                    }
                }
            }
        }
    }
