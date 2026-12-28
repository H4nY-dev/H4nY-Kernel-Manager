# KM3.6 - Settings & Appearance

Application: H4nY Kernel Manager
Developer: H4nY_dev
Version: v0.1-alpha
Target: Xiaomi Redmi 7 (onclite)
Status: COMPLETE

## Development stages

| Stage | Description | Status |
|---|---|---|
| KM3.6a | Source Inspection | COMPLETE |
| KM3.6b | Settings & About Implementation | COMPLETE |
| KM3.6c | Build & Visual Validation | COMPLETE |
| KM3.6d | Documentation & Git | COMPLETE |

## Settings implementation

- Consistent application header and Settings icon.
- Shared H4nYDiagnosticLayout.
- Theme-aware outlined cards.
- Dedicated Appearance and About sections.
- Removal of generic placeholder preference sections.
- Existing preference saving indicator preserved.
- Existing error dialog and dismissal handling preserved.

## Responsive Theme Selector

Four supported appearance modes:

- Pure Black (default).
- Dark.
- White.
- System default.

Features:

- Visual theme previews.
- Two-column layout under normal conditions.
- Single-column fallback below 280 dp available width.
- Single-column fallback above font scale 1.3.
- Equal-height cards within each two-column row.
- Selected theme highlighted with an accent border.
- Radio button selection semantics.
- Theme selection disabled while preferences are saving.

Theme Engine, ThemeViewModel and PreferencesRepository
remain unchanged.

## About section

- Temporary cyan processor icon.
- H4nY Kernel Manager branding.
- Application version obtained from installed package metadata.
- Release channel derived from version name.
- Developer: H4nY_dev.
- Target device: Redmi 7.
- Project type: Open-source (planned).

Official branding text:

Designed for Redmi 7.

Built with precision.
Developed with passion.

## Build and device validation

- Debug build: SUCCESS.
- Build duration: 10 seconds.
- Total script duration: 15 seconds.
- APK installation: SUCCESS.
- Foreground activity: verified.
- Process ID: 3560.
- PSS: 79986 KiB.
- RSS: 171680 KiB.
- Swap PSS: 243 KiB.

Debug APK SHA-256:
8f42bed6f62a690ea5719f6c701646b4f91fe5dc0e8f22dfe9d2c3b3137b1e1e

## Manual validation

| Test | Result |
|---|---|
| Pure Black Settings appearance | PASS |
| Two-column theme selector | PASS |
| Selected theme highlighting | PASS |
| Dark appearance and switching | PASS |
| White appearance and switching | PASS |
| System light and dark modes | PASS |
| About branding and version | PASS |
| Project information and slogans | PASS |
| Font scale 150 percent and single-column layout | PASS |
| Theme persistence after closing and reopening | PASS |
| Scrolling and navigation | PASS |
| Restore Pure Black and font scale 100 percent | PASS |

Result: 12/12 PASS.
User reported no visual defects.

## Safety and scope

- No root requests.
- No kernel parameter writes.
- No new application permissions.
- No new dependencies.
- No changes to preference storage.
- No changes to diagnostic screens.

## Known limitations and deferred work

- Final application logo is scheduled for KM3.10.
- Extreme font scaling and accessibility optimization
  remain scheduled for KM3.7.
- Narrow-width fallback was not independently tested.
- Error handling was preserved but failure injection
  was not performed in this milestone.
- Theme persistence was manually verified after reopening
  the application, not after a device reboot.
- Cold launch performance was not measured.
- Memory measurements are individual observations,
  not controlled performance benchmarks.
- Release build was not repeated.
- ATS remains paused and excluded from this commit.

## Next milestone

KM3.7 - Visual Optimization

Designed for Redmi 7.
