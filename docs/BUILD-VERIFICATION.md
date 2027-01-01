# H4nY Kernel Manager — Build Verification

**Project:** H4nY Kernel Manager  
**Version:** v0.1-alpha  
**Standard:** H4nY Security & Transparency  
**Status:** Pre-publication technical documentation

## 1. Purpose

This document describes the build environment, application
signing infrastructure, artifact verification procedures
and known limitations of H4nY Kernel Manager.

Its purpose is to support independent technical inspection
of the source code and official application packages.

The current validation evidence concerns a pre-publication
Release candidate.

It does not constitute authorization to publish the
application or its source code.

## 2. Verification principles

H4nY Kernel Manager follows these principles:

- Transparent by Design.
- Security First.
- Read-only by Default.
- User Control.
- Verified and Reversible where supported.

Build transparency complements the application security
architecture and documented privileged operations.

Related documentation:

- [Security Architecture](SECURITY-ARCHITECTURE.md)
- [Root Operations](ROOT-OPERATIONS.md)
- [Kernel Writes](KERNEL-WRITES.md)

## 3. Application identity

| Property | Value |
|---|---|
| Application | H4nY Kernel Manager |
| Developer identity | H4nY_dev |
| Application ID | com.h4ny.kernelmanager |
| Namespace | com.h4ny.kernelmanager |
| Version name | 0.1-alpha |
| Version code | 1 |
| Minimum Android API | 28 |
| Target Android API | 36 |
| Compile Android API | 36 |

The minimum Android API describes the declared installation
requirement.

It does not establish compatibility with every device,
kernel or Android version above that requirement.

Privileged CPU profile operations have additional device
and kernel compatibility restrictions.

Source: [Application build configuration](../app/build.gradle.kts).

## 4. Reference build environment

The audited development environment uses:

| Component | Reference value |
|---|---|
| Host operating system | Debian GNU/Linux 13 (trixie) |
| Host architecture | x86_64 |
| Java runtime | OpenJDK 21.0.13.1 |
| Gradle | 8.13 |
| Android Gradle Plugin | 8.11.1 |
| Kotlin | 2.2.0 |
| Kotlin Compose plugin | 2.2.0 |
| Android SDK Platform | 36 |
| Android SDK Build Tools | 36.0.0 |
| Java source compatibility | 17 |
| Java target compatibility | 17 |
| Kotlin JVM toolchain | 21 |
| Kotlin JVM target | 17 |

Java 21 is the configured Kotlin toolchain.

Java and Kotlin compilation target JVM 17.

The reference host environment is documented for
transparency. Other environments have not been established
as equivalent reproducible build environments.

Sources:

- [Root build configuration](../build.gradle.kts)
- [Application build configuration](../app/build.gradle.kts)
- [Gradle properties](../gradle.properties)

## 5. Gradle Wrapper

The project uses the Gradle Wrapper rather than requiring
a separately installed matching Gradle version.

Configured distribution:

```text
gradle-8.13-bin.zip
```

Distribution SHA-256:

```text
20f1b1176237254a6fc204d8434196fa11a4cfb387567519c61556e8710aed78
```

Gradle Wrapper JAR SHA-256:

```text
81a82aaea5abcc8ff68b3dfcb58b3c3c429378efd98e7433460610fecd7ae45f
```

Verify the Wrapper JAR before executing it:

```bash
printf '%s  %s\n' \
  '81a82aaea5abcc8ff68b3dfcb58b3c3c429378efd98e7433460610fecd7ae45f' \
  gradle/wrapper/gradle-wrapper.jar |
  sha256sum -c -
```

The configured distribution checksum protects the expected
Gradle distribution during Wrapper download verification.

It does not independently authenticate every build
dependency or previously extracted Gradle installation.

Sources:

- [Wrapper configuration](../gradle/wrapper/gradle-wrapper.properties)
- [Wrapper JAR](../gradle/wrapper/gradle-wrapper.jar)

## 6. Wrapper launcher integrity

Reference launcher SHA-256 values:

Linux and Unix launcher:

```text
734b3879d3501dce471cf0522d3bcbafe76873d9fc5129345b67fb43bd15e933
```

Windows launcher:

```text
57931b17dd228e5c24dac90e815d0bf82477e831a4618dfab4136f5446b42a9f
```

Verification:

```bash
sha256sum gradlew gradlew.bat
```

Compare the resulting hashes with the expected values
from a trusted copy of this documentation.

A matching checksum establishes file identity relative
to the reference value, not independent code safety.

