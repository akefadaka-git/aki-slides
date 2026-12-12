package com.akitech.akislides.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "projects",
    indices = [Index(value = ["status", "modified_at"]), Index(value = ["active_revision_id"])]
)
data class ProjectEntity(
    @PrimaryKey @ColumnInfo(name = "project_id") val projectId: String,
    val name: String,
    @ColumnInfo(name = "package_uri") val packageUri: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "modified_at") val modifiedAt: Long,
    @ColumnInfo(name = "active_revision_id") val activeRevisionId: String?,
    val status: String = "ACTIVE"
)

@Entity(
    tableName = "revisions",
    foreignKeys = [ForeignKey(
        entity = ProjectEntity::class, parentColumns = ["project_id"],
        childColumns = ["project_id"], onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["project_id", "revision_number"], unique = true), Index(value = ["project_id"])]
)
data class RevisionEntity(
    @PrimaryKey @ColumnInfo(name = "revision_id") val revisionId: String,
    @ColumnInfo(name = "project_id") val projectId: String,
    @ColumnInfo(name = "revision_number") val revisionNumber: Int,
    @ColumnInfo(name = "package_hash") val packageHash: String,
    @ColumnInfo(name = "schema_version") val schemaVersion: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "parent_revision_id") val parentRevisionId: String?
)

@Entity(
    tableName = "assets",
    foreignKeys = [ForeignKey(
        entity = ProjectEntity::class, parentColumns = ["project_id"],
        childColumns = ["project_id"], onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["project_id", "relative_path"], unique = true), Index(value = ["project_id", "media_type"])]
)
data class AssetEntity(
    @PrimaryKey @ColumnInfo(name = "asset_id") val assetId: String,
    @ColumnInfo(name = "project_id") val projectId: String,
    @ColumnInfo(name = "relative_path") val relativePath: String,
    @ColumnInfo(name = "media_type") val mediaType: String,
    @ColumnInfo(name = "size_bytes") val sizeBytes: Long,
    val sha256: String,
    val width: Int?,
    val height: Int?,
    @ColumnInfo(name = "duration_us") val durationUs: Long?,
    @ColumnInfo(name = "provenance_json") val provenanceJson: String?
)

@Entity(
    tableName = "recovery_records",
    foreignKeys = [ForeignKey(
        entity = ProjectEntity::class, parentColumns = ["project_id"],
        childColumns = ["project_id"], onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["project_id", "created_at"])]
)
data class RecoveryEntity(
    @PrimaryKey @ColumnInfo(name = "recovery_id") val recoveryId: String,
    @ColumnInfo(name = "project_id") val projectId: String,
    @ColumnInfo(name = "base_revision_id") val baseRevisionId: String?,
    @ColumnInfo(name = "journal_uri") val journalUri: String,
    val checksum: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    val state: String
)

@Entity(
    tableName = "recent_projects",
    foreignKeys = [ForeignKey(
        entity = ProjectEntity::class, parentColumns = ["project_id"],
        childColumns = ["project_id"], onDelete = ForeignKey.CASCADE
    )],
    indices = [Index(value = ["last_opened_at"])]
)
data class RecentProjectEntity(
    @PrimaryKey @ColumnInfo(name = "project_id") val projectId: String,
    @ColumnInfo(name = "last_opened_at") val lastOpenedAt: Long,
    val pinned: Boolean = false
)
