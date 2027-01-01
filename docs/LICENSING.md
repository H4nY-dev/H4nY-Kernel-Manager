# H4nY Kernel Manager – licensing and release gate

Status: INTERNAL ASSESSMENT COMPLETED WITH QUALIFICATIONS
Public distribution: NOT AUTHORIZED

Selected model: Source-Available Freeware, H4nY-SAL-1.0, copyright
© 2026 H4nY_dev. The English license is the reference version.

## Internal licensing assessment

The KM6.5 internal assessment has been completed with qualifications.

- [x] Historical licensing and distribution evidence reviewed.
- [x] Maintainer copyright and provenance declarations collected.
- [x] AI-assisted development and contractual ownership reviewed.
- [x] Release dependency and binary artifact inventory verified.
- [x] Third-party license texts and attribution evidence reviewed.
- [x] Repository security and source candidate inventory reviewed.
- [x] Branding inventory and exact-name trademark searches reviewed.
- [x] Official package identity and signing infrastructure verified.
- [x] GitHub terms and public-fork implications accepted.
- [x] Maintainer decision to continue release preparation recorded.

These completed items describe internal reviews, not definitive
legal clearance or proof of exclusive ownership.

Comprehensive upstream provenance and trademark similarity clearance
have not been established. Independent legal consultation remains
recommended.

## Technical audit status

The following engineering checks have been completed:

- [x] Exact release dependency inventory: 116 external components.
- [x] Resolved binary inventory: 74 unique binary artifacts.
- [x] Declared dependency license identification.
- [x] Third-party license text and attribution collection.
- [x] Internal source and graphic asset provenance inventory.
- [x] Third-party notices generation and technical validation.
- [x] English and Czech application license integration.
- [x] Expandable third-party license section.
- [x] Debug APK legal asset verification: 7/7 documents.
- [x] Release APK legal asset verification: 7/7 documents.
- [x] Third-party legal UI manual testing: 24/24 PASS.
- [x] Exact release dependency consistency verification.
- [x] Git history and repository security audit.
- [x] Public source candidate security and integrity audit.
- [x] Historical license inventory and maintainer declaration collected.
- [x] Root command and CPU profile security validation.
- [x] Debug runtime regression testing: 36/36 PASS.
- [x] Dedicated Release signing infrastructure established.
- [x] Encrypted signing-key backup and restoration verified.
- [x] Official Release certificate and APK signatures verified.
- [x] Signed Release migration and regression testing: 36/36 PASS.
- [x] Signed Release legal asset verification: 7/7 documents.
- [x] Final dependency inventory coverage: 116/116 components.
- [x] Original binary artifact integrity: 74/74 unique artifacts.
- [x] Upstream evidence manifest verification: 21/21 files.
- [x] Historical attribution candidate references: 33/33.
- [x] Final release dependency license coverage: 116/116.
- [x] Archived third-party notice integrity: 41/41.
- [x] Signed Release CPU profile runtime validation (KM6.4).
- [x] Signed Release original CPU settings restoration.
- [x] Internal copyright assessment (KM6.5.2).
- [x] Final technical third-party compliance review (KM6.5.3).
- [x] Internal branding assessment (KM6.5.4).
- [x] Internal legal and distribution assessment (KM6.5.5).

These checks establish technical evidence only.
They do not constitute independent legal clearance.

## Application integration

Legal information is accessible from the Settings screen.

The application provides:

- English and Czech H4nY-SAL-1.0 license texts.
- Language switching for the application license.
- An expandable third-party license section.
- Offline access to all bundled legal documents.
- Compatibility with Pure Black, Dark, White and System themes.

Bundled documents:

    app/src/main/assets/legal/
    |-- LICENSE
    |-- LICENSE-CS.md
    |-- THIRD-PARTY-NOTICES.md
    `-- licenses/
        |-- Apache-2.0.txt
        |-- Boost-BSL-1.0.txt
        |-- Protobuf-BSD-3-Clause.txt
        `-- ThreeTenBP-BSD-3-Clause.txt

