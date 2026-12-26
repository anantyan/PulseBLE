package com.anantyan.pulseble.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
import com.anantyan.pulseble.core.ui.motion.PulseBleMotion
import com.anantyan.pulseble.feature.history.HistoryScreen
import com.anantyan.pulseble.feature.history.HistoryViewModel
import com.anantyan.pulseble.feature.radar.RadarScreen
import com.anantyan.pulseble.feature.radar.RadarViewModel
import com.anantyan.pulseble.feature.scanner.ScannerScreen
import com.anantyan.pulseble.feature.scanner.ScannerViewModel
import com.anantyan.pulseble.presentation.settings.SettingsScreen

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
    val showBottomBar = currentRoute == NavScreen.Scanner.route ||
        currentRoute == NavScreen.History.route ||
        currentRoute == NavScreen.Settings.route
    val colorScheme = MaterialTheme.colorScheme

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
            startDestination = NavScreen.Scanner.route,
            modifier = Modifier.padding(innerPadding),
        ) {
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
                )
            }

            composable(
                route = NavScreen.Settings.route,
                enterTransition = { PulseBleMotion.paneEnterTransition() },
                exitTransition = { PulseBleMotion.screenExitTransition() },
                popEnterTransition = { PulseBleMotion.screenPopEnterTransition() },
            ) {
                SettingsScreen(
                    preferences = preferences,
                    onThemeModeChange = onThemeModeChange,
                    onDynamicColorChange = onDynamicColorChange,
                    onHapticEnabledChange = onHapticEnabledChange,
                )
            }
        }
    }
}
