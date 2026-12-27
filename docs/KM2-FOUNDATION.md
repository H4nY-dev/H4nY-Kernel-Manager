# KM2 - Application Foundation

## Status

Completed: 2026-12-27

## Application

- Name: H4nY Kernel Manager
- Developer: H4nY_dev
- Version: 0.1-alpha
- Version code: 1
- Package: com.h4ny.kernelmanager

## Build environment

- JDK: 21
- Gradle: 8.13
- Android Gradle Plugin: 8.11.1
- Kotlin: 2.2.0
- Compose BOM: 2025.06.01
- Compose UI: 1.8.3
- Material 3: 1.3.2
- Minimum SDK: 28
- Compile SDK: 36
- Target SDK: 36

## First APK build

- Date: 2026-12-27
- Variant: Debug
- Size: approximately 26 MB
- Build time: 5m 52s
- Gradle tasks: 35/35
- APK signature: verified (v2)
- SHA256:

  1b9eaaa8baf7b45d2585663c6f4148fbc86ffffc9f858ae4a5b58a593011d97f

## Test device

- Xiaomi Redmi 7 (onclite)
- Android 17 (API 37)
- LineageOS 24.0 by hadad
- Kernel: 4.9.337-H4nY-v0.2-dev-ge9588aa25128
- Architecture: arm64-v8a
- Display: 720x1520
- Density: 269 DPI

## Runtime validation

- Installation: PASS
- Application launch: PASS
- First cold start: 1689 ms
- Process validation: PASS
- Crash log: empty during validation
- Visual validation: PASS
- Edge-to-edge: PASS

## Development notes

Use adb shell -n inside Bash heredoc scripts
to prevent ADB from consuming standard input.

The debug build reported a non-fatal symbol
stripping warning for libandroidx.graphics.path.so.

The foundation screen is temporary.
Root and kernel operations are not implemented.

## Next milestone

KM3 - GUI & Theme System
