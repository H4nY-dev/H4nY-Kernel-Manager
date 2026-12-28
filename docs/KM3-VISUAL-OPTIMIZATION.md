# KM3.7 - Visual Optimization

Developer: H4nY_dev
Application: H4nY Kernel Manager
Version: v0.1-alpha
Target device: Xiaomi Redmi 7 (onclite)
Status: COMPLETE WITH NOTES

## Development stages

| Stage | Description | Status |
|---|---|---|
| KM3.7a | Performance & Source Audit | COMPLETE |
| KM3.7b | Rendering & Layout Optimization | COMPLETE |
| KM3.7c | Accessibility & Responsive Layout | COMPLETE WITH NOTES |
| KM3.7d | Combined Validation | COMPLETE WITH NOTES |
| KM3.7e | Documentation & Git | Finalization |

## Rendering optimization

- Cached chart rendering geometry and drawing resources.
- Reduced repeated allocations during chart drawing.
- Preserved chart data model and public chart API.
- Preserved chart selection and scrolling behavior.
- Improved initialization of persisted theme preferences.
- Adjusted system bar initialization.
- No new external dependencies.

## Responsive layout

Added H4nYResponsiveMetricPair.

The component uses a single-column layout when font scale
exceeds 1.5 or available width is below 280 dp.

Integrated five responsive metric pairs:

- CPU: one pair.
- RAM: two pairs.
- Battery: two pairs.

Numeric text scaling respects large font preferences.

Circular gauge implementation was preserved.

## Adaptive navigation

At font scales above 1.5:

- Inactive destinations display icons.
- Active destination displays its icon and full label.
- Inactive items use a nominal width of 48 dp.
- Accessible destination names remain available.
- Standard navigation layout is preserved at normal scale.

## Accessibility validation

Initial 200 percent font test:

- PASS: 8.
- FAIL: 2.

Confirmed issues involved diagnostic metric card layout
on CPU and Battery screens.

Responsive layout validation:

- Four checks passed at 200 percent.
- Navigation label wrapping initially failed.
- Four normal-scale checks were deferred.

Final responsive validation:

- Adaptive navigation at 200 percent: PASS.
- CPU layout at 100 percent: PASS.
- Battery layout at 100 percent: PASS.
- RAM layout at 100 percent: PASS.
- Standard navigation at 100 percent: PASS.

All reported visual defects were resolved on Onclite.

## Combined chart and theme validation

Temporary synthetic data was used in the existing CPU charts.

| Test | Result |
|---|---|
| Chart line, gradient and grid | PASS |
| Missing samples and isolated point | SKIP |
| Automatic chart range | PASS |
| Tap and drag selection | PASS |
| Vertical scrolling | PASS |
| White and Pure Black themes | PASS |
| White theme cold-start initialization | PASS |
| Restore Pure Black and normal font scale | PASS |

Total: 7 PASS, 0 FAIL, 1 SKIP.

Synthetic data was removed from production source.
Production APK was rebuilt and installed.

## Runtime observations

| Measurement | KM3.7a | KM3.7d.1 |
|---|---:|---:|
| PSS | 94.99 MiB | 90.09 MiB |
| RSS | 187.55 MiB | 181.86 MiB |
| Janky frames | 9.93% | 14.38% |

These cumulative measurements represent different workloads.
They do not establish a performance improvement or regression.

## Cold-start observations

| Build | TotalTime |
|---|---:|
| KM3.4 Dashboard | 2514 ms |
| KM3.7b optimization | 1197 ms |
| KM3.7d final production-source build | 1265 ms |

These are individual observations, not a controlled benchmark.

## Final production-source debug build

- Build result: SUCCESS.
- Build duration: 3 seconds, with cache reuse.
- Gradle tasks: 35.
- Executed: 1.
- From cache: 3.
- Up-to-date: 31.
- APK archive integrity: PASS.
- Installation: PASS.
- Installed APK SHA-256 matches local APK.
- Launch state: COLD.
- TotalTime: 1265 ms.
- WaitTime: 1269 ms.
- Application PID: 7393.
- Foreground activity: MainActivity.
- Total PSS: 80080 KiB.
- Total RSS: 172152 KiB.
- Total swap PSS: 243 KiB.
- Crash buffer: empty.
- Font scale: 1.0.
- Android night mode: yes.

### APK SHA-256

fd0e13aa75b23cbdf8607fbb70709c6c613a92ebff01d586ac1db1d0b0aa1655

## Known limitations and deferred validation

- Missing chart samples and isolated points were not
  independently verified after renderer optimization.
- Live chart updates remain pending for KM4.
- Chart cache performance gains are not benchmarked.
- Practical TalkBack validation remains pending.
- Extreme narrow-width layouts remain unverified.
- Actual minimum touch target dimensions were not
  independently measured.
- System splash-window appearance is separate from
  Compose theme initialization.
- Chart animation remains unimplemented.
- Gradle file-system watching remains disabled as a
  temporary workaround.
- Final release build and signing remain pending.

## Scope and safety

No root operations, kernel writes or diagnostic data
collection were introduced by KM3.7.

The application version remains v0.1-alpha.

The paused ATS development files are excluded from
this milestone.

## Next stage

KM3.8 - Device Testing.

Designed for Redmi 7.

Built with precision. Developed with passion.
