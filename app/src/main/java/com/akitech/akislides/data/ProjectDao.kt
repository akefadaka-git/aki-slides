package com.akitech.akislides.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import java.util.UUID

@Dao
abstract class ProjectDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract fun insertProject(project: ProjectEntity)

    @Query("SELECT * FROM projects ORDER BY modified_at DESC")
    abstract fun listProjects(): List<ProjectEntity>

    @Query("SELECT * FROM projects WHERE project_id = :projectId")
    abstract fun findProject(projectId: String): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract fun insertRevision(revision: RevisionEntity)

    @Query("SELECT MAX(revision_number) FROM revisions WHERE project_id = :projectId")
    abstract fun latestRevisionNumber(projectId: String): Int?

    @Query("SELECT revision_id FROM revisions WHERE project_id = :projectId ORDER BY revision_number DESC LIMIT 1")
    abstract fun latestRevisionId(projectId: String): String?

    @Query("UPDATE projects SET package_uri = :packageUri, modified_at = :modifiedAt, active_revision_id = :revisionId WHERE project_id = :projectId")
    abstract fun updateActivePackage(projectId: String, packageUri: String, modifiedAt: Long, revisionId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insertRecovery(recovery: RecoveryEntity)

    @Query("SELECT * FROM recovery_records WHERE project_id = :projectId ORDER BY created_at DESC")
    abstract fun recoveryRecords(projectId: String): List<RecoveryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun touchRecent(recent: RecentProjectEntity)

    @Transaction
    open fun commitPackageRevision(projectId: String, packageUri: String, packageHash: String, schemaVersion: Int, now: Long): RevisionEntity {
        check(findProject(projectId) != null) { "Project does not exist" }
        val revisionNumber = (latestRevisionNumber(projectId) ?: 0) + 1
        val revision = RevisionEntity(
            revisionId = UUID.randomUUID().toString(),
            projectId = projectId,
            revisionNumber = revisionNumber,
            packageHash = packageHash,
            schemaVersion = schemaVersion,
            createdAt = now,
            parentRevisionId = latestRevisionId(projectId)
        )
        insertRevision(revision)
        check(updateActivePackage(projectId, packageUri, now, revision.revisionId) == 1) {
            "Project package pointer could not be advanced"
        }
        return revision
    }
}
