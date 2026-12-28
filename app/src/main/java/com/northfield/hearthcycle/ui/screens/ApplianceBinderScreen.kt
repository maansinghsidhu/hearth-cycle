package com.northfield.hearthcycle.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.hearthcycle.R
import com.northfield.hearthcycle.domain.model.HomeSystem
import com.northfield.hearthcycle.ui.theme.HearthSpecMonoStyle
import com.northfield.hearthcycle.ui.viewmodel.HearthCycleUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ApplianceBinderScreen(
    state: HearthCycleUiState,
    onQueryChange: (String) -> Unit,
    onOpenScanner: () -> Unit,
    onEditSystem: (HomeSystem) -> Unit,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onExportPdf: () -> Unit,
) {
    val query = state.binderQuery.trim().lowercase()
    val filteredSystems =
        if (query.isBlank()) {
            state.systems
        } else {
            state.systems.filter { sys ->
                sys.name.lowercase().contains(query) ||
                    sys.manufacturer.lowercase().contains(query) ||
                    sys.modelNumber.lowercase().contains(query) ||
                    sys.serialNumber.lowercase().contains(query) ||
                    sys.consumableSpec.lowercase().contains(query)
            }
        }

    LazyColumn(
        modifier =
        Modifier
            .fillMaxSize()
            .testTag("list_binder"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.binder_title),
                style = MaterialTheme.typography.titleLarge,
            )
        }

        item {
            OutlinedTextField(
                value = state.binderQuery,
                onValueChange = onQueryChange,
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                placeholder = { Text(stringResource(R.string.binder_search_hint)) },
                singleLine = true,
                modifier =
                Modifier
                    .fillMaxWidth()
                    .testTag("input_binder_search"),
            )
        }

        item {
            Button(
                onClick = onOpenScanner,
                modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_scan_nameplate"),
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.action_scan_plate), maxLines = 1)
            }
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_csv"),
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.binder_export_csv), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onExportJson,
                    modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_json"),
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.binder_export_json), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onImportJson,
                    modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_import_json"),
                ) {
                    Icon(Icons.Rounded.Upload, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.binder_import_json), maxLines = 1)
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_pdf"),
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.binder_export_pdf), maxLines = 1)
                }
            }
        }

        if (filteredSystems.isEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = stringResource(R.string.binder_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.binder_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(filteredSystems, key = { it.id }) { sys ->
                BinderSpecCard(
                    system = sys,
                    onClick = { onEditSystem(sys) },
                )
            }
        }
    }
}

@Composable
private fun BinderSpecCard(
    system: HomeSystem,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier =
        Modifier
            .fillMaxWidth()
            .testTag("binder_card_${system.id}"),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "${system.manufacturer} ${system.name}",
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(8.dp))
            SpecRow(
                label = stringResource(R.string.binder_model_label),
                value = system.modelNumber,
            )
            SpecRow(
                label = stringResource(R.string.binder_serial_label),
                value = system.serialNumber,
            )
            SpecRow(
                label = stringResource(R.string.binder_installed_label),
                value = system.installYear.toString(),
            )
            if (system.consumableSpec.isNotBlank()) {
                SpecRow(
                    label = stringResource(R.string.systems_consumable_label),
                    value = system.consumableSpec,
                )
            }
            if (system.warrantyNote.isNotBlank()) {
                SpecRow(
                    label = stringResource(R.string.binder_warranty_label),
                    value = system.warrantyNote,
                )
            }
        }
    }
}

@Composable
private fun SpecRow(
    label: String,
    value: String,
) {
    Row(
        modifier =
        Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.42f),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = HearthSpecMonoStyle,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.58f),
        )
    }
}
