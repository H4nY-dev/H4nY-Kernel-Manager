# H4nY Kernel Manager

A native Android kernel management application
developed for the H4nY Kernel project.

## Development status

- Version: 0.1-alpha
- Status: Early development
- Primary device: Xiaomi Redmi 7 (onclite)
- Package: com.h4ny.kernelmanager

## Planned features

- Pure Black AMOLED interface
- Real-time kernel diagnostics
- CPU frequency and governor monitoring
- RAM and ZRAM monitoring
- Battery and thermal monitoring
- Root access diagnostics
- BakaSU and SUSFS integration status
- Battery, Balanced and Performance profiles

## Technology

- Kotlin 2.2.0
- Jetpack Compose
- Material 3
- Gradle 8.13
- Android Gradle Plugin 8.11.1
- Java 21 build environment
- Compile SDK 36
- Target SDK 36
- Minimum SDK 28

## Safety principles

- Read-only diagnostics by default
- Explicit root authorization
- Runtime capability detection
- No automatic kernel modifications
- No disabling thermal protection
- No unsupported overclocking
- Verified and reversible profile changes

## Related project

H4nY Kernel for Xiaomi Redmi 7 (onclite):

https://github.com/H4nY-Dev/android_kernel_xiaomi_onclite_bakasu_susfs

## License

To be determined before public release.
