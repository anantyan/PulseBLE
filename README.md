<h1 align="center">PulseBLE</h1>

<p align="center">
  <b>Scan, identify, estimate distance, and track nearby Bluetooth Low Energy (BLE) devices in real time.</b><br>
  A native Kotlin &amp; Jetpack Compose Android application structured with multi-module Clean Architecture,<br>
  EMA-smoothed RSSI signal telemetry, a tactical proximity radar, and offline Room device history.
</p>

<p align="center">
  <img alt="Kotlin 2.3" src="https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?style=flat-square&logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Compose-Material%203-1B6B56?style=flat-square&logo=jetpackcompose&logoColor=white">
  <img alt="AGP 9.0.1" src="https://img.shields.io/badge/AGP-9.0.1-3ddc84?style=flat-square&logo=android&logoColor=white">
  <img alt="Android 7.0+ (API 24–35)" src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024%E2%80%9335)-3ddc84?style=flat-square&logo=android&logoColor=white">
  <img alt="License: MIT" src="https://img.shields.io/badge/license-MIT-3a3a3a?style=flat-square">
  <br>
  <a href="https://github.com/anantyan/PulseBLE/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/anantyan/PulseBLE/actions/workflows/ci.yml/badge.svg"></a>
  <a href="https://github.com/anantyan/PulseBLE/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/anantyan/PulseBLE?style=flat-square&color=1B6B56"></a>
</p>

<p align="center">
  <a href="#features">Features</a> ·
  <a href="#screenshots">Screenshots</a> ·
  <a href="#architecture">Architecture</a> ·
  <a href="#permissions--privacy">Permissions &amp; privacy</a> ·
  <a href="#build--verify">Build &amp; verify</a> ·
  <a href="#downloads">Downloads</a> ·
  <a href="#license">License</a>
</p>

<br>

> [!NOTE]
> **100% local &amp; offline-first.** PulseBLE has no backend, no analytics, no telemetry, and does not request the `INTERNET` permission. All scan history, custom device aliases, and preferences stay strictly on your device.

<br>

<table>
  <tr>
    <td width="25%" valign="top">
      <h3>📡 Live BLE Scanner</h3>
      Low-latency Bluetooth LE scanning with real-time RSSI sorting, Bluetooth SIG vendor &amp; EIR name resolution, scroll-anchored list updates, instant search, and persisted RSSI threshold filtering.
    </td>
    <td width="25%" valign="top">
      <h3>🎯 Tactical Radar &amp; Haptics</h3>
      Concentric 5-ring radar view, 360° sweep beam, EMA-filtered distance estimation, live packet-rate &amp; jitter metrics, RSSI sparkline chart, and optional zone-based haptic proximity pings.
    </td>
    <td width="25%" valign="top">
      <h3>🧱 Multi-Module Clean Arch</h3>
      Pure Kotlin JVM <code>:core:model</code> domain layer separated from <code>:core:ble</code>, <code>:core:database</code> (Room), <code>:core:datastore</code>, <code>:core:ui</code>, and isolated feature modules wired with Hilt.
    </td>
    <td width="25%" valign="top">
      <h3>🎨 Material 3 Craft</h3>
      Curated Emerald-Sage Light &amp; Soft Charcoal-Green Dark palettes with optional Material You dynamic color, tabular monospace telemetry figures, edge-to-edge system bars, and flicker-free transitions.
    </td>
  </tr>
</table>

<br>

## Features

