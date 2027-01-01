# H4nY Kernel Manager — Root Operations

**Standard:** H4nY Security & Transparency  
**Target version:** v0.1-alpha  
**Status:** Pre-release documentation — pending final validation  
**Maintainer:** H4nY_dev

## 1. Purpose

H4nY Kernel Manager uses privileged operations to provide
extended system diagnostics and controlled CPU profile management.

This document describes the application's root operations,
their purpose, execution boundaries and relevant source code.

The documented behavior applies to the current v0.1-alpha
implementation and is not a guarantee of compatibility with
other devices, kernels or root implementations.

## 2. Security and transparency principles

- Transparent by Design
- Security First
- Read-only by Default
- User Control
- Verified & Reversible

Diagnostic operations are designed to read system information
without changing kernel configuration.

CPU profile management is a separate, explicitly confirmed
write-capable feature.

## 3. Root authorization

The application requests privileged execution through
`/system/bin/su`.

Root authorization is controlled by the installed root solution.
The reference development environment uses BakaSU.

Root availability may be checked automatically during foreground
initialization or through an explicit user recheck.

A successful root identity check requires UID 0.

The application records the result as an internal root access
state. A previously granted state does not guarantee that root
authorization remains available indefinitely.

Privileged diagnostic sampling is gated by the recorded
authorization state.

Root verification is restricted to foreground execution by the
monitoring controller.

### Reference-device authorization behavior

On the reference Xiaomi Redmi 7 (onclite) development setup,
a change to the application's Superuser authorization in BakaSU
may not be reflected immediately in an already running application.

In the observed configuration, the application may need to be
fully stopped and subsequently reopened or refreshed before
the updated authorization state is detected.

This is an observed Android/BakaSU integration behavior on the
reference device, not a guarantee that every BakaSU installation
or Android version behaves identically.

The application must not treat a previously granted internal
authorization state as proof that root access remains available.


Source:

- [RootDiagnosticSource.kt](../app/src/main/java/com/h4ny/kernelmanager/data/diagnostics/RootDiagnosticSource.kt)
- [DiagnosticRepository.kt](../app/src/main/java/com/h4ny/kernelmanager/data/diagnostics/DiagnosticRepository.kt)
- [SharedMonitoringController.kt](../app/src/main/java/com/h4ny/kernelmanager/data/monitoring/SharedMonitoringController.kt)

## 4. Root operation inventory

| Operation | Purpose | Intended access |
|---|---|---|
| ROOT_IDENTITY | Verify effective UID | Read-only |
| SELINUX_MODE | Identify SELinux mode | Read-only |
| CPU_STAT | Read CPU time counters | Read-only |
| SUSFS_VERSION | Query SUSFS version | Read-only |
| BATTERY_DETAILS | Extended battery and thermal diagnostics | Read-only |
| RAM_DETAILS | Extended memory and ZRAM diagnostics | Read-only |
| CPU_THERMAL | Read selected CPU thermal sensors | Read-only |
| CPU profile snapshot | Inspect CPU configuration and compatibility | Read-only |
| CPU profile setting | Apply or restore validated CPU settings | Controlled write |

The first seven operations are defined in the private
diagnostic operation enumeration.

CPU profile operations use a separate validated shell command
builder and the same private command executor.

## 5. Root identity

Command:

`/system/bin/id -u`

Purpose:

Determine whether privileged execution returns UID 0.

This operation does not modify root configuration or grant
root authorization independently of the installed root solution.

## 6. SELinux diagnostics

Command:

`/system/bin/getenforce`

Recognized results:

- Enforcing
- Permissive
- Disabled

The application reads SELinux status.
It does not change SELinux mode through this operation.

CPU profile management requires SELinux Enforcing.

## 7. CPU statistics

Command:

`/system/bin/cat /proc/stat`

This operation provides CPU time counters.

The diagnostic repository attempts direct access before
using the authorized root fallback for live CPU counters.

