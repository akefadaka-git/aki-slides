# AKI SLIDES — IROKA Integration Contract

Version: 1.1-reconciled · Status: transport-neutral proposal; production transport disabled.

## Verified boundary
IROKA has governed identity, cryptography, policy, request/decision, owner approval, trust lifecycle and audit concepts. The inspected repository contract does not establish an app-facing HTTP router/server, token issuer, discovery/JWKS endpoint or client SDK. AKI SLIDES must not invent them.

## Responsibility split
AKI SLIDES owns projects, slides, assets, edit history, rendering, recordings and exports. IROKA may own trusted identity assertions, capability registration, policy, approval, risk, audit and orchestration after an approved integration is deployed.

## Proposed capability vocabulary (not registered)
slides.generate, slides.analyze, slides.design.suggest, slides.research, slides.translate, slides.narrate, slides.verify, slides.media.generate, slides.workflow.execute, slides.publish.prepare. Names are proposals; registration and policy ownership belong to IROKA operators.

## Request envelope
Versioned schema, request/trace ID, application ID aki-slides, one capability, purpose, data classification, minimized context manifest, consent reference, idempotency key and issue/expiry timestamps. Do not accept client-supplied verified principal identity. Trusted gateway derives principal from validated credentials.

## Response envelope
Versioned response, request ID, status, decision, result/proposals, evidence/confidence where available, requiresUserReview, audit reference, policy version and timestamps. Treat response as untrusted input; validate schema, size, revision and semantics.

## Authorization invariants
- An ALLOW decision alone is not an execution grant.
- AI output is a proposal, never a direct document mutation.
- Preview and explicit user acceptance are required before local proposal application.
- Application is revision-bound and represented as reversible typed commands.
- Publish/share/replace/external transmission requires separate explicit confirmation and a short-lived purpose/resource-bound authorization.
- Missing consent, denied/expired authorization, audit outage, invalid output or IROKA unavailability fails closed for protected remote actions.
- Offline editing, preview, presentation, local recording and supported export remain available.
- Send minimum necessary context; never transmit the whole project package by default.

## Consent and activation gate
Consent is purpose-, provider- and data-class-specific, revocable and time-bounded. Explain what leaves the device, why, to whom and retention terms where known. Before transport implementation obtain approved API specification, environment/base URL, authentication/key rotation, issuer/audience/scope, capability registration, consent semantics, audit behavior, rate limits, error/retry/idempotency rules and staging account. Until then integration remains disabled behind an interface.
