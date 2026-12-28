# H4nY Kernel Manager
## KM4.4 - CPU Diagnostics

- Developer: H4nY_dev
- Application version: v0.1-alpha
- Target device: Xiaomi Redmi 7 (onclite)
- Kernel: 4.9.337-H4nY-v0.2-dev-ge9588aa25128
- Android: 17 / API 37
- Status: COMPLETE WITH NOTES
- Completion date: 2026-12-28

## 1. Objective

Implement read-only CPU diagnostics using actual device
and kernel data without modifying CPU configuration.

## 2. Diagnostic architecture

Implemented components:

- CpuDiagnosticModels.kt
- CpuDiagnosticSource.kt
- CpuDiagnosticParser
- KernelFileReader integration
- RootDiagnosticSource integration
- DiagnosticRepository integration
- DiagnosticViewModel integration

The CPU snapshot is shared between Dashboard and CPU screens.

Diagnostics are collected at startup and during explicit
refresh operations. Continuous monitoring is not enabled.

## 3. CPU utilization

CPU utilization is calculated from two /proc/stat samples.

The calculation uses counter differences and excludes
guest counters from the total to avoid double counting.

Idle and iowait are treated as idle time.

Invalid samples and unavailable readings are not replaced
with fabricated zero values.

The sampling interval includes a nominal one-second delay.

## 4. CPU topology

Validated device configuration:

- Qualcomm Snapdragon 632
- ABI: arm64-v8a
- Eight CPU cores
- Two CPU frequency policies
- policy0: CPU 0-3
- policy4: CPU 4-7
- Frequency scaling driver: msm
- Observed governor: schedutil

Frequency limits:

| Policy | Minimum kHz | Maximum kHz |
|--------|-------------|-------------|
| policy0 | 614400 | 1804800 |
| policy4 | 633600 | 1804800 |

Available governors and frequencies are read from sysfs.

Policy frequencies represent shared frequency domains,
not independent per-core hardware measurements.

## 5. Root fallback

Direct file access is preferred.

Restricted root operations are available for:

- /proc/stat
- Selected CPU thermal sensors

Root fallback is enabled when the last verified root
access state is GRANTED.

The root provider is BakaSU.

Root commands are predefined and read-only.
No arbitrary user-provided shell commands are accepted.

Root operation limits:

- Nominal timeout: 5000 milliseconds
- Maximum captured output: 65536 bytes

SELinux remains Enforcing.

No kernel configuration, governor, frequency limit,
thermal protection or system permission is modified.

## 6. Thermal diagnostics

Selected CPU-related thermal sensor types:

- apc1-cpu0-usr
- apc1-cpu1-usr
- apc1-cpu2-usr
- apc1-cpu3-usr
- cpuss0-usr

Known Onclite zone IDs are discovery hints only.
Sensor names are validated before accepting readings.

Temperature values are converted from millidegrees Celsius.

The main CPU temperature represents the maximum reading
among the available selected sensors.

It is not a measurement of every thermal zone.

## 7. Idle diagnostics

CPU idle state information includes available:

- State name and description
- Latency
- Target residency
- Entry count
- Accumulated idle time

The CPU screen provides expandable per-core idle sections.

Idle time is displayed in seconds.

## 8. Frequency statistics

Available policy statistics include:

- Total frequency transitions
- Time in state

Time-in-state counters are displayed in kernel units.
No unverified time-unit conversion is applied.

## 9. User interface

Implemented features:

- Dashboard CPU utilization
- Main CPU utilization gauge
- Highest sampled policy frequency
- CPU temperature
- CPU topology
- Per-core utilization gauges
- Online and offline indicators
- CPU cluster cards
- Governor and frequency information
- Thermal sensor readings
- Expandable idle-state sections
- Frequency statistics
- Manual diagnostic refresh
- English and Czech localization

History charts remain intentionally empty until KM4.7.

## 10. Final validation

### Build and installation

- Debug build: PASS
- Build duration: 27 seconds
- APK archive integrity: PASS
- Device installation: PASS
- Application process: RUNNING
- Crash buffer: EMPTY

### Functional acceptance

| Test | Result |
|------|--------|
| Dashboard CPU utilization | PASS |
| CPU overview utilization | PASS |
| All eight core utilization readings | PASS |
| CPU temperature and selected sensors | PASS |
| Cluster titles | PASS |
| Online indicators | PASS |
| Expandable idle states | PASS |
| Manual diagnostic refresh | PASS |

Total: 8 PASS, 0 FAIL.

### Observed diagnostic snapshot

- Total CPU utilization: 3.1%
- policy0 frequency: 1670.4 MHz
- policy4 frequency: 633.6 MHz
- Online CPU cores: 8/8

| CPU | Utilization |
|-----|-------------|
| CPU 0 | 14.53% |
| CPU 1 | 3.42% |
| CPU 2 | 5.13% |
| CPU 3 | 1.72% |
| CPU 4 | 0% |
| CPU 5 | 0% |
| CPU 6 | 0% |
| CPU 7 | 0% |

### Observed thermal snapshot

| Sensor | Temperature Celsius |
|--------|---------------------|
| apc1-cpu0-usr | 28.6 |
| apc1-cpu1-usr | 28.6 |
| apc1-cpu2-usr | 28.6 |
| apc1-cpu3-usr | 28.3 |
| cpuss0-usr | 30.6 |

Maximum selected temperature: 30.6 degrees Celsius.

### Memory snapshot

- PSS: 71227 KiB
- RSS: 163784 KiB
- Swap PSS: 235 KiB

These are individual measurements, not benchmark averages.

### Visual evidence

Six final screenshots were captured on the target device:

- 01-Dashboard.png
- 02-CPU-Overview.png
- 03-CPU-Cluster0.png
- 04-CPU-Cluster1.png
- 05-CPU-Thermal.png
- 06-CPU-Idle.png

Screenshots remain in the external desktop project folder.

## 11. Known limitations

- Continuous monitoring and history are deferred to KM4.7.
- CPU diagnostics are read-only.
- Root permission state reflects the last verification.
- CPU-specific behavior after root revocation is unverified.
- Exact acquisition path of each thermal reading was
  not independently confirmed.
- Missing fields may be represented as null or empty lists.
- Root process timeout is not a hard end-to-end guarantee.
- Independent parser edge-case tests remain outstanding.
- Long-term resource usage has not been validated.
- Final CPU GUI acceptance used the Czech Pure Black theme.
- Full accessibility and cross-theme regression are deferred.
- Cold-start timing was not confirmed in the final run.
- SUSFS runtime remains independently unverified.

## 12. Next milestone

KM4.5 - RAM Diagnostics.

CPU configuration and performance profiles remain
outside the scope of KM4.


## 13. APK integrity

SHA-256:

`757cdfe6da68aeb42ad91bbd400f82f79880fb3aa5fd276e7ab2af9568942582`

Local and installed APK hashes verified.
