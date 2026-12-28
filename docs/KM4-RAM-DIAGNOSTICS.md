# KM4.5 - RAM Diagnostics

## Milestone information

- Project: H4nY Kernel Manager
- Developer: H4nY_dev
- Application version: v0.1-alpha
- Target device: Xiaomi Redmi 7 (onclite)
- Date: 2026-12-28
- Status: COMPLETE WITH NOTES
- Kernel: H4nY v0.2-dev, Linux 4.9.337
- Previous milestone: km4-cpu-diagnostics
- Current milestone: km4-ram-diagnostics

## 1. Objectives

Implement comprehensive read-only memory diagnostics,
including RAM, ZRAM, swap, memory pressure and VM parameters.

Maintain a shared diagnostic architecture and avoid
unnecessary background services or monitoring loops.

## 2. Diagnostic architecture

Implemented components:

- RamDiagnosticModels.kt
- RamDiagnosticSource.kt
- DiagnosticRepository.kt integration
- RootDiagnosticSource.kt RAM_DETAILS operation
- RamScreen.kt
- H4nYNavHost.kt integration
- English and Czech localization

The RAM screen uses the existing activity-scoped
DiagnosticViewModel and shared DiagnosticSnapshot.

Dashboard and RAM overview use Android ActivityManager
memory information from the same snapshot.

Detailed kernel memory information is obtained from
/proc/meminfo when accessible.

Additional privileged diagnostics are collected through
a fixed, read-only, batched root command.

The command does not accept user-supplied shell arguments.
No kernel settings are modified.

## 3. RAM diagnostics

Supported measurements:

- Total memory
- Used memory
- Available memory
- Memory utilization
- Free memory
- Cached memory
- Buffers
- Anonymous memory
- Shared memory
- Slab memory
- Reclaimable and unreclaimable slab
- Swap cache
- Kernel stack
- Page tables

Used memory is calculated as total minus available memory.

Free memory and available memory are distinct measurements.

Android API and kernel details may be sampled at different
times and should not be treated as an atomic measurement.

## 4. ZRAM diagnostics

Supported measurements:

- ZRAM device identification
- Initialization state
- Disk capacity
- Active compression algorithm
- Available compression algorithms
- Original data size
- Compressed data size
- Physical memory consumption
- Compression ratio
- Estimated memory savings
- Memory savings percentage
- Memory limit
- Peak memory consumption
- Same pages
- Compacted pages
- Huge pages
- Maximum compression streams

Compression ratio:

    originalBytes / compressedBytes

Estimated net memory savings:

    originalBytes - memoryUsedBytes

Memory savings percentage:

    memorySavingsBytes / originalBytes * 100

Undefined ratios are represented as unavailable.
Negative net savings are preserved.

A zero memory limit represents unlimited memory.

The target kernel exposes ten mm_stat columns.
The first eight supported fields are parsed.
The two additional deduplication fields are not exposed
because their interpretation has not been validated.

## 5. Swap diagnostics

Supported measurements:

- Total swap
- Used swap
- Free swap
- Swap utilization
- Active swap devices
- Device type
- Device priority
- Per-device capacity and utilization

An empty device list is distinct from unavailable data.

## 6. Memory pressure

Pressure Stall Information (PSI):

- some avg10
- some avg60
- some avg300
- some total
- full avg10
- full avg60
- full avg300
- full total

PSI averages are percentages.
Cumulative stall time is converted from microseconds
to seconds for display.

Zero is a valid measurement and is not interpreted
as missing data.

## 7. VM parameters

Read-only parameters:

- swappiness
- vfs_cache_pressure
- dirty_ratio
- dirty_background_ratio
- dirty_bytes
- dirty_background_bytes
- min_free_kbytes
- extra_free_kbytes
- page-cluster

No parameter modification is implemented.

## 8. Target-device reference audit

Observed reference configuration:

- ZRAM capacity: 1073741824 bytes
- Compression algorithm: zstd
- ZRAM initialized: yes
- Maximum compression streams: 8
- Swappiness: 100
- VFS cache pressure: 100
- Dirty ratio: 20
- Dirty background ratio: 10
- Dirty bytes: 0
- Dirty background bytes: 0
- Minimum free memory: 6748 KiB
- Extra free memory: 12825 KiB
- Page cluster: 3
- Swap priority: -1

Reference ZRAM sample:

