# H4nY Kernel Manager — Kernel Writes

**Version:** v0.1-alpha  
**Standard:** H4nY Security & Transparency  
**Status:** Pre-release documentation — pending final validation

## 1. Purpose

This document describes the kernel configuration writes implemented
by H4nY Kernel Manager v0.1-alpha, their authorization requirements,
validation rules, transaction handling and recovery limitations.

It documents existing functionality rather than planned features.

## 2. Security principles

- Transparent by Design.
- Security First.
- Read-only by Default.
- User Control.
- Verified & Reversible, within documented technical limitations.

Reversibility is an engineering objective, not an unconditional
guarantee that every failure can be recovered automatically.

## 3. Supported environment

CPU profile controls target the following reference environment:

| Property | Required value |
|---|---|
| Device | onclite |
| Kernel | 4.9.337-H4nY-v0.2-dev-ge9588aa25128 |
| Root identity | UID 0 |
| SELinux | Enforcing |
| CPU driver | msm |
| CPU policies | policy0 and policy4 |

The application also requires a compatible runtime integration state.

Other devices and kernel releases are not validated write targets
for this version.

Source: [CpuProfileModels.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/CpuProfileModels.kt)

## 4. Exact kernel write inventory

The CPU profile implementation writes only the following sysfs
configuration fields.

| Policy | Writable path |
|---|---|
| policy0 | /sys/devices/system/cpu/cpufreq/policy0/scaling_min_freq |
| policy0 | /sys/devices/system/cpu/cpufreq/policy0/scaling_max_freq |
| policy0 | /sys/devices/system/cpu/cpufreq/policy0/scaling_governor |
| policy4 | /sys/devices/system/cpu/cpufreq/policy4/scaling_min_freq |
| policy4 | /sys/devices/system/cpu/cpufreq/policy4/scaling_max_freq |
| policy4 | /sys/devices/system/cpu/cpufreq/policy4/scaling_governor |

There is one kernel write implementation in the CPU profile shell
command generator.

Profile application, explicit restoration and transaction rollback
use the same restricted write interface.

The application does not expose an arbitrary kernel path or shell
command input through this interface.

Source: [CpuProfileShell.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/CpuProfileShell.kt)

## 5. Supported CPU policies

| Policy | Related CPUs |
|---|---|
| policy0 | 0, 1, 2, 3 |
| policy4 | 4, 5, 6, 7 |

The privileged shell checks that exactly two policy paths exist
and that policy0 and policy4 are directories.

Reference snapshot validation and individual write guards provide
additional topology and compatibility checks.

## 6. Allowed frequency values

All frequency values are expressed in kHz.

### policy0

- 614400
- 883200
- 1036800
- 1363200
- 1536000
- 1670400
- 1804800

### policy4

- 633600
- 902400
- 1094400
- 1401600
- 1555200
- 1804800

Both minimum and maximum frequencies must belong to the relevant
policy allowlist.

The minimum must not exceed the maximum.

The target frequencies must also be present in the live kernel's
available frequency list before a write.

## 7. Allowed governors

The known governor allowlist contains:

- interactive
- conservative
- ondemand
- userspace
- powersave
- performance
- schedutil

A governor must also be available in the relevant live CPU policy.

The allowlist does not mean that every governor is exposed as a
standalone user-selectable control.

The predefined CPU profiles use schedutil.

Restoration may return a previously captured supported governor.

## 8. Predefined CPU profiles

| Profile | Policy | Minimum kHz | Maximum kHz | Governor |
|---|---|---:|---:|---|
| Battery | policy0 | 614400 | 1363200 | schedutil |
| Battery | policy4 | 633600 | 1401600 | schedutil |
| Balanced | policy0 | 614400 | 1804800 | schedutil |
| Balanced | policy4 | 633600 | 1804800 | schedutil |
| Performance | policy0 | 1036800 | 1804800 | schedutil |
| Performance | policy4 | 1094400 | 1804800 | schedutil |

These profiles change CPU frequency limits and, when necessary,
the governor.

They do not change CPU voltage, hardware frequency tables,
thermal protection or CPU core online state.

Performance may increase power consumption and heat generation.
Battery may reduce peak performance.

Actual effects depend on workload and kernel behavior.

## 9. User authorization

Profile controls require:

- Foreground application state.
- No active diagnostic refresh or root verification.
- RootAccessState.GRANTED.
- KernelCompatibility.COMPATIBLE.
- The supported device and kernel release.
- SELinux Enforcing.
- An available profile inspection.
- No conflicting profile operation.

