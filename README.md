# AKI SLIDES

**Beyond Presentations. Beyond Imagination.**

AKI SLIDES is an Android-first visual communication and multimedia production platform by **AKI Tech PLC**. It combines presentation authoring, graphic design, 2D/3D motion, live presenting, rehearsal, recording and media production in one coherent creative workspace.

> Project status: **A1 baseline frozen at v1.1-reconciled; A2 assessment completed; A3 foundation started.** The Android app scaffold is present. Feature scope remains early-stage and is not a production release.

## Product pillars

- **Create** — presentations, layouts, typography, diagrams, charts, themes and brand kits.
- **Animate** — keyframes, transitions, 2D motion and spatial 3D scenes.
- **Present** — audience display, presenter view, notes, rehearsal and session timers.
- **Record** — narration, camera, microphone and screen capture.
- **Produce** — export and repurpose work into presentation, document, image and video formats.
- **Connect** — optional, governed AI capabilities through the IROKA integration boundary.

## Product principles

1. Offline-first authoring and presentation; network services are optional.
2. A versioned, renderer-neutral document model is the canonical source of truth.
3. Editing operations are reversible, testable and suitable for undo/redo.
4. User confirmation is required before publishing, sharing or other external side effects.
5. Accessibility, localization (including Ethiopic script), privacy and security are design requirements.
6. Performance and device capability determine advanced rendering paths; no 3D dependency is allowed to compromise core 2D workflows.

## Proposed Android technology baseline

The current evaluation baseline is Kotlin, Jetpack Compose, a modular Clean Architecture, Room for local metadata, Android storage for media, CameraX/Media3 for capture and production, and a renderer abstraction for 2D/3D. Filament and glTF/GLB are candidates for 3D. These are proposals pending implementation spikes and an explicit architecture freeze.

## Repository map

- `docs/product/` — product requirements and scope.
- `docs/architecture/` — architecture, document model, module map and decisions.
- `docs/ux/` — screen, interaction and navigation specifications.
- `docs/integration/` — IROKA boundary and contracts.
- `docs/security/` — threat model and security requirements.
- `docs/quality/` — acceptance criteria and test strategy.
- `database/` — local data model and schema artifacts.
- `schemas/` — versioned JSON contracts.
- `design/` — AKI NEXUS design tokens.
- `app/`, `core/`, `feature/` — planned Android source modules; implementation is not yet present.

## Development phases

| Phase | Goal | Exit evidence |
|---|---|---|
| A1 | Product, UX, architecture and contracts | Reviewed and frozen specifications; decisions recorded |
| A2 | Read-only repository and toolchain assessment | Baseline inventory, compatibility findings, risks |
| A3 | Incremental implementation | Small reviewed changes and passing tests |
| A4 | Exact-SHA validation | CI run, test reports, artifact hashes and review |
| A5 | Release preparation | Signed build, release checklist and user-approved distribution |

## Build status

There is no Android Gradle project or Gradle wrapper in the initial documentation baseline. Android build CI will be enabled only after the app scaffold and wrapper are committed. The initial workflow validates documentation and JSON contracts without pretending to build an Android app.

## IROKA integration

IROKA is treated as a governed external intelligence and authorization boundary, not as a locally invented API. No endpoint, token format, identity claim or deployment is assumed. AI results are proposals until validated and accepted by the user. An authorization decision alone is not permission to execute a protected side effect. See `docs/integration/IROKA-INTEGRATION-BOUNDARY.md`.

## Contributing

Read [CONTRIBUTING.md](CONTRIBUTING.md), keep changes focused, add tests with implementation, and record architectural decisions. Do not commit secrets, credentials, private user data or generated signing keys.

## License

Apache License 2.0. See [LICENSE](LICENSE).
