# Contributing to AKI SLIDES

## Current project stage
The project is in A1 specification drafting. Do not assume an Android application scaffold exists. Keep product and architecture changes aligned with the decision register and mark unresolved choices as proposals.

## Change process
1. Describe the problem, user impact and scope.
2. Identify affected product, UX, architecture, security and quality documents.
3. Prefer small, reviewable changes.
4. Add or update acceptance criteria and tests for behavior changes.
5. Record material architecture choices and alternatives.
6. Report exact commit SHA and validation evidence.

## Engineering expectations
- Kotlin-first Android implementation when the app scaffold is introduced.
- Keep the canonical document model independent of rendering libraries and export formats.
- Preserve offline-first core workflows.
- Use explicit, reversible commands for document edits.
- Never invent IROKA endpoints or trust client-supplied identity claims.
- Require explicit user approval for external side effects.
- Provide accessible touch targets, contrast, keyboard/focus behavior and localization-safe layouts.

## Pull requests
Include purpose, scope, risks, tests, screenshots where relevant, migration impact and rollback considerations. State clearly when a feature is a prototype rather than production-ready.

## Security
Never commit secrets, tokens, signing keys, personal data or production datasets. Report vulnerabilities privately using the process in SECURITY.md.