Sources:

- [Unix launcher](../gradlew)
- [Windows launcher](../gradlew.bat)

## 7. Build repositories

The configured plugin repositories are:

- Google Maven.
- Maven Central.
- Gradle Plugin Portal.

The configured application dependency repositories are:

- Google Maven.
- Maven Central.

Project-level dependency repositories are rejected through
RepositoriesMode.FAIL_ON_PROJECT_REPOS.

Repository restrictions reduce unexpected repository
configuration but do not constitute a complete
software supply-chain security guarantee.

Source: [Repository configuration](../settings.gradle.kts).

## 8. Application dependencies

The declared application dependencies include:

| Component | Declared version |
|---|---|
| Jetpack Compose BOM | 2025.06.01 |
| AndroidX Core KTX | 1.16.0 |
| Activity Compose | 1.10.1 |
| Lifecycle components | 2.9.1 |
| DataStore Preferences | 1.1.7 |
| Navigation Compose | 2.9.0 |
| JUnit | 4.13.2 |

Additional Compose and Material dependencies use versions
resolved through the configured dependency graph and BOM.

The previous Release dependency audit identified
116 external runtime components.

This number includes resolved components that do not
necessarily correspond to separate files packaged in
the final APK.

The dependency audit is not a permanent guarantee for
future dependency versions or repository contents.

Sources:

- [Application dependencies](../app/build.gradle.kts)
- [Third-party notices](../THIRD-PARTY-NOTICES.md)
- [Licensing documentation](LICENSING.md)

## 9. Preparing an independent build

Independent builders require:

- A trusted copy of the corresponding project source.
- A compatible Java 21 environment.
- Android SDK Platform 36.
- Android SDK Build Tools 36.0.0.
- The project Gradle Wrapper.
- Access to the required dependency repositories or a
  previously populated and trusted local dependency cache.

On Linux, configure ANDROID_HOME to the location of
the installed Android SDK.

For example:

```bash
export ANDROID_HOME="$HOME/Android/Sdk"
export PATH="$ANDROID_HOME/platform-tools:$PATH"
```

The example SDK path must be adjusted when necessary.

Do not copy the developer's local configuration,
credentials or private signing material.

Independent builds must comply with the applicable
project and third-party licenses.

## 10. Building the Debug variant

From the project root on Linux:

```bash
./gradlew --version
./gradlew :app:assembleDebug
```

Expected output location:

```text
app/build/outputs/apk/debug/app-debug.apk
```

A Debug APK is a development artifact.

Its signing identity is not the official H4nY Release
signing identity.

Debug artifacts must not be presented as officially
signed Release packages.

## 11. Building the unsigned Release variant

From the project root:

```bash
./gradlew :app:assembleRelease
```

Expected output location:

```text
app/build/outputs/apk/release/app-release-unsigned.apk
```

The audited application build configuration does not
contain an official Release signing configuration.

The unsigned Release APK can be used for independent
build and payload comparison.

It is not the official installable signed Release APK.

## 12. Offline builds

After the required Gradle distribution, SDK components
and dependencies have been obtained, Gradle supports
offline build execution.

Examples:

```bash
./gradlew --offline :app:assembleDebug
./gradlew --offline :app:assembleRelease
```

Offline mode does not obtain missing dependencies.

A clean environment may require an initial online
dependency resolution.

Gradle offline mode does not establish dependency
authenticity or reproducibility by itself.

## 13. H4nY Build Controller

Official development builds use the local
H4nY Build Controller v1.0.

Supported commands:

```bash
h4ny-km-build --debug
h4ny-km-build --unsigned
h4ny-km-build --signed
h4ny-km-build --help
```

The controller uses Gradle offline mode.

The official signing operation is performed outside
the application Gradle signing configuration.

The controller does not automatically install or
publish application packages.

Reference controller SHA-256:

```text
3f642bc47dc737eb3af615ef848566203a90de5a78af156d071f24fe4a4b948f
```

The controller is a local maintainer tool and is not
required for independent unsigned builds.

Its checksum identifies the audited local version.
It does not establish that the controller is included
in the public source distribution.

## 14. Official signing infrastructure

Official Release packages use a dedicated H4nY Release
signing identity.

The private signing key is not part of the application
source distribution.

Private signing material and signing credentials must
not be published.

The official signing process is controlled locally by
the maintainer.

The private signing key is not required for independent
source builds, APK integrity checks or verification of
the public signing certificate.