Applying a profile requires a valid inspection without pending
recovery or storage errors.

Explicit restoration requires an inspection permitting restoration.

The user interface presents confirmation dialogs for applying
profiles and restoring original settings.

Sources:

- [H4nYCpuProfiles.kt](../app/src/main/java/com/h4ny/kernelmanager/ui/components/H4nYCpuProfiles.kt)
- [DiagnosticViewModel.kt](../app/src/main/java/com/h4ny/kernelmanager/ui/diagnostics/DiagnosticViewModel.kt)

## 10. Privileged execution boundary

The write execution path is:

User interface -> DiagnosticViewModel -> CpuProfileEngine ->
RootCpuProfileBackend -> RootDiagnosticSource -> CpuProfileShell.

The shell command is generated from validated structured arguments.

The root executor uses /system/bin/su.

Actual root authorization remains controlled by the external
root solution. A previously observed GRANTED state does not
guarantee that subsequent privileged execution will succeed.

Sources:

- [RootCpuProfileBackend.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/RootCpuProfileBackend.kt)
- [RootDiagnosticSource.kt](../app/src/main/java/com/h4ny/kernelmanager/data/diagnostics/RootDiagnosticSource.kt)

## 11. Reference snapshot validation

Before changing CPU configuration, the engine obtains a validated
reference snapshot.

The snapshot includes:

- Current boot ID.
- CPU policy identifiers.
- Related CPU lists.
- Scaling driver.
- Available frequencies and governors.
- Hardware minimum and maximum frequencies.
- Current minimum and maximum frequencies.
- Current governor.

The shell response must contain exactly four logical lines:
a BOOT header, two policy records and an END marker.

Missing or duplicate policies and malformed records are rejected.

The parsed snapshot must satisfy reference validation.

## 12. Input validation

The shell command generator accepts structured policy identifiers
and enumerated setting fields.

The boot ID must match the supported UUID format.

Both expected and proposed CPU settings are validated.

Numeric values must use their canonical decimal representation.

Governor values must belong to the known allowlist.

Invalid arguments are rejected before privileged command execution.

## 13. Per-write runtime guards

Each generated write command checks:

- Root UID 0.
- Device identity.
- Exact kernel release.
- SELinux Enforcing.
- Expected CPU policy topology.
- Matching boot ID.
- Related CPU list.
- Scaling driver msm.
- Expected hardware frequency boundaries.
- Availability of target frequencies and governor.
- Expected current minimum, maximum and governor.
- Writability of the selected sysfs field.

The expected-state checks reduce the risk of overwriting unexpected
external changes.

They do not provide an atomic compare-and-write operation against
other privileged processes.

## 14. Write execution and readback

After successful validation, the command writes one canonical
value to one enumerated sysfs field.

It immediately reads the same field and compares the returned
value with the requested value.

A successful command emits VERIFIED.

The root diagnostic layer maps command results as follows:

| Result | Interpretation |
|---|---|
| Invalid generated command | REJECTED |
| Exit 0 with exact VERIFIED output | VERIFIED |
| Exit 20 | REJECTED |
| Exit 21 | UNKNOWN |
| Missing result or other response | UNKNOWN |

Exit 21 represents a write or readback failure.

UNKNOWN does not prove that the kernel remained unchanged.

## 15. Transaction serialization

The application owns a shared CPU profile engine.

The engine uses a coroutine Mutex to serialize its operations.

This prevents overlapping transactions within that engine.

Changing transactions run inside a NonCancellable coroutine
context after initial cancellation checks.

This does not prevent process termination, device shutdown,
kernel failure or interference from external privileged software.

Source: [CpuProfileEngine.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/CpuProfileEngine.kt)

## 16. Original configuration capture

The first changing profile operation captures the validated
same-boot original CPU configuration.

Subsequent successful profile changes retain that original
configuration rather than replacing it with the preceding profile.

If the requested profile already matches the live configuration,
the engine returns ALREADY_MATCHES without issuing kernel writes.

A no-op does not create a new original configuration record.

## 17. Recovery persistence before writes

Before starting a changing transaction, the engine saves a recovery
record with pending=true.

The production recovery store verifies the saved record by reading
it back.

If this persistence operation fails, the transaction returns
STORAGE_ERROR before entering the kernel write sequence.

