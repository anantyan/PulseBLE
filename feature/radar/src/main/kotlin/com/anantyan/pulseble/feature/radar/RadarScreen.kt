package com.anantyan.pulseble.feature.radar

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anantyan.pulseble.core.model.ProximityZone
import com.anantyan.pulseble.core.ui.component.RenameDeviceDialog
import com.anantyan.pulseble.core.ui.component.TonalCard
import com.anantyan.pulseble.core.ui.theme.signalColor
import com.anantyan.pulseble.core.ui.theme.tabular
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RadarScreen(
    state: RadarUiState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    onUpdateCustomName: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val device = state.device
    val zone = device?.proximityZone ?: ProximityZone.LOST
    var showRenameDialog by remember { mutableStateOf(false) }

    val colorScheme = MaterialTheme.colorScheme
    val animatedAccentColor by animateColorAsState(
        targetValue = zone.signalColor(),
        label = "AccentColorAnimation",
    )

    LaunchedEffect(device?.updateCount, zone, state.hapticEnabled) {
        if (device != null && state.hapticEnabled) {
            HapticProximityEngine.triggerProximityPing(context, zone)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background),
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = device?.displayName ?: "Melacak Perangkat",
                        style = MaterialTheme.typography.titleMedium,
                        color = colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Text(
                        text = state.macAddress,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = colorScheme.onBackground,
                    )
                }
            },
            actions = {
                IconButton(onClick = { showRenameDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Ubah Nama",
                        tint = colorScheme.onSurfaceVariant,
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = colorScheme.background),
        )

        if (showRenameDialog && device != null) {
            RenameDeviceDialog(
                macAddress = state.macAddress,
                currentDisplayName = device.customName ?: device.displayName,
                onConfirm = { newName ->
                    onUpdateCustomName(newName)
                    showRenameDialog = false
                },
                onDismiss = { showRenameDialog = false },
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ConcentricRadarCanvas(
                targetDevice = device,
                modifier = Modifier.padding(vertical = 4.dp),
            )

            TonalCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                containerColor = colorScheme.surfaceContainerLow,
                border = BorderStroke(1.5.dp, animatedAccentColor.copy(alpha = 0.45f)),
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(animatedAccentColor),
                        )
                        Text(
                            text = zone.categoryName,
                            style = MaterialTheme.typography.titleSmall,
                            color = animatedAccentColor,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Text(
                        text = device?.formattedDistance ?: "Mencari Sinyal...",
                        style = MaterialTheme.typography.headlineMedium.tabular.copy(
                            fontFamily = FontFamily.Monospace,
                        ),
                        color = colorScheme.onSurface,
                        fontWeight = FontWeight.ExtraBold,
                    )

                    Text(
                        text = "Zona: ${zone.distanceDescription}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MetricCard(
                    icon = Icons.Default.Wifi,
                    title = "Kekuatan Sinyal",
                    primaryValue = if (device != null) "${device.rawRssi} dBm" else "--",
                    secondaryValue = if (device != null) "EMA: ${device.smoothedRssi} dBm" else "Menunggu...",
                    accentColor = animatedAccentColor,
                    modifier = Modifier.weight(1f),
                )

                MetricCard(
                    icon = Icons.Default.Speed,
                    title = "Frekuensi Update",
                    primaryValue = if (state.packetReceptionRateHz > 0) {
                        String.format(Locale.US, "%.1f Hz", state.packetReceptionRateHz)
                    } else {
                        "0.0 Hz"
                    },
                    secondaryValue = if (state.signalJitter > 0) {
                        "Jitter: ±${String.format(Locale.US, "%.1f", state.signalJitter)} dB"
                    } else {
                        "Stabil"
                    },
                    accentColor = colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                )
            }

            RssiSparklineChart(
                rssiHistory = device?.rssiHistory ?: emptyList(),
                currentRssi = device?.rawRssi ?: -95,
                accentColor = animatedAccentColor,
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MetricCard(
    icon: ImageVector,
    title: String,
    primaryValue: String,
    secondaryValue: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    TonalCard(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentPadding = PaddingValues(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = primaryValue,
                style = MaterialTheme.typography.titleMedium.tabular.copy(fontFamily = FontFamily.Monospace),
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = secondaryValue,
                style = MaterialTheme.typography.labelSmall.tabular,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