Independent builders cannot produce an APK with the
official H4nY signing identity without access to the
corresponding private key.

## 15. Official public signing certificate

| Property | Value |
|---|---|
| Certificate common name | H4nY_dev |
| Organizational unit | H4nY Kernel Manager |
| Public key algorithm | RSA |
| Key size | 4096 bits |
| Certificate signature algorithm | SHA256withRSA |
| Valid from | 2026-12-30 |
| Valid until | 2076-12-30 |

Certificate SHA-256 fingerprint:

```text
fa5b0ab07bcfc267115eb4f254dfb350febcc3047491a0a661e1e6edc3b9286a
```

Public key SHA-256 fingerprint:

```text
e7c741d14b85733e7d16b30995a3c1487beb418634b379c4b62781a7b5773b4e
```

The certificate fingerprint and public key fingerprint
identify different encoded objects and must not be
treated as interchangeable.

The certificate subject is not independent proof of
the developer's legal identity.

The expected certificate fingerprint must be obtained
through a trusted project reference.

## 16. Reference application artifacts

The following artifacts were preserved during internal
technical validation.

| Artifact | Size in bytes |
|---|---:|
| app-debug.apk | 31589254 |
| app-release-unsigned.apk | 23931783 |
| H4nY-Kernel-Manager-0.1-alpha-release-signed.apk | 23942683 |

Debug APK SHA-256:

```text
503bbdc3da1c76173a4465ad5cecc2a4c62c03791e1812c7ca2da01c6063a7a2
```

Unsigned Release APK SHA-256:

```text
b40c104b020bcf9da3f12d71d54957f5d0598a106b3f803209909bf6ef914581
```

Signed Release APK SHA-256:

```text
c10616fbf1d05f788d0f6852e8f41a2716f9da401fb818798c340555bdff79a2
```

These are historical reference artifact values.

They do not authorize distribution of the current
Release candidate.

The final public release must provide the checksums
corresponding to the artifacts actually distributed.

## 17. Verifying APK integrity

Set the path to the downloaded or preserved APK:

```bash
APK="H4nY-Kernel-Manager-0.1-alpha-release-signed.apk"

sha256sum "$APK"
```

For the current reference candidate:

```bash
printf '%s  %s\n' \
  'c10616fbf1d05f788d0f6852e8f41a2716f9da401fb818798c340555bdff79a2' \
  "$APK" |
  sha256sum -c -
```

For a future published release containing SHA256SUMS:

```bash
sha256sum -c SHA256SUMS
```

Use the checksum file corresponding to that release.

A matching SHA-256 establishes artifact identity relative
to the expected checksum.

It does not independently establish who produced the APK.

A checksum obtained from the same untrusted source as
the APK is not sufficient evidence of authenticity.

## 18. Verifying the official APK signature

Use the Android SDK apksigner tool.

```bash
apksigner verify \
  --verbose \
  --print-certs \
  "$APK"
```

Successful verification must be accompanied by inspection
of the signer identity.

The expected certificate SHA-256 fingerprint is:

```text
fa5b0ab07bcfc267115eb4f254dfb350febcc3047491a0a661e1e6edc3b9286a
```

The audited reference candidate has one signer.

An APK that verifies successfully under a different
certificate is not thereby an official H4nY Release APK.

A valid official signature does not establish the absence
of software vulnerabilities or prove that the APK was
built from a particular published source revision.

## 19. APK signature scheme verification

The reference Release APK uses APK Signature Scheme
v2 and v3.

The observed apksigner version was 0.9.

The verification output depends on the selected Android
API range.

To explicitly verify both schemes:

```bash
apksigner verify \
  --verbose \
  --print-certs \
  --min-sdk-version 24 \
  --max-sdk-version 36 \
  "$APK"
```

Observed results:

| Verification range | v2 verified | v3 verified |
|---|---|---|
| Default | No | Yes |
| API 24-27 | Yes | No |
| API 28-36 | No | Yes |
| API 24-36 | Yes | Yes |

All four verification operations succeeded.

A scheme reported as false in a restricted verification
range is not necessarily absent from the APK.

During the API 24-27 verification, apksigner reported
a warning about a reference to unknown signature scheme
ID 3. Verification nevertheless returned exit status 0.

The combined API 24-36 verification successfully
verified both schemes.

This observation does not justify ignoring arbitrary
signature verification warnings or errors.

The API 24-27 range is used only for signature inspection.
The application still declares minSdk 28.

Signature verification is not a runtime compatibility test.

## 20. APK alignment

