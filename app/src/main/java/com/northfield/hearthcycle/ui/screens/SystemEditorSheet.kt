package com.northfield.hearthcycle.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.hearthcycle.R
import com.northfield.hearthcycle.domain.model.HomeSystem
import com.northfield.hearthcycle.domain.model.SystemZone
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun SystemEditorSheet(
    existing: HomeSystem?,
    onSave: (
        name: String,
        zone: SystemZone,
        manufacturer: String,
        modelNumber: String,
        serialNumber: String,
        consumableSpec: String,
        installYear: Int,
        expectedLifespanYears: Int,
        replacementCostUsd: Int,
        warrantyNote: String,
    ) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val defaultYear = LocalDate.now().year
    var name by rememberSaveable(existing?.id) { mutableStateOf(existing?.name.orEmpty()) }
    var manufacturer by rememberSaveable(existing?.id) { mutableStateOf(existing?.manufacturer.orEmpty()) }
    var model by rememberSaveable(existing?.id) { mutableStateOf(existing?.modelNumber.orEmpty()) }
    var serial by rememberSaveable(existing?.id) { mutableStateOf(existing?.serialNumber.orEmpty()) }
    var spec by rememberSaveable(existing?.id) { mutableStateOf(existing?.consumableSpec.orEmpty()) }
    var installYearStr by rememberSaveable(existing?.id) {
        mutableStateOf((existing?.installYear ?: defaultYear).toString())
    }
    var lifespanStr by rememberSaveable(existing?.id) {
        mutableStateOf((existing?.expectedLifespanYears ?: 15).toString())
    }
    var costStr by rememberSaveable(existing?.id) {
        mutableStateOf((existing?.replacementCostUsd ?: 2500).toString())
    }
    var zoneName by rememberSaveable(existing?.id) {
        mutableStateOf((existing?.zone ?: SystemZone.HVAC).name)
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
                    .testTag("sheet_system_editor"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.editor_new_system),
                style = MaterialTheme.typography.titleLarge,
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.editor_system_name)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_system_name"),
            )
            OutlinedTextField(
                value = manufacturer,
                onValueChange = { manufacturer = it },
                label = { Text(stringResource(R.string.editor_system_make)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_system_make"),
            )
            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                label = { Text(stringResource(R.string.editor_system_model)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_system_model"),
            )
            OutlinedTextField(
                value = serial,
                onValueChange = { serial = it },
                label = { Text(stringResource(R.string.editor_system_serial)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_system_serial"),
            )
            OutlinedTextField(
                value = spec,
                onValueChange = { spec = it },
                label = { Text(stringResource(R.string.editor_task_spec)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("input_system_spec"),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = installYearStr,
                    onValueChange = { installYearStr = it.filter(Char::isDigit).take(4) },
                    label = { Text(stringResource(R.string.editor_system_install_year)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = lifespanStr,
                    onValueChange = { lifespanStr = it.filter(Char::isDigit).take(2) },
                    label = { Text(stringResource(R.string.editor_system_lifespan)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }

            OutlinedTextField(
                value = costStr,
                onValueChange = { costStr = it.filter(Char::isDigit).take(6) },
                label = { Text(stringResource(R.string.editor_system_cost)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SystemZone.entries.forEach { zone ->
                    FilterChip(
                        selected = zoneName == zone.name,
                        onClick = { zoneName = zone.name },
                        label = { Text(zoneLabel(zone)) },
                    )
                }
            }

            SystemEditorButtons(
                saveEnabled = name.isNotBlank(),
                onDismiss = onDismiss,
                onSave = {
                    onSave(
                        name,
                        SystemZone.valueOf(zoneName),
                        manufacturer,
                        model,
                        serial,
                        spec,
                        installYearStr.toIntOrNull() ?: defaultYear,
                        lifespanStr.toIntOrNull() ?: 15,
                        costStr.toIntOrNull() ?: 0,
                        existing?.warrantyNote.orEmpty(),
                    )
                },
                onDelete = onDelete,
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SystemEditorButtons(
    saveEnabled: Boolean,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onDelete: (() -> Unit)?,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.editor_cancel))
        }
        Button(
            onClick = onSave,
            enabled = saveEnabled,
            modifier =
                Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("btn_save_system"),
        ) {
            Text(stringResource(R.string.editor_save))
        }
    }

    if (onDelete != null) {
        TextButton(
            onClick = onDelete,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(
                text = stringResource(R.string.editor_delete),
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}
