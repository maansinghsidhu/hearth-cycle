package com.northfield.hearthcycle.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.northfield.hearthcycle.R
import com.northfield.hearthcycle.domain.model.Season
import com.northfield.hearthcycle.ui.theme.HearthSpecMonoStyle
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeasonalAlmanacWheelCard(
    selectedSeason: Season,
    seasonTaskCounts: Map<Season, Int>,
    completionPercent: Int,
    onSelectSeason: (Season) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val animatedCompletion by animateFloatAsState(
        targetValue = (completionPercent.coerceIn(0, 100) / 100f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "season_completion_anim",
    )

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val surfaceContainerHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
    val onSurface = MaterialTheme.colorScheme.onSurface

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.season_wheel_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = onSurface,
                )
                Text(
                    text = stringResource(R.string.season_completion_pct, completionPercent),
                    style = HearthSpecMonoStyle,
                    color = secondary,
                    modifier = Modifier.testTag("txt_season_completion"),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(188.dp),
            ) {
                Canvas(
                    modifier =
                        Modifier
                            .size(188.dp)
                            .testTag("canvas_seasonal_wheel")
                            .pointerInput(selectedSeason) {
                                detectTapGestures { tap ->
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val dx = tap.x - cx
                                    val dy = tap.y - cy
                                    val angleDeg = ((atan2(dy, dx) * 180.0 / PI) + 360.0) % 360.0
                                    val tappedSeason =
                                        when {
                                            angleDeg >= 270.0 -> Season.SPRING
                                            angleDeg < 90.0 -> Season.SUMMER
                                            angleDeg < 180.0 -> Season.AUTUMN
                                            else -> Season.WINTER
                                        }
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectSeason(tappedSeason)
                                }
                            },
                ) {
                    val strokePx = 22.dp.toPx()
                    val inset = strokePx / 2f + 6.dp.toPx()
                    val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                    val topLeft = Offset(inset, inset)

                    val quadrantSpecs =
                        listOf(
                            Triple(Season.SPRING, 275f, secondary),
                            Triple(Season.SUMMER, 5f, primary),
                            Triple(Season.AUTUMN, 95f, tertiary),
                            Triple(Season.WINTER, 185f, outlineVariant),
                        )

                    quadrantSpecs.forEach { (season, startAngle, baseColor) ->
                        val isSelected = season == selectedSeason
                        drawArc(
                            color = if (isSelected) primary else baseColor.copy(alpha = 0.42f),
                            startAngle = startAngle,
                            sweepAngle = 80f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style =
                                Stroke(
                                    width = if (isSelected) strokePx + 5.dp.toPx() else strokePx,
                                    cap = StrokeCap.Round,
                                ),
                        )

                        val count = (seasonTaskCounts[season] ?: 0).coerceIn(0, 5)
                        val midRad = Math.toRadians((startAngle + 40f).toDouble())
                        val pipRingR = (size.minDimension / 2f) - inset - strokePx * 0.95f
                        for (idx in 0 until count) {
                            val offsetRad = midRad + (idx - (count - 1) / 2.0) * 0.14
                            val px = center.x + (pipRingR * cos(offsetRad)).toFloat()
                            val py = center.y + (pipRingR * sin(offsetRad)).toFloat()
                            drawCircle(
                                color = if (isSelected) primary else secondary,
                                radius = 3.dp.toPx(),
                                center = Offset(px, py),
                            )
                        }
                    }

                    val innerInset = inset + strokePx + 14.dp.toPx()
                    val innerSize = Size(size.width - innerInset * 2f, size.height - innerInset * 2f)
                    drawArc(
                        color = surfaceContainerHigh,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(innerInset, innerInset),
                        size = innerSize,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                    )
                    drawArc(
                        color = secondary,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedCompletion,
                        useCenter = false,
                        topLeft = Offset(innerInset, innerInset),
                        size = innerSize,
                        style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = seasonLabel(selectedSeason),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = onSurface,
                    )
                    Text(
                        text =
                            stringResource(
                                R.string.season_tasks_remaining,
                                seasonTaskCounts[selectedSeason] ?: 0,
                            ),
                        style = HearthSpecMonoStyle,
                        color = primary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Season.entries.forEach { season ->
                    val selected = season == selectedSeason
                    FilterChip(
                        selected = selected,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectSeason(season)
                        },
                        label = {
                            Text(
                                text = "${seasonLabel(season)} (${seasonTaskCounts[season] ?: 0})",
                                maxLines = 1,
                            )
                        },
                        colors =
                            FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                        modifier =
                            Modifier
                                .widthIn(min = 48.dp)
                                .testTag("btn_season_${season.name.lowercase()}"),
                    )
                }
            }
        }
    }
}

@Composable
fun seasonLabel(season: Season): String =
    when (season) {
        Season.SPRING -> stringResource(R.string.season_spring)
        Season.SUMMER -> stringResource(R.string.season_summer)
        Season.AUTUMN -> stringResource(R.string.season_autumn)
        Season.WINTER -> stringResource(R.string.season_winter)
    }