Verify the reference APK using:

```bash
zipalign -c 4 "$APK"
```

The reference candidate passed this check.

This establishes the tested four-byte ZIP alignment
condition.

It does not establish every possible native library
alignment requirement or compatibility with devices
using 16 KiB memory pages.

Alignment verification does not replace APK signature
verification.

## 21. Signed and unsigned payload comparison

The preserved unsigned Release APK and the signed
Release candidate were compared using the SHA-256
of every uncompressed ZIP file entry.

The comparison established:

| Property | Result |
|---|---:|
| Unsigned file entries | 184 |
| Signed file entries | 184 |
| Added file entries | 0 |
| Removed file entries | 0 |
| Modified file entries | 0 |

All 184 file payloads matched.

Duplicate ZIP entry names, absolute POSIX entry paths,
parent traversal components and ZIP integrity errors
were also checked.

The comparison did not compare ZIP metadata,
compression representations or APK signing blocks.

It establishes payload equivalence between the two
preserved artifacts.

It does not establish independent reproducibility
from source code.

## 22. Independent payload comparison procedure

The following Python 3 example compares the uncompressed
file payloads of two APKs without extracting them.

```python
from pathlib import PurePosixPath
from zipfile import ZipFile
from hashlib import sha256
import sys


def inventory(path):
    with ZipFile(path) as apk:
        names = apk.namelist()

        if len(names) != len(set(names)):
            raise ValueError("Duplicate ZIP entries")

        for name in names:
            parts = PurePosixPath(name)

            if parts.is_absolute() or ".." in parts.parts:
                raise ValueError("Unsafe ZIP entry path")

        if apk.testzip() is not None:
            raise ValueError("ZIP integrity failure")

        return {
            entry.filename:
                sha256(apk.read(entry)).hexdigest()
            for entry in apk.infolist()
            if not entry.is_dir()
        }


if len(sys.argv) != 3:
    raise SystemExit(
        "Usage: compare-apks.py first.apk second.apk"
    )

first = inventory(sys.argv[1])
second = inventory(sys.argv[2])

added = set(second) - set(first)
removed = set(first) - set(second)

modified = {
    name for name in set(first) & set(second)
    if first[name] != second[name]
}

print("First file entries:", len(first))
print("Second file entries:", len(second))
print("Added:", sorted(added))
print("Removed:", sorted(removed))
print("Modified:", sorted(modified))

if added or removed or modified:
    raise SystemExit(1)

print("Uncompressed file payloads match.")
```

Save the example as compare-apks.py and run:

```bash
python3 compare-apks.py \
  app-release-unsigned.apk \
  H4nY-Kernel-Manager-0.1-alpha-release-signed.apk
```

The example is intended for ordinary APKs of manageable
size. It does not impose resource limits for malicious
or excessively large ZIP archives.

Payload comparison is not signature verification,
a comprehensive archive security audit or proof of
reproducible builds.

## 23. Native library inventory

The reference Release APK contains two native libraries:

```text
libandroidx.graphics.path.so
libdatastore_shared_counter.so
```

Each is present for four ABIs:

- arm64-v8a
- armeabi-v7a
- x86
- x86_64

Total native library entries: 8.

The previous native library audit established byte
equivalence between the packaged libraries and their
audited AndroidX AAR artifacts.

The native libraries originate from:

- androidx.graphics:graphics-path:1.0.1
- androidx.datastore:datastore-core-android:1.1.7

The previous build reported that these libraries could
not be stripped and were packaged as-is.

The presence of native libraries for an ABI does not
establish complete application or kernel compatibility
with devices using that ABI.

## 24. Unit test execution

