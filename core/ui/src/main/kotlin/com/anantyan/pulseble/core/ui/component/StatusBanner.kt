package com.anantyan.pulseble.core.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anantyan.pulseble.core.model.ProximityZone
import com.anantyan.pulseble.core.ui.theme.signalColor

@Composable
fun StatusBanner(
    isBluetoothEnabled: Boolean,
    hasPermissions: Boolean,
    errorMessage: String?,
    onEnableBluetoothClick: () -> Unit,
    onRequestPermissionsClick: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val showBanner = !isBluetoothEnabled || !hasPermissions || errorMessage != null

    AnimatedVisibility(
        visible = showBanner,
        enter = expandVertically(),
        exit = shrinkVertically(),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!hasPermissions) {
                BannerItem(
                    icon = Icons.Default.Warning,
                    title = "Izin Diperlukan",
                    description = "Aplikasi membutuhkan izin Bluetooth dan Lokasi untuk mendeteksi beacon.",
                    buttonText = "Berikan Izin",
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    accentColor = MaterialTheme.colorScheme.error,
                    onButtonClick = onRequestPermissionsClick,
                )
            } else if (!isBluetoothEnabled) {
                val warningAccent = ProximityZone.WEAK.signalColor()
                BannerItem(
                    icon = Icons.Default.BluetoothDisabled,
                    title = "Bluetooth Nonaktif",
                    description = "Nyalakan Bluetooth untuk memindai perangkat BLE di sekitar.",
                    buttonText = "Nyalakan",
                    containerColor = warningAccent.copy(alpha = 0.12f),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    accentColor = warningAccent,
                    onButtonClick = onEnableBluetoothClick,
                )
            }

            if (errorMessage != null) {
                BannerItem(
                    icon = Icons.Default.Warning,
                    title = "Kendala Pemindaian",
                    description = errorMessage,
                    buttonText = "Tutup",
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    accentColor = MaterialTheme.colorScheme.error,
                    onButtonClick = onDismissError,
                )
            }
        }
    }
}

@Composable
private fun BannerItem(
    icon: ImageVector,
    title: String,
    description: String,
    buttonText: String,
    containerColor: Color,
    contentColor: Color,
    accentColor: Color,
    onButtonClick: () -> Unit,
) {
    TonalCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        containerColor = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        contentPadding = PaddingValues(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(22.dp),
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = contentColor,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor.copy(alpha = 0.85f),
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            OutlinedButton(
                onClick = onButtonClick,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = accentColor),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = buttonText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