## 8. SUSFS version diagnostics

Client:

`/data/adb/ksu/bin/ksu_susfs`

Arguments:

`show version`

The operation checks:

- Effective UID is 0.
- The client exists.
- The client is a regular file.
- The client is executable.

The application then invokes the client's version query.

The application does not implement the SUSFS client itself.
Its behavior depends on the installed external executable.

This operation is not called by the live sampling scheduler.

No SUSFS configuration changes are requested by this operation.

## 9. Battery and power diagnostics

Base directory:

`/sys/class/power_supply`

### Battery

Directory: `battery`

Fields:

- technology
- charge_counter
- charge_full
- constant_charge_current_max
- voltage_max
- charging_enabled
- battery_charging_enabled
- charge_done

### Battery management system

Directory: `bms`

Fields:

- soh
- cycle_count
- battery_type

### USB power supply

Directory: `usb`

Fields:

- present
- online
- real_type
- voltage_now
- input_current_now
- current_max

### Additional power information

- `/sys/class/power_supply/pc_port/online`
- `/sys/kernel/debug/suspend_stats`

These interfaces are read for diagnostic purposes.

Charging controls and charging limits are not modified
by the battery diagnostic operation.

## 10. Battery-related thermal diagnostics

The battery diagnostic operation enumerates:

`/sys/class/thermal/thermal_zone*`

It reads the thermal zone type and selects these sensor names:

- battery
- bms
- gpu0-usr
- cpuss0-usr
- pm8953_tz
- pmi632_tz
- backlight-therm-adc

For matching zones, the operation reads:

- type
- temp
- mode

Thermal cooling devices are enumerated through:

`/sys/class/thermal/cooling_device*`

Fields:

- type
- cur_state
- max_state

The operation does not change thermal modes or cooling states.

Individual battery diagnostic reads use a one-second shell
timeout with a 0.2-second forced termination grace period.

## 11. RAM and virtual memory diagnostics

System interfaces:

- `/proc/swaps`
- `/proc/pressure/memory`

Virtual memory fields under `/proc/sys/vm/`:

- swappiness
- vfs_cache_pressure
- dirty_ratio
- dirty_background_ratio
- dirty_bytes
- dirty_background_bytes
- min_free_kbytes
- extra_free_kbytes
- page-cluster

These values are read only.

The application does not modify virtual memory parameters
through this diagnostic operation.

## 12. ZRAM diagnostics

Device discovery:

`/sys/block/zram[0-9]*`

The operation checks directory existence and filters device
names before reading the following fields:

- disksize
- initstate
- comp_algorithm
- mm_stat
- max_comp_streams

This operation does not resize, reset or reconfigure ZRAM.

## 13. CPU thermal diagnostics

The operation enumerates:

`/sys/class/thermal/thermal_zone*`

Supported sensor names:

- apc1-cpu0-usr
- apc1-cpu1-usr
- apc1-cpu2-usr
- apc1-cpu3-usr
- cpuss0-usr

The operation reads the thermal zone type and temperature.

No thermal configuration changes are requested.

## 14. CPU profile inspection

CPU profile inspection reads the current CPU configuration
and checks whether the reference device and kernel are supported.

The operation uses the dedicated CPU profile shell implementation.

The reference compatibility checks include:

- Root identity.
- Device codename.
- Exact supported kernel release.
- SELinux Enforcing.
- Expected CPU policy topology.
- Boot identity.
- Valid CPU frequency and governor information.

Inspection does not apply a CPU profile.

Source:

- [CpuProfileShell.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/CpuProfileShell.kt)
- [CpuProfileModels.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/CpuProfileModels.kt)
- [CpuProfileBootId.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/CpuProfileBootId.kt)

## 15. Controlled CPU writes

The current implementation restricts CPU profile writes to
policy0 and policy4 under:

`/sys/devices/system/cpu/cpufreq/`

Permitted fields:

- scaling_min_freq
- scaling_max_freq
- scaling_governor

