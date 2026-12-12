# A1 Freeze Record — AKI SLIDES

Baseline: 1.1-reconciled · Date: 2026-12-12

## Frozen scope
Product pillars, R1 boundary, user journeys, canonical document ownership, offline guarantees, command mutation model, persistence split, security invariants, acceptance criteria and IROKA safety boundary.

## Frozen decisions
Native Android/Kotlin/Compose product; offline-first core; versioned .akis package and renderer-neutral document schema canonical; typed reversible revision-bound commands; Room metadata with file-backed content/media; Android Canvas 2D first; PDF/image export first; IROKA transport disabled pending approved API/auth/consent contract; AI output is a proposal requiring review/acceptance; external side effects require separate confirmation and short-lived authorization.

## Deferred, non-blocking
PPTX engine selection; production Filament adoption; final minimum SDK; pricing/entitlements; collaboration backend. Each has an explicit revisit trigger in the decision register. These are not falsely represented as solved.

## Freeze statement
The A1 product/architecture/UX/data/security/integration baseline is frozen at version 1.1-reconciled. This is a specification freeze, not implementation or release readiness. Material change requires a new ADR and versioned amendment.
