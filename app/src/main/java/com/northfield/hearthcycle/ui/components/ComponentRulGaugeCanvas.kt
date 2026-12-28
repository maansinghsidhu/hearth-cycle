package com.northfield.hearthcycle.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.northfield.hearthcycle.domain.model.SystemHealthBand

@Composable
fun ComponentRulGaugeCanvas(
    rulPercent: Int,
    healthBand: SystemHealthBand,
    modifier: Modifier = Modifier,
) {
    val targetFraction = (rulPercent.coerceIn(0, 100) / 100f)
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 450),
        label = "rul_gauge_anim",
    )

    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val tickColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val fillColor =
        when (healthBand) {
            SystemHealthBand.HEALTHY -> MaterialTheme.colorScheme.secondary
            SystemHealthBand.WATCH -> MaterialTheme.colorScheme.tertiary
            SystemHealthBand.URGENT -> MaterialTheme.colorScheme.primary
        }

    Canvas(
        modifier =
            modifier
                .fillMaxWidth()
                .height(18.dp),
    ) {
        val barHeight = 10.dp.toPx()
        val topY = (size.height - barHeight) / 2f
        val corner = CornerRadius(barHeight / 2f, barHeight / 2f)

        drawRoundRect(
            color = trackColor,
            topLeft = Offset(0f, topY),
            size = Size(size.width, barHeight),
            cornerRadius = corner,
        )

        val fillWidth = (size.width * animatedFraction).coerceAtLeast(if (rulPercent > 0) 8.dp.toPx() else 0f)
        if (fillWidth > 0f) {
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(0f, topY),
                size = Size(fillWidth, barHeight),
                cornerRadius = corner,
            )
        }

        // Craftsman brass tick marks at 25%, 50%, 75%
        listOf(0.25f, 0.50f, 0.75f).forEach { mark ->
            val x = size.width * mark
            drawLine(
                color = tickColor,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1.5.dp.toPx(),
            )
        }
    }
}
