# H4nY Kernel Manager — Security Architecture

**Standard:** H4nY Security & Transparency  
**Target version:** v0.1-alpha  
**Status:** Pre-release documentation — pending final validation  
**Maintainer:** H4nY_dev

## 1. Purpose

This document describes the security architecture of
H4nY Kernel Manager, its trust boundaries, privileged
execution model, local storage and distribution safeguards.

It complements the detailed
[Root Operations](ROOT-OPERATIONS.md) documentation.

The application is a privileged system management tool.
Its security mechanisms reduce specific risks but do not
eliminate the inherent risks of root access.

## 2. Security principles

The H4nY Security & Transparency standard is based on:

- Transparent by Design
- Security First
- Read-only by Default
- User Control
- Verified & Reversible

These principles describe the project's design objectives.

They do not constitute an independent security certification
or a guarantee against every possible failure.

## 3. Application identity and platform

| Property | Value |
|---|---|
| Application ID | com.h4ny.kernelmanager |
| Version name | 0.1-alpha |
| Version code | 1 |
| Minimum Android API | 28 |
| Target Android API | 36 |
| Compile Android API | 36 |
| Implementation | Kotlin |
| User interface | Jetpack Compose |

The reference development environment is Xiaomi Redmi 7
(Onclite) with the supported H4nY Kernel and BakaSU.

The minimum Android API does not imply that every supported
Android version or device has been independently validated.

Source:

- [Application build configuration](../app/build.gradle.kts)

## 4. Architecture and trust boundaries

The application separates:

- User interface and user confirmation.
- Diagnostic data collection.
- Shared monitoring state.
- CPU profile transaction management.
- Privileged command execution.
- Persistent preferences and recovery information.

The Android application sandbox is the primary boundary
for ordinary application execution.

Privileged commands cross this boundary through the
installed root solution.

The application depends on the integrity and behavior of:

- Android and its application isolation mechanisms.
- The installed kernel.
- The installed root solution.
- System shell utilities.
- The external SUSFS client, when available.

The application cannot independently guarantee the integrity
of a compromised operating system or privileged environment.

## 5. Application-scoped components

H4nYApplication provides lazily initialized instances of:

- CpuProfileEngine.
- SharedMonitoringController.

The CPU profile engine is constructed with a dedicated root
backend and a private recovery store.

The monitoring controller is shared between the application
interface and monitoring service.

This architecture centralizes monitoring and profile
transaction state within the application process.

It does not provide synchronization against unrelated
external root tools or kernel configuration changes.

Source:

- [H4nYApplication.kt](../app/src/main/java/com/h4ny/kernelmanager/H4nYApplication.kt)

## 6. Android permissions

The application source manifest declares:

| Permission | Purpose |
|---|---|
| FOREGROUND_SERVICE | Foreground monitoring service |
| FOREGROUND_SERVICE_SPECIAL_USE | Special-use foreground monitoring |
| POST_NOTIFICATIONS | Monitoring notifications |
| RECEIVE_BOOT_COMPLETED | Optional monitoring startup after boot |

The application source manifest does not declare:

- android.permission.INTERNET
- android.permission.QUERY_ALL_PACKAGES
- android.permission.MANAGE_EXTERNAL_STORAGE
- android.permission.READ_EXTERNAL_STORAGE
- android.permission.WRITE_EXTERNAL_STORAGE

Dependencies may contribute additional components or
permissions to the merged Android manifest.

The final packaged manifest must therefore be reviewed
separately during release verification.

Source:

- [AndroidManifest.xml](../app/src/main/AndroidManifest.xml)

## 7. Android component exposure

The application source manifest defines:

| Component | Exported |
|---|---|
| MainActivity | Yes |
| MonitoringBootReceiver | No |
| MonitoringService | No |

MainActivity is the standard launcher activity.

The reviewed activity implementation does not interpret
external intent extras as privileged commands.

The monitoring service is non-exported and does not expose
a bound service interface: onBind returns null.

The boot receiver is non-exported and checks the received
broadcast action before processing it.

These statements describe application-owned components.
Dependency-provided components require separate review.

Source:

- [MainActivity.kt](../app/src/main/java/com/h4ny/kernelmanager/MainActivity.kt)
- [MonitoringBootReceiver.kt](../app/src/main/java/com/h4ny/kernelmanager/data/monitoring/MonitoringBootReceiver.kt)
- [MonitoringService.kt](../app/src/main/java/com/h4ny/kernelmanager/data/monitoring/MonitoringService.kt)

## 8. Root authorization

Privileged commands are executed through /system/bin/su.

Authorization is controlled by the installed root solution,
not by the application's Android permission declarations.

The reference root solution is BakaSU.

The application checks the effective UID and records the
result as an internal root access state.

