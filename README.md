# H4nY Kernel Manager

A native Android kernel management application
developed for the H4nY Kernel project.

## Development status

- Version: 0.1-alpha
- Status: Alpha development / pre-publication validation
- Primary device: Xiaomi Redmi 7 (onclite)
- Package: com.h4ny.kernelmanager

## Implemented features

- Pure Black AMOLED interface
- Real-time kernel diagnostics
- CPU frequency and governor monitoring
- RAM and ZRAM monitoring
- Battery and thermal monitoring
- Root access diagnostics
- BakaSU and SUSFS integration status
- Battery, Balanced and Performance CPU profiles
- Verified CPU profile restoration
- English and Czech localization
- Pure Black, Dark, White and System themes
- Offline legal information and third-party notices

## Planned development

- Expanded kernel capability diagnostics
- Additional supported kernel management controls
- Performance profiling and UI optimization

Future capabilities are subject to device support,
implementation and runtime validation.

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
- Verified CPU profile changes with recovery support

## Related project

H4nY Kernel for Xiaomi Redmi 7 (onclite):

https://github.com/H4nY-Dev/android_kernel_xiaomi_onclite_bakasu_susfs

<!-- H4NY-LICENSING:BEGIN -->
## License and distribution

H4nY Kernel Manager is intended to be distributed as **Source-Available
Freeware** under the H4nY Source-Available License v1.0 (H4nY-SAL-1.0).
Under the selected license, the source is intended to be available
for inspection, personal non-commercial builds and contributions. This is not an OSI-approved
open-source license. Unauthorized external redistribution and unofficial
APK distribution require prior permission; platform rights, applicable law
and independent third-party licenses are preserved.

- [License (English)](LICENSE) · [Licence (česky)](LICENSE-CS.md)
- [Copyright](COPYRIGHT.md) · [Contributing](CONTRIBUTING.md) · [Česky](CONTRIBUTING-CS.md)
- [CLA](CLA.md) · [Brand policy](TRADEMARK.md) · [Security](SECURITY.md)
- [Third-party notices](THIRD-PARTY-NOTICES.md)

**Pre-publication:** Technical dependency and security audits,
dedicated Release signing infrastructure, signed Release regression
testing and target-device CPU profile validation have been completed.

The internal licensing, copyright, third-party compliance and branding
assessments have been completed with qualifications.

The maintainer has authorized continued release preparation without
requiring independent legal consultation as an internal gate.
Independent legal clearance has not been obtained.

Final release validation and repository configuration remain pending.
Neither the repository nor the signed Release APK is authorized
for public distribution at this stage.

## Security & Transparency

H4nY Kernel Manager is designed with security, transparency and user control at its core.

Users can inspect the source code and review how the application interacts with Android, root services and kernel interfaces.

### Security documentation

- [Security Architecture](docs/SECURITY-ARCHITECTURE.md)
- [Root Operations](docs/ROOT-OPERATIONS.md)
- [Kernel Writes](docs/KERNEL-WRITES.md)
- [Build Verification](docs/BUILD-VERIFICATION.md)

### Our principles

- **Transparent by Design** — documented and inspectable behavior.
- **Security First** — explicit authorization and restricted privileged operations.
- **Read-only by Default** — diagnostics do not intentionally modify kernel configuration.
- **User Control** — kernel profile changes require user interaction.
- **Verified Changes & Recovery Support** — CPU writes are validated through readback; rollback is attempted when possible, but successful recovery cannot be guaranteed in every failure scenario.

The documentation describes the current implementation and its known limitations. It does not constitute independent security certification or a guarantee of complete device safety.

<!-- H4NY-LICENSING:END -->
