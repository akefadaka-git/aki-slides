# AKI SLIDES — Canonical Document Model

Version: 1.1-reconciled · Schema version: 1

## Ownership
The native .akis package is the canonical editable project. The canonical model is independent of Compose, Canvas, Filament and Office formats. Renderers consume immutable model snapshots; import/export adapters translate to/from this model and report fidelity loss.

## Package layout
A package contains a versioned manifest, canonical document JSON, assets under normalized relative paths, and integrity metadata/checksums. The manifest records package version, document schema version, project ID, revision, creation/update instants and asset inventory. No absolute paths, executable macros or scripts are permitted.

## Core concepts
Presentation → ordered Slides → ordered Elements. Elements have stable IDs, semantic type, normalized geometry, style, transform, accessibility metadata and type-specific payload. Assets are referenced by stable asset ID and integrity hash, not raw filesystem paths. Theme tokens and fonts are versioned. Animation tracks reference stable element IDs and monotonic timeline positions.

## Invariants
- IDs are stable and unique within their declared scope.
- Geometry is normalized and renderer-independent.
- Ordering is explicit and deterministic.
- Every asset reference resolves to a package asset or a declared missing-asset state.
- Unknown fields are preserved where safe or surfaced as unsupported; never silently discarded on round-trip.
- Schema migrations are pure, versioned and tested with fixtures.
- Document mutation is performed only by validated commands against an expected revision.

## Editing commands
InsertSlide, DeleteSlide, ReorderSlides, InsertElement, UpdateText, TransformElement, ApplyTheme, SetAnimationKeyframe and DeleteElement. Each command returns a new revision plus an inverse command where reversible. Conflicts reject rather than silently overwrite.

## Export adapters
PDF/image are initial export priorities. PPTX/ODP/video adapters are separate modules and may declare unsupported feature warnings. Export operates on a fixed document revision, writes to a temporary destination, validates output, then atomically commits.

## Security
Imported archives are untrusted. Enforce path normalization, entry-count/size/compression limits, checksum verification and parser resource limits. No active content execution. Never trust paths or type declarations from archive metadata alone.