Foreground initialization may perform root verification
automatically. Users can also explicitly request a recheck.

Privileged diagnostic sampling is gated by the recorded
authorization state.

A recorded granted state does not guarantee that root
authorization remains available indefinitely.

The source manifest contains a package visibility query
for com.resukisu.resukisu.

This query is not itself a root permission grant.

Source:

- [RootDiagnosticSource.kt](../app/src/main/java/com/h4ny/kernelmanager/data/diagnostics/RootDiagnosticSource.kt)
- [DiagnosticRepository.kt](../app/src/main/java/com/h4ny/kernelmanager/data/diagnostics/DiagnosticRepository.kt)
- [SharedMonitoringController.kt](../app/src/main/java/com/h4ny/kernelmanager/data/monitoring/SharedMonitoringController.kt)

## 9. Privileged execution boundaries

Privileged execution is centralized in a private command
executor.

Diagnostic commands are internally defined.

CPU profile commands are generated by a dedicated validated
shell implementation.

The application does not expose an arbitrary root command
interface to the user.

Execution safeguards include:

- Shell and application-level timeouts.
- Bounded command output.
- Closed process standard input.
- Coroutine cancellation checks.
- Process termination attempts during cleanup.

These mechanisms do not guarantee termination of every
privileged descendant or uninterruptible kernel operation.

See [Root Operations](ROOT-OPERATIONS.md) for the complete
operation inventory and execution limits.

Source:

- [RootCommandTimeout.kt](../app/src/main/java/com/h4ny/kernelmanager/data/diagnostics/RootCommandTimeout.kt)

## 10. Diagnostic and write separation

System diagnostics are designed to read information without
changing kernel configuration.

The application uses ordinary system interfaces where
available and authorized root access where required.

CPU profile management is a separate write-capable feature.

Its implementation restricts write targets to supported
CPU policies and explicitly enumerated setting fields.

Profile application and restoration require confirmation
through the current user interface.

Monitoring does not automatically apply or continuously
enforce CPU profiles.

Source:

- [CpuProfileShell.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/CpuProfileShell.kt)
- [CpuProfileEngine.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/CpuProfileEngine.kt)
- [H4nYCpuProfiles.kt](../app/src/main/java/com/h4ny/kernelmanager/ui/components/H4nYCpuProfiles.kt)

## 11. CPU transaction safety

CPU profile management includes checks for:

- Root identity.
- Supported device and kernel.
- SELinux Enforcing.
- Expected CPU policy topology.
- Boot identity.
- Supported frequencies and governors.
- Expected configuration before a write.
- Read-back verification after a write.

Recovery information is preserved before controlled
kernel configuration changes.

The transaction engine can attempt rollback after a
failed or uncertain write.

An uncertain write is not treated as verified success.

Successful restoration cannot be guaranteed in every
failure scenario, especially when root access, system
interfaces or kernel behavior change unexpectedly.

Source:

- [RootCpuProfileBackend.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/RootCpuProfileBackend.kt)
- [CpuProfileModels.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/CpuProfileModels.kt)
- [CpuProfileBootId.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/CpuProfileBootId.kt)

## 12. Foreground monitoring

The default monitoring mode is Foreground Only.

MainActivity communicates foreground lifecycle changes
to the diagnostic ViewModel.

The shared monitoring controller coordinates diagnostic
collection and monitoring state.

Root verification is restricted to foreground execution
by the monitoring controller.

Previously authorized diagnostic sampling may continue
in background monitoring modes where permitted.

Source:

- [DiagnosticViewModel.kt](../app/src/main/java/com/h4ny/kernelmanager/ui/diagnostics/DiagnosticViewModel.kt)

## 13. Background monitoring service

Background monitoring uses a non-exported foreground
service.

The service supports internal actions for:

- Start.
- Pause.
- Resume.
- Stop.

The service rejects startup when the controller is configured
for Foreground Only monitoring.

It returns START_NOT_STICKY rather than requesting automatic
sticky recreation.

Its notification provides controls for pausing, resuming,
opening the application and stopping monitoring.

Notification PendingIntents use explicit component targets
and FLAG_IMMUTABLE.

The service uses the specialUse foreground service type
on Android API 34 and newer.

Service cleanup cancels associated coroutine work and
updates the controller's background service state.

## 14. Boot startup

Monitoring startup after boot is disabled by default.

The boot receiver accepts ACTION_BOOT_COMPLETED and reads
the persisted monitoring configuration.

Startup requires:

- Start-on-boot enabled.
- A monitoring mode other than Foreground Only.
- Application notifications enabled.
- The existing monitoring notification channel not disabled.

The receiver uses a five-second configuration processing
timeout.

Its asynchronous broadcast result is completed in a
finally block.

The receiver starts the monitoring service, not a CPU
profile application operation.

