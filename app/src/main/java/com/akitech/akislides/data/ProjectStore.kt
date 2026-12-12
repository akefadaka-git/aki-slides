package com.akitech.akislides.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Files
import java.nio.file.StandardCopyOption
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
 * Initial on-device persistence implementation. SQLite stores project metadata;
 * the versioned .akis archive owns the editable document and embedded assets.
 */
class ProjectStore(context: Context) : SQLiteOpenHelper(context, "aki_slides.db", null, 1) {
    private val packagesDir = File(context.filesDir, "projects").apply { mkdirs() }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE projects (
                id TEXT PRIMARY KEY NOT NULL,
                title TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                package_path TEXT
            )""".trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Future migrations must be additive and preserve existing project records.
    }

    fun createProject(title: String): SlideProject {
        val cleanTitle = title.trim().ifEmpty { "Untitled presentation" }
        val now = System.currentTimeMillis()
        val project = SlideProject(UUID.randomUUID().toString(), cleanTitle, now, now, null)
        val values = ContentValues().apply {
            put("id", project.id)
            put("title", project.title)
            put("created_at", project.createdAt)
            put("updated_at", project.updatedAt)
        }
        writableDatabase.insertOrThrow("projects", null, values)
        return project
    }

    fun listProjects(): List<SlideProject> {
        val result = mutableListOf<SlideProject>()
        readableDatabase.query(
            "projects", arrayOf("id", "title", "created_at", "updated_at", "package_path"),
            null, null, null, null, "updated_at DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += SlideProject(
                    cursor.getString(0), cursor.getString(1), cursor.getLong(2),
                    cursor.getLong(3), if (cursor.isNull(4)) null else cursor.getString(4)
                )
            }
        }
        return result
    }

    /** Publishes a completed archive with an atomic same-filesystem replacement. */
    fun savePackage(projectId: String, document: JSONObject, assets: Map<String, ByteArray> = emptyMap()): File {
        require(projectId.isNotBlank()) { "Project id is required" }
        val target = File(packagesDir, "$projectId.akis")
        val temp = File(packagesDir, ".$projectId.${UUID.randomUUID()}.tmp")
        try {
            ZipOutputStream(FileOutputStream(temp)).use { zip ->
                zip.putNextEntry(ZipEntry("manifest.json"))
                zip.write(
                    JSONObject().put("format", "AKIS").put("version", 1).put("projectId", projectId)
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
            Files.move(
                temp.toPath(), target.toPath(),
                StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING
            )
            val values = ContentValues().apply {
                put("package_path", target.absolutePath)
                put("updated_at", System.currentTimeMillis())
            }
            writableDatabase.update("projects", values, "id = ?", arrayOf(projectId))
            return target
        } finally {
            if (temp.exists()) temp.delete()
        }
    }

    fun readDocument(packageFile: File): JSONObject {
        require(packageFile.isFile && packageFile.extension == "akis") { "Not an AKI SLIDES project package" }
        ZipFile(packageFile).use { zip ->
            val entry = zip.getEntry("document.json") ?: error("Project package has no document.json")
            return JSONObject(zip.getInputStream(entry).bufferedReader(Charsets.UTF_8).use { it.readText() })
        }
    }
}
