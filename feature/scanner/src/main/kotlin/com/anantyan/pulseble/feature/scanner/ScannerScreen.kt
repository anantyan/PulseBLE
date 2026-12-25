package com.anantyan.pulseble.feature.scanner

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anantyan.pulseble.core.model.BleDevice
import com.anantyan.pulseble.core.model.MAX_RSSI_THRESHOLD
import com.anantyan.pulseble.core.model.MIN_RSSI_THRESHOLD
import com.anantyan.pulseble.core.ui.component.EmptyStateView
import com.anantyan.pulseble.core.ui.component.RenameDeviceDialog
import com.anantyan.pulseble.core.ui.component.StatusBanner
import com.anantyan.pulseble.core.ui.component.TonalCard
import com.anantyan.pulseble.core.ui.theme.tabular
import kotlin.math.roundToInt

private fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(
    state: ScannerUiState,
    onToggleScan: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onMinRssiChange: (Int) -> Unit,
    onDeviceClick: (String) -> Unit,
    onEnableBluetoothClick: () -> Unit,
    onRequestPermissionsClick: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier,
    onUpdateCustomName: (String, String) -> Unit = { _, _ -> },
    onOpenSettingsClick: (() -> Unit)? = null,
) {
    var showFilterPanel by remember { mutableStateOf(false) }
    var renamingDevice by remember { mutableStateOf<BleDevice?>(null) }
    var isSearchVisible by remember { mutableStateOf(true) }
    val listState = rememberLazyListState()

    var isAtTop by remember { mutableStateOf(true) }
    var anchoredKey by remember { mutableStateOf<String?>(null) }
    var anchoredOffset by remember { mutableIntStateOf(0) }

    LaunchedEffect(listState) {
        snapshotFlow {
            val isTop = listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
            val topVisibleKey = listState.layoutInfo.visibleItemsInfo.firstOrNull()?.key as? String
            val offset = listState.firstVisibleItemScrollOffset
            Triple(isTop, topVisibleKey, offset)
        }.collect { (isTop, key, offset) ->
            isAtTop = isTop
            if (!isTop && key != null) {
                anchoredKey = key
                anchoredOffset = offset
            }
        }
    }

    LaunchedEffect(state.devices) {
        if (listState.isScrollInProgress || state.devices.isEmpty()) return@LaunchedEffect

        if (isAtTop) {
            if (listState.firstVisibleItemIndex != 0 || listState.firstVisibleItemScrollOffset != 0) {
                listState.scrollToItem(0, 0)
            }
        } else {
            anchoredKey?.let { targetKey ->
                val targetIndex = state.devices.indexOfFirst { it.macAddress == targetKey }
                if (targetIndex >= 0 &&
                    (listState.firstVisibleItemIndex != targetIndex || listState.firstVisibleItemScrollOffset != anchoredOffset)
                ) {
                    listState.scrollToItem(targetIndex, anchoredOffset)
                }
            }
        }
    }

    val context = LocalContext.current
    BackHandler {
        context.findActivity()?.finish()
    }

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                if (delta < -10f && isSearchVisible) {
                    isSearchVisible = false
                } else if (delta > 10f && !isSearchVisible) {
                    isSearchVisible = true
                }
                return Offset.Zero
            }
        }
    }

    LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset) {
        if (listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0) {
            isSearchVisible = true
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "LivePulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "Alpha",
    )

    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
            .nestedScroll(nestedScrollConnection),
    ) {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Radar,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PulseBLE",
                        style = MaterialTheme.typography.titleLarge,
                        color = colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (state.isScanning) colorScheme.primary.copy(alpha = pulseAlpha)
                                    else colorScheme.outline,
                                ),
                        )
                        Text(
                            text = if (state.isScanning) "SCANNING" else "STANDBY",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.isScanning) colorScheme.primary else colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            },
            actions = {
                FilledTonalButton(
                    onClick = onToggleScan,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (state.isScanning) colorScheme.errorContainer
                        else colorScheme.primaryContainer,
                        contentColor = if (state.isScanning) colorScheme.onErrorContainer
                        else colorScheme.onPrimaryContainer,
                    ),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp),
                ) {
                    Icon(
                        imageVector = if (state.isScanning) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (state.isScanning) "Hentikan" else "Pindai",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }

                if (onOpenSettingsClick != null) {
                    IconButton(onClick = onOpenSettingsClick) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Pengaturan",
                            tint = colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = colorScheme.background),
        )

        StatusBanner(
            isBluetoothEnabled = state.isBluetoothEnabled,
            hasPermissions = state.hasPermissions,
            errorMessage = state.scanError,
            onEnableBluetoothClick = onEnableBluetoothClick,
            onRequestPermissionsClick = onRequestPermissionsClick,
            onDismissError = onDismissError,
        )

        AnimatedVisibility(
            visible = isSearchVisible || state.searchQuery.isNotEmpty() || showFilterPanel,
            enter = expandVertically(
                animationSpec = tween(220, easing = FastOutSlowInEasing),
            ) + fadeIn(animationSpec = tween(220)),
            exit = shrinkVertically(
                animationSpec = tween(220, easing = FastOutSlowInEasing),
            ) + fadeOut(animationSpec = tween(220)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = CircleShape,
                        color = colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.7f)),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Cari",
                                tint = colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                if (state.searchQuery.isEmpty()) {
                                    Text(
                                        text = "Cari nama atau MAC...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                    )
                                }
                                BasicTextField(
                                    value = state.searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = colorScheme.onSurface,
                                    ),
                                    cursorBrush = SolidColor(colorScheme.primary),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { onSearchQueryChange("") },
                                    modifier = Modifier.size(24.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Hapus",
                                        tint = colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }

                    val isFilterActive = showFilterPanel || state.minRssiThreshold > MIN_RSSI_THRESHOLD
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { showFilterPanel = !showFilterPanel },
                        shape = CircleShape,
                        color = if (isFilterActive) colorScheme.primaryContainer else colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.dp,
                            if (isFilterActive) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.7f),
                        ),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Filter RSSI",
                                tint = if (isFilterActive) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = showFilterPanel) {
                    TonalCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        containerColor = colorScheme.surfaceContainerLow,
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Ambang Batas Sinyal Minimum (RSSI)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = if (state.minRssiThreshold <= MIN_RSSI_THRESHOLD) "Semua Sinyal"
                                    else "≥ ${state.minRssiThreshold} dBm",
                                    style = MaterialTheme.typography.labelMedium.tabular.copy(
                                        fontFamily = FontFamily.Monospace,
                                    ),
                                    color = colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }

                            Slider(
                                value = state.minRssiThreshold.toFloat(),
                                onValueChange = { onMinRssiChange(it.roundToInt()) },
                                valueRange = MIN_RSSI_THRESHOLD.toFloat()..MAX_RSSI_THRESHOLD.toFloat(),
                                steps = 13,
                                colors = SliderDefaults.colors(
                                    thumbColor = colorScheme.primary,
                                    activeTrackColor = colorScheme.primary,
                                    inactiveTrackColor = colorScheme.surfaceContainerHighest,
                                ),
                            )

                            Text(
                                text = "Hanya menampilkan perangkat dengan kekuatan sinyal di atas ambang batas.",
                                style = MaterialTheme.typography.labelSmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Ditemukan: ${state.activeDeviceCount} perangkat",
                style = MaterialTheme.typography.labelMedium.tabular,
                color = colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold,
            )

            if (state.minRssiThreshold > MIN_RSSI_THRESHOLD) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(colorScheme.primaryContainer)
                        .border(1.dp, colorScheme.primary.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .clickable { onMinRssiChange(MIN_RSSI_THRESHOLD) }
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "≥ ${state.minRssiThreshold} dBm",
                        style = MaterialTheme.typography.labelSmall.tabular,
                        color = colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Reset filter",
                        tint = colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }

        if (state.devices.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                EmptyStateView(
                    icon = Icons.Default.Radar,
                    title = if (state.isScanning) "Memindai frekuensi BLE sekitar..."
                    else "Pemindaian Dihentikan",
                    description = if (state.isScanning) "Mendeteksi beacon & advertising packets secara real-time."
                    else "Tekan tombol 'Pindai' di atas untuk mulai mencari perangkat Bluetooth di sekitar.",
                    actionLabel = if (!state.isScanning && state.isBluetoothEnabled && state.hasPermissions) "Mulai Pindai" else null,
                    onActionClick = if (!state.isScanning && state.isBluetoothEnabled && state.hasPermissions) onToggleScan else null,
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(
                    items = state.devices,
                    key = { it.macAddress },
                ) { device ->
                    BleDeviceCard(
                        modifier = Modifier.animateItem(),
                        device = device,
                        onClick = { onDeviceClick(device.macAddress) },
                        onRenameClick = { renamingDevice = device },
                    )
                }
            }
        }

        renamingDevice?.let { dev ->
            RenameDeviceDialog(
                macAddress = dev.macAddress,
                currentDisplayName = dev.customName ?: dev.displayName,
                onConfirm = { newName ->
                    onUpdateCustomName(dev.macAddress, newName)
                    renamingDevice = null
                },
                onDismiss = { renamingDevice = null },
            )
        }
    }
}