This results in six permitted CPU setting targets.

The application does not expose a general-purpose root shell
or arbitrary kernel file write interface.

CPU profile application and restoration require explicit
confirmation through the current user interface.

The transaction engine performs compatibility checks,
validates settings, preserves recovery information and
verifies the resulting values.

A failed or uncertain write can trigger a rollback attempt.

Successful recovery cannot be guaranteed in every failure
scenario.

Source:

- [CpuProfileEngine.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/CpuProfileEngine.kt)
- [RootCpuProfileBackend.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/RootCpuProfileBackend.kt)
- [CpuProfileRecoveryStore.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/CpuProfileRecoveryStore.kt)
- [DiagnosticViewModel.kt](../app/src/main/java/com/h4ny/kernelmanager/ui/diagnostics/DiagnosticViewModel.kt)
- [H4nYCpuProfiles.kt](../app/src/main/java/com/h4ny/kernelmanager/ui/components/H4nYCpuProfiles.kt)

## 16. Command execution boundaries

The private command executor uses:

- `/system/bin/su`
- `/system/bin/timeout`
- `/system/bin/sh`

Diagnostic commands are defined internally.

CPU profile commands are generated by the validated
CPU profile shell implementation.

The executor closes process standard input and combines
standard output and standard error.

Output is bounded to 65,536 bytes.

Process output is checked using a 20-millisecond polling
interval when waiting for additional output.

| Policy | Shell timeout | Application timeout |
|---|---:|---:|
| DEFAULT | 3.5 seconds | 5 seconds |
| BATTERY | 12 seconds | 15 seconds |

The outer shell timeout wrapper uses a 0.5-second forced
termination grace period.

The application checks coroutine cancellation and attempts
to terminate the process during cleanup when necessary.

These mechanisms limit normal command execution but do not
guarantee termination of every possible privileged descendant
process or uninterruptible kernel operation.

Source:

- [RootCommandTimeout.kt](../app/src/main/java/com/h4ny/kernelmanager/data/diagnostics/RootCommandTimeout.kt)
- [RootDiagnosticSource.kt](../app/src/main/java/com/h4ny/kernelmanager/data/diagnostics/RootDiagnosticSource.kt)

## 17. Error handling

The executor uses internal result codes for selected failures:

| Code | Meaning |
|---|---|
| -1 | Application timeout |
| -2 | Output limit exceeded |
| -3 | Security exception |

An I/O exception may result in an unavailable command result.

CPU setting writes distinguish between:

- VERIFIED
- REJECTED
- UNKNOWN

A write is reported as VERIFIED only when the command exits
successfully and returns the expected verification marker.

An uncertain write is not treated as a confirmed success.

## 18. Monitoring behavior

The default monitoring mode is Foreground Only.

Background monitoring and start-on-boot behavior depend on
user configuration.

The default start-on-boot setting is disabled.

Monitoring does not automatically apply or continuously
enforce CPU profiles.

CPU profile inspection and CPU profile modification are
separate operations.

## 19. Scope and limitations

The documented implementation is intended for the reference
Onclite development environment.

Unsupported, inaccessible or missing system interfaces may
result in unavailable diagnostic information.

Root access remains a privileged capability with inherent
security and system stability risks.

This document describes the application implementation.
It does not independently certify the kernel, root solution,
external SUSFS client or Android operating system.

Static source review and runtime validation provide different
forms of evidence.

Actual CPU write and restoration testing has been performed
with the Debug build. Equivalent signed Release testing
remains pending at this documentation stage.

This document does not constitute an independent security
certification or authorization for public distribution.

## 20. Source transparency

The project intends to make its application source available
for public inspection under the H4nY Source-Available License.

Users should be able to inspect the root operation definitions,
CPU write restrictions and recovery implementation directly.

Public source availability alone does not establish that a
distributed APK was built from the corresponding source.

Build and artifact verification will be documented separately.

---

Copyright (c) 2026 H4nY_dev
