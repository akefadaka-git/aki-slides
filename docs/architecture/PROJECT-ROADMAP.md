# AKI SLIDES Project Roadmap

## A1 — Assessment, specification and freeze
Complete product requirements, user journeys, canonical document model, architecture options, security model, integration contracts and acceptance matrix. Resolve open decisions before declaring A1 frozen.

## A2 — Read-only repository and toolchain assessment
Inspect repository state, Android/Gradle/JDK compatibility, device support, dependency licensing, export/import options and CI constraints. Do not modify the default branch during assessment unless explicitly authorized by the project workflow.

## A3 — Implementation
Build in vertical slices: project shell and persistence; document model and editor commands; 2D canvas; typography/assets; themes and charts; presentation mode and timer; import/export; animation; recording; 3D; governed AI integration.

## A4 — Exact-SHA validation
For every candidate release SHA, retain the commit SHA, workflow run, full test results, build artifacts and SHA-256 digests. Validate on supported physical devices as well as emulator coverage.

## A5 — Release preparation
Complete privacy/security review, accessibility checks, performance testing, signing, store compliance and release/rollback planning. Release only after explicit approval.

## Priority order
P0: reliable document model, save/recovery, basic slide editing, 2D rendering, offline presenting.
P1: typography, shapes, charts, themes, import/export, presenter notes and timer.
P2: animation timeline, narration/recording, video production and collaboration.
P3: advanced 3D, AI-assisted workflows and virtual presenter capabilities.

Advanced features must not destabilize the P0 editing and presentation experience.
