# KM3 - GUI & Theme System

## Project information

- Application: H4nY Kernel Manager
- Version: v0.1-alpha
- Developer: H4nY_dev
- Target: Xiaomi Redmi 7 (onclite)
- Date: 2026-12-28
- Status: COMPLETE WITH NOTES

## Completed milestones

| Stage | Description | Status |
| --- | --- | --- |
| KM3.1 | Theme Engine | COMPLETE |
| KM3.2 | Application Navigation | COMPLETE |
| KM3.3 | Reusable UI Components | COMPLETE WITH NOTES |
| KM3.4 | Dashboard | COMPLETE |
| KM3.5 | CPU, RAM & Battery | COMPLETE |
| KM3.6 | Settings & Appearance | COMPLETE |
| KM3.7 | Visual Optimization | COMPLETE WITH NOTES |
| KM3.8 | Device Testing | COMPLETE WITH NOTES |
| KM3.9 | Documentation & Git | COMPLETION |
| KM3.10 | Branding & Visual Identity | COMPLETE WITH NOTES |
| KM3.11 | Localization & Language System | COMPLETE WITH NOTES |

## GUI architecture

- Native Android application.
- Kotlin and Jetpack Compose.
- Material 3 design system.
- Shared design tokens and reusable components.
- Persistent application preferences.
- Five primary navigation destinations.
- Responsive layouts and enlarged font support.

## Application screens

- Dashboard
- CPU
- RAM
- Battery
- Settings

## Theme system

- Pure Black (default)
- Dark
- White
- System

## Localization

- English (default)
- Czech
- Persistent explicit language selection.
- Android resource-based translations.
- Locale-aware numeric formatting.
- Localized chart timestamps and plural resources.

Bilingual validation: 22/22 manual checks passed.

## Visual identity

- H4nY Core Neon - Video Edition.
- Dashboard and About branding.
- Transparent in-app logo assets.
- Adaptive and legacy launcher icons.
- Monochrome launcher resources.
- Launcher label: H4nY KM.
- Application name: H4nY Kernel Manager.

Designed for Redmi 7.

Built with precision. Developed with passion.

## Device validation - KM3.8a

- Device: Xiaomi Redmi 7 (onclite)
- Architecture: arm64-v8a
- Android: 17
- API level: 37
- ROM: LineageOS 24.0 by hadad
- Kernel: 4.9.337-H4nY-v0.2-dev-ge9588aa25128
- SELinux: Enforcing
- Display: 720x1520
- Density: 269 dpi
- Font scale: 1.0

Validation results:

- Source integrity: PASS
- Device identity: PASS
- Kernel and display inspection: PASS
- APK integrity: PASS
- APK metadata: PASS
- Debug signature verification: PASS
- Installed APK hash comparison: PASS
- Installed application metadata: PASS
- Running process inspection: PASS
- Crash buffer inspection: PASS

Total: 10/10 PASS.

## APK metadata

- Package: com.h4ny.kernelmanager
- Version name: 0.1-alpha
- Version code: 1
- Minimum SDK: 28
- Target SDK: 36
- Compile SDK: 36
- Signature: APK Signature Scheme v2
- Signing key: Android Debug, RSA 2048

SHA-256:

34fbd53bb18fb7d5f0aa1bd2c3c1f49c473f4f2b50295c6d7de41f9ebb7acc7e

The local and installed APK hashes matched.

## Lifecycle validation - KM3.8b

- Test duration: 97 seconds.
- Background/foreground cycles: 10/10.
- Original process retained: 10/10.
- Cold start cycles: 5/5.
- Recorded application crashes: 0.
- Recorded ANR events: 0.
- Source modifications: none.

### HOT startup measurements

Milliseconds:

83, 102, 86, 82, 102, 118, 95, 92, 88, 98

- Mean: 94.6 ms
- Minimum: 82 ms
- Maximum: 118 ms

### COLD startup measurements

Milliseconds:

1189, 1226, 1204, 1260, 1178

- Mean: 1211.4 ms
- Minimum: 1178 ms
- Maximum: 1260 ms

### Memory measurements

All values in KiB.

| Sample | PSS | RSS | Swap PSS |
| --- | ---: | ---: | ---: |
| Baseline | 90913 | 187784 | 114 |
| After HOT cycles | 91232 | 188216 | 114 |
| Settled sample 1 | 79106 | 172452 | 238 |
| Settled sample 2 | 83103 | 177596 | 116 |
| Settled sample 3 | 82767 | 177260 | 116 |

PSS increase during HOT cycles: 319 KiB.

No substantial memory growth was observed during
the short foreground/background test.

Long-term absence of memory leaks is not established.

### Frame statistics

- Rendered frames: 10
- Janky frames: 10 (100%)
- Frame time P50: 53 ms
- Frame time P99: 77 ms
- GPU time P99: 8 ms

The sample is limited to foreground transitions.
It is not representative of normal GUI rendering.

This observation remains documented for future
performance investigation.

## Final visual acceptance - KM3.8c

- Dashboard design: PASS
- CPU layout: PASS
- RAM layout: PASS
- Battery layout: PASS
- Settings and About: PASS
- Branding: PASS
- Navigation and scrolling: PASS
- Czech interface readability: PASS
- No visible graphical defects: PASS
- Overall GUI acceptance: PASS

Total: 10 PASS / 0 FAIL / 0 SKIP.

The developer accepted the final GUI.

## Known limitations

- Live kernel diagnostics are not connected.
- Root and integration statuses are not verified by
  the application.
- Performance profiles remain unavailable.
- Live chart updates and numeric localization require
  validation with real diagnostic data.
- Full accessibility validation remains incomplete.
- Device reboot persistence is not independently verified.
- Fresh-install default language requires validation.
- Launcher monochrome resource consumption is not
  independently verified.
- Long-term memory and rendering performance remain
  subject to further investigation.
- Production signing is deferred to KM6.

## Safety

No root requests, kernel parameter writes or performance
profile activation were introduced during KM3.

No device reboot was required for final validation.

ATS development remains paused and excluded from
the KM3 completion commit.

## Next milestone

KM4 - Kernel Diagnostics

Connect the completed GUI to real device and kernel
information using read-only diagnostic operations.

Root access and kernel integration must be verified
before displaying confirmed availability.

Kernel management and parameter modification remain
outside the scope of KM4.

## Conclusion

All eleven KM3 stages are complete with documented notes.

The v0.1-alpha GUI foundation has been accepted on
the target device and is ready for KM4 development.
