package com.anantyan.pulseble.feature.radar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anantyan.pulseble.core.ui.component.TonalCard
import com.anantyan.pulseble.core.ui.theme.tabular

@Composable
fun RssiSparklineChart(
    rssiHistory: List<Int>,
    currentRssi: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val minRssi = (rssiHistory.minOrNull() ?: -95).coerceAtMost(-95)
    val maxRssi = (rssiHistory.maxOrNull() ?: -30).coerceAtLeast(-30)
    val colorScheme = MaterialTheme.colorScheme
    val pointOutlineColor = colorScheme.surfaceContainerLow

    TonalCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        containerColor = colorScheme.surfaceContainerLow,
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Riwayat Kekuatan Sinyal (RSSI)",
                        style = MaterialTheme.typography.titleSmall,
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Memantau kestabilan transmisi sinyal real-time",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "$currentRssi dBm",
                    style = MaterialTheme.typography.titleSmall.tabular.copy(fontFamily = FontFamily.Monospace),
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    softWrap = false,
                    maxLines = 1,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .padding(vertical = 4.dp),
            ) {
                if (rssiHistory.size < 2) {
                    Text(
                        text = "Mengumpulkan sampel sinyal...",
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Center),
                    )
                } else {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val width = size.width
                        val height = size.height
                        val range = (maxRssi - minRssi).toFloat().coerceAtLeast(10f)

                        val points = rssiHistory.mapIndexed { index, rssi ->
                            val x = (index.toFloat() / (rssiHistory.size - 1)) * width
                            val normalizedY = 1f - ((rssi - minRssi) / range)
                            val y = (normalizedY * (height - 16.dp.toPx())) + 8.dp.toPx()
                            Offset(x, y)
                        }

                        val linePath = Path().apply {
                            moveTo(points.first().x, points.first().y)
                            for (i in 1 until points.size) {
                                lineTo(points[i].x, points[i].y)
                            }
                        }

                        val fillPath = Path().apply {
                            addPath(linePath)
                            lineTo(points.last().x, height)
                            lineTo(points.first().x, height)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(accentColor.copy(alpha = 0.28f), Color.Transparent),
                                startY = 0f,
                                endY = height,
                            ),
                        )

                        drawPath(
                            path = linePath,
                            color = accentColor,
                            style = Stroke(width = 2.dp.toPx()),
                        )

                        val lastPoint = points.last()
                        drawCircle(
                            color = pointOutlineColor,
                            radius = 5.dp.toPx(),
                            center = lastPoint,
                        )
                        drawCircle(
                            color = accentColor,
                            radius = 3.dp.toPx(),
                            center = lastPoint,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Min: $minRssi dBm",
                    style = MaterialTheme.typography.labelSmall.tabular.copy(fontFamily = FontFamily.Monospace),
                    color = colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Sampel: ${rssiHistory.size} paket",
                    style = MaterialTheme.typography.labelSmall.tabular,
                    color = colorScheme.primary,
                )
                Text(
                    text = "Max: $maxRssi dBm",
                    style = MaterialTheme.typography.labelSmall.tabular.copy(fontFamily = FontFamily.Monospace),
                    color = colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
