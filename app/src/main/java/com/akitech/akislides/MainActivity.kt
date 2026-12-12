package com.akitech.akislides

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import org.json.JSONArray
import org.json.JSONObject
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
    var title by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Your projects are stored on this device.") }
    val io = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose { io.shutdown() }
    }

    LaunchedEffect(Unit) {
        io.execute {
            val loaded = runCatching { store.listProjects() }
            // Compose state is only mutated on the UI thread.
            android.os.Handler(android.os.Looper.getMainLooper()).post {
                loaded.onSuccess { projects.clear(); projects.addAll(it) }
                    .onFailure { status = "Could not load projects: ${it.message}" }
            }
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.fillMaxSize().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("AKI SLIDES", style = MaterialTheme.typography.headlineLarge)
                Text("Beyond Presentations. Beyond Imagination.")
                Text("Create and manage presentations offline.", style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Project name") },
                    singleLine = true
                )
                Button(
                    onClick = {
                        val requestedTitle = title
                        status = "Creating project…"
                        io.execute {
                            val result = runCatching {
                                val project = store.createProject(requestedTitle)
                                val document = JSONObject()
                                    .put("schemaVersion", 1)
                                    .put("projectId", project.id)
                                    .put("title", project.title)
                                    .put("slides", JSONArray())
                                store.savePackage(project.id, document)
                                project.copy(packagePath = "projects/${project.id}.akis")
                            }
                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                result.onSuccess {
                                    projects.add(0, it)
                                    title = ""
                                    status = "Saved locally as an .akis project."
                                }.onFailure { error ->
                                    status = "Project creation failed: ${error.message}"
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Create project")
                }
                Text(status, style = MaterialTheme.typography.bodySmall)
                Text("Recent projects", style = MaterialTheme.typography.titleLarge)
                if (projects.isEmpty()) {
                    Text("No projects yet. Create your first presentation above.")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(projects, key = { it.id }) { project ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(project.title, style = MaterialTheme.typography.titleMedium)
                                        Text("Updated ${project.updatedAt}", style = MaterialTheme.typography.bodySmall)
                                        Text(if (project.packagePath != null) "On-device .akis package" else "Local project metadata")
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
