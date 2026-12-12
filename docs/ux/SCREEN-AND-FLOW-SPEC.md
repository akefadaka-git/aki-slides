# AKI SLIDES — Screen and Flow Specification

ID: AKS-UX-001 · Version: 1.1-reconciled

## Navigation
Primary destinations: Home, Projects, Templates, Assets and Settings. A project opens Editor, Presenter/Preview, Timeline (when applicable), Export and Project Details. Phone layouts use one primary pane with contextual sheets; tablets/foldables may expose inspector, layer and asset panes side-by-side.

## Screens
1. Welcome/onboarding: local-first value proposition; explain permissions at point of need; optional account/integration.
2. Home: recent projects, create/import, templates and storage status.
3. Project browser: list/grid, search, sort, duplicate, rename, archive and confirmed delete.
4. Create/import: blank deck, template, SAF picker and format compatibility notice.
5. Editor: slide canvas, navigator, contextual insert/edit toolbar, layers, inspector and undo/redo.
6. Object inspector: typography, color, alignment, geometry, transforms, accessibility description and locking.
7. Assets: local media, provenance/licensing, crop/replace and safe import feedback.
8. Timeline: slide, object animation, audio, camera/video and transition tracks.
9. Preview: playback with explicit PREVIEW timer isolated from live session history.
10. Presenter: audience output; presenter-only notes; current/next slide; elapsed/countdown/per-slide time and progress.
11. Recording: capture source, permission status, persistent indicator, pause/stop and recovery.
12. Export: format/profile, destination, hidden-slide/notes policy, compatibility warnings, progress, cancellation and verification.
13. Settings: theme, language, accessibility, storage, privacy, backup and optional integrations.

## Journeys
Create/edit: Home → New Project → Blank/Template → Editor → add/reorder slides → edit objects → autosave → Preview → Export.

Import: Home → Import → SAF picker → preflight validation → compatibility report → imported project → review unsupported elements → save native copy.

Present: Project → Presenter setup → display/output → timer configuration → audience view. Notes and controls are private by default.

Record: Project → Record → explain/request permissions → capture indicator → pause/resume/stop → finalize → verify output → save metadata.

Future AI proposal: choose capability → disclose purpose/data → consent → request → validate schema and source revision → preview diff → accept/reject → apply reversible command.

## Responsive and accessibility
Use window size classes, not device-name checks. Phone uses single-pane editing and inspector sheets; expanded width exposes navigator, canvas and inspector. External display isolates audience output from presenter controls. Preserve selection and revision across fold/unfold. Controls require labels, roles, state, reading order, keyboard/switch/screen-reader support, scalable type, contrast, reduced motion and Ethiopic shaping/fallback. No essential action depends on color alone.

## Error/recovery states
Unsaved/recovery available; storage full; permission denied/revoked; unsupported import feature; missing font/media; export cancelled/failed; display disconnected; AI denied/unavailable/invalid; corrupted project. Explain impact and safe next action. Never show success for partial/corrupt output.
