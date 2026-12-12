# AKI SLIDES — Feature and Module Map

Start as a single Android app module with domain packages. Extract Gradle modules only when independent ownership, build isolation or test boundaries justify it.

| Boundary | Responsibility | Stage |
|---|---|---|
| app | Composition root, activity, navigation, app shell | A3 foundation |
| core:common | IDs, clocks, result/error primitives | A3 |
| core:designsystem | AKI NEXUS tokens and shared Compose components | A3 |
| core:database | Room metadata and migrations | R1 |
| core:storage | .akis package, SAF, asset integrity and recovery | R1 |
| engine:document | Canonical schema, validation and edit commands | R1 |
| engine:render2d | 2D layout/render plan and Canvas backend | R1 |
| feature:home/projects/editor | Project workflows and basic slide editing | R1 |
| feature:presenter | Audience/presenter views and monotonic timers | R1 |
| feature:import/export | PDF/images first; Office adapters gated by compatibility | R1 |
| engine:animation | Keyframe timeline | R2 |
| engine:media / feature:recording | Capture, narration and MP4 | R2 |
| engine:scene / render3d | GLB and 3D adapter | R3 |
| integration:iroka / feature:ai | Governed proposal workflow, disabled until contract gate | R3 |
| feature:collaboration | Review, shared assets and permissions | R4 |

No empty modules are committed. Module extraction requires dependency-direction checks and module-level tests.