Run the Debug and Release unit test tasks:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:testReleaseUnitTest
```

Offline equivalents:

```bash
./gradlew --offline :app:testDebugUnitTest
./gradlew --offline :app:testReleaseUnitTest
```

Current test source inventory:

| Test class | Test methods |
|---|---:|
| CpuProfileEngineTest | 17 |
| CpuProfileBootIdTest | 2 |
| RootCommandTimeoutTest | 6 |
| Total | 25 |

Historical validation results:

- Debug unit tests: 25/25 PASS.
- Release unit tests: 25/25 PASS.
- Total successful test executions: 50.
- Distinct unit tests: 25.

These are historical results, not newly executed tests
from the documentation audit.

The unit tests do not replace device-level validation
of privileged operations.

Sources:

- [CPU profile engine tests](../app/src/test/java/com/h4ny/kernelmanager/data/profiles/CpuProfileEngineTest.kt)
- [CPU boot ID tests](../app/src/test/java/com/h4ny/kernelmanager/data/profiles/CpuProfileBootIdTest.kt)
- [Root command timeout tests](../app/src/test/java/com/h4ny/kernelmanager/data/diagnostics/RootCommandTimeoutTest.kt)

## 25. Historical runtime validation

The reference application was validated on the
Xiaomi Redmi 7 (onclite) reference environment.

Recorded regression results:

- Debug runtime regression: 36/36 PASS.
- Signed Release runtime regression: 36/36 PASS.
- Debug CPU profile write and restoration: 32/32 PASS.

The Debug CPU write validation included applying the
Battery profile and restoring the original settings.

Equivalent signed Release CPU write and restoration
validation remains pending.

The Performance profile has not completed device-level
write validation.

Successful historical runtime checks do not establish
universal device compatibility.

See [Kernel Writes](KERNEL-WRITES.md) for the exact
privileged write inventory and recovery limitations.

## 26. Source and artifact correspondence

A published source revision and a signed APK are
separate verification subjects.

The following evidence must be distinguished:

- Source file checksums.
- Source revision and release tag identity.
- Build environment and dependency information.
- Unsigned APK checksum.
- Signed APK checksum.
- Official certificate fingerprint.
- Uncompressed APK payload equivalence.
- Independent reproducible build results.

The internal audit preserved source candidate manifests
and historical reference artifacts.

These internal manifests are not public release tags
or independent build attestations.

The current source candidate inventory includes
documentation added after the reference APK was built.

The existence of a source manifest does not prove that
every current candidate file was an input to that APK.

The final release process must establish and document
the intended correspondence between published source
and distributed artifacts.

## 27. Reproducible build status

Reproducible builds remain a long-term project objective.

They have not been established for the current
Release candidate.

The project does not currently claim that an independent
builder can produce a byte-identical unsigned APK or
a byte-identical official signed APK.

The previous signed and unsigned payload comparison
does not constitute an independent rebuild.

Future reproducibility work should include:

- An exact published source revision.
- Verified build tools and dependency artifacts.
- A controlled independent build environment.
- Documented build inputs.
- Comparison of independently generated unsigned APKs.
- Investigation of any nondeterministic build inputs.
- Documented comparison results and limitations.

Official signing must remain separate from independent
build verification.

## 28. Official distribution standard

The intended official distribution channel is
GitHub Releases, subject to publication approval.

The planned release package includes:

- Officially signed Release APK.
- SHA256SUMS.
- RELEASE-NOTES.md.
- RELEASE-NOTES-CS.md.
- Source archives corresponding to the release tag.

The project uses the Source-Available Freeware model.

Independent source inspection and compilation are
subject to the applicable project license and
third-party license obligations.

Automatic APK publication is not part of the approved
release workflow.

Sources:

- [Project license](../LICENSE)
- [Licensing documentation](LICENSING.md)
- [Project README](../README.md)

## 29. H4nY Release Quality Gate

The official release workflow requires review of:

1. Source integrity.
2. License compliance.
3. Security changes.
4. Release build.
5. Unit tests.
6. Official signing certificate.
7. Onclite runtime validation.
8. Known limitations.
9. SHA-256 artifact checksums.
10. Explicit maintainer approval.

Historical validation does not automatically satisfy
all requirements for a future release.

The release candidate must be evaluated against the
applicable release requirements before publication.

## 30. Known limitations

The current verification evidence has these limitations:

- Reproducible builds have not been established.
- No independent build attestation is claimed.
- No independent security certification is claimed.
- APK payload equivalence is not source equivalence.
- Signature validity is not proof of software safety.
- Four-byte ZIP alignment is not 16 KiB compatibility
  certification.
- Signed Release CPU write validation remains pending.
- Performance profile runtime validation remains pending.
- Other device and kernel environments remain unvalidated.
- Final licensing and publication requirements remain open.

Documentation checks and historical validation do not
eliminate the need for future release-specific review.

## 31. Security reporting and transparency

Potential security issues should be reported according
to the project security policy.

Do not publish private signing material, credentials,
sensitive diagnostic information or vulnerability
details through inappropriate public channels.

See [Security Policy](../SECURITY.md).

H4nY Kernel Manager aims to make its build process,
privileged operations, verification evidence and known
limitations understandable to independent reviewers.

Transparency is a continuing engineering practice,
not a guarantee that the application is free of defects.