| Area | What it does |
| :--- | :--- |
| **Live BLE Scanner** | Scans nearby advertising packets via `BluetoothLeScanner` (`SCAN_MODE_LOW_LATENCY`), resolves Android 11+ device aliases, bonded names, raw EIR local names (`0x08`/`0x09`), and manufacturer/service vendor hints (Apple sub-types, Samsung, Xiaomi, Google Fast Pair, Eddystone, ESP32, etc.). |
| **Signal Math &amp; Zones** | Applies an Exponential Moving Average (`α = 0.35`) low-pass filter and Log-Distance Path Loss estimation (`TxPower = -59 dBm`, `n = 2.0`) mapped across 6 discrete proximity zones (`VERY_CLOSE` to `LOST`). |
| **Tactical Radar View** | Concentric 5-ring `Canvas` radar plotting target distance, real-time update rate (`Hz`), signal jitter (`±dB`), a 25-sample RSSI sparkline chart, and toggleable haptic pulses for close proximity. |
| **Offline History (Room)** | Debounced batch persistence (2s) of discovered devices in local SQLite (`Room 2.7.2`) with search, custom device aliases, individual deletion, and clear-all confirmation. |
| **Preferences (DataStore)** | Persists theme mode (`System` / `Light` / `Dark`), Material You dynamic color (Android 12+), minimum RSSI filter threshold, and haptic proximity ping preference in `DataStore Preferences`. |
| **Lifecycle-Aware Scanning** | Automatically pauses BLE scanning in `onStop` and resumes on `onResume` when returning to the foreground, conserving battery while keeping the UI responsive. |

## Screenshots

<p align="center">
  <table>
    <tr>
      <td width="20%" align="center" valign="top">
        <img src="docs/screenshots/01_splash_screen.png" alt="PulseBLE Splash screen" width="100%"><br>
        <sub><b>Splash:</b> animated radar sweep and dynamic version badge.</sub>
      </td>
      <td width="20%" align="center" valign="top">
        <img src="docs/screenshots/02_scanner_screen.png" alt="PulseBLE Scanner screen" width="100%"><br>
        <sub><b>Scanner:</b> live RSSI sorting, search, and threshold filter.</sub>
      </td>
      <td width="20%" align="center" valign="top">
        <img src="docs/screenshots/03_radar_screen.png" alt="PulseBLE Tactical Radar screen" width="100%"><br>
        <sub><b>Radar:</b> concentric range rings, metrics, and RSSI sparkline.</sub>
      </td>
      <td width="20%" align="center" valign="top">
        <img src="docs/screenshots/04_history_screen.png" alt="PulseBLE History screen" width="100%"><br>
        <sub><b>History:</b> offline Room log with quick re-track &amp; delete.</sub>
      </td>
      <td width="20%" align="center" valign="top">
        <img src="docs/screenshots/05_rename_dialog.png" alt="PulseBLE Rename device dialog" width="100%"><br>
        <sub><b>Rename:</b> assign persistent custom aliases to peripherals.</sub>
      </td>
    </tr>
  </table>
</p>

> [!TIP]
> The screenshots above were captured on the previous dark theme prior to the **Material 3 Emerald-Sage Light &amp; Soft Charcoal-Green Dark** redesign. They will be refreshed after the next on-device capture pass.

## Architecture

PulseBLE uses a layered, multi-module Clean Architecture with unidirectional data flow (`StateFlow` + `collectAsStateWithLifecycle`):

```text
PulseBLE/
├── app/                   # Application shell, Hilt root, MainActivity, PulseNavHost, SplashScreen & Preferences sheet
├── core/
│   ├── model/             # Pure Kotlin JVM: BleDevice, ProximityZone, DistanceCalculator, BleCompanyIdentifiers, repository interfaces & use cases
│   ├── ble/               # Android BLE data source (NativeBleScannerDataSource, ScanRecord resolver, Hilt bindings)
│   ├── database/          # Room v2 DB (PulseBleDatabase, DeviceDao, DeviceEntity, DeviceMapper) & BleDeviceRepositoryImpl
│   ├── datastore/         # DataStore Preferences for theme mode, dynamic color, RSSI threshold & haptics
│   └── ui/                # PulseBleTheme (Emerald-Sage/Charcoal), PulseBleMotion, TonalCard, EmptyStateView, SignalBadge, StatusBanner & RenameDeviceDialog
└── feature/
    ├── scanner/           # ScannerScreen, ScannerViewModel, ScannerUiState & BleDeviceCard
    ├── radar/             # RadarScreen, RadarViewModel, ConcentricRadarCanvas, RssiSparklineChart & HapticProximityEngine
    └── history/           # HistoryScreen, HistoryViewModel & HistoryUiState
```

