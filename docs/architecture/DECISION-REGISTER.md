# AKI SLIDES — Architecture Decision Register

Version: 1.1-reconciled. A1 baseline decisions are resolved; evidence-dependent choices are explicitly deferred.

| ID | Decision | State | Revisit trigger |
|---|---|---|---|
| ADR-001 | Native Android, Kotlin and Compose | Accepted | Platform strategy change |
| ADR-002 | Versioned .akis package is canonical | Accepted | Interchange requirement invalidates ownership |
| ADR-003 | Renderer-neutral document model | Accepted | None without new ADR |
| ADR-004 | Typed reversible revision-bound commands | Accepted | Mutation model evidence |
| ADR-005 | Offline-first core | Accepted | None; product invariant |
| ADR-006 | Room metadata; files for content/media | Accepted | Scale/storage benchmark |
| ADR-007 | Android Canvas 2D first | Accepted | Benchmark proves inadequate |
| ADR-008 | Filament/glTF behind 3D interface | Conditional | Device/performance/license spike |
| ADR-009 | PPTX engine not selected | Deferred, non-blocking | Comparative compatibility and license proof |
| ADR-010 | PDF/image export before broad Office interchange | Accepted | R1 scope review |
| ADR-011 | IROKA transport disabled until approved contract | Accepted | Verified API/auth/consent contract |
| ADR-012 | AI output is proposal, not command/grant | Accepted | Security review |
| ADR-013 | External side effects require separate confirmation/grant | Accepted | Security review |
| ADR-014 | API 26 minimum | Provisional | Device distribution and feature coverage |
| ADR-015 | Collaboration excluded from R1 | Accepted | Backend ACL and conflict design |
| ADR-016 | Pricing and entitlements deferred | Deferred, non-blocking | Commercial discovery |
| ADR-017 | Pinned stable toolchain; no dynamic versions | Accepted | Scheduled dependency review |

## Freeze conditions
Product pillars, R1 boundary, document ownership, offline guarantees, command mutation model, persistence split, security invariants, UX journeys, acceptance criteria and IROKA safety boundary are frozen as baseline. ADR-008, 009, 014 and 016 remain explicitly conditional/deferred and do not block baseline freeze. Material changes require a new ADR and versioned amendment.
