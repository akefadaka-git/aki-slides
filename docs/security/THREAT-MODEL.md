# AKI SLIDES — Threat Model

Version: 1.1-reconciled · STRIDE-oriented initial model; not a penetration-test report.

## Assets and boundaries
Assets: presentation content, hidden slides, notes, media, projects/revisions, credentials/consent, AI prompts/responses, exports, recordings, signing keys and build artifacts. Boundaries: Android OS/permissions; SAF providers; untrusted import parsers; rendering/media libraries; future IROKA gateway/kernel; external data services; CI/dependency supply chain.

## Threats and controls
- Archive/path traversal/bomb: normalize/reject absolute/traversal/duplicate paths; cap size, entry count and compression ratio.
- Malformed XML/JSON/SVG/fonts/images/GLB: hardened parsers, size bounds, fuzzing, patch policy and isolation where feasible.
- Active macros/scripts: never execute imported active content; inert import and explicit warnings.
- Local project disclosure: app-private defaults, SAF user selection and explicit sharing/export.
- Token theft/forged principal: Keystore-backed secrets, short-lived credentials, server-derived identity and audience/scope checks.
- Replay/scope widening: expiry, nonce/idempotency, revocation and resource-bound grants.
- Prompt injection: imported content is untrusted data; tool allowlists and governed policy boundary.
- Silent AI mutation: typed proposal, schema validation, preview/diff, revision binding and acceptance.
- Unconsented transmission: classification, minimization, purpose/provider consent and local-only alternative.
- Unauthorized publishing: separate confirmation and short-lived execution grant.
- Partial export: temporary output, container/checksum verification and atomic commit.
- Recording without consent: runtime permission, MediaProjection consent, visible indicator and stop on revocation.
- Supply-chain compromise: pinned dependencies, verification, SBOM/license review, secret scanning and protected release workflow.

## Data classification
PUBLIC, INTERNAL, CONFIDENTIAL, RESTRICTED. Imported projects default INTERNAL unless user/org policy assigns stricter classification. Confidential/restricted content is not sent externally without explicit policy authorization and user consent.

## Residual risks
Office/3D/media engine security, backup/encryption policy, provider retention terms and collaboration ACLs require validation after prototypes and before public beta.
