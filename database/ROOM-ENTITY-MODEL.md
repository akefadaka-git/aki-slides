# AKI SLIDES — Room Entity Model

Version: 1.1-reconciled. Room stores searchable metadata and operational state. Native .akis packages and media files store document bodies and binary assets; large media blobs do not belong in Room.

| Entity | Key fields | Relationships/constraints |
|---|---|---|
| ProjectEntity | projectId, name, packageUri, createdAt, modifiedAt, activeRevisionId, status | 1:N revisions, exports, recordings |
| RevisionEntity | revisionId, projectId, revisionNumber, packageHash, schemaVersion, createdAt, parentRevisionId | Unique project+revisionNumber |
| AssetEntity | assetId, projectId, relativePath, mediaType, sizeBytes, sha256, dimensions, duration, provenance | Unique project+relativePath |
| TemplateEntity | templateId, name, category, previewUri, packageUri, licenseRef, version | Reusable template |
| ThemeEntity | themeId, projectId, tokensJson, fontsJson, effectsJson | Project or global |
| SectionEntity | sectionId, projectId, title, position | N:1 project |
| ExportJobEntity | exportId, projectId, revisionId, format, profile, destinationUri, state, progress, errorCode | State/time indexes |
| RecordingEntity | recordingId, projectId, revisionId, mediaUri, durationUs, sourcesJson, syncMetadataUri, state | N:1 project/revision |
| RecoveryEntity | recoveryId, projectId, baseRevisionId, journalUri, checksum, createdAt, state | N:1 project |
| RecentProjectEntity | projectId, lastOpenedAt, pinned | 1:1 project |
| PreferenceEntity | key, valueJson, updatedAt | Global |
| IrokaConnectionEntity | connectionId, issuer, audience, status, grantedCapabilitiesJson, consentVersion | Secrets separate |
| ConsentEntity | consentId, purpose, dataClasses, provider, grantedAt, expiresAt, revokedAt | Consent audit |
| AiTaskEntity | taskId, capability, projectId, sourceRevisionId, requestId, state, proposalUri, auditRef | requestId unique |

## Invariants
UTC instants stored; revision numbers increase monotonically per project; package write validates before active revision pointer advances; pointer update and revision insert occur in one Room transaction; export states QUEUED→RUNNING→VERIFYING→SUCCEEDED/FAILED/CANCELLED; consent revocation blocks future requests; external exports are not silently deleted; migrations are versioned with fixtures and no destructive fallback; secrets are never stored plaintext in Room.
