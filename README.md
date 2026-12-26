<p align="center">
  <img src="docs/brand/pulseble-icon.svg" width="112" height="112" alt="PulseBLE icon: concentric radar rings with a Bluetooth symbol">
</p>

<h1 align="center">PulseBLE</h1>

<p align="center">
  <b>Offline-first Android Bluetooth LE forensic scanner, RF proximity radar, and local device discovery logger.</b><br>
  Part of a privacy-first mobile digital forensics toolkit alongside <a href="https://github.com/anantyan/WaVault">WaVault</a> —<br>
  built with Kotlin, Jetpack Compose, Material 3, and multi-module Clean Architecture.
</p>

<p align="center">
  <img alt="Kotlin 2.3" src="https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?style=flat-square&logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Compose-Material%203-1B6B56?style=flat-square&logo=jetpackcompose&logoColor=white">
  <img alt="AGP 9.0.1" src="https://img.shields.io/badge/AGP-9.0.1-3ddc84?style=flat-square&logo=android&logoColor=white">
  <img alt="Android 7.0+ (API 24–35)" src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024%E2%80%9335)-3ddc84?style=flat-square&logo=android&logoColor=white">
  <img alt="Digital Forensics" src="https://img.shields.io/badge/Focus-Digital%20Forensics-28665E?style=flat-square">
  <img alt="License: MIT" src="https://img.shields.io/badge/license-MIT-3a3a3a?style=flat-square">
  <br>
  <a href="https://github.com/anantyan/PulseBLE/actions/workflows/ci.yml"><img alt="CI" src="https://github.com/anantyan/PulseBLE/actions/workflows/ci.yml/badge.svg"></a>
  <a href="https://github.com/anantyan/PulseBLE/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/anantyan/PulseBLE?style=flat-square&color=1B6B56"></a>
</p>

<p align="center">
  <a href="#digital-forensics--field-use-cases">Forensics use cases</a> ·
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
> **100% local, air-gapped &amp; offline-first.** PulseBLE has no backend, no analytics, no telemetry, and does not request the `INTERNET` permission (`android:allowBackup="false"`). Every discovered BLE peripheral, custom alias, and preference stays strictly on the examiner's device.

<br>

<table>
  <tr>
    <td width="25%" valign="top">
      <h3>🔎 Forensic BLE Triage</h3>
      Capture nearby advertising packets with zero network exposure. Resolve raw EIR local names (<code>0x08</code>/<code>0x09</code>), Android aliases, bonded names, and Bluetooth SIG vendor identifiers.
    </td>
    <td width="25%" valign="top">
      <h3>🎯 RF Proximity Radar</h3>
      Concentric 5-ring radar canvas, 360° sweep beam, EMA-filtered distance estimation, live packet-rate (<code>Hz</code>) &amp; jitter (<code>±dB</code>) metrics, RSSI sparkline, and optional haptic pings.
    </td>
    <td width="25%" valign="top">
      <h3>🧱 Multi-Module Clean Arch</h3>
      Pure Kotlin JVM <code>:core:model</code> domain layer separated from <code>:core:ble</code>, <code>:core:database</code> (Room), <code>:core:datastore</code>, <code>:core:ui</code>, and isolated feature modules wired with Hilt.
    </td>
    <td width="25%" valign="top">
      <h3>🎨 Material 3 Craft</h3>
      Curated Emerald-Sage Light &amp; Soft Charcoal-Green Dark palettes with optional Material You dynamic color, direct launch to Scanner, and a 3-tab bottom bar (<code>Scanner</code>, <code>Riwayat</code>, <code>Setelan</code>).
    </td>
  </tr>
</table>

<br>

## Digital Forensics &amp; Field Use Cases