| Module | Type | Responsibility |
| :--- | :--- | :--- |
| `:app` | Android Application | Single-activity host, runtime BLE permission flow, Bluetooth state receiver, Navigation Compose graph, SplashScreen, and Preferences bottom sheet. |
| `:core:model` | Kotlin JVM Library | Zero-Android domain models (`@Immutable`), signal math, EIR name parser, company identifier catalog, preferences contract, repository interfaces, and Hilt-injectable use cases. |
| `:core:ble` | Android Library | `BleScannerDataSource` interface and `NativeBleScannerDataSource` wrapping `BluetoothLeScanner`. |
| `:core:database` | Android Library | Room database, entity mapper, debounced upsert cache, and `BleDeviceRepositoryImpl`. |
| `:core:datastore` | Android Library | `PulsePreferencesDataSource` backed by `androidx.datastore:datastore-preferences`. |
| `:core:ui` | Android Library | Material 3 theme tokens (Light/Dark + optional dynamic color), semantic 6-zone proximity colors, typography with tabular figures, motion specs, and shared Compose components. |
| `:feature:scanner` | Android Library | Live device list with scroll anchoring, search, persisted RSSI slider filter, and rename trigger. |
| `:feature:radar` | Android Library | Target device tracking via `SavedStateHandle`, concentric radar canvas, sparkline chart, jitter/Hz metrics, and haptic feedback engine. |
| `:feature:history` | Android Library | Persistent device log, search filter, single delete, clear-all dialog, and re-track navigation. |

**Toolchain:** AGP `9.0.1` · Kotlin `2.3.20` · KSP `2.3.12` · Gradle `9.1.0` · JVM `17` · Compose BOM `2025.12.01` · Hilt `2.60.1` · Room `2.7.2` · DataStore `1.1.7` · Navigation Compose `2.8.9`.

## Permissions & privacy

- **Bluetooth LE (`BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`)** on Android 12+ (API 31+) with `neverForLocation` flag set on `BLUETOOTH_SCAN`.
- **Legacy Bluetooth &amp; Location (`BLUETOOTH`, `BLUETOOTH_ADMIN`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`)** for BLE scanning compatibility on Android 7.0–11 (API 24–30).
- **Haptics (`VIBRATE`)** for optional close-proximity pulses in the Radar view.
- **No `INTERNET` permission** and `android:allowBackup="false"` so discovered device addresses and custom aliases stay strictly local.

## Build & verify

### Prerequisites

- **JDK 17** and **Android SDK** (`compileSdk = 36`, `targetSdk = 35`, `minSdk = 24`)

### Commands

```sh
git clone https://github.com/anantyan/PulseBLE.git
cd PulseBLE

# Run unit tests (JVM domain + Android modules) and Android Lint
./gradlew :core:model:test testDebugUnitTest lint --no-daemon --console=plain

# Build Debug and minified R8 Release APKs
./gradlew assembleDebug assembleRelease --no-daemon --console=plain
```

On Windows PowerShell, replace `./gradlew` with `.\gradlew.bat`.

## Downloads

Pre-built APKs are published on GitHub Releases via [`.github/workflows/release.yml`](.github/workflows/release.yml) whenever CI passes on `main` (or via manual `workflow_dispatch`). Check the [latest release](https://github.com/anantyan/PulseBLE/releases/latest) or browse [all releases](https://github.com/anantyan/PulseBLE/releases).

| Asset | Notes |
| :--- | :--- |
| `PulseBLE-<ver>-release.apk` | Minified &amp; resource-shrunk release build (R8 enabled). Falls back to debug signing when signing secrets are not set. |
| `PulseBLE-<ver>-debug.apk` | Debuggable build for local inspection and testing. |
| `SHA256SUMS.txt` | SHA-256 checksums for every APK in the release. |

Verify a downloaded APK:

```sh
sha256sum -c SHA256SUMS.txt
```

### Optional release signing secrets

Configure these repository secrets under **Settings → Secrets and variables → Actions** to sign release APKs with your own keystore (never commit keystores to Git):

- `SIGNING_KEYSTORE_BASE64`
- `SIGNING_KEYSTORE_PASSWORD`
- `SIGNING_KEY_ALIAS`
- `SIGNING_KEY_PASSWORD`

## License

Released under the [MIT License](LICENSE).
