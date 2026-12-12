package com.akitech.akislides

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.akitech.akislides.data.ProjectStore
import com.akitech.akislides.data.SlideProject
import com.akitech.akislides.domain.PresentationDocument
import com.akitech.akislides.domain.Slide
import com.akitech.akislides.domain.SlideElement
import com.akitech.akislides.editor.PresentationEditorSession
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    private lateinit var projectStore: ProjectStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        projectStore = ProjectStore(applicationContext)
        setContent { AkiSlidesApp(projectStore) }
    }

    override fun onDestroy() {
        projectStore.close()
        super.onDestroy()
    }
}

@Composable
private fun AkiSlidesApp(store: ProjectStore) {
    val projects = remember { mutableStateListOf<SlideProject>() }
    var selectedProject by remember { mutableStateOf<SlideProject?>(null) }
    var openedDocument by remember { mutableStateOf<PresentationDocument?>(null) }
    var title by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Your projects are stored on this device.") }
    val io = remember { Executors.newSingleThreadExecutor() }
    val main = remember { Handler(Looper.getMainLooper()) }

    DisposableEffect(Unit) { onDispose { io.shutdown() } }

    LaunchedEffect(Unit) {
        io.execute {
            val loaded = runCatching { store.listProjects() }
            main.post {
                loaded.onSuccess { projects.clear(); projects.addAll(it) }
                    .onFailure { status = "Could not load projects: ${it.message}" }
            }
        }
    }

    fun open(project: SlideProject) {
        status = "Opening project…"
        io.execute {
            val result = runCatching {
                val path = project.packagePath ?: error("This project has no saved .akis package.")
                jsonToDocument(store.readDocument(File(path)))
            }
            main.post {
                result.onSuccess {
                    selectedProject = project
                    openedDocument = it
                    status = "Project opened."
                }.onFailure { status = "Could not open project: ${it.message}" }
            }
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            val project = selectedProject
            val document = openedDocument
            if (project != null && document != null) {
                EditorScreen(project, document, store) {
                    selectedProject = null
                    openedDocument = null
                    status = "Project closed."
                    io.execute {
                        val latest = runCatching { store.listProjects() }
                        main.post { latest.onSuccess { projects.clear(); projects.addAll(it) } }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("AKI SLIDES", style = MaterialTheme.typography.headlineLarge)
                    Text("Beyond Presentations. Beyond Imagination.")
                    Text("Create and edit presentations offline.", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        value = title, onValueChange = { title = it },
                        modifier = Modifier.fillMaxWidth(), label = { Text("Project name") }, singleLine = true
                    )
                    Button(
                        onClick = {
                            val requestedTitle = title
                            status = "Creating project…"
                            io.execute {
                                val result = runCatching {
                                    val project = store.createProject(requestedTitle)
                                    val document = PresentationDocument(
                                        id = project.id, title = project.title,
                                        slides = listOf(Slide("slide-${UUID.randomUUID()}"))
                                    )
                                    val packageFile = store.savePackage(project.id, documentToJson(document))
                                    project.copy(packagePath = packageFile.absolutePath) to document
                                }
                                main.post {
                                    result.onSuccess { (savedProject, savedDocument) ->
                                        title = ""
                                        projects.add(0, savedProject)
                                        selectedProject = savedProject
                                        openedDocument = savedDocument
                                        status = "Project saved. Editor ready."
                                    }.onFailure { status = "Project creation failed: ${it.message}" }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Create presentation") }
                    Text(status, style = MaterialTheme.typography.bodySmall)
                    Text("Recent projects", style = MaterialTheme.typography.titleLarge)
                    if (projects.isEmpty()) {
                        Text("No projects yet. Create your first presentation above.")
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(projects, key = { it.id }) { item ->
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                                        Text("Updated ${item.updatedAt}", style = MaterialTheme.typography.bodySmall)
                                        Text(if (item.packagePath != null) "On-device .akis package" else "Local project metadata")
                                        Button(onClick = { open(item) }) { Text("Open editor") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorScreen(
    project: SlideProject,
    initialDocument: PresentationDocument,
    store: ProjectStore,
    onBack: () -> Unit
) {
    val session = remember(project.id) { PresentationEditorSession(initialDocument) }
    var document by remember(project.id) { mutableStateOf(initialDocument) }
    var selectedSlideId by remember(project.id) { mutableStateOf(initialDocument.slides.firstOrNull()?.id.orEmpty()) }
    var selectedElementId by remember(project.id) { mutableStateOf<String?>(null) }
    var titleDraft by remember(project.id) { mutableStateOf(initialDocument.title) }
    var textDraft by remember(project.id) { mutableStateOf("") }
    var status by remember(project.id) { mutableStateOf("All edits are local until saved.") }
    val io = remember(project.id) { Executors.newSingleThreadExecutor() }
    val main = remember { Handler(Looper.getMainLooper()) }
    DisposableEffect(project.id) { onDispose { io.shutdown() } }

    val selectedSlide = document.slides.firstOrNull { it.id == selectedSlideId }
    val selectedElement = selectedSlide?.elements?.firstOrNull { it.id == selectedElementId }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onBack) { Text("Projects") }
            Text("AKI SLIDES Editor", style = MaterialTheme.typography.titleLarge)
        }
        OutlinedTextField(
            value = titleDraft, onValueChange = { titleDraft = it },
            modifier = Modifier.fillMaxWidth(), label = { Text("Presentation title") }, singleLine = true
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = {
                runCatching { session.rename(titleDraft) }
                    .onSuccess { document = session.document; status = "Title updated." }
                    .onFailure { status = it.message ?: "Title update failed." }
            }) { Text("Apply title") }
            Button(onClick = {
                val id = session.addSlide()
                document = session.document
                selectedSlideId = id
                selectedElementId = null
                status = "Slide added."
            }) { Text("Add slide") }
            Button(onClick = {
                selectedSlideId.takeIf { it.isNotBlank() }?.let { id ->
                    selectedElementId = session.addText(id)
                    document = session.document
                    textDraft = "Double tap to edit text"
                    status = "Text box added."
                }
            }) { Text("Add text") }
            Button(enabled = session.canUndo, onClick = {
                if (session.undo()) {
                    document = session.document
                    titleDraft = document.title
                    status = "Undo complete."
                }
            }) { Text("Undo") }
            Button(enabled = session.canRedo, onClick = {
                if (session.redo()) {
                    document = session.document
                    titleDraft = document.title
                    status = "Redo complete."
                }
            }) { Text("Redo") }
        }
        Text("Slides", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.heightIn(min = 64.dp)) {
            items(document.slides, key = { it.id }) { slide ->
                Card(modifier = Modifier.clickable {
                    selectedSlideId = slide.id
                    selectedElementId = null
                    textDraft = ""
                }) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Slide ${document.slides.indexOf(slide) + 1}")
                        Text(if (slide.id == selectedSlideId) "Selected" else "${slide.elements.size} objects")
                    }
                }
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(min = 240.dp).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(document.title, style = MaterialTheme.typography.titleLarge)
                if (selectedSlide == null || selectedSlide.elements.isEmpty()) {
                    Text("Blank slide — add a text box to begin.")
                } else {
                    selectedSlide.elements.forEach { element ->
                        Card(modifier = Modifier.fillMaxWidth().clickable {
                            selectedElementId = element.id
                            textDraft = element.text.orEmpty()
                        }) {
                            Text(
                                element.text.orEmpty(), modifier = Modifier.padding(14.dp),
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        }
        if (selectedElement != null) {
            Text("Text inspector", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = textDraft, onValueChange = { textDraft = it },
                modifier = Modifier.fillMaxWidth(), label = { Text("Selected text") }
            )
            Button(onClick = {
                runCatching { session.updateText(selectedElement.id, textDraft) }
                    .onSuccess { document = session.document; status = "Text updated." }
                    .onFailure { status = it.message ?: "Text update failed." }
            }) { Text("Apply text") }
        }
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                status = "Saving .akis package…"
                val snapshot = document
                io.execute {
                    val result = runCatching { store.savePackage(project.id, documentToJson(snapshot)) }
                    main.post {
                        result.onSuccess { status = "Saved revision to the native .akis package." }
                            .onFailure { status = "Save failed: ${it.message}" }
                    }
                }
            }
        ) { Text("Save presentation") }
        Text(status, style = MaterialTheme.typography.bodySmall)
    }
}

private fun documentToJson(document: PresentationDocument): JSONObject {
    val slides = JSONArray()
    document.slides.forEach { slide ->
        val elements = JSONArray()
        slide.elements.forEach { element ->
            elements.put(JSONObject().put("id", element.id).put("type", element.type).put("text", element.text))
        }
        slides.put(JSONObject().put("id", slide.id).put("elements", elements))
    }
    return JSONObject()
        .put("schemaVersion", document.schemaVersion)
        .put("projectId", document.id)
        .put("id", document.id)
        .put("title", document.title)
        .put("slides", slides)
}

private fun jsonToDocument(json: JSONObject): PresentationDocument {
    val slidesJson = json.optJSONArray("slides") ?: JSONArray()
    val slides = (0 until slidesJson.length()).map { index ->
        val slideJson = slidesJson.getJSONObject(index)
        val elementsJson = slideJson.optJSONArray("elements") ?: JSONArray()
        val elements = (0 until elementsJson.length()).map { elementIndex ->
            val element = elementsJson.getJSONObject(elementIndex)
            SlideElement(
                id = element.optString("id"),
                type = element.optString("type", "text"),
                text = element.optString("text").takeUnless { it == "null" }
            )
        }
        Slide(id = slideJson.optString("id"), elements = elements)
    }
    return PresentationDocument(
        schemaVersion = json.optInt("schemaVersion", 1),
        id = json.optString("id", json.optString("projectId")),
        title = json.optString("title", "Untitled presentation"),
        slides = slides
    )
}
