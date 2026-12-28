# KM3.10 - Application Branding & Visual Identity

## Status

COMPLETE WITH NOTES

- Application: H4nY Kernel Manager
- Launcher label: H4nY KM
- Version: v0.1-alpha
- Developer: H4nY_dev
- Target: Xiaomi Redmi 7 (onclite)
- Official artwork: H4nY Core Neon - Video Edition

## Official Visual Identity

The approved neon artwork is shared across
Dashboard, Settings/About and the Android launcher.

No independent logo redesign was introduced.

## In-App Branding

- Dashboard: 192x192 lossless WebP, displayed at 56 dp.
- About: 384x384 lossless WebP, displayed at 112 dp.
- Shared H4nYBrandLogo Compose component.
- Decorative image semantics.
- No runtime tinting.
- Transparent background with soft alpha transitions.

## Launcher Branding

- Launcher label: H4nY KM.
- Full application name: H4nY Kernel Manager.
- Legacy and round launcher icons.
- Adaptive launcher icons for Android 8.0+.
- Adaptive foreground artwork: 76 dp.
- Black adaptive background.
- Five density-specific resource sets.

The launcher label was temporarily changed to H4nY-KM.
The user preferred H4nY KM and the change was reverted.

## Monochrome Themed Icon

- Dedicated monochrome resources for Android 13+.
- Generated from the original neon foreground artwork.
- Luminance-based white alpha mask.
- Density-specific PNG resources.
- Standard neon icon remains unchanged.

The initial conversion produced a fully opaque mask.
This was corrected using a separate luminance mask
and CopyOpacity composition.

### Alpha Mask Validation

| Density | Minimum | Maximum | Unique values |
|---|---:|---:|---:|
| mdpi | 0 | 1 | 252 |
| hdpi | 0 | 1 | 256 |
| xhdpi | 0 | 1 | 256 |
| xxhdpi | 0 | 1 | 256 |
| xxxhdpi | 0 | 1 | 256 |

All five masks passed numerical validation.

## Transparent Branding Optimization

The user identified a visible black square behind
the in-app logo in Dark and White themes.

### Initial Approach

Edge-connected flood fill with 12 percent tolerance.

The resulting binary alpha mask removed the square
but introduced hard edges and minor artwork damage.

This variant was not integrated into the application.

### Final Approach

Soft Alpha Transparency using Python, Pillow and NumPy.

- Original 1254x1254 source artwork.
- Protected polygon covering the chip interior.
- Brightness-based continuous alpha calculation.
- Black matte contamination correction.
- Lossless WebP output.
- Existing display dimensions preserved.

Source alpha validation:

- Minimum: 0.
- Maximum: 255.
- Unique alpha values: 148.

Nine previews were generated across Pure Black,
Dark and White backgrounds at 56, 112 and 384 pixels.

The final transparent assets were integrated into
Dashboard and About.

Launcher artwork was not intentionally modified
during transparent branding integration.

## Combined Visual Validation

Device: Xiaomi Redmi 7 (onclite).
Launcher: LineageOS Trebuchet.

| Test | Result |
|---|---|
| Neon launcher icon size | PASS |
| Launcher label | PASS |
| Dashboard branding | PASS |
| About branding | PASS |
| Pure Black appearance | PASS |
| Dark appearance | PASS |
| White appearance | PASS |
| System appearance | PASS |
| Themed icon appearance | PASS |
| Default appearance restoration | PASS |

Total: 10 PASS, 0 FAIL, 0 SKIP.

The user confirmed icon adaptation in Trebuchet
using its Minimal icon style.

## Transparent Branding Validation

| Test | Result |
|---|---|
| Dashboard - Pure Black | PASS |
| Dashboard - Dark | PASS |
| Dashboard - White | PASS |
| About - Pure Black | PASS |
| About - Dark | PASS |
| About - White | PASS |
| Pure Black restoration | PASS |

Total: 7 PASS, 0 FAIL, 0 SKIP.

Combined manual validation:
17 PASS, 0 FAIL, 0 SKIP across two test rounds.

## APK Validation

Final debug APK SHA-256:

3d1c4d95db11ff498162e4bab642f4b6ee03ba9cdf926f922b2ccd9f4f6d525a

The final APK checksum was confirmed by the user.
The archive integrity is checked before this commit.

## Notes and Limitations

- Trebuchet themed icon appearance verified visually.
- Direct consumption of the supplied monochrome
  resource by Trebuchet was not independently verified.
- Other launchers and Android versions were not tested.
- System theme was tested before transparent integration.
- Final transparent integration terminal output
  was not retained in the development conversation.
- Final transparent branding passed all seven manual tests.
- No new application dependencies or kernel operations.
- ATS development remains paused.

## Next Stage

KM3.11 - Localization & Language System.

English remains the default language.
Czech localization will be implemented next.

---

Designed for Redmi 7.

Built with precision. Developed with passion.

H4nY_dev
