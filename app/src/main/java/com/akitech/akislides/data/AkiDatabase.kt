package com.akitech.akislides.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ProjectEntity::class,
        RevisionEntity::class,
        AssetEntity::class,
        RecoveryEntity::class,
        RecentProjectEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AkiDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao

    companion object {
        /**
         * Converts the first prototype's SQLiteOpenHelper schema (version 1)
         * without dropping user project metadata or package paths.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE projects RENAME TO legacy_projects")
                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS projects (
                        project_id TEXT NOT NULL PRIMARY KEY,
                        name TEXT NOT NULL,
                        package_uri TEXT NOT NULL,
                        created_at INTEGER NOT NULL,
                        modified_at INTEGER NOT NULL,
                        active_revision_id TEXT,
                        status TEXT NOT NULL
                    )"""
                )
                db.execSQL(
                    """INSERT INTO projects
                        (project_id, name, package_uri, created_at, modified_at, active_revision_id, status)
                        SELECT id, title, COALESCE(package_path, ''), created_at, updated_at, NULL, 'ACTIVE'
                        FROM legacy_projects"""
                )
                db.execSQL("DROP TABLE legacy_projects")

                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS revisions (
                        revision_id TEXT NOT NULL PRIMARY KEY,
                        project_id TEXT NOT NULL,
                        revision_number INTEGER NOT NULL,
                        package_hash TEXT NOT NULL,
                        schema_version INTEGER NOT NULL,
                        created_at INTEGER NOT NULL,
                        parent_revision_id TEXT,
                        FOREIGN KEY(project_id) REFERENCES projects(project_id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )"""
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_revisions_project_id_revision_number ON revisions(project_id, revision_number)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_revisions_project_id ON revisions(project_id)")

                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS assets (
                        asset_id TEXT NOT NULL PRIMARY KEY,
                        project_id TEXT NOT NULL,
                        relative_path TEXT NOT NULL,
                        media_type TEXT NOT NULL,
                        size_bytes INTEGER NOT NULL,
                        sha256 TEXT NOT NULL,
                        width INTEGER,
                        height INTEGER,
                        duration_us INTEGER,
                        provenance_json TEXT,
                        FOREIGN KEY(project_id) REFERENCES projects(project_id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )"""
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_assets_project_id_relative_path ON assets(project_id, relative_path)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_assets_project_id_media_type ON assets(project_id, media_type)")

                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS recovery_records (
                        recovery_id TEXT NOT NULL PRIMARY KEY,
                        project_id TEXT NOT NULL,
                        base_revision_id TEXT,
                        journal_uri TEXT NOT NULL,
                        checksum TEXT NOT NULL,
                        created_at INTEGER NOT NULL,
                        state TEXT NOT NULL,
                        FOREIGN KEY(project_id) REFERENCES projects(project_id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )"""
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_recovery_records_project_id_created_at ON recovery_records(project_id, created_at)")

                db.execSQL(
                    """CREATE TABLE IF NOT EXISTS recent_projects (
                        project_id TEXT NOT NULL PRIMARY KEY,
                        last_opened_at INTEGER NOT NULL,
                        pinned INTEGER NOT NULL,
                        FOREIGN KEY(project_id) REFERENCES projects(project_id) ON UPDATE NO ACTION ON DELETE CASCADE
                    )"""
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_recent_projects_last_opened_at ON recent_projects(last_opened_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_projects_status_modified_at ON projects(status, modified_at)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_projects_active_revision_id ON projects(active_revision_id)")
            }
        }
    }
}