PulseBLE is designed as a lightweight companion for **mobile digital forensics, incident response, and physical RF sweeps** — pairing with [WaVault](https://github.com/anantyan/WaVault) (offline WhatsApp archive analysis) to keep field evidence strictly on-device:

- **RF Site Triage &amp; Peripheral Discovery:** Rapidly enumerate active Bluetooth LE devices, IoT hardware, smartwear, ESP32/embedded transmitters, and beacon broadcasts in a controlled room or vehicle without cloud lookups.
- **Rogue Tracker &amp; Concealed Beacon Localization:** Identify suspicious Apple Find My / AirTag-class, Samsung, Xiaomi, Google Fast Pair, and Eddystone advertisements, then switch to the Radar view with EMA-smoothed RSSI sparklines and haptic pulses to physically close in on the source.
- **Offline Evidence Hygiene:** Runs without `INTERNET` permission, disables Android cloud backup (`allowBackup="false"`), uses `BLUETOOTH_SCAN` with `neverForLocation` on Android 12+, and stores sightings locally in SQLite (Room) with persistent examiner aliases for field labeling.

## Features

| Area | What it does |
| :--- | :--- |
| **Live BLE Scanner** | Scans nearby advertising packets via `BluetoothLeScanner` (`SCAN_MODE_LOW_LATENCY`), resolves Android 11+ aliases, bonded names, raw EIR local names (`0x08`/`0x09`), and manufacturer/service vendor hints, with scroll-anchored RSSI sorting, search, and persisted threshold filtering. |
| **Signal Math &amp; Zones** | Applies an Exponential Moving Average (`α = 0.35`) low-pass filter and Log-Distance Path Loss estimation (`TxPower = -59 dBm`, `n = 2.0`) mapped across 6 proximity zones (`VERY_CLOSE` to `LOST`). |
| **Tactical Radar View** | Concentric 5-ring `Canvas` radar plotting target distance, real-time update rate (`Hz`), signal jitter (`±dB`), a 25-sample RSSI sparkline chart, and toggleable haptic pulses for close proximity. |
| **Offline History (Room)** | Debounced batch persistence (2s) of discovered devices in local SQLite (`Room 2.7.2`) with search, custom forensic aliases, individual deletion, and clear-all confirmation. |
| **Dedicated Settings Tab** | Bottom navigation `Setelan` screen persisting theme mode (`System` / `Light` / `Dark`), Material You dynamic color (Android 12+), haptic proximity feedback, and offline forensic/privacy metadata via `DataStore Preferences`. |
| **Direct Launch &amp; Lifecycle Safety** | Opens straight into the Scanner (no blocking splash delay) and automatically pauses BLE scanning in `onStop` and resumes on `onResume`. |

## Screenshots

<p align="center">
  <table>
    <tr>
      <td width="25%" align="center" valign="top">
        <img src="docs/screenshots/02_scanner_screen.png" alt="PulseBLE Scanner screen" width="100%"><br>
        <sub><b>Scanner:</b> live RSSI sorting, search, and threshold filter.</sub>
      </td>
      <td width="25%" align="center" valign="top">
        <img src="docs/screenshots/03_radar_screen.png" alt="PulseBLE Tactical Radar screen" width="100%"><br>
        <sub><b>Radar:</b> concentric range rings, metrics, and RSSI sparkline.</sub>
      </td>
      <td width="25%" align="center" valign="top">
        <img src="docs/screenshots/04_history_screen.png" alt="PulseBLE History screen" width="100%"><br>
        <sub><b>History:</b> offline Room log with quick re-track &amp; delete.</sub>
      </td>
      <td width="25%" align="center" valign="top">
        <img src="docs/screenshots/05_rename_dialog.png" alt="PulseBLE Rename device dialog" width="100%"><br>
        <sub><b>Rename:</b> assign persistent forensic labels to peripherals.</sub>
      </td>
    </tr>
  </table>
</p>

> [!TIP]
> The screenshots above were captured on the previous dark theme prior to the **Material 3 Emerald-Sage Light &amp; Soft Charcoal-Green Dark** redesign and 3-tab bottom navigation (`Scanner`, `Riwayat`, `Setelan`). They will be refreshed after the next on-device capture pass.

## Architecture

PulseBLE uses a layered, multi-module Clean Architecture with unidirectional data flow (`StateFlow` + `collectAsStateWithLifecycle`) and launches directly into the Scanner screen:

```text
PulseBLE/
├── app/                   # Application shell, Hilt root, MainActivity, PulseNavHost (3-tab bottom bar) & SettingsScreen
├── core/
│   ├── model/             # Pure Kotlin JVM: BleDevice, ProximityZone, DistanceCalculator, BleCompanyIdentifiers, repository interfaces & use cases
│   ├── ble/               # Android BLE data source (NativeBleScannerDataSource, ScanRecord resolver, Hilt bindings)
│   ├── database/          # Room v2 DB (PulseBleDatabase, DeviceDao, DeviceEntity, DeviceMapper) & BleDeviceRepositoryImpl
│   ├── datastore/         # DataStore Preferences for theme mode, dynamic color, RSSI threshold & haptics
│   └── ui/                # PulseBleTheme (Emerald-Sage/Charcoal), PulseBleMotion, TonalCard, EmptyStateView, SignalBadge, StatusBanner & RenameDeviceDialog
├── feature/
│   ├── scanner/           # ScannerScreen, ScannerViewModel, ScannerUiState & BleDeviceCard
│   ├── radar/             # RadarScreen, RadarViewModel, ConcentricRadarCanvas, RssiSparklineChart & HapticProximityEngine
│   └── history/           # HistoryScreen, HistoryViewModel & HistoryUiState
└── docs/
    ├── brand/             # Custom Bluetooth + Radar SVG launcher icon
    └── screenshots/       # App preview images
```

| Module | Type | Responsibility |
| :--- | :--- | :--- |
| `:app` | Android Application | Single-activity host, runtime BLE permission flow, Bluetooth state receiver, 3-tab Navigation Compose graph (`Scanner`, `History`, `Settings`), and `SettingsScreen`. |
| `:core:model` | Kotlin JVM Library | Zero-Android domain models (`@Immutable`), signal math, EIR name parser, company identifier catalog, preferences contract, repository interfaces, and Hilt-injectable use cases. |
| `:core:ble` | Android Library | `BleScannerDataSource` interface and `NativeBleScannerDataSource` wrapping `BluetoothLeScanner`. |
| `:core:database` | Android Library | Room database, entity mapper, debounced upsert cache, and `BleDeviceRepositoryImpl`. |
| `:core:datastore` | Android Library | `PulsePreferencesDataSource` backed by `androidx.datastore:datastore-preferences`. |
| `:core:ui` | Android Library | Material 3 theme tokens (Light/Dark + optional dynamic color), semantic 6-zone proximity colors, typography with tabular figures, motion specs, and shared Compose components. |
| `:feature:scanner` | Android Library | Live device list with scroll anchoring, search, persisted RSSI slider filter, and rename trigger. |
| `:feature:radar` | Android Library | Target device tracking via `SavedStateHandle`, concentric radar canvas, sparkline chart, jitter/Hz metrics, and haptic feedback engine. |
| `:feature:history` | Android Library | Persistent device log, search filter, single delete, clear-all dialog, and re-track navigation. |

**Toolchain:** AGP `9.0.1` · Kotlin `2.3.20` · KSP `2.3.12` · Gradle `9.1.0` · JVM `17` · Compose BOM `2025.12.01` · Hilt `2.60.1` · Room `2.7.2` · DataStore `1.1.7` · Navigation Compose `2.8.9`.

## Permissions &amp; privacy

- **Bluetooth LE (`BLUETOOTH_SCAN`, `BLUETOOTH_CONNECT`)** on Android 12+ (API 31+) with `neverForLocation` flag set on `BLUETOOTH_SCAN`.
- **Legacy Bluetooth &amp; Location (`BLUETOOTH`, `BLUETOOTH_ADMIN`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`)** for BLE scanning compatibility on Android 7.0–11 (API 24–30).
- **Haptics (`VIBRATE`)** for optional close-proximity pulses in the Radar view.
- **No `INTERNET` permission** and `android:allowBackup="false"` so discovered device addresses and custom labels remain air-gapped on the device.

## Build &amp; verify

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