The pending marker allows later inspection to identify an
interrupted or uncertain transaction.

## 18. Safe frequency transition ordering

The engine processes policy0 and policy4 sequentially.

For each policy, if the desired minimum exceeds the current
maximum, the field order is:

1. Maximum frequency.
2. Minimum frequency.
3. Governor.

Otherwise, the field order is:

1. Minimum frequency.
2. Maximum frequency.
3. Governor.

Unchanged fields are skipped.

This ordering avoids intentionally creating an inverted frequency
range during a supported transition.

Each successful field write updates the expected state for the
next write.

## 19. Final transaction verification

After attempting the requested transition, the engine reads a
fresh validated snapshot.

Success requires:

- A VERIFIED transition result.
- An available reference snapshot.
- The same boot ID.
- Exact matching target settings for both CPU policies.

Only then can the operation report APPLIED or RESTORED.

This is verification of the observed configuration at that time,
not a guarantee that another process cannot change it later.

## 20. Automatic rollback

When a transition fails verification, the engine attempts to
restore the configuration observed immediately before that
transaction.

Rollback is attempted only when a valid live snapshot exists,
the boot ID still matches and the previous settings are supported.

The engine uses the same restricted write interface and safe
frequency transition ordering.

A verified rollback requires:

- The original attempt was not UNKNOWN.
- The rollback transition returned VERIFIED.
- A fresh validated snapshot is available.
- The boot ID still matches.
- Both policies match the pre-transaction configuration.

The result is ROLLED_BACK only when these conditions are met.

Otherwise, the result is ROLLBACK_UNCERTAIN.

## 21. Uncertain transaction handling

An UNKNOWN write result is treated conservatively.

Even if later readback matches the previous configuration, the
engine does not report a verified rollback for that attempt.

ROLLBACK_UNCERTAIN preserves the pending recovery record.

Further profile applications are blocked while pending recovery
is detected.

Explicit restoration remains available when the inspection and
runtime requirements permit it.

Automatic rollback is part of the already authorized transaction,
not an independent background profile operation.

## 22. Explicit restoration

Restore Original targets the saved original configuration from
the same boot.

It does not necessarily restore the Balanced profile or factory
defaults.

Restoration uses the same validation, persistence, transaction,
readback and rollback mechanisms as profile application.

Successful restoration clears the recovery record.

A verified rollback of a failed restoration preserves the
preceding recovery record.

If final recovery persistence fails, STORAGE_ERROR is reported.
The kernel configuration may already have changed.

## 23. Recovery record storage

The production recovery store uses Android AtomicFile in the
application's noBackupFilesDir.

Filename:

    cpu-profile-recovery-v1

The record contains a boot ID, original settings for both policies
and a pending flag.

The file reader accepts a maximum of 512 bytes.

An empty recovery state is represented by the exact text EMPTY
followed by a newline.

A populated record has the following structure:

    KM5|<boot-id>|<pending>
    0|<min-khz>|<max-khz>|<governor>
    4|<min-khz>|<max-khz>|<governor>

Each line ends with a newline.

The pending field is either 0 or 1.

The codec validates the format, policy ordering, allowed settings
and canonical encoding.

The storage implementation detects an interrupted initial write
when a staging file exists without a base or backup file.

Saved records are read back for verification.

AtomicFile and canonical encoding do not provide cryptographic
authentication or protection against arbitrary root-level changes.

Source: [CpuProfileRecoveryStore.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/CpuProfileRecoveryStore.kt)

## 24. Process recreation and device reboot

A saved original configuration may be recovered after application
process recreation during the same device boot.

Pending recovery blocks new profile applications.

A previous-boot record is discarded only after observing a
validated live snapshot with a different boot ID.

Settings saved during an earlier boot are not automatically
restored onto the current boot.

Profile inspection may update private recovery storage when
discarding a stale record, but does not write CPU configuration.

CPU profiles are not automatically reapplied by the boot receiver.

The boot ID validator accepts the canonical hexadecimal UUID
shape, including uppercase and lowercase hexadecimal digits.

Sources:

- [CpuProfileBootId.kt](../app/src/main/java/com/h4ny/kernelmanager/data/profiles/CpuProfileBootId.kt)
- [MonitoringBootReceiver.kt](../app/src/main/java/com/h4ny/kernelmanager/data/monitoring/MonitoringBootReceiver.kt)

## 25. Command execution limits

CPU profile commands use the default root command timeout policy.

