# KM4.3 - Live Dashboard

## Project

- Application: H4nY Kernel Manager
- Version: v0.1-alpha
- Developer: H4nY_dev
- Target: Xiaomi Redmi 7 (onclite)
- Date: 2026-12-28
- Status: COMPLETE WITH NOTES

## Architecture

A shared Activity-scoped DiagnosticViewModel connects
the diagnostic repository to the production Dashboard.

Integration path:

DiagnosticRepository
-> DiagnosticViewModel
-> MainActivity
-> H4nYAppScaffold
-> H4nYNavHost
-> DashboardScreen

## Implemented functionality

- Dynamic kernel and device identification
- Root access diagnostics
- BakaSU Manager version and build detection
- BakaSU Manager launch action
- SUSFS build metadata presentation
- Separate SUSFS runtime status
- SELinux runtime diagnostics
- Capability-based integration compatibility
- RAM utilization
- Battery charge level
- Battery temperature
- Manual diagnostic refresh
- Manual root verification and recheck
- Automatic root verification at startup

## Automatic root detection

Automatic verification is initiated once during
DiagnosticViewModel initialization.

The previous Dashboard-triggered initial refresh
was removed to avoid redundant diagnostic operations.

Root verification remains available manually.

Automatic verification does not grant root access.
Authorization remains controlled by BakaSU Manager.

Root results represent the latest verification,
not continuous authorization monitoring.

## Visual identity

- Original Dashboard design retained
- H4nY Core Neon branding retained
- Pure Black, Dark, White and System themes
- English and Czech localization
- Responsive metric layout
- Performance profiles remain unavailable

## Validation

### Initial Live Dashboard

- PASS: 17
- FAIL: 0
- SKIP: 1

The skipped test concerned the previous startup
root verification behavior, which was subsequently
replaced by automatic root detection.

Initial cold start: 1284 ms.
Initial PSS: 85431 KiB.

### Automatic root detection

| Test | Result |
|---|---|
| Automatic verification after restart | PASS |
| Automatic SELinux detection | PASS |
| Automatic compatibility evaluation | PASS |
| Manual root recheck | PASS |
| Navigation stability | PASS |
| Theme and language stability | PASS |
| Operation without root authorization | PASS |
| Recovery after root authorization | PASS |

Total: 8 PASS, 0 FAIL.

### Final build

- Build duration: 15 seconds
- Gradle tasks: 35
- Executed tasks: 10
- Up-to-date tasks: 25
- APK archive integrity: PASS
- Installation: PASS
- Launch state: WARM
- Launch duration: 1368 ms
- PSS: 75525 KiB
- RSS: 168240 KiB
- Swap PSS: 235 KiB
- Crash buffer: empty

## Known limitations

- CPU utilization is not connected yet.
- SUSFS runtime remains independently unverified.
- Integration compatibility is not a guarantee of
  complete kernel compatibility.
- Root verification is not continuous monitoring.
- Absence of redundant root requests was assessed
  through source design and visible behavior.
- Continuous metric sampling and history are pending.
- Final launch timing represents a warm start.
- Performance profile controls remain unavailable.

## Safety

No kernel parameters were modified.
No SELinux policy changes were performed.
No root authorization was granted automatically.

## Next milestone

KM4.4 - CPU Diagnostics

Designed for Redmi 7.

Built with precision. Developed with passion.

## Validated APK SHA-256

`ce8102f741d58ba95c240659ebda8cca4a46f60a25a0437fb6533e61c3a58815`
