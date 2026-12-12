# AKI SLIDES — Technology Evaluation and A2 Baseline

Version: 1.1-reconciled · Evidence date: 2026-12-12

| Component | Selected baseline | Constraint |
|---|---|---|
| Android Gradle Plugin | 9.5.0 | Stable; supports API 37 |
| Gradle | 9.9.4 | Pinned patched release; AGP 9.5 minimum 9.6 |
| JDK | 17 | AGP minimum/default |
| Kotlin | 2.4.10 via Compose compiler plugin with AGP built-in Kotlin | AGP 9.x provides built-in Kotlin; Compose plugin aligns KGP version |
| Compose BOM | 2026.12.00 | Current stable BOM |
| compileSdk / targetSdk | 36 / 36 | Stable platform baseline; revisit Play policy before release |
| minSdk | 26 | Provisional; validate device coverage |
| App ID | com.akitech.akislides | Provisional stable namespace |

Versions are pinned; no dynamic selectors or unverified previews. Refresh dependencies through reviewed changes with license inventory.

## UI and persistence
Kotlin, Compose and unidirectional state flow. Compose is application UI; slide rendering remains behind an engine API. Use adaptive window classes and accessibility semantics. Room stores metadata; file-backed .akis stores document/media payload. Use SAF for user-selected import/export.

## Rendering and 3D
Android Canvas/Compose primitives for 2D first. Benchmark large decks, text, images, transforms and transitions. Filament 1.81.2 was evaluated as a candidate only; not a production dependency. GLB/glTF 2.0 is a candidate interchange format. No production 3D renderer is implied.

## Media
CameraX for camera; MediaProjection for screen capture with explicit user consent; MediaCodec/Media3 for encoding/transformation; audio APIs for narration. Device tests must cover lifecycle, thermal behavior, storage pressure and A/V sync.

## Office formats
Canonical schema stays independent. PDF/image export is R1 priority. PPTX libraries require comparative evaluation of license, Android runtime support, feature coverage, memory, performance and round-trip fidelity. No broad compatibility claim until fixtures pass.

## IROKA
Transport-neutral adapter only. No app endpoint, token format, issuer, JWKS, SDK or API deployment is assumed. Implement only after verified interface, identity proof, consent model, capability registration and staging endpoint exist.

## A2 repository/toolchain assessment
At assessment start the repository was documentation-only: no Gradle project, wrapper, Android manifest, app source, tests or Android workflow. Connected GitHub account has admin/push permission. Local environment has OpenJDK 21 but no Gradle executable; no local Android build can be claimed. GitHub Actions is the intended build verifier. Scaffold is introduced on a feature branch after this baseline.

## Device benchmark
Test representative low/mid/high phones and tablet/foldable. Record OS/API, RAM, chipset/GPU, density, storage and thermal state. Measure cold start, project open/save, 20/100/300-slide navigation, 2D frame time, image memory, import/export, recording sync and recovery. Set thresholds from actual device baselines.