The default inner timeout is 3.5 seconds and the outer execution
deadline is 5 seconds.

The root executor also limits collected output to 65536 bytes.

These limits apply to individual root commands, not to the entire
multi-command CPU transaction.

Timeouts and unexpected results may leave the actual kernel state
uncertain.

Process cleanup does not establish a universal guarantee that
all privileged descendant processes have terminated.

Source: [RootCommandTimeout.kt](../app/src/main/java/com/h4ny/kernelmanager/data/diagnostics/RootCommandTimeout.kt)

## 26. Operations outside the write inventory

The audited CPU profile implementation does not provide writes to:

- CPU voltage controls.
- CPU core online controls.
- GPU configuration.
- RAM or ZRAM configuration.
- Virtual memory tunables.
- Storage and I/O schedulers.
- Battery charging controls.
- Thermal protection controls.
- SELinux configuration.
- Kernel modules.
- Boot images or firmware.
- SUSFS configuration.

Diagnostic reads are separate from CPU configuration writes.

This inventory describes application-owned kernel write functionality.
It is not a universal restriction on the external root solution,
external diagnostic clients or other privileged software.

See [ROOT-OPERATIONS.md](ROOT-OPERATIONS.md).

## 27. Unit test coverage

The CPU profile test inventory contains 19 test methods across
two test files.

### CPU profile engine and validation tests

- All predefined profiles and restoration.
- No-op operations without writes.
- Failure on the second policy.
- Unknown write results.
- Failed rollback and blocked further application.
- Unsupported reference environment.
- Boot change invalidation.
- Safe maximum-before-minimum ordering.
- Missing and duplicate policy records.
- Unexpected shell command values.
- Original configuration across engine recreation.
- Pending recovery after simulated process death.
- Initial persistence failure.
- Final persistence failure.
- Corrupt storage handling.
- Stale pending records after simulated reboot.
- Recovery codec validation.

### Boot ID tests

- Valid boot ID acceptance.
- Malformed boot ID rejection.

The engine tests use simulated backends and recovery stores.
They do not execute privileged kernel writes.

The shell validation tests inspect generated commands and parser
behavior rather than executing the commands against a real kernel.

The process-death and reboot cases in these unit tests are
simulated state transitions.

The broader application test suite also contains six root
command timeout tests.

Sources:

- [CpuProfileEngineTest.kt](../app/src/test/java/com/h4ny/kernelmanager/data/profiles/CpuProfileEngineTest.kt)
- [CpuProfileBootIdTest.kt](../app/src/test/java/com/h4ny/kernelmanager/data/profiles/CpuProfileBootIdTest.kt)

## 28. Runtime validation status

Previous development validation recorded successful CPU profile
application and restoration using the Debug application on the
reference onclite device.

The Battery profile was applied and the original CPU configuration
was restored and independently checked.

The Performance profile has not completed equivalent physical
device write validation.

Equivalent signed Release write and restoration testing remains
pending.

Previous clean Debug and Release unit test runs recorded 25
successful tests each.

The current documentation inventory did not rerun these tests.

## 29. Known limitations

- CPU transactions are not atomic kernel transactions.
- External privileged processes can modify CPU configuration.
- Readback verifies observed state at a particular time.
- Root authorization may change during an operation.
- Recovery storage may become unavailable or corrupted.
- NonCancellable does not prevent process death.
- Timeout handling cannot guarantee universal process termination.
- Automatic rollback can fail or remain uncertain.
- Same-boot restoration requires a usable recovery record.
- Previous-boot records are not restored automatically.
- Simulated tests do not establish complete real-device behavior.
- Other devices and kernel versions remain unvalidated.
- Signed Release write validation remains pending.

This documentation does not constitute independent security
certification or a guarantee against device instability.

## 30. Source transparency

The source implementation, write inventory, validation rules,
transaction logic, recovery format and unit tests are intended
to be available for public review with the approved release.

Users should be able to inspect how privileged configuration
changes are performed and how failures are handled.

Public source availability alone does not establish that a
distributed binary was reproducibly built from that source.

Related documentation:

- [ROOT-OPERATIONS.md](ROOT-OPERATIONS.md)
- [SECURITY-ARCHITECTURE.md](SECURITY-ARCHITECTURE.md)
- [LICENSING.md](LICENSING.md)
- [SECURITY.md](../SECURITY.md)

Publication remains subject to the remaining release gates.
