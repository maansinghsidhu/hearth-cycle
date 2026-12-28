package com.northfield.hearthcycle.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.northfield.hearthcycle.BuildConfig
import com.northfield.hearthcycle.R
import com.northfield.hearthcycle.domain.model.AppTier
import com.northfield.hearthcycle.ui.viewmodel.HearthCycleUiState
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    state: HearthCycleUiState,
    onSelectProperty: (String) -> Unit,
    onAddProperty: (String, String, Int) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onTestNotification: () -> Unit,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleDebugPro: (Boolean) -> Unit,
    onSignInGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var newPropertyName by rememberSaveable { mutableStateOf("") }
    var pendingTestNotif by rememberSaveable { mutableStateOf(false) }

    val notifPermLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                onToggleNotifications(true)
                if (pendingTestNotif) {
                    onTestNotification()
                }
            }
            pendingTestNotif = false
        }

    fun requestNotifPermissionIfNeeded(andTest: Boolean): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        val granted =
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        if (!granted) {
            pendingTestNotif = andTest
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        return granted
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier =
            Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .testTag("sheet_settings"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
            )

            PropertySelectorSection(
                state = state,
                newPropertyName = newPropertyName,
                onNewPropertyNameChange = { newPropertyName = it },
                onSelectProperty = onSelectProperty,
                onAddProperty = {
                    onAddProperty(newPropertyName, "Secondary Home", LocalDate.now().year)
                    newPropertyName = ""
                },
            )

            HorizontalDivider()

            SettingToggleRow(
                title = stringResource(R.string.settings_notifications_title),
                subtitle = stringResource(R.string.settings_notifications_desc),
                checked = state.preferences.notificationsEnabled,
                onCheckedChange = { enabled ->
                    if (!enabled || requestNotifPermissionIfNeeded(andTest = false)) {
                        onToggleNotifications(enabled)
                    }
                },
                tag = "switch_notifications",
            )

            OutlinedButton(
                onClick = {
                    if (requestNotifPermissionIfNeeded(andTest = true)) {
                        onTestNotification()
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("btn_test_notification"),
            ) {
                Text(stringResource(R.string.settings_test_notification))
            }

            SettingToggleRow(
                title = stringResource(R.string.settings_dynamic_color_title),
                subtitle = stringResource(R.string.settings_dynamic_color_desc),
                checked = state.preferences.dynamicColorEnabled,
                onCheckedChange = onToggleDynamicColor,
                tag = "switch_dynamic_color",
            )

            HorizontalDivider()

            CloudSyncSection(
                state = state,
                onSignInGoogle = onSignInGoogle,
                onSignOut = onSignOut,
                onSyncNow = onSyncNow,
            )

            HorizontalDivider()

            SettingToggleRow(
                title = stringResource(R.string.settings_pro_preview_title),
                subtitle = stringResource(R.string.settings_pro_preview_desc),
                checked = state.preferences.debugProPreview,
                onCheckedChange = onToggleDebugPro,
                tag = "switch_pro_preview",
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL)),
                            )
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.settings_privacy_policy))
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("btn_close_settings"),
                ) {
                    Text(stringResource(R.string.settings_close))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PropertySelectorSection(
    state: HearthCycleUiState,
    newPropertyName: String,
    onNewPropertyNameChange: (String) -> Unit,
    onSelectProperty: (String) -> Unit,
    onAddProperty: () -> Unit,
) {
    Text(
        text = stringResource(R.string.settings_property_section),
        style = MaterialTheme.typography.titleSmall,
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        state.properties.forEach { prop ->
            FilterChip(
                selected = prop.id == state.activePropertyId,
                onClick = { onSelectProperty(prop.id) },
                label = { Text(prop.name) },
            )
        }
    }

    if (state.effectiveTier == AppTier.PRO) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = newPropertyName,
                onValueChange = onNewPropertyNameChange,
                label = { Text(stringResource(R.string.settings_property_name_hint)) },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("input_new_property"),
            )
            Button(
                onClick = onAddProperty,
                enabled = newPropertyName.isNotBlank(),
                modifier = Modifier.heightIn(min = 48.dp).testTag("btn_add_property"),
            ) {
                Text(stringResource(R.string.settings_add_property))
            }
        }
    }
}

@Composable
private fun CloudSyncSection(
    state: HearthCycleUiState,
    onSignInGoogle: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
) {
    Text(
        text = stringResource(R.string.settings_cloud_section),
        style = MaterialTheme.typography.titleSmall,
    )
    Text(
        text = "Status: ${state.syncState.name} · ${state.preferences.signedInEmail ?: "Local-only"}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (state.preferences.signedInUid == null) {
            OutlinedButton(
                onClick = onSignInGoogle,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_google_sign_in"),
            ) {
                Text(stringResource(R.string.settings_sign_in_google))
            }
        } else {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.settings_sign_out))
            }
        }
        Button(
            onClick = onSyncNow,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("btn_sync_now"),
        ) {
            Text(stringResource(R.string.settings_sync_now))
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
        )
    }
}
