# KM4.1 - Diagnostic Architecture

- Project: H4nY Kernel Manager
- Version: v0.1-alpha
- Developer: H4nY_dev
- Device: Xiaomi Redmi 7 (onclite)
- Date: 2026-12-28
- Status: COMPLETE WITH NOTES
- Baseline: 9dbe260 (km3-gui-complete)

## Completed stages

- KM4.1a: Source & Device Capability Audit
- KM4.1b: Diagnostic Core Implementation
- KM4.1c: Build, Validation & Git

## Architecture

Diagnostic ViewModel
  -> Diagnostic Repository
    -> Android Diagnostic Source
    -> Kernel File Reader

State is exposed through StateFlow.

The diagnostic layer separates available values
from unavailable results and failure reasons.

## Implemented source files

- DiagnosticResult.kt
- KernelFileReader.kt
- AndroidDiagnosticSource.kt
- DiagnosticRepository.kt
- DiagnosticViewModel.kt

Total: 362 Kotlin source lines.

## Diagnostic safety

- Read-only kernel file access.
- Predefined kernel node paths.
- Maximum file result size: 64 KiB.
- Blocking reads dispatched to Dispatchers.IO.
- Monotonic elapsed-time sample timestamps.
- No new application permissions.
- No new external dependencies.
- No root requests.
- No kernel parameter modifications.

## Device capability audit

ADB shell identity: UID 2000.
SELinux: Enforcing.

The audit inspected 21 diagnostic file paths.
Nine were readable and twelve were reported missing.

Missing paths do not establish that the underlying
kernel feature is unsupported.

ADB shell access is not equivalent to application
sandbox access.

Thermal zone inventory: 46 entries.

## Compilation

Initial Kotlin compilation: SUCCESS (9 seconds).

Temporary runtime probe APK: SUCCESS (18 seconds).

## Runtime validation

A temporary MainActivity probe exercised the
DiagnosticViewModel and DiagnosticRepository inside
the actual Android application process.

Runtime process PID: 19758.

All four diagnostic snapshot results were Available.

### Device information

Source: ANDROID_API

- Manufacturer: Xiaomi
- Model: Redmi 7
- Device: onclite
- Android: 17
- SDK: 37
- Kernel: 4.9.337-H4nY-v0.2-dev-ge9588aa25128

### Memory information

Source: ANDROID_API

- Total memory: 2943197184 bytes
- Available memory: 949751808 bytes
- Low memory: false

### Battery information

Source: ANDROID_API

- Level: 100.0 percent
- Temperature: 28.2 degrees Celsius
- Voltage: 4407 mV
- Status: 2 (charging)
- Health: 2 (good)
- Plugged: 1 (AC)

### CPU information

Source: SYSFS

- Online CPU range: 0-7

## Runtime recovery

Initial runtime validation was interrupted.

A subsequent recovery attempt confirmed that
the ADB device was temporarily unavailable.

After USB connectivity was restored, the runtime
probe completed successfully.

The underlying cause of the USB interruption
was not independently established.

## Clean APK restoration

Temporary MainActivity probe removed.

Production source restoration: PASS.

Clean debug APK build: SUCCESS (9 seconds).
ZIP integrity: PASS.
Installation: SUCCESS.
Cold start: 1259 ms.
Final PID: 19872.

Memory:

- PSS: 78755 KiB
- RSS: 172036 KiB
- Swap PSS: 238 KiB

APK SHA-256:

a219abf21aefaaf966fdb428d7221719f49234f626a353e24a5c41c8faa026bb

## Known limitations

- Diagnostic ViewModel is not yet connected to
  the production GUI.
- Continuous monitoring is not implemented.
- Only CPU_ONLINE was exercised through the
  kernel file reader during runtime validation.
- Failure paths and read limits require dedicated
  validation as additional sources are connected.
- Root, BakaSU and SUSFS detection are not implemented.
- Live monitoring resource overhead is not measured.
- Installed APK hash was not independently compared
  with the local APK during this stage.

## Next milestone

KM4.2 - Root & Kernel Integration

Implement verified root and kernel integration
diagnostics without modifying kernel parameters.

ATS development remains paused.
