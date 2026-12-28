# KM3.2 - Application Navigation

## Project Information

- Project: H4nY Kernel Manager
- Version: v0.1-alpha
- Developer: H4nY_dev
- Validation date: 2026-12-27
- Status: Completed with performance observations

## Architecture

- NavigationDestination
- NavigationIcons
- H4nYBottomNavigationBar
- H4nYScreenLayout
- H4nYNavHost
- H4nYAppScaffold
- MainActivity integration

## Application Screens

1. Dashboard
2. CPU
3. RAM
4. Battery
5. Settings

All screens use the shared application layout.
The bottom navigation bar uses custom vector icons.

Navigation supports single-top behavior, destination
state saving and restoration, and centralized insets.

## Theme Integration

- Pure Black Theme (default)
- Dark Theme
- White Theme
- System default

Theme preferences are persisted using Jetpack DataStore.

## Build Information

- Build type: Debug
- Build duration: 17 seconds
- APK size: approximately 36 MiB
- Version code: 1
- Version name: 0.1-alpha
- Minimum SDK: 28
- Target SDK: 36
- Compile SDK: 36
- Signature scheme: APK Signature Scheme v2
- Signing key: Android Debug RSA 2048

APK SHA256:

03a8d28fbd1ed9947b23cc66bcd2e00d80c13007295771e080a0b69115be9801

## Test Device

- Device: Xiaomi Redmi 7
- Codename: onclite
- Android: 17
- Kernel: 4.9.337-H4nY-v0.2-dev-ge9588aa25128
- Display: 720 x 1520

## Functional Validation

| Test group | Result |
|------------|--------|
| Debug APK Build | PASS |
| ADB Installation | PASS |
| Navigation Functional Test | 15/15 PASS |
| Theme and State Validation | 15/15 PASS |
| Theme Persistence | PASS |
| Visual Validation | PASS |
| Stability Validation | PASS with performance observations |

No functional failures were reported.

White Theme persistence was confirmed after force-stop
and application relaunch.

Cold launch TotalTime: 2171 ms.

## Stability Observations

- Crash buffer: empty
- Application crash events: none reported
- ANR events: none reported
- Historical exits: 9
- Force stop: 2
- Remove task: 6
- Package updated: 1

## Memory Baseline

| Metric | Value |
|--------|-------|
| Total PSS | 75140 KiB |
| Total RSS | 172968 KiB |
| Total Swap PSS | 228 KiB |
| Java Heap PSS | 13736 KiB |
| Native Heap PSS | 9496 KiB |
| Graphics PSS | 1752 KiB |
| Activities | 2 |
| ViewRootImpl | 2 |

This is a single debug-build memory snapshot.
Memory leak testing remains pending.

## Graphics Baseline

| Metric | Value |
|--------|-------|
| Total frames | 201 |
| Janky frames | 21 |
| Janky frames percentage | 10.45% |
| Frame P50 | 16 ms |
| Frame P90 | 28 ms |
| Frame P95 | 40 ms |
| Frame P99 | 400 ms |
| GPU P50 | 10 ms |
| GPU P95 | 17 ms |
| GPU P99 | 22 ms |
| Missed Vsync | 4 |
| Slow UI thread | 14 |
| High input latency | 155 |
| Slow bitmap uploads | 0 |

Rendering pipeline: Skia (OpenGL).

The measurements include application startup and
are not a controlled performance benchmark.

Performance optimization is deferred to KM3.7.

## Visual Validation

Five Pure Black screenshots were collected:

- 01-Dashboard.png
- 02-CPU.png
- 03-RAM.png
- 04-Battery.png
- 05-Settings.png

All original screenshots use 720 x 1520 PNG format.

The About section is only partially visible in the
Settings screenshot. Scrolling was functionally tested.

## Known Limitations

- Live diagnostics are not connected.
- Kernel configuration controls are unavailable.
- Kernel profiles are not implemented.
- Launcher icon is not implemented.
- FoundationScreen was removed during KM3.3l component integration.
- Shared card components require consolidation.
- Full device reboot validation remains deferred.
- Long-term stability testing remains pending.
- Controlled rendering benchmarks remain pending.
- Memory lifecycle requires further investigation.
- Visual validation across additional devices is pending.

## Safety

No kernel parameters were modified.
No root permissions were requested by the application.
No device reboot was performed.

## Next Milestone

KM3.3 - Reusable UI Components
