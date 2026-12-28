package com.northfield.hearthcycle.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.hearthcycle.R
import com.northfield.hearthcycle.domain.engine.LifecycleScheduler
import com.northfield.hearthcycle.domain.model.AppTier
import com.northfield.hearthcycle.domain.model.HomeSystem
import com.northfield.hearthcycle.domain.model.SystemHealthBand
import com.northfield.hearthcycle.ui.components.ComponentRulGaugeCanvas
import com.northfield.hearthcycle.ui.theme.HearthSpecMonoStyle
import com.northfield.hearthcycle.ui.viewmodel.HearthCycleUiState
import java.time.LocalDate

@Composable
fun SystemsLifespanScreen(
    state: HearthCycleUiState,
    onLogService: (HomeSystem) -> Unit,
    onEditSystem: (HomeSystem) -> Unit,
    onAddSystem: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    val currentYear = LocalDate.now().year

    LazyColumn(
        modifier =
            Modifier
                .fillMaxSize()
                .testTag("list_systems"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.systems_header_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = stringResource(R.string.systems_header_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onAddSystem,
                    modifier =
                        Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_add_system"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.action_add_system), maxLines = 1)
                }
            }
        }

        if (state.systems.isEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = stringResource(R.string.systems_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.systems_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(state.systems, key = { it.id }) { sys ->
                val rul =
                    LifecycleScheduler.remainingUsefulLifePercent(
                        sys.installYear,
                        sys.expectedLifespanYears,
                        currentYear,
                    )
                val band = LifecycleScheduler.healthBand(rul)
                val replaceYear =
                    LifecycleScheduler.estimatedReplacementYear(
                        sys.installYear,
                        sys.expectedLifespanYears,
                    )
                val healthLabel =
                    when (band) {
                        SystemHealthBand.HEALTHY -> stringResource(R.string.systems_health_good)
                        SystemHealthBand.WATCH -> stringResource(R.string.systems_health_watch)
                        SystemHealthBand.URGENT -> stringResource(R.string.systems_health_urgent)
                    }

                Surface(
                    onClick = { onEditSystem(sys) },
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("sys_card_${sys.id}"),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = sys.name,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = healthLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "${sys.manufacturer} · ${sys.modelNumber}",
                            style = HearthSpecMonoStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        ComponentRulGaugeCanvas(
                            rulPercent = rul,
                            healthBand = band,
                            modifier = Modifier.testTag("gauge_${sys.id}"),
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(R.string.systems_rul_percent, rul),
                                style = HearthSpecMonoStyle,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stringResource(R.string.systems_replace_est, replaceYear),
                                style = HearthSpecMonoStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        if (sys.consumableSpec.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${stringResource(R.string.systems_consumable_label)}: ${sys.consumableSpec}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = { onLogService(sys) },
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_log_service_${sys.id}"),
                        ) {
                            Icon(Icons.Rounded.Handyman, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.systems_log_service), maxLines = 1)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                onClick = {
                    if (state.effectiveTier != AppTier.PRO) onOpenPaywall()
                },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("card_capex_forecast"),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.systems_capex_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (state.effectiveTier != AppTier.PRO) {
                        Text(
                            text = stringResource(R.string.systems_capex_pro_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    state.capExTimeline.take(4).forEach { item ->
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${item.replacementYear} · ${item.systemName}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "$${item.estimatedCostUsd}",
                                style = HearthSpecMonoStyle,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                    }
                }
            }
        }
    }
}
