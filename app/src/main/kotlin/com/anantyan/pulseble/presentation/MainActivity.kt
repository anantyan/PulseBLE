package com.anantyan.pulseble.presentation

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.anantyan.pulseble.core.model.PulsePreferences
import com.anantyan.pulseble.core.model.PulseThemeMode
import com.anantyan.pulseble.core.model.repository.PulsePreferencesRepository
import com.anantyan.pulseble.core.ui.theme.PulseBleTheme
import com.anantyan.pulseble.feature.scanner.ScannerViewModel
import com.anantyan.pulseble.presentation.navigation.PulseNavHost
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferencesRepository: PulsePreferencesRepository

    private val scannerViewModel: ScannerViewModel by viewModels()

    private val bluetoothAdapter: BluetoothAdapter?
        get() = (getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter

    private val bluetoothEnableLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        checkBluetoothStatus()
        if (bluetoothAdapter?.isEnabled == true && hasRequiredPermissions()) {
            scannerViewModel.startScanning()
        }
    }

    private val showSettingsDialog = mutableStateOf(false)
    private var hasRequestedPermissionsOnce = false

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        scannerViewModel.setPermissionsGranted(allGranted)
        checkBluetoothStatus()
        if (allGranted) {
            if (bluetoothAdapter?.isEnabled == true) {
                scannerViewModel.startScanning()
            }
        } else {
            val anyPermanentlyDenied = getRequiredPermissions().any { perm ->
                ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED &&
                    !shouldShowRequestPermissionRationale(perm)
            }
            if (anyPermanentlyDenied && hasRequestedPermissionsOnce) {
                showSettingsDialog.value = true
            }
        }
    }

    private val bluetoothStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == BluetoothAdapter.ACTION_STATE_CHANGED) {
                val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                scannerViewModel.setBluetoothEnabled(state == BluetoothAdapter.STATE_ON)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        lifecycle.addObserver(
            object : DefaultLifecycleObserver {
                override fun onResume(owner: LifecycleOwner) {
                    checkPermissionsAndBluetooth()
                    scannerViewModel.onAppForegrounded()
                }

                override fun onStop(owner: LifecycleOwner) {
                    scannerViewModel.onAppBackgrounded()
                }
            },
        )

        registerReceiver(bluetoothStateReceiver, IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED))

        val preferencesState = preferencesRepository.preferences.stateIn(
            scope = lifecycleScope,
            started = SharingStarted.Eagerly,
            initialValue = PulsePreferences(),
        )

        setContent {
            val prefs by preferencesState.collectAsStateWithLifecycle()
            val darkTheme = when (prefs.themeMode) {
                PulseThemeMode.SYSTEM -> isSystemInDarkTheme()
                PulseThemeMode.LIGHT -> false
                PulseThemeMode.DARK -> true
            }

            val lastSystemBarDark = remember { arrayOfNulls<Boolean>(1) }
            SideEffect {
                if (lastSystemBarDark[0] != darkTheme) {
                    lastSystemBarDark[0] = darkTheme
                    val barStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                    enableEdgeToEdge(
                        statusBarStyle = barStyle,
                        navigationBarStyle = barStyle,
                    )
                }
            }

            PulseBleTheme(
                darkTheme = darkTheme,
                dynamicColor = prefs.dynamicColor,
            ) {
                PulseNavHost(
                    scannerViewModel = scannerViewModel,
                    preferences = prefs,
                    onThemeModeChange = { mode ->
                        lifecycleScope.launch { preferencesRepository.setThemeMode(mode) }
                    },
                    onDynamicColorChange = { enabled ->
                        lifecycleScope.launch { preferencesRepository.setDynamicColor(enabled) }
                    },
                    onHapticEnabledChange = { enabled ->
                        lifecycleScope.launch { preferencesRepository.setHapticEnabled(enabled) }
                    },
                    onEnableBluetooth = ::requestEnableBluetooth,
                    onRequestPermissions = ::requestRequiredPermissions,
                )

                if (showSettingsDialog.value) {
                    AlertDialog(
                        onDismissRequest = { showSettingsDialog.value = false },
                        title = { Text("Izin Aplikasi Dibutuhkan") },
                        text = {
                            Text(
                                "PulseBLE membutuhkan izin Bluetooth untuk memindai sinyal beacon di sekitar. " +
                                    "Harap aktifkan izin secara manual melalui Pengaturan Aplikasi.",
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    showSettingsDialog.value = false
                                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.fromParts("package", packageName, null)
                                    }
                                    startActivity(intent)
                                },
                            ) {
                                Text("Buka Pengaturan")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showSettingsDialog.value = false }) {
                                Text("Batal")
                            }
                        },
                    )
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(bluetoothStateReceiver)
        } catch (_: Exception) {
            // Safe ignore if receiver was not registered
        }
    }

    private fun checkPermissionsAndBluetooth() {
        scannerViewModel.setPermissionsGranted(hasRequiredPermissions())
        checkBluetoothStatus()
    }

    private fun checkBluetoothStatus() {
        scannerViewModel.setBluetoothEnabled(bluetoothAdapter?.isEnabled == true)
    }

    private fun hasRequiredPermissions(): Boolean = getRequiredPermissions().all {
        ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED
    }

    private fun getRequiredPermissions(): Array<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT,
            )
        } else {
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
            )
        }

    private fun requestRequiredPermissions() {
        val anyPermanentlyDenied = getRequiredPermissions().any { perm ->
            ContextCompat.checkSelfPermission(this, perm) != PackageManager.PERMISSION_GRANTED &&
                !shouldShowRequestPermissionRationale(perm)
        }
        if (hasRequestedPermissionsOnce && anyPermanentlyDenied) {
            showSettingsDialog.value = true
        } else {
            hasRequestedPermissionsOnce = true
            permissionLauncher.launch(getRequiredPermissions())
        }
    }

    private fun requestEnableBluetooth() {
        try {
            bluetoothEnableLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
        } catch (_: Exception) {
            // Intent not supported on some emulators
        }
    }
}
