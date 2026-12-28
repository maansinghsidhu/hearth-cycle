package com.northfield.hearthcycle.ui.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.hearthcycle.R
import com.northfield.hearthcycle.data.engine.readBoundedBytes
import com.northfield.hearthcycle.domain.model.AppTier
import com.northfield.hearthcycle.domain.model.HomeSystem
import com.northfield.hearthcycle.domain.model.MaintenanceTask
import com.northfield.hearthcycle.ui.viewmodel.HearthCycleUiState
import com.northfield.hearthcycle.ui.viewmodel.HearthCycleViewModel
import com.northfield.hearthcycle.ui.viewmodel.HearthTab

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun HearthCycleAppRoot(
    state: HearthCycleUiState,
    viewModel: HearthCycleViewModel,
    activity: Activity?,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showTaskEditor by rememberSaveable { mutableStateOf(false) }
    var editingTaskId by rememberSaveable { mutableStateOf<String?>(null) }

    var showSystemEditor by rememberSaveable { mutableStateOf(false) }
    var editingSystemId by rememberSaveable { mutableStateOf<String?>(null) }

    var showScannerSheet by rememberSaveable { mutableStateOf(false) }
    var showPaywallSheet by rememberSaveable { mutableStateOf(false) }
    var showSettingsSheet by rememberSaveable { mutableStateOf(false) }

    val importBackupLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val bytes = context.contentResolver.readBoundedBytes(uri)
                if (bytes != null) {
                    viewModel.importJsonBackup(bytes)
                }
            }
        }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val activeProperty = state.properties.firstOrNull { it.id == state.activePropertyId }

    Scaffold(
        modifier =
            Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            AlmanacTopBar(
                propertyName = activeProperty?.name ?: stringResource(R.string.app_name),
                isPro = state.effectiveTier == AppTier.PRO,
                onOpenPaywall = { showPaywallSheet = true },
                onOpenSettings = { showSettingsSheet = true },
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                NavigationBarItem(
                    selected = state.activeTab == HearthTab.ALMANAC,
                    onClick = { viewModel.selectTab(HearthTab.ALMANAC) },
                    icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_almanac), maxLines = 1) },
                    modifier = Modifier.testTag("tab_almanac"),
                )
                NavigationBarItem(
                    selected = state.activeTab == HearthTab.SYSTEMS,
                    onClick = { viewModel.selectTab(HearthTab.SYSTEMS) },
                    icon = { Icon(Icons.Rounded.Build, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_systems), maxLines = 1) },
                    modifier = Modifier.testTag("tab_systems"),
                )
                NavigationBarItem(
                    selected = state.activeTab == HearthTab.BINDER,
                    onClick = { viewModel.selectTab(HearthTab.BINDER) },
                    icon = { Icon(Icons.Rounded.FolderCopy, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_binder), maxLines = 1) },
                    modifier = Modifier.testTag("tab_binder"),
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                when (state.activeTab) {
                    HearthTab.ALMANAC ->
                        SeasonalAlmanacScreen(
                            state = state,
                            onSelectSeason = viewModel::selectSeason,
                            onSelectZone = viewModel::selectZone,
                            onCompleteTask = viewModel::completeTask,
                            onSnoozeTask = { id -> viewModel.snoozeTask(id, 7) },
                            onEditTask = { task ->
                                editingTaskId = task.id
                                showTaskEditor = true
                            },
                            onAddTask = {
                                editingTaskId = null
                                showTaskEditor = true
                            },
                        )
                    HearthTab.SYSTEMS ->
                        SystemsLifespanScreen(
                            state = state,
                            onLogService = { sys ->
                                viewModel.logSystemService(
                                    systemId = sys.id,
                                    title = "Routine Inspection & Service",
                                    costUsd = 0,
                                    notes = sys.consumableSpec,
                                )
                            },
                            onEditSystem = { sys ->
                                editingSystemId = sys.id
                                showSystemEditor = true
                            },
                            onAddSystem = {
                                editingSystemId = null
                                showSystemEditor = true
                            },
                            onOpenPaywall = { showPaywallSheet = true },
                        )
                    HearthTab.BINDER ->
                        ApplianceBinderScreen(
                            state = state,
                            onQueryChange = viewModel::updateBinderQuery,
                            onOpenScanner = { showScannerSheet = true },
                            onEditSystem = { sys ->
                                editingSystemId = sys.id
                                showSystemEditor = true
                            },
                            onExportCsv = viewModel::exportCsv,
                            onExportJson = viewModel::exportJsonBackup,
                            onImportJson = {
                                importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            onExportPdf = {
                                if (state.effectiveTier == AppTier.PRO) {
                                    viewModel.exportPdfDossier()
                                } else {
                                    showPaywallSheet = true
                                }
                            },
                        )
                }
            }
        }
    }

    if (showTaskEditor) {
        val editingTask: MaintenanceTask? = state.tasks.firstOrNull { it.id == editingTaskId }
        TaskEditorSheet(
            existing = editingTask,
            defaultSeason = state.selectedSeason,
            systems = state.systems,
            onSave = { title, zone, season, spec, months, systemId ->
                viewModel.saveTask(editingTask?.id, title, zone, season, spec, months, systemId)
                showTaskEditor = false
            },
            onDelete =
                editingTask?.let { task ->
                    {
                        viewModel.deleteTask(task.id)
                        showTaskEditor = false
                    }
                },
            onDismiss = { showTaskEditor = false },
        )
    }

    if (showSystemEditor) {
        val editingSystem: HomeSystem? = state.systems.firstOrNull { it.id == editingSystemId }
        SystemEditorSheet(
            existing = editingSystem,
            onSave = { name, zone, mfg, model, serial, spec, year, life, cost, warranty ->
                viewModel.saveSystem(
                    existingId = editingSystem?.id,
                    name = name,
                    zone = zone,
                    manufacturer = mfg,
                    modelNumber = model,
                    serialNumber = serial,
                    consumableSpec = spec,
                    installYear = year,
                    expectedLifespanYears = life,
                    replacementCostUsd = cost,
                    warrantyNote = warranty,
                )
                showSystemEditor = false
            },
            onDelete =
                editingSystem?.let { sys ->
                    {
                        viewModel.deleteSystem(sys.id)
                        showSystemEditor = false
                    }
                },
            onDismiss = { showSystemEditor = false },
        )
    }

    if (showScannerSheet) {
        NameplateScannerSheet(
            isPro = state.effectiveTier == AppTier.PRO,
            isScanning = state.isScanningPlate,
            scanResult = state.latestScanResult,
            onAnalyzeBitmap = { bmp, preset -> viewModel.analyzeNameplate(bmp, preset) },
            onSaveToBinder = viewModel::saveScannedPlateToBinder,
            onOpenPaywall = {
                showScannerSheet = false
                showPaywallSheet = true
            },
            onDismiss = {
                viewModel.clearLatestScan()
                showScannerSheet = false
            },
        )
    }

    if (showPaywallSheet) {
        ProPaywallSheet(
            isPro = state.effectiveTier == AppTier.PRO,
            billingState = state.billingState,
            onPurchase = { productId ->
                if (activity != null) {
                    viewModel.purchasePro(activity, productId)
                }
            },
            onRestore = viewModel::restorePurchases,
            onDismiss = { showPaywallSheet = false },
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            state = state,
            onSelectProperty = viewModel::selectProperty,
            onAddProperty = viewModel::addProperty,
            onToggleNotifications = viewModel::setNotificationsEnabled,
            onTestNotification = viewModel::triggerTestReminderNotification,
            onToggleDynamicColor = viewModel::setDynamicColorEnabled,
            onToggleDebugPro = viewModel::setDebugProPreview,
            onSignInGoogle = {
                if (activity != null) {
                    viewModel.signInWithGoogle(activity)
                }
            },
            onSignOut = viewModel::signOut,
            onSyncNow = viewModel::syncNow,
            onDismiss = { showSettingsSheet = false },
        )
    }
}

@Composable
private fun AlmanacTopBar(
    propertyName: String,
    isPro: Boolean,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = propertyName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("txt_active_property"),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            AssistChip(
                onClick = onOpenPaywall,
                label = {
                    Text(
                        text =
                            if (isPro) {
                                stringResource(R.string.action_pro_badge)
                            } else {
                                stringResource(R.string.action_upgrade)
                            },
                        maxLines = 1,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                    )
                },
                colors =
                    AssistChipDefaults.assistChipColors(
                        containerColor =
                            if (isPro) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                        labelColor =
                            if (isPro) {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                    ),
                modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_pro_badge"),
            )
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("btn_settings"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.action_settings),
                )
            }
        }
    }
}
