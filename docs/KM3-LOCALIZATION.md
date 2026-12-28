# KM3.11 - Localization & Language System

## Project

- Application: H4nY Kernel Manager
- Version: v0.1-alpha
- Developer: H4nY_dev
- Target device: Xiaomi Redmi 7 (onclite)
- Date: 2026-12-28
- Status: COMPLETE WITH NOTES

## Objectives

- English as the default application language.
- Full Czech application localization.
- Explicit language selection independent of Android.
- Persistent language and theme preferences.
- Extensible Android resource-based translations.
- Locale-aware numeric and relative time formatting.

## Architecture

The localization system uses Android string resources,
a persistent LanguageMode preference and a localized
Compose configuration context.

Resource directories:

- res/values/strings.xml
- res/values-cs/strings.xml

Language selection is integrated into Settings.
Supported languages are English and Czech.

No system-language selection mode is provided.

## Implementation

- LanguageMode model.
- PreferencesRepository language persistence.
- ThemeViewModel language state.
- H4nYLocalization configuration provider.
- LanguageSelector component.
- Localized Dashboard, CPU, RAM, Battery and Settings.
- Localized navigation, themes and performance profiles.
- Localized status indicators and empty states.
- Localized gauges, metric cards and charts.
- Locale-aware NumberFormat.
- Localized relative chart timestamps.
- Plural resources for chart sample counts.

Technical identifiers and branding remain unchanged.

## Compatibility correction

LocalResources was unavailable in the installed
Compose UI version.

The implementation was corrected to provide a localized
configuration context through LocalContext.

No Compose dependency upgrade was required.

## Build validation

- Combined Kotlin compilation: SUCCESS, 21 seconds.
- Debug APK assembly: SUCCESS, 12 seconds.
- APK integrity: PASS.
- Installation: SUCCESS.
- Cold start: 1230 ms.
- Process verification: PASS.
- PSS: 78387 KiB.
- RSS: 171608 KiB.
- Swap PSS: 238 KiB.
- Crash buffer: empty.

APK SHA-256:

34fbd53bb18fb7d5f0aa1bd2c3c1f49c473f4f2b50295c6d7de41f9ebb7acc7e

## Manual validation

### Czech localization

- Immediate language switching: PASS
- Dashboard: PASS
- CPU: PASS
- RAM: PASS
- Battery: PASS
- Settings: PASS
- Bottom navigation: PASS
- No unintended English strings: PASS

### Theme compatibility

- Pure Black: PASS
- Dark: PASS
- White: PASS
- System: PASS

### Readability and persistence

- Czech interface at 150% font scale: PASS
- Czech language persistence: PASS
- Theme persistence: PASS

### English localization

- Immediate language switching: PASS
- All five screens: PASS
- Navigation, profiles and themes: PASS
- English language persistence: PASS

### Environment restoration

- Font scale 100%: PASS
- Pure Black theme: PASS
- Czech selected: PASS

## Results

- Build and installation checks: 8/8 PASS
- Manual bilingual validation: 22/22 PASS
- Total: 30/30 PASS
- Failed: 0
- Skipped: 0

## Known limitations

- Live numeric formatting requires runtime validation
  when diagnostic data is connected in KM4.
- Relative chart time and plural formatting require
  validation with populated chart data.
- TalkBack localization has not been independently tested.
- Fresh-install default language and device reboot
  persistence were not independently tested.
- Startup and memory figures are individual observations,
  not controlled performance benchmarks.

## Safety

No root requests, kernel parameter changes or
performance profile activation were introduced.

ATS development remains paused.

## Conclusion

KM3.11 is complete with documented limitations.
The bilingual interface is ready for KM3.8 device testing.
