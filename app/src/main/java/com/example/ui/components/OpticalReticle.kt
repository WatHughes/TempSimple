package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.R
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.OpticalInk

@Composable
fun OpticalReticle(
    accentColor: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val reticleDescription = stringResource(R.string.cd_target_reticle)
    val infiniteTransition = rememberInfiniteTransition(label = "reticle_pulse")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "reticle_pulse_progress"
    )

    Canvas(
        modifier = modifier
            .testTag("optical_reticle")
            .semantics {
                contentDescription = reticleDescription
            }
    ) {
        val minDimension = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = minDimension * 0.34f
        val innerGap = minDimension * 0.12f
        val tickOuter = outerRadius + minDimension * 0.08f
        val haloStrokeWidth = (minDimension * 0.022f).coerceIn(3f, 8f)
        val lineStrokeWidth = (minDimension * 0.011f).coerceIn(1.5f, 4f)

        // Subtle thermal glow behind the center spot when actively reading
        if (isActive) {
            val glowRadius = outerRadius * (0.75f + 0.15f * pulseProgress)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.24f - 0.08f * pulseProgress),
                        accentColor.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = center
            )
        }

        // Subtle dark contrast ring behind precision arcs
        val arcTopLeft = Offset(center.x - outerRadius, center.y - outerRadius)
        val arcSize = Size(outerRadius * 2f, outerRadius * 2f)
        val arcSweep = 52f
        val startAngles = listOf(19f, 109f, 199f, 289f)

        startAngles.forEach { startAngle ->
            drawArc(
                color = ObsidianDeep.copy(alpha = 0.55f),
                startAngle = startAngle,
                sweepAngle = arcSweep,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = haloStrokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = OpticalInk.copy(alpha = 0.88f),
                startAngle = startAngle,
                sweepAngle = arcSweep,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = lineStrokeWidth, cap = StrokeCap.Round)
            )
        }

        // Four precision optical crosshairs (N, S, E, W)
        val ticks = listOf(
            Offset(center.x, center.y - tickOuter) to Offset(center.x, center.y - innerGap),
            Offset(center.x, center.y + innerGap) to Offset(center.x, center.y + tickOuter),
            Offset(center.x - tickOuter, center.y) to Offset(center.x - innerGap, center.y),
            Offset(center.x + innerGap, center.y) to Offset(center.x + tickOuter, center.y)
        )

        ticks.forEach { (start, end) ->
            drawLine(
                color = ObsidianDeep.copy(alpha = 0.6f),
                start = start,
                end = end,
                strokeWidth = haloStrokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = accentColor.copy(alpha = 0.95f),
                start = start,
                end = end,
                strokeWidth = lineStrokeWidth,
                cap = StrokeCap.Round
            )
        }

        // Crisp center thermal spot dot
        val dotRadius = (minDimension * 0.024f).coerceIn(3.5f, 8f)
        drawCircle(
            color = ObsidianDeep.copy(alpha = 0.7f),
            radius = dotRadius + 2.5f,
            center = center
        )
        drawCircle(
            color = accentColor,
            radius = dotRadius,
            center = center
        )
    }
}
