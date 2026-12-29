# KM5.2 + KM5.3 — CPU Profile Engine

Implementation baseline: commit 15a31091d7e7d4229b40ab078018bce28707bd4e.
Reference: Xiaomi Redmi 7 (onclite), 4.9.337-H4nY-v0.2-dev-ge9588aa25128.

## Approved settings (kHz)

| Profile | policy0 min | policy0 max | policy4 min | policy4 max |
|---|---:|---:|---:|---:|
| Battery | 614400 | 1363200 | 633600 | 1401600 |
| Balanced | 614400 | 1804800 | 633600 | 1804800 |
| Performance | 1036800 | 1804800 | 1094400 | 1804800 |

All named profiles use schedutil. Performance does not overclock.
Actual effects on temperature, battery life and performance are unmeasured.

## Architecture at KM5.3 (before GUI integration)

- Application-owned lazy CpuProfileEngine, with a single mutex.
- Fixed root commands and enumerated policy/field identifiers; no arbitrary commands.
- Root UID, onclite, exact kernel, Enforcing SELinux and two policy directories required.
- Audited driver, core topology, hardware bounds, available frequencies and governor
  validated before a transaction.
- Expected current settings and boot ID checked again before each write.
- No changes to thermal settings, security settings, GPU, or other tunables.
- Min/max writes ordered to maintain a valid interval.
- Read-back after each write and full snapshot after the transaction.
- A failed transaction attempts verified rollback to its immediate pre-state.
- Unknown command outcome or unverifiable rollback blocks further profile application
  until explicit recovery; a successful explicit restore clears that in-memory flag.
- Original settings saved before the first changing operation and restored explicitly.
  The original snapshot is scoped to the current process and boot; it is not persisted.
- Inspect reports a currently observed matching profile, not a persisted requested name.

## Validation

The included JUnit tests simulate the engine through a fake backend. They do not
write to a device. Build and execute with Gradle :app:testReleaseUnitTest.
A separate host review exercised substituted shell commands against temporary mock
files, including guard rejection and read-back. Android runtime behavior and
PowerHAL interaction have not been verified yet.

## Initial KM5.3 limitations (durable storage and GUI superseded by KM5.4)

No GUI calls the engine yet; no profile is applied during launch, boot, installation,
or monitoring. KM5.4 will wire explicit foreground user actions to the engine and
display read-back state and all failure outcomes. No continuous enforcement is intended.

The sysfs interface is not atomic across fields or policies. An external writer can
race the checks, and read-back only establishes an observation at the time of the read.
The app process may die between writes; RAM-only rollback state is then lost. A root
command timeout can leave an uncertain outcome. Treat uncertain recovery as a failure,
not as confirmation of restoration. Before enabling the GUI, add a durable same-boot
recovery strategy and perform on-device validation with actual root authorization,
including thermal behavior, external changes, and recovery. No new runtime dependency
is introduced; JUnit is a test-only dependency.

## KM5.4 — explicit dashboard controls and durable recovery

- The application stores the same-boot original settings in an AtomicFile in its
  private no-backup directory. The store is bounded, strictly parsed and verified
  after saving. No storage or network permission is added.
- Before a CPU transaction, the record is saved with a pending marker. A verified
  success retains the original; successful explicit restore clears it. Verified
  rollback restores the previous record. Unknown outcomes keep the pending record.
- If the process is killed mid-transaction, a subsequent inspection can detect
  the pending record. Only explicit restoration is allowed, and only within the
  same validated boot. No automatic CPU writes occur at launch or boot.
- A storage failure blocks changes if the record cannot be verified. A corrupt
  record is never silently replaced. Clearing app data removes the recovery record.
- Dashboard uses the existing profile cards, actual audited policy limits,
  localized confirmations and result messages. The highlighted profile reflects
  the last successful observation, not continuous enforcement. Read-only refresh
  occurs on entry, foreground return, and manual verification.
- Controls require verified root, Compatible status, exact reference device/kernel
  and Enforcing SELinux; the root backend repeats its own guards.
- Added seven simulated recovery tests to the ten original tests, including
  recreation, pending recovery, storage failure, reboot and malformed records.

Device validation is still required. Test Battery and restore first; verify exact
sysfs read-back and original values. Test cancellation, root denial, app restart
and reboot without boot application. Test higher minimum frequencies only briefly
while observing temperature; do not disable thermal limits. A persistent journal
cannot guarantee immediate recovery if root is unavailable or another writer
continues to change sysfs.

## KM5.5 — validation checkpoint (2026-12-29)

KM5.4 test APK SHA-256: `8ee1dbc1293edf3d9a67093f464f8b1d0d8ec032d8d530946252c81392713421`.

- KM5.4 release build and 17/17 simulated unit tests passed.
- KM5.5a: Battery application, cancellation, process restart and exact same-boot restoration passed.
- KM5.5b: 8/8 GUI and independent CPU read-back checks passed in 150 seconds.
- KM5.5c: 4/4 Performance and restoration checks passed in 87 seconds.
- All three named profiles matched the audited limits above; original Balanced
  settings were restored, with the same boot ID and PID during each automated run.
- Final PSS: 65953 KiB (KM5.5b), 75013 KiB (KM5.5c); crash buffers were empty.
  These are point observations, not a memory-leak or energy benchmark.
- KM5.5e removes a redundant null check in the GUI without changing its intended guards.

Evidence directories under media/reports:
- KM5.5a-20261229-223547-D38EcZpg
- KM5.5b-Auto-v3-20261229-230007-gxj7eEdJ
- KM5.5c-Performance-20261229-230935-BLNtD158

KM5.5d physical reboot validation remains deferred because the reference device
provides the notebook's hotspot. Root denial, physical mid-transaction interruption,
external-writer races and long-term thermal/energy effects remain unverified on-device.
The checkpoint is not a full KM5 completion or public release. The prior KM5.4 APK
was the runtime-tested artifact; the final source cleanup requires a fresh build.

## KM5.5d - Reboot Recovery Validation

Status: PASS
Date: 2026-12-29

- Previous boot ID: c5504e41-e2bd-4aa4-8373-c4251c33d5c6
- New boot ID: 9f39e36f-60db-4d37-b365-e53e8a4c4022
- Battery profile verified before reboot.
- Default CPU limits verified after reboot.
- Policy 0: 614400-1804800 kHz, schedutil.
- Policy 4: 633600-1804800 kHz, schedutil.
- Opening the application did not change CPU settings.
- GUI validation: 6/6 PASS.
- Stale recovery action no longer displayed.
- Crash buffer: empty.
- Warm start: 376 ms.
- Runtime validation performed on KM5.4 test APK.
- KM5.5e source build and 17 unit tests passed separately.
- Wireless ADB unavailable after reboot; USB ADB used.

Report:
media/reports/KM5.5d-After-Reboot-toQtkfzY

KM5 implementation and planned functional validation are complete.
Long-term energy and performance benefits remain unverified.
