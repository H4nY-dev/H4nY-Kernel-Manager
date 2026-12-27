# KM3.1 - Theme Engine

## Status

Functional validation completed: 2026-12-27

## Supported themes

- Pure Black Theme (default)
- Dark Theme
- White Theme
- System default

## Architecture

- ThemeMode
- PreferencesRepository
- ThemeViewModel
- ThemeSelector
- Adaptive Material 3 color schemes
- Dynamic system bars
- Jetpack DataStore Preferences 1.1.7

## Build validation

- Version: 0.1-alpha
- Variant: Debug
- APK size: approximately 36 MB
- Gradle build time: 2m 6s
- Gradle tasks: 35
- APK signature: verified (v2)
- SHA256:

  915faf4aa49183202cba56819dcb29dd5e3dc78da850c86222394e3e789ac22c

## Device validation

Device: Xiaomi Redmi 7 (onclite)
OS: Android 17 / LineageOS 24.0

- Pure Black: PASS
- Dark: PASS
- White: PASS
- System default (light): PASS
- System default (dark): PASS
- Dynamic system bars: visual PASS
- Theme selector: visual PASS
- Persistence after force-stop: PASS for tested selection
- Cold start: 1730 ms
- Persistence after device reboot: DEFERRED

Device reboot testing was deferred to avoid
interrupting the active mobile hotspot.

## Known limitations

- Foundation screen is temporary.
- Final Material 3 color roles require refinement.
- Startup theme transition requires further testing.
- Full accessibility and stability testing is pending.
- Release APK size optimization is pending.
- Non-fatal native library stripping warning:
  libdatastore_shared_counter.so

## Next milestone

KM3.2 - Application Navigation
