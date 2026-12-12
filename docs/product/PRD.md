# AKI SLIDES — Product Requirements Document

ID: AKS-PRD-001 · Version: 1.1-reconciled · Owner: AKI Tech PLC

## Product definition
AKI SLIDES is an Android-first visual communication and multimedia production platform for creating, editing, animating, presenting, recording and producing visual content. It combines presentation authoring, graphic design, a unified motion timeline, 3D scene capability, presenter/rehearsal tools, recording and format conversion.

Positioning: **Beyond Presentations. Beyond Imagination.**

The native .akis project is canonical. PPTX, PDF, ODP, images and video are interchange adapters with explicit compatibility declarations.

## Outcomes
1. Enable phone users to create polished presentations without desktop software.
2. Provide tablet/foldable users an adaptive multi-panel workspace.
3. Keep local authoring, editing, preview, presentation and supported exports usable offline.
4. Coordinate slide, object, scene, audio and video timing through a unified timeline.
5. Make save/recovery, presenter timing and recording dependable.
6. Produce validated output with transparent format limitations.
7. Add AI assistance without silent document mutation or autonomous external side effects.
8. Establish modular foundations for future collaboration and business workspaces.

## Personas
Students/educators create lessons and narrated material; business professionals prepare reports and investor decks; presenters rehearse and manage time; designers control typography, layers, motion and 3D; analysts create evidence-backed visual narratives; marketing teams repurpose assets; organizations manage brands and approved templates.

## Product pillars
- Create: presentations, layouts, typography, diagrams, charts, themes and brand kits.
- Animate: transitions, keyframes, 2D motion and spatial 3D scenes.
- Present: audience display, presenter view, notes, rehearsal and timers.
- Record: narration, camera, microphone and screen capture.
- Produce: presentation, document, image and video export/repurposing.
- Connect: optional governed intelligence through a verified IROKA contract.

## Release scope
**R1 — Offline presentation studio (P0):** project management and .akis package; slide canvas, text, shapes, images, tables and basic charts; layers, alignment, grouping, undo/redo, autosave/recovery; themes/templates; preview and presenter mode with elapsed/countdown/per-slide timers; PDF and image export. PPTX import/export only after compatibility proof, with unsupported features reported.

**R2 — Motion and recording:** keyframe/transition timeline, narration, slide timing, camera overlay, recording and MP4 export with verified A/V synchronization.

**R3 — 3D and governed intelligence:** 3D assets/materials/lights/camera animation; IROKA workflows only after server/API, identity, consent and authorization contracts are verified; research evidence, translation, narration and rehearsal analysis.

**R4 — Collaboration and interactive delivery:** review/comments, shared assets, approval workflows, polls, audience questions, nonlinear branches and business administration.

## First-release non-goals
Desktop-grade nonlinear video editing; unrestricted AI agent execution; mandatory cloud account; real-time multi-user editing; perfect reproduction of every proprietary PowerPoint feature; full physics simulation/game-engine authoring.

## UX and accessibility
Phone-first progressive disclosure; adaptive tablet/foldable layouts; dark and light themes; minimum 48dp primary touch targets; scalable type; accessible semantics and focus; reduced motion; Amharic/Ethiopic shaping and fallback; English localization; visible autosave/recovery state. No slide content is transmitted externally without purpose-bound consent.

## Business model
Free: core offline editing, local projects, standard templates and basic export. Pro: premium assets, advanced animation/3D, advanced recording/export and AI allowances. Business: brand management, shared assets, collaboration, approval, administration and governed integrations. Pricing, billing, entitlement policy, AI limits and offline grace periods are deferred commercial decisions.

## Success measures
Crash-free sessions; project recovery success; save/open latency; semantic document integrity; import/export success by feature class; frame performance, memory and thermal behavior; timer accuracy; recording synchronization; task completion time; accessibility/localization coverage; and consented AI proposal acceptance/error rates.

## Definition of done
Implementation, error handling, persistence, automated tests, UI/device validation, accessibility, security/privacy review, performance evidence and exact-SHA verification are required. A visible but inert control is not a completed feature.
