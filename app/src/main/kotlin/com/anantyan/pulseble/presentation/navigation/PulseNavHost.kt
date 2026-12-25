package com.anantyan.pulseble.presentation.navigation

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.anantyan.pulseble.core.model.PulsePreferences
import com.anantyan.pulseble.core.model.PulseThemeMode
import com.anantyan.pulseble.core.ui.component.PulseSectionHeader
import com.anantyan.pulseble.core.ui.motion.PulseBleMotion
import com.anantyan.pulseble.feature.history.HistoryScreen
import com.anantyan.pulseble.feature.history.HistoryViewModel
import com.anantyan.pulseble.feature.radar.RadarScreen
import com.anantyan.pulseble.feature.radar.RadarViewModel
import com.anantyan.pulseble.feature.scanner.ScannerScreen
import com.anantyan.pulseble.feature.scanner.ScannerViewModel
import com.anantyan.pulseble.presentation.splash.SplashScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PulseNavHost(
    scannerViewModel: ScannerViewModel,
    preferences: PulsePreferences,
    onThemeModeChange: (PulseThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onHapticEnabledChange: (Boolean) -> Unit,
    onEnableBluetooth: () -> Unit,
    onRequestPermissions: () -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute == NavScreen.Scanner.route || currentRoute == NavScreen.History.route
    val colorScheme = MaterialTheme.colorScheme
    var showPreferencesSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background),
        containerColor = colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                Column {
                    HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.6f))
                    NavigationBar(
                        containerColor = colorScheme.surfaceContainerLow,
                        tonalElevation = 0.dp,
                    ) {
                        BottomNavItem.items.forEach { item ->
                            val selected = currentRoute == item.screen.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (currentRoute != item.screen.route) {
                                        if (item.screen == NavScreen.Scanner) {
                                            navController.navigate(NavScreen.Scanner.route) {
                                                popUpTo(NavScreen.Scanner.route) {
                                                    inclusive = false
                                                }
                                                launchSingleTop = true
                                            }
                                        } else {
                                            navController.navigate(item.screen.route) {
                                                popUpTo(NavScreen.Scanner.route) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title,
                                        modifier = Modifier.size(22.dp),
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = colorScheme.onPrimaryContainer,
                                    selectedTextColor = colorScheme.primary,
                                    unselectedIconColor = colorScheme.onSurfaceVariant,
                                    unselectedTextColor = colorScheme.onSurfaceVariant,
                                    indicatorColor = colorScheme.primaryContainer,
                                ),
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavScreen.Splash.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(
                route = NavScreen.Splash.route,
                exitTransition = { PulseBleMotion.overlayExitTransition() },
            ) {
                SplashScreen(
                    onNavigateToMain = {
                        navController.navigate(NavScreen.Scanner.route) {
                            popUpTo(NavScreen.Splash.route) {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    },
                )
            }

            composable(
                route = NavScreen.Scanner.route,
                enterTransition = { PulseBleMotion.paneEnterTransition() },
                exitTransition = { PulseBleMotion.screenExitTransition() },
                popEnterTransition = { PulseBleMotion.screenPopEnterTransition() },
            ) {
                val scannerState by scannerViewModel.uiState.collectAsStateWithLifecycle()
                ScannerScreen(
                    state = scannerState,
                    onToggleScan = { scannerViewModel.toggleScanning() },
                    onSearchQueryChange = { scannerViewModel.onSearchQueryChanged(it) },
                    onMinRssiChange = { scannerViewModel.onMinRssiThresholdChanged(it) },
                    onDeviceClick = { mac ->
                        navController.navigate(NavScreen.Radar.createRoute(mac))
                    },
                    onEnableBluetoothClick = onEnableBluetooth,
                    onRequestPermissionsClick = onRequestPermissions,
                    onDismissError = { scannerViewModel.dismissError() },
                    onUpdateCustomName = { mac, name -> scannerViewModel.updateCustomName(mac, name) },
                    onOpenSettingsClick = { showPreferencesSheet = true },
                )
            }

            composable(
                route = NavScreen.Radar.route,
                arguments = listOf(
                    navArgument("macAddress") {
                        type = NavType.StringType
                    },
                ),
                enterTransition = { PulseBleMotion.screenEnterTransition() },
                exitTransition = { PulseBleMotion.screenExitTransition() },
                popEnterTransition = { PulseBleMotion.screenPopEnterTransition() },
                popExitTransition = { PulseBleMotion.screenPopExitTransition() },
            ) {
                val radarViewModel: RadarViewModel = hiltViewModel()
                val radarState by radarViewModel.uiState.collectAsStateWithLifecycle()

                RadarScreen(
                    state = radarState,
                    onBackClick = { navController.popBackStack() },
                    onUpdateCustomName = { name -> radarViewModel.updateCustomName(name) },
                )
            }

            composable(
                route = NavScreen.History.route,
                enterTransition = { PulseBleMotion.paneEnterTransition() },
                exitTransition = { PulseBleMotion.screenExitTransition() },
                popEnterTransition = { PulseBleMotion.screenPopEnterTransition() },
            ) {
                val historyViewModel: HistoryViewModel = hiltViewModel()
                val historyState by historyViewModel.uiState.collectAsStateWithLifecycle()

                HistoryScreen(
                    state = historyState,
                    onSearchQueryChange = { historyViewModel.onSearchQueryChanged(it) },
                    onTrackDeviceClick = { mac ->
                        scannerViewModel.startScanning()
                        navController.navigate(NavScreen.Radar.createRoute(mac))
                    },
                    onDeleteDeviceClick = { mac -> historyViewModel.deleteDevice(mac) },
                    onClearAllHistoryClick = { historyViewModel.clearAllHistory() },
                    onOpenSettingsClick = { showPreferencesSheet = true },
                )
            }
        }
    }

    if (showPreferencesSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPreferencesSheet = false },
            sheetState = sheetState,
            containerColor = colorScheme.surfaceContainerLow,
        ) {
            PreferencesSheetContent(
                preferences = preferences,
                onThemeModeChange = onThemeModeChange,
                onDynamicColorChange = onDynamicColorChange,
                onHapticEnabledChange = onHapticEnabledChange,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PreferencesSheetContent(
    preferences: PulsePreferences,
    onThemeModeChange: (PulseThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onHapticEnabledChange: (Boolean) -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val modes = listOf(
        PulseThemeMode.SYSTEM to "Sistem",
        PulseThemeMode.LIGHT to "Terang",
        PulseThemeMode.DARK to "Gelap",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Preferensi",
            style = MaterialTheme.typography.titleLarge,
            color = colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )

        PulseSectionHeader(title = "Tampilan")

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            modes.forEachIndexed { index, (mode, label) ->
                SegmentedButton(
                    selected = preferences.themeMode == mode,
                    onClick = { onThemeModeChange(mode) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size),
                    label = { Text(text = label) },
                )
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PreferenceToggleRow(
                title = "Warna Dinamis (Material You)",
                subtitle = "Ikuti palet warna wallpaper perangkat",
                checked = preferences.dynamicColor,
                onCheckedChange = onDynamicColorChange,
            )
        }

        HorizontalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.5f))

        PulseSectionHeader(title = "Radar & Pelacakan")

        PreferenceToggleRow(
            title = "Getaran Haptik Proximity",
            subtitle = "Pulsa getaran otomatis saat mendekati beacon di tampilan Radar",
            checked = preferences.hapticEnabled,
            onCheckedChange = onHapticEnabledChange,
        )

        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun PreferenceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
