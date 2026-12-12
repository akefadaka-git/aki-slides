package com.akitech.akislides

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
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
    var xDraft by remember(project.id) { mutableStateOf("24") }
    var yDraft by remember(project.id) { mutableStateOf("24") }
    var widthDraft by remember(project.id) { mutableStateOf("312") }
    var heightDraft by remember(project.id) { mutableStateOf("80") }
    var fontSizeDraft by remember(project.id) { mutableStateOf("24") }
    var colorDraft by remember(project.id) { mutableStateOf("#202124") }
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
            Button(onClick = { selectedSlideId.takeIf { it.isNotBlank() }?.let { selectedElementId = session.addShape(it, "rectangle"); document = session.document; status = "Rectangle added." } }) { Text("Rectangle") }
            Button(onClick = { selectedSlideId.takeIf { it.isNotBlank() }?.let { selectedElementId = session.addShape(it, "ellipse"); document = session.document; status = "Ellipse added." } }) { Text("Ellipse") }
            Button(onClick = { selectedSlideId.takeIf { it.isNotBlank() }?.let { selectedElementId = session.addShape(it, "line"); document = session.document; status = "Line added." } }) { Text("Line") }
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
        Text("16:9 slide canvas", style = MaterialTheme.typography.titleMedium)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val scale = maxWidth.value / 360f
            val density = LocalDensity.current.density
            Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.White, RoundedCornerShape(10.dp)).border(1.dp, Color.LightGray, RoundedCornerShape(10.dp))) {
                if (selectedSlide == null || selectedSlide.elements.isEmpty()) {
                    Text("Blank slide", color = Color.DarkGray, modifier = Modifier.align(Alignment.Center))
                } else selectedSlide.elements.forEach { element ->
                    val selected = element.id == selectedElementId
                    var dragPosition by remember(element.id, element.x, element.y) { mutableStateOf(Offset(element.x, element.y)) }
                    val objectShape = if (element.type == "ellipse") CircleShape else RoundedCornerShape(3.dp)
                    Box(Modifier.offset((dragPosition.x * scale).dp, (dragPosition.y * scale).dp)
                        .width((element.width * scale).dp).height((element.height * scale).dp)
                        .border(if (selected) 2.dp else 1.dp, if (selected) Color(0xFF356AE6) else Color.LightGray, objectShape)
                        .pointerInput(element.id, scale, density) {
                            detectDragGestures(onDragEnd = {
                                val boundedX = dragPosition.x.coerceIn(0f, (360f - element.width).coerceAtLeast(0f))
                                val boundedY = dragPosition.y.coerceIn(0f, (202.5f - element.height).coerceAtLeast(0f))
                                runCatching { session.updateGeometry(element.id, boundedX, boundedY, element.width, element.height, element.rotation) }
                                    .onSuccess { document = session.document; dragPosition = Offset(boundedX, boundedY); status = "Object moved." }
                                    .onFailure { status = it.message ?: "Move failed." }
                            }) { change, amount ->
                                change.consume()
                                dragPosition += amount / (scale * density)
                            }
                        }
                        .clickable {
                            selectedElementId = element.id; textDraft = element.text.orEmpty()
                            xDraft = element.x.toString(); yDraft = element.y.toString()
                            widthDraft = element.width.toString(); heightDraft = element.height.toString()
                            fontSizeDraft = element.fontSize.toString(); colorDraft = element.color
                        }.padding(4.dp), contentAlignment = Alignment.CenterStart) {
                        if (element.type == "text") {
                            Text(element.text.orEmpty(),
                                color = runCatching { Color(android.graphics.Color.parseColor(element.color)) }.getOrDefault(Color.DarkGray),
                                fontSize = (element.fontSize * scale).coerceIn(8f, 36f).sp,
                                fontWeight = if (element.bold) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal,
                                textAlign = when (element.alignment) { "center" -> androidx.compose.ui.text.style.TextAlign.Center; "end" -> androidx.compose.ui.text.style.TextAlign.End; else -> androidx.compose.ui.text.style.TextAlign.Start })
                        } else {
                            val fill = runCatching { Color(android.graphics.Color.parseColor(element.fillColor)) }.getOrDefault(Color(0xFFFFCA28))
                            val stroke = runCatching { Color(android.graphics.Color.parseColor(element.strokeColor)) }.getOrDefault(Color.DarkGray)
                            if (element.type == "line") {
                                Box(Modifier.fillMaxWidth().height((element.height * scale).coerceAtLeast(1f).dp).background(stroke))
                            } else {
                                Box(Modifier.fillMaxSize().background(fill, objectShape).border((element.strokeWidth * scale).coerceAtLeast(0f).dp, stroke, objectShape))
                            }
                        }
                    }
                }
            }
        }
        if (selectedElement != null) {
            Text("Object inspector", style = MaterialTheme.typography.titleMedium)
            if (selectedElement.type == "text") {
                OutlinedTextField(value = textDraft, onValueChange = { textDraft = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Selected text") })
                Button(onClick = {
                    runCatching { session.updateText(selectedElement.id, textDraft) }
                        .onSuccess { document = session.document; status = "Text updated." }
                        .onFailure { status = it.message ?: "Text update failed." }
                }) { Text("Apply text") }
            } else {
                Text("Shape: ${selectedElement.type}. Drag it on the canvas to reposition.")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(xDraft, { xDraft = it }, Modifier.weight(1f), label = { Text("X") }, singleLine = true)
                OutlinedTextField(yDraft, { yDraft = it }, Modifier.weight(1f), label = { Text("Y") }, singleLine = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(widthDraft, { widthDraft = it }, Modifier.weight(1f), label = { Text("Width") }, singleLine = true)
                OutlinedTextField(heightDraft, { heightDraft = it }, Modifier.weight(1f), label = { Text("Height") }, singleLine = true)
            }
            Button(onClick = {
                runCatching { session.updateGeometry(selectedElement.id, xDraft.toFloat(), yDraft.toFloat(), widthDraft.toFloat(), heightDraft.toFloat(), selectedElement.rotation) }
                    .onSuccess { document = session.document; status = "Object geometry updated." }
                    .onFailure { status = it.message ?: "Geometry update failed." }
            }) { Text("Apply position and size") }
            OutlinedTextField(fontSizeDraft, { fontSizeDraft = it }, Modifier.fillMaxWidth(), label = { Text("Font size (1–256)") }, singleLine = true)
            OutlinedTextField(colorDraft, { colorDraft = it }, Modifier.fillMaxWidth(), label = { Text("Text color (#RRGGBB)") }, singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    runCatching { session.updateStyle(selectedElement.id, fontSizeDraft.toFloat(), colorDraft, !selectedElement.bold, selectedElement.alignment) }
                        .onSuccess { document = session.document; status = "Bold setting toggled." }
                        .onFailure { status = it.message ?: "Style update failed." }
                }) { Text(if (selectedElement.bold) "Disable bold" else "Bold") }
                Button(onClick = {
                    val next = when (selectedElement.alignment) { "start" -> "center"; "center" -> "end"; else -> "start" }
                    runCatching { session.updateStyle(selectedElement.id, fontSizeDraft.toFloat(), colorDraft, selectedElement.bold, next) }
                        .onSuccess { document = session.document; status = "Alignment: $next" }
                        .onFailure { status = it.message ?: "Alignment update failed." }
                }) { Text("Align: ${selectedElement.alignment}") }
            }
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
            elements.put(JSONObject().put("id", element.id).put("type", element.type).put("text", element.text)
                .put("x", element.x.toDouble()).put("y", element.y.toDouble()).put("width", element.width.toDouble())
                .put("height", element.height.toDouble()).put("rotation", element.rotation.toDouble())
                .put("fontSize", element.fontSize.toDouble()).put("color", element.color).put("bold", element.bold).put("alignment", element.alignment)
                .put("fillColor", element.fillColor).put("strokeColor", element.strokeColor).put("strokeWidth", element.strokeWidth.toDouble()))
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
                text = element.optString("text").takeUnless { it == "null" },
                x = element.optDouble("x", 24.0).toFloat(), y = element.optDouble("y", 24.0).toFloat(),
                width = element.optDouble("width", 312.0).toFloat(), height = element.optDouble("height", 80.0).toFloat(),
                rotation = element.optDouble("rotation", 0.0).toFloat(), fontSize = element.optDouble("fontSize", 24.0).toFloat(),
                color = element.optString("color", "#202124"), bold = element.optBoolean("bold", false),
                alignment = element.optString("alignment", "start"),
                fillColor = element.optString("fillColor", "#FFCA28"),
                strokeColor = element.optString("strokeColor", "#202124"),
                strokeWidth = element.optDouble("strokeWidth", 2.0).toFloat()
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