This does not constitute a guarantee that every Android
version or device will permit background service startup.

## 15. Persistent preferences

Application preferences use AndroidX Preferences DataStore.

Store name:

h4ny_kernel_manager_settings

The reviewed repository defines five preference keys:

- theme_mode
- language_mode
- monitoring_start_on_boot
- monitoring_mode
- monitoring_precision

The repository uses the application context.

I/O exceptions during preference reads are handled using
empty preferences and the corresponding default values.

These preferences are stored locally through the Android
application storage mechanism.

The implementation does not claim additional application-level
encryption for these preferences.

Source:

- [PreferencesRepository.kt](../app/src/main/java/com/h4ny/kernelmanager/data/repository/PreferencesRepository.kt)

## 16. CPU recovery storage

CPU recovery information uses a dedicated private file:

cpu-profile-recovery-v1

The file is located under context.noBackupFilesDir.

Android AtomicFile is used for recovery record persistence.

The recovery mechanism associates saved information with
the relevant boot identity and validates stored records.

AtomicFile provides a mechanism for safer file replacement.
It is not a cryptographic integrity or encryption mechanism.

An external process with sufficient privileges may still
modify or remove application-private recovery information.

Source:

- [CpuProfileRecoveryStore.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/CpuProfileRecoveryStore.kt)

## 17. Backup and storage exposure

The application source manifest specifies:

- android:allowBackup="false"

The recovery store additionally uses the no-backup directory.

These settings reduce exposure through ordinary Android
backup mechanisms.

They do not prevent access by every privileged process,
device-specific migration mechanism or forensic tool.

The reviewed application source inventory did not identify
the searched external storage APIs or permissions.

## 18. Network communication and privacy

The application source manifest does not declare INTERNET.

It also specifies:

- android:usesCleartextTraffic="false"

The reviewed application source inventory did not identify
the searched network APIs, external sharing interfaces
or external storage interfaces.

The current application design does not include an
intentional remote diagnostics or telemetry feature.

This assessment is based on static source inspection.

The absence of INTERNET in the application manifest does
not independently prove that privileged processes, external
executables or compromised dependencies cannot communicate
over a network.

The cleartext traffic setting is not a universal network
firewall.

Absolute network isolation has not been independently
demonstrated.

## 19. Diagnostic logging

The reviewed application source inventory identified
two Android logging call sites in MonitoringBootReceiver.

They report:

- Boot configuration timeout.
- Failure to start boot monitoring.

The second logging call can include an exception object.

Diagnostic logs should therefore be reviewed and redacted
before being shared publicly.

The static inventory does not establish that Android,
dependencies or the installed root solution never generate
additional logs.

## 20. Dependency and native code boundaries

The application uses AndroidX, Kotlin and other resolved
third-party runtime dependencies.

Dependency license and binary inventories have been
reviewed during the technical pre-publication audit.

The audited APK contains native libraries supplied by
AndroidX dependencies.

Dependency provenance and license verification do not
constitute a complete vulnerability assessment.

Dependency changes require renewed review.

See:

- [Third-party notices](../THIRD-PARTY-NOTICES.md)
- [Licensing and release gate](LICENSING.md)

## 21. Release signing and distribution

The project uses a dedicated official Release signing
identity.

The private signing key is maintained outside the public
source candidate inventory.

Release signing is performed through a local build and
signing workflow.

The official distribution model requires:

- An approved Release artifact.
- Verification of its signing certificate.
- SHA-256 artifact checksums.
- Release notes and known limitations.
- Explicit maintainer approval before publication.

A valid APK signature establishes integrity relative to
the signing identity.

It does not independently establish that an APK is safe
or reproducibly built from the published source.

Build verification is addressed separately.

## 22. Security validation and limitations

Technical validation includes static source review,
repository integrity checks, unit tests and runtime tests
on the reference development device.

CPU write and restoration testing has been performed
with the Debug build.

Equivalent signed Release write and restoration testing
remains pending at this documentation stage.

Other devices and Android versions have not received
equivalent runtime validation.

The current documentation is not an independent security
certification.

Public distribution remains subject to the project's
remaining publication gates.

## 23. Vulnerability reporting

Security vulnerabilities should be reported through
the project's private vulnerability reporting route.

Sensitive vulnerability details must not be posted in
public issues.

If private reporting is unavailable, users should request
a private reporting channel without disclosing the
vulnerability details publicly.

The maintainer must enable and verify the private
reporting route before publication.

See [Security policy](../SECURITY.md).

## 24. Source transparency

The project intends to make its application source
available for public inspection under the H4nY
Source-Available License.

Security-relevant implementation details are documented
so users can inspect the actual code rather than relying
solely on security claims.

Source availability does not replace runtime validation,
dependency review or independent security assessment.

---

Copyright (c) 2026 H4nY_dev
