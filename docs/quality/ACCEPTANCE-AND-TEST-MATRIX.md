# AKI SLIDES — Acceptance and Test Matrix

Version: 1.1-reconciled

| Area | Acceptance | Evidence |
|---|---|---|
| Project integrity | Create/open/save/duplicate/rename/delete with revision integrity | Unit, Room and device tests |
| Document model | Versioned schema and migration preserve semantics | Schema fixtures |
| Editing | Commands validate, commit atomically and undo/redo | Domain tests |
| Rendering | Deterministic layout across supported sizes | Screenshot/golden tests |
| Accessibility | Labels, focus, scaling, contrast, reduced motion | Compose UI/accessibility tests |
| Localization | Ethiopic shaping/fallback and expansion | Font/device matrix |
| Timer | Monotonic elapsed/countdown/per-slide; preview isolated; process death never fabricates precision | Fake-clock/lifecycle tests |
| Presenter | Notes/controls excluded from audience display by default | External display test |
| Import | Archive/path/size limits; unsupported content reported; no active content execution | Parser fuzz/fixture tests |
| Export | Atomic output, cancellation, checksum/container verification | Fault injection |
| Recording | Permission revocation stops capture; output finalized or marked incomplete | Device tests |
| IROKA | No forged identity, replay, scope widening or unconsented transfer | Contract/security tests |
| AI proposal | Schema/source revision checked; preview/accept/reject; reversible apply | Domain/integration tests |
| CI | Build, unit tests, lint and artifact tied to exact SHA | Actions run |

## Timer targets
Monotonic clock. Foreground error ≤1 second over 60 minutes; background-capable validated session ≤2 seconds. Pause/resume accumulates active intervals. Preview is opt-in and labelled PREVIEW, never mutates live history. After uncertain process restoration, disclose uncertainty.

## Compatibility
Maintain PPTX/ODP fixtures for text, shapes, images, tables, charts, notes, masters, fonts, transitions, animations, video and embedded objects. Record semantic preservation, visual diff, substitutions, unsupported diagnostics and round-trip result. No blanket compatibility claim.

## Release gate
All P0 tests pass; no unresolved critical/high security issue without written risk acceptance; compatibility limitations documented; reference phone/tablet performance measured; exact SHA, workflow, reports and artifact SHA-256 retained; dependency/license/SBOM and privacy/permission review complete.