All seven documents were verified byte-for-byte
against the repository copies in both Debug and Release APKs.

The technical third-party compliance review is complete.
The updated legal documents require verification in the next
signed Release candidate before publication.

## Publication readiness

### Completed technical gates

- [x] Repository and Git history security audit.
- [x] Final source candidate inventory and security inspection.
- [x] Dedicated Release signing infrastructure.
- [x] Encrypted signing-key backup and restoration test.
- [x] Official Release signing certificate verification.
- [x] Signed Release APK target-device regression testing.
- [x] Technical third-party distribution evidence verification.

### Maintainer decision

Decision date: 2027-01-01.
Decision reference: KM6.5.5e, option A.

The maintainer accepts the residual legal risks and authorizes
continued release preparation based on the internal assessment.

Independent legal clearance: NOT OBTAINED.
Independent legal consultation remains recommended but is not
required as an internal continuation gate.

This decision does not waive statutory obligations, third-party
rights or applicable contractual duties.

Public distribution: NOT AUTHORIZED.

### Remaining publication gates

- [ ] Complete licensing documentation and in-app status updates.
- [ ] Build and sign the updated Release candidate.
- [ ] Verify updated APK legal assets and runtime behavior.
- [ ] Configure repository security and contribution safeguards.
- [ ] Complete the H4nY Release Quality Gate.
- [ ] Obtain explicit maintainer publication authorization.

### Historical licensing evidence

The maintainer declared no prior distribution, no other developers,
and no known copied GPL/LGPL/AGPL implementation code.

The technical history review found no historical license file
or GPL-related text references in the scanned history.

These findings are evidence, not independent proof of ownership
or authority to relicense every component.

### Release artifact status

An officially signed Release APK has been generated and tested
on the primary target device, Xiaomi Redmi 7 (onclite).

APK Signature Scheme v2 and v3 verification passed.

The unsigned Release APK remains a technical validation artifact
and must not be distributed as an official installable release.

The signed Release APK is a private release candidate.
Signing and successful testing do not authorize publication.

### Validation limitations

- Actual CPU profile writes and restoration were tested in Debug
  and in the signed Release reference build.
- Signed Release regression testing passed 36/36 checks.
- Battery, Balanced and Performance profiles were runtime-tested
  on the primary target device.
- Restoration of original CPU settings was independently checked
  using read-only ADB observations.
- A transient intermediate mismatch was observed during a
  Battery-to-Performance transition. Controlled sampling reproduced
  an intermediate state consistent with sequential kernel writes.
  The original observation was retained; its exact timing relative
  to application completion was not independently established.
- The private recovery file was not directly inspected in the
  non-debuggable signed Release build.
- Extended thermal and stress testing was not performed.
- Other devices and Android versions remain unvalidated.
- UI performance optimization remains deferred.
- Technical security and licensing audits are not independent
  legal or security certification.
- AI-assisted copyright protection, complete upstream provenance,
  trademark similarity and custom-license enforceability remain
  subject to legal qualifications.

## Platform and legal references
- GitHub Terms of Service, especially sections D.3-D.8:
  https://docs.github.com/en/site-policy/github-terms/github-terms-of-service
- GitHub fork visibility: https://docs.github.com/en/pull-requests/reference/forks
- Open Source Definition: https://opensource.org/osd
- EU Directive 2009/24/EC, computer programs:
  https://eur-lex.europa.eu/eli/dir/2009/24/oj/eng
- Apache License 2.0: https://www.apache.org/licenses/LICENSE-2.0
- BSD 3-Clause License: https://opensource.org/license/bsd-3-clause
- GPL FAQ: https://www.gnu.org/licenses/gpl-faq.html

Additional AI service references:

- https://openai.com/policies/eu-terms-of-use/
- https://openai.com/policies/services-agreement/
- https://openai.com/policies/service-terms/

This is internal assessment and engineering documentation,
not independent legal clearance.
