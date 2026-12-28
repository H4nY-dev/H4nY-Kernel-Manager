# H4nY Kernel Manager - Development Roadmap

## KM1 - Project foundation

- [x] KM1.1 - Repository initialization
- [x] KM1.2 - Development environment
- [x] KM1.3 - Documentation and initial commit

## KM2 - Android application foundation

- [ ] Android Gradle configuration
- [ ] Kotlin and Compose configuration
- [ ] Android manifest
- [ ] Application architecture
- [ ] First successful APK build
- [ ] Installation on onclite

## KM3 - Pure Black Dashboard

- [ ] Pure Black theme (#000000)
- [ ] Dashboard layout
- [ ] Navigation
- [ ] Device information
- [ ] Profile cards
- [ ] Root and Kernel Integration section

## KM4 - Diagnostics

- [ ] Root authorization
- [ ] Kernel information
- [ ] CPU monitoring
- [ ] RAM and ZRAM monitoring
- [ ] Battery monitoring
- [ ] Thermal monitoring
- [ ] BakaSU detection
- [ ] SUSFS detection
- [ ] SELinux status

## KM5 - Kernel profiles

- [ ] Battery profile
- [ ] Balanced profile
- [ ] Performance profile
- [ ] Capability validation
- [ ] Safe application and rollback
- [ ] On-device testing

## KM6 - Alpha release

- [ ] Functional testing
- [ ] Stability testing
- [ ] Documentation
- [ ] License selection
- [ ] APK release
- [ ] GitHub publication

## KM3.11 - Localization & Language System

Target release: v0.1-alpha
Status: APPROVED / PLANNED

### Supported languages

- English (default).
- Czech (Cesky).
- No System default language option.

### Requirements

- Language selection in Settings between Appearance and About.
- Persistent application language preference.
- Complete localization of all application screens.
- Localized status indicators and error messages.
- Localized accessibility descriptions.
- Locale-aware numeric formatting.
- Android string resources: values and values-cs.
- Extensible architecture for future languages.
- Preserve technical identifiers and project branding.
- Preserve all four existing appearance modes.

### Development stages

| Stage | Description |
|---|---|
| KM3.11a | String Resources & Localization Architecture |
| KM3.11b | Czech Translation & Language Selector |
| KM3.11c | Combined Build & Bilingual Validation |
| KM3.11d | Documentation & Git |

Implementation follows KM3.10 branding.
Final release validation and documentation must include
both supported languages.
