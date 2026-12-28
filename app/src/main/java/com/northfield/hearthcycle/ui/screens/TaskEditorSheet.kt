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
import com.northfield.hearthcycle.domain.model.MaintenanceTask
import com.northfield.hearthcycle.domain.model.Season
import com.northfield.hearthcycle.domain.model.SystemZone
import com.northfield.hearthcycle.ui.components.seasonLabel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditorSheet(
    existing: MaintenanceTask?,
    defaultSeason: Season,
    systems: List<HomeSystem>,
    onSave: (
        title: String,
        zone: SystemZone,
        season: Season,
        consumableSpec: String,
        intervalMonths: Int,
        systemId: String?,
    ) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by rememberSaveable(existing?.id) { mutableStateOf(existing?.title.orEmpty()) }
    var spec by rememberSaveable(existing?.id) { mutableStateOf(existing?.consumableSpec.orEmpty()) }
    var intervalStr by rememberSaveable(existing?.id) {
        mutableStateOf((existing?.intervalMonths ?: 3).toString())
    }
    var zoneName by rememberSaveable(existing?.id) {
        mutableStateOf((existing?.zone ?: SystemZone.HVAC).name)
    }
    var seasonName by rememberSaveable(existing?.id) {
        mutableStateOf((existing?.season ?: defaultSeason).name)
    }
    val linkedSystemId = existing?.systemId ?: systems.firstOrNull()?.id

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
                    .testTag("sheet_task_editor"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text =
                    if (existing == null) {
                        stringResource(R.string.editor_new_task)
                    } else {
                        stringResource(R.string.editor_edit_task)
                    },
                style = MaterialTheme.typography.titleLarge,
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.editor_task_title)) },
                singleLine = true,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("input_task_title"),
            )

            OutlinedTextField(
                value = spec,
                onValueChange = { spec = it },
                label = { Text(stringResource(R.string.editor_task_spec)) },
                singleLine = true,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("input_task_spec"),
            )

            OutlinedTextField(
                value = intervalStr,
                onValueChange = { intervalStr = it.filter(Char::isDigit).take(3) },
                label = { Text(stringResource(R.string.editor_task_interval)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("input_task_interval"),
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Season.entries.forEach { season ->
                    FilterChip(
                        selected = seasonName == season.name,
                        onClick = { seasonName = season.name },
                        label = { Text(seasonLabel(season)) },
                    )
                }
            }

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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier =
                        Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.editor_cancel))
                }
                Button(
                    onClick = {
                        onSave(
                            title,
                            SystemZone.valueOf(zoneName),
                            Season.valueOf(seasonName),
                            spec,
                            intervalStr.toIntOrNull() ?: 3,
                            linkedSystemId,
                        )
                    },
                    enabled = title.isNotBlank(),
                    modifier =
                        Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_save_task"),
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

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
