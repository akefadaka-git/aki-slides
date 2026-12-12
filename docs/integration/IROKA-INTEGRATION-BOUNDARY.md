# IROKA Integration Boundary

## Status
Design contract only. No app-facing IROKA HTTP API, token issuer, discovery endpoint or client SDK is assumed to exist until independently verified and approved.

## Responsibility split
AKI SLIDES owns presentation projects, slides, assets, edit history, recordings, rendering and exports. IROKA may provide governed identity, capability authorization, policy, approval, risk, audit and orchestration when an approved integration becomes available.

## Non-negotiable rules
- Do not invent endpoint URLs, token formats, JWKS locations, claims or capability registrations.
- Derive authenticated identity at the trusted gateway; never trust a client-supplied verified user identifier.
- Send only minimum necessary context under purpose-bound consent.
- Treat generated content as an untrusted proposal. Validate it against the document schema and applicable policy.
- Require user review/acceptance before applying AI-generated document changes.
- Require a distinct explicit confirmation and valid execution authorization for publishing, sharing, replacing files or other external side effects.
- An ALLOW decision alone is not an execution grant.
- IROKA unavailability, denial, expired consent, invalid output or authentication failure must not silently mutate a document or trigger a fallback side effect.
- Core editing, presenting, recording and export remain usable offline.

## Future verification gate
Before enabling transport: obtain the approved deployed API specification, authentication and key-rotation contract, capability registration process, consent model, audit semantics, rate limits, error model and staging environment. Add contract tests against that verified interface.
