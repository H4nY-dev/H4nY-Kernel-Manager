# KM4.2 - Root & Kernel Integration

- Project: H4nY Kernel Manager
- Version: v0.1-alpha
- Developer: H4nY_dev
- Device: Xiaomi Redmi 7 (onclite)
- Date: 2026-12-28
- Status: COMPLETE WITH NOTES
- Baseline: 6875b0c

## Completed stages

- Capability Audit
- Integration Interface Discovery
- Integration Metadata
- Kotlin Implementation
- Dynamic Kernel Detection
- Resource Safety & Runtime Validation

## Architecture

KernelIdentityParser
KernelIntegrationSource
KernelIntegrationModels
DiagnosticRepository
KernelFileReader

Kernel identity is parsed dynamically.

Historical build metadata is separated from
runtime capability evidence.

Compatibility states:

- COMPATIBLE
- PARTIALLY_COMPATIBLE
- UNVERIFIED
- INCOMPATIBLE

Capability evaluation is not implemented yet.
Current compatibility remains UNVERIFIED.

## Manager integration

Package: com.resukisu.resukisu

Activity:
org.bakasu.bakasu.ui.MainActivity

Runtime PackageManager results:

- Version: v4.2.0-rc3
- Version code: 35309

Targeted package visibility is implemented.

No QUERY_ALL_PACKAGES permission.
No new uses-permission declarations.
No new external dependencies.

Package signing identity is not verified.

## Kernel build metadata

Kernel release:
4.9.337-H4nY-v0.2-dev-ge9588aa25128

Kernel source revision:
e9588aa2512897addd488606eace02af8e2d153e

BakaSU source revision:
ee8619b65397739d7b60036d3143731d5a32816c

SUSFS source revision:
71345ded5af28f55d76ebcdc7a9df9cea56111e1

SUSFS source baseline: v2.3.0

Audited build configuration:

CONFIG_KSU=y
CONFIG_KSU_SUSFS=y

Build metadata is not proof of runtime functionality.

## Dynamic kernel identity

Seven parser inputs were exercised:

- H4nY v0.2-dev
- H4nY v0.3-dev
- H4nY v0.4-dev
- H4nY v1.0-beta
- H4nY v1.0-rc1
- H4nY v1.0-stable
- Other kernel: 4.9.337-perf

Result: 7/7 PASS.

Project version and kernel family were asserted.
Linux version, channel and revision were logged
and reviewed for the supplied cases.

Future builds are recognized when their naming
format remains compatible with the parser.

## HKAPI

H4nY Kernel API is an approved future concept.

See docs/HKAPI-ROADMAP.md.

No kernel-side HKAPI implementation exists yet.

## File descriptor safety

Explicit Os.close(fd) added in a finally block.

Runtime test:

- Successful SYSFS reads: 100/100
- FD count before: 118
- FD count after: 118
- FD delta: 0

No descriptor growth was observed in this test.

This does not establish long-term leak freedom
or validate every exceptional read path.

## Runtime integration results

Test process PID: 21268.

Kernel identity: Available.
Manager information: Available.
Known build metadata: Available.

Root access: NOT_VERIFIED.
Compatibility: UNVERIFIED.

SELinux result:

Unavailable(
    reason=PERMISSION_DENIED,
    source=SYSFS
)

Earlier ADB shell audit reported Enforcing.

ADB shell evidence is not substituted for
application runtime evidence.

SUSFS runtime functionality remains unverified.

## Build and APK restoration

Initial integration compilation: 12 seconds.
Dynamic parser compilation: 8 seconds.
Runtime probe APK build: 14 seconds.

Runtime probe: PASS.

Temporary MainActivity probe removed.

Production debug APK build: 9 seconds.
ZIP integrity: PASS.
Installation: SUCCESS.
Cold start: 1309 ms.
Final PID: 21367.

Memory:

- PSS: 66405 KiB
- RSS: 158408 KiB
- Swap PSS: 235 KiB

APK SHA-256:

266952c3d44bb0b3fbf97a3e4dfe5cf29bf530a1569dc76e01b954a426f8d209

## Remaining work

- Explicit user-authorized root verification.
- Verified runtime integration capabilities.
- Runtime SUSFS version and availability.
- Capability-based compatibility evaluation.
- SELinux diagnostic access limitations.
- Live Dashboard integration.
- Long-term monitoring validation.
- HKAPI interface design and implementation.

No kernel parameters were modified.
No root authorization was requested.

Installed APK hash was not independently
compared with the local APK.

ATS development remains paused.

## Next milestone

KM4.3 - Live Dashboard

Connect verified diagnostic information to
the production Dashboard.

Preserve unavailable and unverified states.
