package com.akitech.akislides.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ProjectStorePersistenceTest {
    private lateinit var context: Context
    private lateinit var root: File
    private lateinit var databaseName: String
    private var store: ProjectStore? = null

    @Before fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        root = File(context.cacheDir, "aki-store-tests-${UUID.randomUUID()}").apply { mkdirs() }
        databaseName = "aki-test-${UUID.randomUUID()}.db"
    }

    @After fun tearDown() {
        store?.close()
        context.deleteDatabase(databaseName)
        root.deleteRecursively()
    }

    @Test fun migrationPreservesLegacyProjectMetadataAndPackagePointer() {
        val legacy = context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null)
        legacy.execSQL(
            """CREATE TABLE projects (
                id TEXT PRIMARY KEY NOT NULL,
                title TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                package_path TEXT
            )"""
        )
        legacy.execSQL(
            "INSERT INTO projects(id,title,created_at,updated_at,package_path) VALUES(?,?,?,?,?)",
            arrayOf<Any?>("legacy-1", "Legacy deck", 100L, 200L, "/old/files/legacy-1.akis")
        )
        legacy.version = 1
        legacy.close()

        store = ProjectStore(context, databaseName, root, allowMainThreadQueriesForTests = true)
        val migrated = store!!.listProjects().single()
        assertEquals("legacy-1", migrated.id)
        assertEquals("Legacy deck", migrated.title)
        assertEquals(100L, migrated.createdAt)
        assertEquals(200L, migrated.updatedAt)
        assertEquals("/old/files/legacy-1.akis", migrated.packagePath)
    }

    @Test fun packageSurvivesRestartAndStaleTempIsNeverPromoted() {
        store = ProjectStore(context, databaseName, root, allowMainThreadQueriesForTests = true)
        val project = store!!.createProject("Recovery test")
        val document = JSONObject()
            .put("schemaVersion", 1)
            .put("id", project.id)
            .put("title", project.title)
            .put("slides", org.json.JSONArray())
        val saved = store!!.savePackage(project.id, document, mapOf("images/cover.bin" to byteArrayOf(1, 2, 3)))
        assertTrue(saved.isFile)
        assertEquals(project.id, store!!.readDocument(saved).getString("id"))
        store!!.close()
        store = null

        val staleTemp = File(root, ".${project.id}.interrupted.tmp").apply { writeText("partial archive") }
        store = ProjectStore(context, databaseName, root, allowMainThreadQueriesForTests = true)
        val recovered = store!!.recoverPackage(project.id)

        assertNotNull(recovered)
        assertEquals(project.id, store!!.readDocument(recovered!!).getString("id"))
        assertFalse("Incomplete temp archive must be discarded", staleTemp.exists())
        assertEquals("RECOVERED", store!!.recoveryRecords(project.id).single().state)
    }

    @Test fun invalidActivePackageIsNotReturnedAsRecovered() {
        store = ProjectStore(context, databaseName, root, allowMainThreadQueriesForTests = true)
        val project = store!!.createProject("Damaged package")
        val document = JSONObject().put("schemaVersion", 1).put("id", project.id).put("slides", org.json.JSONArray())
        val saved = store!!.savePackage(project.id, document)
        saved.writeText("not a zip archive")

        assertNull(store!!.recoverPackage(project.id))
        assertEquals("NEEDS_REPAIR", store!!.recoveryRecords(project.id).single().state)
    }

    @Test fun projectWithoutPackageDoesNotRecover() {
        store = ProjectStore(context, databaseName, root, allowMainThreadQueriesForTests = true)
        val project = store!!.createProject("Identity")
        val document = JSONObject().put("schemaVersion", 1).put("id", project.id)
        store!!.savePackage(project.id, document)
        val otherProject = store!!.createProject("Other")
        assertNull(store!!.recoverPackage(otherProject.id))
    }
}
