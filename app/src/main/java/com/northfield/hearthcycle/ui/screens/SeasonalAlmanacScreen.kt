package com.northfield.hearthcycle.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.hearthcycle.R
import com.northfield.hearthcycle.domain.engine.LifecycleScheduler
import com.northfield.hearthcycle.domain.model.MaintenanceTask
import com.northfield.hearthcycle.domain.model.Season
import com.northfield.hearthcycle.domain.model.SystemZone
import com.northfield.hearthcycle.ui.components.SeasonalAlmanacWheelCard
import com.northfield.hearthcycle.ui.theme.HearthSpecMonoStyle
import com.northfield.hearthcycle.ui.viewmodel.HearthCycleUiState
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeasonalAlmanacScreen(
    state: HearthCycleUiState,
    onSelectSeason: (Season) -> Unit,
    onSelectZone: (SystemZone?) -> Unit,
    onCompleteTask: (String) -> Unit,
    onSnoozeTask: (String) -> Unit,
    onEditTask: (MaintenanceTask) -> Unit,
    onAddTask: () -> Unit,
) {
    val todayEpoch = LocalDate.now().toEpochDay()
    val seasonCounts = Season.entries.associateWith { s -> state.tasks.count { it.season == s } }
    val completionPct = LifecycleScheduler.seasonCompletionPercent(state.tasks, state.selectedSeason, todayEpoch)

    val visibleTasks =
        state.tasks.filter { task ->
            task.season == state.selectedSeason &&
                (state.selectedZone == null || task.zone == state.selectedZone)
        }.sortedBy { it.nextDueEpochDay }

    LazyColumn(
        modifier =
        Modifier
            .fillMaxSize()
            .testTag("list_almanac"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            SeasonalAlmanacWheelCard(
                selectedSeason = state.selectedSeason,
                seasonTaskCounts = seasonCounts,
                completionPercent = completionPct,
                onSelectSeason = onSelectSeason,
            )
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                FilterChip(
                    selected = state.selectedZone == null,
                    onClick = { onSelectZone(null) },
                    label = { Text(stringResource(R.string.zone_all), maxLines = 1) },
                    modifier =
                    Modifier
                        .widthIn(min = 48.dp)
                        .testTag("chip_zone_all"),
                )
                SystemZone.entries.forEach { zone ->
                    FilterChip(
                        selected = state.selectedZone == zone,
                        onClick = { onSelectZone(if (state.selectedZone == zone) null else zone) },
                        label = { Text(zoneLabel(zone), maxLines = 1) },
                        modifier =
                        Modifier
                            .widthIn(min = 48.dp)
                            .testTag("chip_zone_${zone.name.lowercase()}"),
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Button(
                    onClick = onAddTask,
                    modifier =
                    Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_add_task"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_add_task), maxLines = 1)
                }
            }
        }

        if (visibleTasks.isEmpty()) {
            item {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = stringResource(R.string.task_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.task_empty_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(visibleTasks, key = { it.id }) { task ->
                TaskAlmanacCard(
                    task = task,
                    todayEpoch = todayEpoch,
                    onComplete = { onCompleteTask(task.id) },
                    onSnooze = { onSnoozeTask(task.id) },
                    onEdit = { onEditTask(task) },
                )
            }
        }
    }
}

@Composable
private fun TaskAlmanacCard(
    task: MaintenanceTask,
    todayEpoch: Long,
    onComplete: () -> Unit,
    onSnooze: () -> Unit,
    onEdit: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val diffDays = LifecycleScheduler.daysUntilDue(task.nextDueEpochDay, todayEpoch)
    val dueLabel =
        when {
            diffDays < 0L -> stringResource(R.string.task_overdue_days, (-diffDays).toInt())
            diffDays == 0L -> stringResource(R.string.task_due_today)
            else -> stringResource(R.string.task_due_in_days, diffDays.toInt())
        }
    val dueColor =
        when {
            diffDays <= 0L -> MaterialTheme.colorScheme.primary
            diffDays <= 14L -> MaterialTheme.colorScheme.tertiary
            else -> MaterialTheme.colorScheme.secondary
        }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier =
        Modifier
            .fillMaxWidth()
            .testTag("task_card_${task.id}"),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Column(modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        Text(
                            text = zoneLabel(task.zone),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = dueLabel,
                        style = HearthSpecMonoStyle,
                        color = dueColor,
                        modifier = Modifier.testTag("txt_due_${task.id}"),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                if (task.consumableSpec.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${task.consumableSpec} · ${stringResource(R.string.task_every_months, task.intervalMonths)}",
                        style = HearthSpecMonoStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onComplete()
                    },
                    colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                    ),
                    modifier =
                    Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_done_${task.id}"),
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.task_mark_done),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                OutlinedButton(
                    onClick = onSnooze,
                    modifier =
                    Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_snooze_${task.id}"),
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.task_snooze_7d),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun zoneLabel(zone: SystemZone): String =
    when (zone) {
        SystemZone.HVAC -> stringResource(R.string.zone_hvac)
        SystemZone.PLUMBING -> stringResource(R.string.zone_plumbing)
        SystemZone.EXTERIOR -> stringResource(R.string.zone_exterior)
        SystemZone.SAFETY -> stringResource(R.string.zone_safety)
    }
