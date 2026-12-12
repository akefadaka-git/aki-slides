# AKI SLIDES — Architecture Baseline

ID: AKS-ARCH-001 · Version: 1.1-reconciled

## Principles
Native Android/Kotlin; offline-first core; canonical renderer-neutral document model; typed commands own mutation; transactional persistence; replaceable rendering/media engines; capability-aware fallbacks; imports are untrusted; optional IROKA is not a runtime dependency for local authoring or presentation.

## Layers
- UI: Compose screens, AKI NEXUS design system, accessibility and adaptive layouts.
- Application: use cases, command dispatch, workflows, state holders and background orchestration.
- Domain: project, presentation, slide, object, scene, asset, animation, recording and export models.
- Engines: serialization, layout, 2D/3D rendering, animation, audio/video and interchange.
- Persistence: Room metadata, native package storage, asset store and recovery journal.
- Adapters: IROKA, AI providers, PPTX/ODP/PDF, data sources and Android platform APIs.
- Platform: lifecycle, SAF, Keystore, CameraX, MediaProjection, MediaCodec and WorkManager.

## Module strategy
Start with a small buildable app and extract modules only when stable ownership boundaries exist. Planned boundaries: app; core common/ui/designsystem/navigation/database/storage/security/testing; engine document/render2d/scene/animation/media/compatibility; feature home/projects/editor/templates/assets/presenter/recording/import/export/settings; integration iroka/ai-provider/office-formats. Do not create empty modules to match a map.

## Document and mutation
The versioned document model is independent of UI, renderer and interchange. Native .akis is a package containing manifest, JSON document, assets and integrity metadata. Mutations are typed commands with expected revision, validated payload, immutable change record, inverse operation and atomic commit. Undo/redo uses bounded command history and snapshots. AI proposals are schema-validated, revision-bound and user-accepted before becoming commands.

## Rendering
Canonical model → asset resolution → scene graph → layout/constraints → style/effects → render plan → 2D/3D backend → compositor/export. Compose renders application chrome; slide object rendering has its own engine boundary. Start with Android Canvas/Compose primitives. Adopt a separate renderer only when benchmarks demonstrate need. 3D is capability-aware and isolated; unsupported devices retain 2D workflows.

## Persistence and platform
Room stores metadata and operational state, not large media. Native package/media files live in app-private storage or user-selected SAF locations. Validate package writes before advancing active revision. Maintain checksums and recovery journals. Version Room and document schema migrations independently; no destructive fallback. WorkManager handles deferrable durable work; foreground services only for user-visible capture where required. Use Keystore for secrets and persistable SAF grants correctly.

## Security and reliability
Treat archives, SVG, XML, JSON, fonts, media and GLB as hostile. Bound size, entries, decompression, parsing and GPU resources; reject traversal and active content. Exports are atomic and verified before success. Never store credentials in Room/logs. Offline core remains available during IROKA outage.
