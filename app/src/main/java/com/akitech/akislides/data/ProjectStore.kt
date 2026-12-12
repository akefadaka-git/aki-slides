package com.akitech.akislides.data

import android.content.Context
import androidx.room.Room
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

data class SlideProject(
    val id: String,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val packagePath: String?
)

/**
 * Room-backed project catalogue and versioned native package store.
 * Callers perform disk/database operations on their IO executor.
 */
class ProjectStore(
    context: Context,
    databaseName: String = DATABASE_NAME,
    packageRoot: File = File(context.filesDir, "projects"),
    allowMainThreadQueriesForTests: Boolean = false
) : AutoCloseable {
    private val databaseBuilder = Room.databaseBuilder(context, AkiDatabase::class.java, databaseName)
        .addMigrations(AkiDatabase.MIGRATION_1_2)
    private val database = (if (allowMainThreadQueriesForTests) databaseBuilder.allowMainThreadQueries() else databaseBuilder).build()
    private val dao = database.projectDao()
    private val packagesDir = packageRoot.apply { mkdirs() }

    fun createProject(title: String): SlideProject {
        val cleanTitle = title.trim().ifEmpty { "Untitled presentation" }
        val now = System.currentTimeMillis()
        val project = ProjectEntity(
            projectId = UUID.randomUUID().toString(),
            name = cleanTitle,
            packageUri = "",
            createdAt = now,
            modifiedAt = now,
            activeRevisionId = null
        )
        dao.insertProject(project)
        dao.touchRecent(RecentProjectEntity(project.projectId, now))
        return project.toModel()
    }

    fun listProjects(): List<SlideProject> = dao.listProjects().map { it.toModel() }

    /**
     * A complete archive is closed and validated before it is atomically published.
     * The database revision row and active-package pointer then advance in one Room transaction.
     */
    fun savePackage(projectId: String, document: JSONObject, assets: Map<String, ByteArray> = emptyMap()): File {
        require(projectId.isNotBlank()) { "Project id is required" }
        require(dao.findProject(projectId) != null) { "Project does not exist" }
        val schemaVersion = document.optInt("schemaVersion", 1)
        require(schemaVersion > 0) { "Document schema version must be positive" }
        val target = File(packagesDir, "$projectId.akis")
        val temp = File(packagesDir, ".$projectId.${UUID.randomUUID()}.tmp")
        try {
            ZipOutputStream(FileOutputStream(temp)).use { zip ->
                zip.putNextEntry(ZipEntry("manifest.json"))
                zip.write(
                    JSONObject().put("format", "AKIS").put("version", 1)
                        .put("projectId", projectId).put("documentSchemaVersion", schemaVersion)
                        .toString().toByteArray(Charsets.UTF_8)
                )
                zip.closeEntry()
                zip.putNextEntry(ZipEntry("document.json"))
                zip.write(document.toString().toByteArray(Charsets.UTF_8))
                zip.closeEntry()
                assets.forEach { (name, bytes) ->
                    require(name.isNotBlank() && !name.startsWith("/") && !name.split('/').contains("..")) {
                        "Asset path must remain inside the project package"
                    }
                    zip.putNextEntry(ZipEntry("assets/$name"))
                    zip.write(bytes)
                    zip.closeEntry()
                }
            }
            validatePackage(temp, projectId)
            java.nio.file.Files.move(
                temp.toPath(), target.toPath(),
                java.nio.file.StandardCopyOption.ATOMIC_MOVE,
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
            )
            val hash = sha256(target)
            dao.commitPackageRevision(
                projectId = projectId,
                packageUri = target.absolutePath,
                packageHash = hash,
                schemaVersion = schemaVersion,
                now = System.currentTimeMillis()
            )
            return target
        } finally {
            if (temp.exists()) temp.delete()
        }
    }

    /** Validates the active archive after restart and records its recovery outcome. */
    fun recoverPackage(projectId: String): File? {
        val project = dao.findProject(projectId) ?: return null
        val packageFile = project.packageUri.takeIf { it.isNotBlank() }?.let(::File)
        val now = System.currentTimeMillis()
        val valid = packageFile?.takeIf { it.isFile && runCatching { validatePackage(it, projectId) }.isSuccess }
        dao.insertRecovery(
            RecoveryEntity(
                recoveryId = UUID.randomUUID().toString(),
                projectId = projectId,
                baseRevisionId = project.activeRevisionId,
                journalUri = packageFile?.absolutePath ?: "",
                checksum = valid?.let(::sha256) ?: "",
                createdAt = now,
                state = if (valid != null) "RECOVERED" else "NEEDS_REPAIR"
            )
        )
        // An incomplete temporary archive is never promoted over the last valid package.
        packagesDir.listFiles()?.filter { it.name.startsWith(".$projectId.") && it.name.endsWith(".tmp") }
            ?.forEach { it.delete() }
        return valid
    }

    fun recoveryRecords(projectId: String): List<RecoveryEntity> = dao.recoveryRecords(projectId)

    fun readDocument(packageFile: File): JSONObject {
        require(packageFile.isFile && packageFile.extension == "akis") {
            "Not an AKI SLIDES project package"
        }
        ZipFile(packageFile).use { zip ->
            val manifestEntry = zip.getEntry("manifest.json") ?: error("Project package has no manifest")
            val manifest = JSONObject(zip.getInputStream(manifestEntry).bufferedReader(Charsets.UTF_8).use { it.readText() })
            require(manifest.optString("format") == "AKIS" && manifest.optInt("version") == 1) {
                "Unsupported AKI SLIDES package format"
            }
            val documentEntry = zip.getEntry("document.json") ?: error("Project package has no document.json")
            return JSONObject(zip.getInputStream(documentEntry).bufferedReader(Charsets.UTF_8).use { it.readText() })
        }
    }

    private fun validatePackage(file: File, expectedProjectId: String) {
        ZipFile(file).use { zip ->
            val manifestEntry = zip.getEntry("manifest.json") ?: error("Project package has no manifest")
            val manifest = JSONObject(zip.getInputStream(manifestEntry).bufferedReader(Charsets.UTF_8).use { it.readText() })
            require(manifest.optString("format") == "AKIS") { "Invalid package format" }
            require(manifest.optInt("version") == 1) { "Unsupported package version" }
            require(manifest.optString("projectId") == expectedProjectId) { "Package project identity mismatch" }
            val documentEntry = zip.getEntry("document.json") ?: error("Project package has no document")
            JSONObject(zip.getInputStream(documentEntry).bufferedReader(Charsets.UTF_8).use { it.readText() })
        }
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun ProjectEntity.toModel() = SlideProject(
        id = projectId,
        title = name,
        createdAt = createdAt,
        updatedAt = modifiedAt,
        packagePath = packageUri.takeIf { it.isNotBlank() }
    )

    override fun close() {
        database.close()
    }

    companion object {
        const val DATABASE_NAME = "aki_slides.db"
    }
}