- Original data: 493330432 bytes
- Compressed data: 113650723 bytes
- Physical memory consumption: 120082432 bytes
- Compression ratio: approximately 4.34:1

These values are historical observations, not constants
or guaranteed current device settings.

## 9. GUI implementation

- Shared diagnostic layout
- Circular RAM utilization gauge
- Responsive memory metric pairs
- ZRAM diagnostic section
- Swap diagnostic section
- PSI diagnostic section
- Expandable memory details
- Expandable ZRAM statistics
- Expandable VM parameters
- Manual refresh
- Localized unavailable states
- English and Czech resources
- Memory history chart placeholder

Continuous monitoring and history collection are
reserved for KM4.7.

## 10. Resource optimization

Implemented design decisions:

- Shared DiagnosticViewModel
- Shared diagnostic snapshot
- No independent RAM background service
- No independent navigation-triggered sampling loop
- Batched privileged RAM reads
- Collapsible diagnostic sections
- Non-animated gauges
- Composition-local reuse of number formatters

These decisions reduce potential unnecessary work.
Their individual memory savings have not been isolated
or independently benchmarked.

## 11. Build and installation validation

- Build: SUCCESS
- Build duration: 17 seconds
- Gradle tasks: 35
- Executed tasks: 10
- Up-to-date tasks: 25
- Installation: SUCCESS
- Cold start: 1432 ms
- Initial crash buffer: empty

APK SHA256:

25204669c2a49c3ab484e9df589a64c8677e235436c81ebc321dfddb5ecdb1c8

## 12. Functional acceptance

Manual device validation reported by the developer:

| Test | Result |
| --- | --- |
| Real RAM measurements | PASS |
| Dashboard synchronization | PASS |
| ZRAM capacity and zstd | PASS |
| Compression ratio and savings | PASS |
| Expandable ZRAM statistics | PASS |
| Swap utilization and devices | PASS |
| PSI some and full | PASS |
| Expandable memory details | PASS |
| VM parameters | PASS |
| Manual refresh | PASS |
| English and Czech localization | PASS |
| Scrolling and navigation | PASS |

Total: 12 PASS, 0 FAIL, 0 SKIP.

No functional issues reported.

## 13. Memory performance validation

Raw measurements from dumpsys meminfo:

| State | PSS KiB | RSS KiB | Swap PSS KiB |
| --- | ---: | ---: | ---: |
| Cold start | 71363 | 163156 | 235 |
| RAM collapsed | 107310 | 203652 | 112 |
| RAM expanded | 99714 | 196104 | 112 |
| Dashboard settled | 104576 | 201088 | 112 |

Process identity during navigation validation:

- Initial PID: 3038
- Final PID: 3038
- Activities: 1
- ViewRootImpl: 1
- AppContexts: 6
- Crash buffer: empty

Provisional performance targets:

| State | Target MiB PSS | Observed MiB PSS | Result |
| --- | ---: | ---: | --- |
| Cold start | 80 | 69.69 | PASS |
| RAM collapsed | 90 | 104.79 | ABOVE TARGET |
| RAM expanded | 100 | 97.38 | PASS |
| Dashboard settled | 80 | 102.13 | ABOVE TARGET |

The settled Dashboard PSS remained approximately
32.44 MiB above the initial cold-start measurement.

Memory measurements were not obtained under a fully
controlled repeated benchmark.

The observations do not establish a memory leak,
its absence, or a permanent memory regression.

## 14. Known limitations

- Runtime memory consumption exceeds some provisional
  performance targets.
- Long-term memory stability remains unverified.
- RAM-specific root revocation testing remains pending.
- Detailed diagnostics depend on kernel interface access.
- Per-field source and failure provenance is limited.
- Direct meminfo access may vary by device and policy.
- Swap summary depends on available meminfo fields.
- Root execution has a nominal timeout, not a proven
  absolute process-tree termination guarantee.
- Parser edge cases require additional validation.
- Deduplication-specific ZRAM fields are not exposed.
- Continuous monitoring and chart history are pending.
- SUSFS runtime verification remains outside this milestone.

## 15. Final decision

KM4.5 is accepted as COMPLETE WITH NOTES.

The developer approved deferring comprehensive resource
optimization until KM4.7 and KM4.8.

Functional RAM diagnostics are accepted.
Performance optimization is not considered complete.

Next milestone: KM4.6 - Battery Diagnostics.
