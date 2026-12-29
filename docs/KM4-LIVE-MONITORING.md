# KM4.7 - Live Monitoring & History

Author: H4nY_dev
Application: H4nY Kernel Manager
Version: v0.1-alpha
Date: 2026-12-29
Status: Implementation complete with notes
Git checkpoint: km4-live-monitoring

## Reference Device

- Xiaomi Redmi 7 (onclite)
- H4nY Kernel v0.2-dev
- Linux kernel 4.9.337
- ARM64 / Non-GKI
- BakaSU root integration
- SELinux Enforcing

## Completed Milestones

| Milestone | Status |
|---|---|
| KM4.7.1 Monitoring Architecture | COMPLETE |
| KM4.7.2 Live Sampling Engine | COMPLETE |
| KM4.7.3 History & Live GUI | COMPLETE |
| KM4.7.4 Background Monitoring | COMPLETE |
| KM4.7.5 Resource Optimization | COMPLETE WITH NOTES |
| KM4.7.6 Documentation & Git | COMPLETE |

## Monitoring Architecture

- Application-scoped SharedMonitoringController.
- Lifecycle-aware UI state collection.
- Shared diagnostic state and monitoring history.
- Serialized sampling operations.
- Monotonic sampling deadlines.
- Screen-specific sampling policies.
- Adaptive background sampling intervals.
- Read-only diagnostic operations.
- Explicit user-controlled pause and resume.

## Foreground Sampling

| Sampling group | Interval |
|---|---:|
| CPU usage | 1000 ms |
| CPU frequency | 1000 ms |
| CPU online state | 2000 ms |
| Memory | 2000 ms |
| CPU thermal | 3000 ms |
| RAM details | 5000 ms |
| Battery | 5000 ms |
| Battery details | 10000 ms |
| CPU statistics | 10000 ms |

Sampling groups are selected according to the active
diagnostic screen. Actual intervals can be longer
depending on operation duration and system scheduling.

## Monitoring History

- Five-minute rolling history.
- Bounded in-memory storage.
- CPU usage and temperature history.
- RAM usage history.
- Battery level history.
- Explicit discontinuities for missing samples.
- Interactive charts with timestamp selection.
- Independent metric history revisions.

History is not persistent across process termination.

## Background Monitoring

Supported modes:

- Foreground only (default).
- Battery background monitoring.
- Full background monitoring.

Supported precision levels:

- Power saving.
- Balanced.
- High precision.

Background monitoring requires explicit user activation.
A foreground service provides monitoring status and
pause, resume, open and stop actions.

Optional monitoring after reboot is disabled by default.

Notification permission and monitoring configuration
are respected. Automatic boot monitoring was tested
successfully on the reference device.

Continuous sampling during deep sleep is not guaranteed.

## Resource Optimization

Implemented optimizations include:

- Lifecycle-aware Compose state collection.
- Selective UI state observation.
- Independent history revisions.
- Reduced unnecessary scheduler restarts.
- Cached chart and gauge calculations.
- Adaptive UI rendering during scrolling.

The experimental LazyColumn migration was reverted
after scrolling regressions were observed.

Diagnostic screens retain the Column-based layout.

Adaptive rendering temporarily holds displayed
diagnostic values during scrolling and catches up
after scrolling stops. Sampling remains independent.

Its isolated performance benefit has not been proven.

## Release Performance Build

- Non-debuggable APK.
- Existing development signing certificate.
- No production signing changes.
- No additional R8 configuration introduced.
- Successful APK integrity verification.
- Successful installation on onclite.

APK SHA-256:

aa0c8c36a5bec053f01bea6c46f667f26406b2392bd0b9198f2c8cec0db98700

## Release Startup Results

| Metric | Observed value |
|---|---:|
| Cold start | 845 ms |
| Initial PSS | 48.10 MiB |
| Initial RSS | 124.29 MiB |
| APK size (approximate) | 23 MiB |
| Activity count | 1 |

No crash buffer entries were reported during
the startup validation.

These results represent a single measured startup.

## Scroll Benchmark

Active monitoring, collapsed diagnostic sections,
foreground-only mode and no screen recording.

| Screen | Debug jank | Release jank |
|---|---:|---:|
| CPU | 16.63% | 5.61% |
| RAM | 7.27% | 12.83% |
| Battery | 8.50% | 8.61% |

| Screen | Debug PSS | Release PSS |
|---|---:|---:|
| CPU | 97.47 MiB | 90.30 MiB |
| RAM | 99.45 MiB | 93.17 MiB |
| Battery | 103.32 MiB | 96.00 MiB |

| Screen | Debug P95/P99 | Release P95/P99 |
|---|---:|---:|
| CPU | 44/117 ms | 29/65 ms |
| RAM | 34/48 ms | 31/44 ms |
| Battery | 32/38 ms | 27/34 ms |

Aggregate frame statistics:

- Debug: 287 janky frames / 2706 frames (10.61%).
- Release: 252 janky frames / 2832 frames (8.90%).
- Slow UI thread events: 239 to 45.
- Missed Vsync events: 4 to 0.
- Application PID remained unchanged.

## Known Limitations

- Jank below 5% has not been achieved.
- Collapsed-screen PSS target remains unmet.
- Expanded-screen Release memory requires validation.
- Settled Release memory requires validation.
- Release background CPU usage requires validation.
- RAM screen jank increased in the Release test.
- Long-term energy consumption remains unmeasured.
- Benchmark results are not statistically conclusive.
- Screen selection and monitoring state require
  visual confirmation.
- No memory leak has been conclusively established.

## Conclusion

KM4.7.5 is accepted as COMPLETE WITH NOTES.

Performance optimization remains an ongoing
development priority. Outstanding targets are
maintained in PERFORMANCE-STRATEGY.md.

This checkpoint does not represent a public release.
