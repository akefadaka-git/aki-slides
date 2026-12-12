-- Illustrative SQLite mapping; Android implementation uses Room.
PRAGMA foreign_keys = ON;
CREATE TABLE projects (
 project_id TEXT PRIMARY KEY NOT NULL, name TEXT NOT NULL, package_uri TEXT NOT NULL,
 created_at TEXT NOT NULL, modified_at TEXT NOT NULL, active_revision_id TEXT,
 status TEXT NOT NULL DEFAULT 'ACTIVE'
);
CREATE TABLE revisions (
 revision_id TEXT PRIMARY KEY NOT NULL,
 project_id TEXT NOT NULL REFERENCES projects(project_id) ON DELETE CASCADE,
 revision_number INTEGER NOT NULL CHECK(revision_number > 0),
 parent_revision_id TEXT REFERENCES revisions(revision_id),
 schema_version INTEGER NOT NULL CHECK(schema_version > 0),
 package_hash TEXT NOT NULL, created_at TEXT NOT NULL,
 UNIQUE(project_id, revision_number)
);
CREATE INDEX idx_revisions_project ON revisions(project_id, revision_number DESC);
CREATE TABLE assets (
 asset_id TEXT PRIMARY KEY NOT NULL,
 project_id TEXT NOT NULL REFERENCES projects(project_id) ON DELETE CASCADE,
 relative_path TEXT NOT NULL, media_type TEXT NOT NULL,
 size_bytes INTEGER NOT NULL CHECK(size_bytes >= 0), sha256 TEXT NOT NULL,
 width INTEGER, height INTEGER, duration_us INTEGER, provenance_json TEXT,
 UNIQUE(project_id, relative_path)
);
CREATE INDEX idx_assets_project_type ON assets(project_id, media_type);
CREATE TABLE export_jobs (
 export_id TEXT PRIMARY KEY NOT NULL,
 project_id TEXT NOT NULL REFERENCES projects(project_id) ON DELETE CASCADE,
 revision_id TEXT NOT NULL REFERENCES revisions(revision_id),
 format TEXT NOT NULL, profile_json TEXT NOT NULL, destination_uri TEXT,
 state TEXT NOT NULL, progress REAL NOT NULL DEFAULT 0 CHECK(progress BETWEEN 0 AND 1),
 error_code TEXT, created_at TEXT NOT NULL, updated_at TEXT NOT NULL
);
CREATE INDEX idx_exports_state_created ON export_jobs(state, created_at);
CREATE TABLE recordings (
 recording_id TEXT PRIMARY KEY NOT NULL,
 project_id TEXT NOT NULL REFERENCES projects(project_id) ON DELETE CASCADE,
 revision_id TEXT NOT NULL REFERENCES revisions(revision_id),
 media_uri TEXT NOT NULL, duration_us INTEGER, sources_json TEXT NOT NULL,
 sync_metadata_uri TEXT, state TEXT NOT NULL, created_at TEXT NOT NULL
);
CREATE TABLE ai_tasks (
 task_id TEXT PRIMARY KEY NOT NULL,
 project_id TEXT NOT NULL REFERENCES projects(project_id) ON DELETE CASCADE,
 source_revision_id TEXT NOT NULL REFERENCES revisions(revision_id),
 capability TEXT NOT NULL, request_id TEXT NOT NULL UNIQUE,
 state TEXT NOT NULL, proposal_uri TEXT, audit_reference TEXT, created_at TEXT NOT NULL
);
