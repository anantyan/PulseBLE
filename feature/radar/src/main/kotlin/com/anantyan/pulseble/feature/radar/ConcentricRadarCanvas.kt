package com.anantyan.pulseble.feature.radar

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.anantyan.pulseble.core.model.BleDevice
import com.anantyan.pulseble.core.model.ProximityZone
import com.anantyan.pulseble.core.ui.theme.LocalPulseBleDarkTheme
import com.anantyan.pulseble.core.ui.theme.signalColor
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun ConcentricRadarCanvas(
    targetDevice: BleDevice?,
    modifier: Modifier = Modifier,
) {
    val isDark = LocalPulseBleDarkTheme.current
    val colorScheme = MaterialTheme.colorScheme
    val plateColor = colorScheme.surfaceContainerLow
    val ringBaseColor = colorScheme.primary
    val sweepColor = colorScheme.primary
    val crosshairColor = colorScheme.outlineVariant.copy(alpha = 0.65f)
    val blipColor = targetDevice?.proximityZone?.signalColor(isDark)

    val infiniteTransition = rememberInfiniteTransition(label = "RadarSweepTransition")

    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "SweepAngle",
    )

    val blipPulse by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "BlipPulse",
    )

    Box(
        modifier = modifier.size(320.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = min(size.width, size.height) / 2f

            // Radar circular plate
            drawCircle(
                color = plateColor,
                radius = maxRadius,
                center = center,
            )

            // Crosshair grid lines
            val crosshairEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            drawLine(
                color = crosshairColor,
                start = Offset(center.x, center.y - maxRadius),
                end = Offset(center.x, center.y + maxRadius),
                strokeWidth = 1.dp.toPx(),
                pathEffect = crosshairEffect,
            )
            drawLine(
                color = crosshairColor,
                start = Offset(center.x - maxRadius, center.y),
                end = Offset(center.x + maxRadius, center.y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = crosshairEffect,
            )

            // 5 concentric range rings
            val ringFractions = floatArrayOf(0.20f, 0.40f, 0.60f, 0.80f, 1.00f)
            val ringAlphas = floatArrayOf(0.32f, 0.28f, 0.24f, 0.20f, 0.35f)

            ringFractions.forEachIndexed { index, fraction ->
                drawCircle(
                    color = ringBaseColor.copy(alpha = ringAlphas[index]),
                    radius = maxRadius * fraction,
                    center = center,
                    style = Stroke(width = if (index == 4) 1.5.dp.toPx() else 1.dp.toPx()),
                )
            }

            // Sweeping radar beam
            val sweepRadians = Math.toRadians(sweepAngle.toDouble())
            val beamEnd = Offset(
                x = (center.x + maxRadius * cos(sweepRadians)).toFloat(),
                y = (center.y + maxRadius * sin(sweepRadians)).toFloat(),
            )
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(sweepColor.copy(alpha = 0.15f), sweepColor),
                    start = center,
                    end = beamEnd,
                ),
                start = center,
                end = beamEnd,
                strokeWidth = 2.dp.toPx(),
            )

            // Target blip marker
            if (targetDevice != null && blipColor != null) {
                val zone = targetDevice.proximityZone
                val normalizedDistanceFraction = when (zone) {
                    ProximityZone.VERY_CLOSE -> 0.12f + (targetDevice.estimatedDistanceMeters.coerceIn(0.1, 1.0) / 1.0 * 0.08f).toFloat()
                    ProximityZone.CLOSE -> 0.22f + ((targetDevice.estimatedDistanceMeters.coerceIn(1.0, 3.0) - 1.0) / 2.0 * 0.16f).toFloat()
                    ProximityZone.MODERATE -> 0.42f + ((targetDevice.estimatedDistanceMeters.coerceIn(3.0, 10.0) - 3.0) / 7.0 * 0.16f).toFloat()
                    ProximityZone.WEAK -> 0.62f + ((targetDevice.estimatedDistanceMeters.coerceIn(10.0, 20.0) - 10.0) / 10.0 * 0.16f).toFloat()
                    ProximityZone.VERY_WEAK -> 0.82f + ((targetDevice.estimatedDistanceMeters.coerceIn(20.0, 30.0) - 20.0) / 10.0 * 0.14f).toFloat()
                    ProximityZone.LOST -> 0.98f
                }

                val angleRad = Math.toRadians(315.0)
                val blipRadius = maxRadius * normalizedDistanceFraction
                val blipCenter = Offset(
                    x = (center.x + blipRadius * cos(angleRad)).toFloat(),
                    y = (center.y + blipRadius * sin(angleRad)).toFloat(),
                )

                drawCircle(
                    color = blipColor.copy(alpha = 0.25f),
                    radius = 16.dp.toPx() * blipPulse,
                    center = blipCenter,
                    style = Stroke(width = 1.5.dp.toPx()),
                )
                drawCircle(
                    color = blipColor.copy(alpha = 0.45f),
                    radius = 9.dp.toPx() * blipPulse,
                    center = blipCenter,
                )
                drawCircle(
                    color = blipColor,
                    radius = 5.dp.toPx(),
                    center = blipCenter,
                )
            }

            // Center anchor
            drawCircle(
                color = ringBaseColor,
                radius = 3.5.dp.toPx(),
                center = center,
            )
        }
    }
}
