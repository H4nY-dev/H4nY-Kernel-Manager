# KM4.6 - Battery Diagnostics

## Project

- Application: H4nY Kernel Manager
- Version: v0.1-alpha
- Developer: H4nY_dev
- Target: Xiaomi Redmi 7 (onclite)
- Status: COMPLETE WITH NOTES
- Mode: Read-only diagnostics

## Scope

KM4.6 implements battery, charging, battery health,
sleep, suspend and thermal diagnostics.

Continuous monitoring and history remain scheduled
for KM4.7. No kernel parameters are modified.

## Architecture

- BatteryDiagnosticModels.kt
- BatteryDiagnosticSource.kt
- BatteryDiagnosticParser
- RootDiagnosticSource.BATTERY_DETAILS
- DiagnosticRepository
- Shared DiagnosticViewModel
- BatteryScreen.kt

The implementation uses Android APIs and a fixed,
read-only batched root operation.

## Android API diagnostics

- Battery level
- Temperature
- Voltage
- Charging status
- Battery health status
- Connected power source
- Instantaneous battery current
- Charge counter
- Android thermal status
- Elapsed realtime and uptime
- Estimated cumulative deep sleep

Battery current uses Android BatteryManager polarity:
positive for charging and negative for discharging.

## Extended battery diagnostics

- Battery technology
- BMS battery profile
- Full charge capacity
- BMS state of health
- BMS cycle count
- Configured maximum charging current
- Maximum battery voltage
- Charging enabled flags
- Charge completion flag

SOH and cycle count are BMS-reported values,
not independently measured battery lifetime metrics.

Design capacity is intentionally omitted because
the audited kernel interfaces report inconsistent
values or units.

## USB diagnostics

- USB presence
- USB supply online state
- PC port online state
- USB source type
- Input voltage
- Input current
- Current limit
- Estimated input power

USB input power is estimated from separately
sampled voltage and current readings.

USB input current is distinct from battery current.

## Sleep and suspend

Deep sleep is estimated using the difference between
SystemClock.elapsedRealtime() and uptimeMillis().

Suspend diagnostics include successful and failed
operations and individual failure counters.

The blocking wakeup_count interface is excluded.
Qualcomm RPM counter conversions are not implemented.

## Thermal diagnostics

Selected temperature sensor names:

- battery
- bms
- gpu0-usr
- cpuss0-usr
- pm8953_tz
- pmi632_tz
- backlight-therm-adc

Non-temperature interfaces are excluded.

Cooling device current and maximum states are
read-only. No thermal protection is disabled.

## GUI integration

- Shared diagnostic snapshot
- Battery overview gauge
- Temperature, voltage, current and health cards
- Battery capacity and SOH section
- Charging information
- Expandable charging details
- Sleep and suspend statistics
- Expandable thermal and cooling device details
- Manual refresh
- Responsive metric pairs
- English and Czech localization
- 63 new bilingual resource keys
- Empty history chart pending KM4.7

## Build verification

Battery engine build: SUCCESS, 19 seconds.
Battery GUI build: SUCCESS, 16 seconds.
APK installation: SUCCESS.

The launch command returned LaunchState UNKNOWN.
A valid cold-start duration was not established.

## Functional validation

Manual device validation:

1. Battery overview and level: PASS
2. Status, temperature, voltage and current: PASS
3. BMS SOH and cycle count: PASS
4. Capacity, charge counter and profile: PASS
5. USB source, voltage and current: PASS
6. Estimated USB input power: PASS
7. Expandable charging details: PASS
8. Uptime, awake time and deep sleep: PASS
9. Suspend statistics and details: PASS
10. Thermal sensors and status: PASS
11. Cooling device details: PASS
12. Manual refresh: PASS
13. English and Czech localization: PASS
14. Scrolling and navigation: PASS
15. Empty history without fabricated values: PASS

Total: 15 PASS, 0 FAIL, 0 SKIP.

## Memory and performance validation

| State | PSS MiB | RSS MiB | PSS target MiB | Result |
|---|---:|---:|---:|---|
| Initial baseline | 66.18 | 155.73 | 80 | PASS |
| Battery collapsed | 97.48 | 190.93 | 90 | ABOVE TARGET |
| Battery expanded | 98.87 | 192.33 | 100 | PASS |
| Dashboard settled | 98.44 | 191.95 | 80 | ABOVE TARGET |

Performance validation duration: 57 seconds.

Initial and final process PID: 7291.
Process continuity: PASS.
Activities: 1.
ViewRootImpl: 1.
AppContexts: 6.
Crash buffer: empty.

Dashboard settled PSS exceeded the initial baseline
by 32.26 MiB.

Expanding the Battery sections increased measured
PSS by 1.39 MiB.

These observations do not establish a memory leak.
The initial baseline was measured separately.

## Known limitations

- Two provisional memory targets were exceeded.
- Long-term resource efficiency remains unverified.
- Battery-specific root revocation was not tested.
- Parser edge cases require additional coverage.
- Root operation uses multiple helper processes.
- The existing five-second root deadline is nominal.
- Per-field source provenance is not exposed.
- Root read failures may produce unavailable values.
- BMS capacity and health accuracy are not independently verified.
- Battery current polarity was not tested across controlled
  charging and discharging conditions.
- Thermal sensor mode is collected but not displayed.
- Full accessibility and cross-theme regression are pending.
- No valid cold-start timing was obtained.
- Continuous monitoring and history remain pending.

## Next milestone

KM4.7 - Live Monitoring & History.

Priorities:

- Foreground lifecycle-aware monitoring
- No overlapping diagnostic operations
- Independent sampling intervals
- Reduced root process overhead
- Bounded history storage
- Efficient UI state updates
- Memory and energy optimization
- No fabricated history samples

## Verified APK SHA-256

`2e1b461f78e92b833a6df84b0b53a788874bd813a81bc75266b445b93c44e44c`
