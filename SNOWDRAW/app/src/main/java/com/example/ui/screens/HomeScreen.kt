package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.StudioRoute
import com.example.data.MangaTemplates
import com.example.data.ProjectIndexEntity
import com.example.model.CanvasBgMode
import com.example.model.ProjectCategory
import com.example.viewmodel.StudioUiState
import com.example.viewmodel.StudioViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(
    ui: StudioUiState,
    projects: List<ProjectIndexEntity>,
    viewModel: StudioViewModel
) {
    var selectedFilter by remember { mutableStateOf("All") }
    var renameTarget by remember { mutableStateOf<ProjectIndexEntity?>(null) }
    var renameText by remember { mutableStateOf("") }
    var showAdultSketches by remember { mutableStateOf(false) }
    val dateFmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    val filtered = remember(projects, selectedFilter) {
        when (selectedFilter) {
            "Manga" -> projects.filter { it.category == ProjectCategory.MANGA.name }
            "Illustration" -> projects.filter { it.category == ProjectCategory.ILLUSTRATION.name }
            "Comic" -> projects.filter { it.category == ProjectCategory.COMIC.name }
            "Blank" -> projects.filter { it.category == ProjectCategory.BLANK.name }
            else -> projects
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("SNOWDRAW", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "Manga & Anime Illustration Suite",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(
                        onClick = { viewModel.navigate(StudioRoute.BRUSH_STUDIO) },
                        modifier = Modifier.testTag("home_brush_studio_btn")
                    ) {
                        Icon(Icons.Filled.Brush, contentDescription = "Brush Studio")
                    }
                    IconButton(
                        onClick = { viewModel.navigate(StudioRoute.SETTINGS) },
                        modifier = Modifier.testTag("home_settings_btn")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                }
            }

            if (ui.recoveryProjectId != null && ui.recoveryProjectName != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Restore, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("Recover unsaved session?", style = MaterialTheme.typography.labelLarge)
                            Text(
                                ui.recoveryProjectName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { viewModel.dismissRecovery() }) { Text("Dismiss") }
                        Button(onClick = { viewModel.openProject(ui.recoveryProjectId) }) { Text("Recover") }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        )
                    )
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary)
                        Text("Start Creating", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "G-Pen, multi-strand Anime Hair Pencil, 10 erasers, editable 1–6 manga panels, layers, bubbles & chapter export.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.showNewProjectDialog(true) },
                            modifier = Modifier.testTag("home_new_project_btn")
                        ) {
                            Icon(Icons.Filled.Add, null, Modifier.padding(end = 6.dp))
                            Text("New Project")
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.createProject(
                                    name = "Manga Chapter 1",
                                    category = ProjectCategory.MANGA,
                                    widthPx = 1200,
                                    heightPx = 1600,
                                    dpi = 300,
                                    bgMode = CanvasBgMode.WHITE,
                                    template = MangaTemplates.all.first { it.id == "fv1" }
                                )
                            },
                            modifier = Modifier.testTag("home_quick_5panel_btn")
                        ) {
                            Icon(Icons.Filled.GridView, null, Modifier.padding(end = 6.dp))
                            Text("5-Panel Manga")
                        }
                        OutlinedButton(onClick = { viewModel.navigate(StudioRoute.BRUSH_STUDIO) }) {
                            Icon(Icons.Filled.Brush, null, Modifier.padding(end = 6.dp))
                            Text("Brush Studio")
                        }
                        OutlinedButton(
                            onClick = { showAdultSketches = true },
                            modifier = Modifier.testTag("home_adult_lingerie_studies_btn")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, null, Modifier.padding(end = 6.dp))
                            Text("Adult Lingerie Studies")
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("All", "Manga", "Illustration", "Comic", "Blank").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Filled.Brush,
                            null,
                            modifier = Modifier.size(44.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        )
                        Text("No projects yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Tap New Project to start with a blank page or manga panel layout.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 152.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { project ->
                        ProjectCard(
                            item = project,
                            dateText = dateFmt.format(Date(project.updatedAt)),
                            onOpen = { viewModel.openProject(project.id) },
                            onRename = { renameTarget = project; renameText = project.name },
                            onDuplicate = { viewModel.duplicateProject(project.id, project.name) },
                            onDelete = { viewModel.deleteProject(project.id) }
                        )
                    }
                }
            }
        }
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Rename Project") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    label = { Text("Project Name") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.renameProject(target.id, renameText)
                    renameTarget = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancel") } }
        )
    }

    if (showAdultSketches) {
        AdultMangaSketchDialog(
            onDismiss = { showAdultSketches = false },
            onCreatePage = { title, templateId ->
                viewModel.createProject(
                    name = title,
                    category = ProjectCategory.MANGA,
                    widthPx = 1200,
                    heightPx = 1600,
                    dpi = 300,
                    bgMode = CanvasBgMode.WHITE,
                    template = MangaTemplates.all.first { it.id == templateId }
                )
                showAdultSketches = false
            }
        )
    }
}

private data class AdultSketchReference(
    val title: String,
    val description: String,
    val templateId: String,
    val panelCount: Int,
    val pose: Int
)

private val adultSketchReferences = listOf(
    AdultSketchReference("Lingerie pose", "Adult woman (18+) in tasteful, fully covered lingerie; relaxed standing pose.", "t1", 2, 0),
    AdultSketchReference("Hand on hip", "Adult woman (18+) practicing a confident fashion pose.", "th3", 3, 1),
    AdultSketchReference("Over-shoulder turn", "Adult woman (18+) studying a modest lingerie silhouette.", "th3", 3, 2),
    AdultSketchReference("Seated fashion pose", "Adult woman (18+) in non-explicit editorial styling.", "f1", 4, 3),
    AdultSketchReference("Runway stance", "Adult woman (18+) practicing balance and gesture.", "fv1", 5, 4)
)

@Composable
private fun AdultMangaSketchDialog(
    onDismiss: () -> Unit,
    onCreatePage: (String, String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adult Lingerie Figure Studies") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Original, non-explicit figure references of adult women (18+) in tasteful, fully opaque lingerie. No nudity or sexual activity. Choose a 2–5 panel practice layout.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                adultSketchReferences.forEach { reference ->
                    AdultSketchCard(reference = reference, onCreatePage = onCreatePage)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun AdultSketchCard(
    reference: AdultSketchReference,
    onCreatePage: (String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AdultPoseSketch(pose = reference.pose, modifier = Modifier.size(width = 96.dp, height = 94.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(reference.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    reference.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        OutlinedButton(
            onClick = { onCreatePage("${reference.title} - Manga Practice", reference.templateId) },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Start ${reference.panelCount}-panel page")
        }
    }
}

@Composable
private fun AdultPoseSketch(pose: Int, modifier: Modifier = Modifier) {
    val paper = MaterialTheme.colorScheme.surface
    val ink = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
    val accent = MaterialTheme.colorScheme.primary.copy(alpha = 0.60f)
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(paper)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
            .padding(4.dp)
    ) {
        val w = size.width
        val h = size.height
        fun point(x: Float, y: Float) = Offset(x * w, y * h)
        fun stroke(x1: Float, y1: Float, x2: Float, y2: Float, color: Color = ink, width: Float = 2.2f) {
            drawLine(color, point(x1, y1), point(x2, y2), strokeWidth = width)
        }
        fun adultFigure(cx: Float, isLeft: Boolean, armStyle: Int) {
            val headCenter = point(cx, 0.25f)
            drawCircle(ink, radius = w * 0.075f, center = headCenter, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.2f))
            // Hair, face and neck details
            stroke(cx - 0.065f, 0.22f, cx - 0.045f, 0.17f, accent, 2.5f)
            stroke(cx - 0.045f, 0.17f, cx + 0.035f, 0.17f, accent, 2.5f)
            stroke(cx + 0.035f, 0.17f, cx + 0.07f, 0.24f, accent, 2.5f)
            stroke(cx - 0.025f, 0.255f, cx - 0.015f, 0.255f, ink, 1.2f)
            stroke(cx + 0.015f, 0.255f, cx + 0.025f, 0.255f, ink, 1.2f)
            stroke(cx - 0.02f, 0.285f, cx + 0.02f, 0.285f, ink, 1.1f)
            stroke(cx - 0.025f, 0.33f, cx - 0.025f, 0.38f)
            stroke(cx + 0.025f, 0.33f, cx + 0.025f, 0.38f)
            // Tasteful, fully opaque lingerie on an explicitly adult figure.
            stroke(cx - 0.025f, 0.37f, cx - 0.12f, 0.41f)
            stroke(cx + 0.025f, 0.37f, cx + 0.12f, 0.41f)
            stroke(cx - 0.12f, 0.41f, cx - 0.095f, 0.56f)
            stroke(cx + 0.12f, 0.41f, cx + 0.095f, 0.56f)
            stroke(cx - 0.095f, 0.56f, cx + 0.095f, 0.56f)
            // Simple bra straps and opaque briefs; deliberately no anatomical detail.
            stroke(cx - 0.06f, 0.39f, cx - 0.035f, 0.44f, accent, 1.5f)
            stroke(cx + 0.06f, 0.39f, cx + 0.035f, 0.44f, accent, 1.5f)
            stroke(cx - 0.07f, 0.46f, cx, 0.49f, accent, 1.5f)
            stroke(cx, 0.49f, cx + 0.07f, 0.46f, accent, 1.5f)
            stroke(cx - 0.07f, 0.46f, cx - 0.07f, 0.51f, accent, 1.5f)
            stroke(cx + 0.07f, 0.46f, cx + 0.07f, 0.51f, accent, 1.5f)
            stroke(cx - 0.08f, 0.61f, cx + 0.08f, 0.61f, accent, 1.8f)
            stroke(cx - 0.08f, 0.61f, cx - 0.055f, 0.69f, accent, 1.8f)
            stroke(cx + 0.08f, 0.61f, cx + 0.055f, 0.69f, accent, 1.8f)
            stroke(cx - 0.055f, 0.69f, cx + 0.055f, 0.69f, accent, 1.8f)
            val inner = if (isLeft) cx + 0.18f else cx - 0.18f
            val outer = if (isLeft) cx - 0.20f else cx + 0.20f
            when (armStyle) {
                0 -> {
                    stroke(cx - 0.12f, 0.41f, outer, 0.48f)
                    stroke(cx + 0.12f, 0.41f, inner, 0.52f)
                }
                1 -> {
                    stroke(cx - 0.12f, 0.41f, inner, 0.52f)
                    stroke(cx + 0.12f, 0.41f, outer, 0.53f)
                }
                2 -> {
                    stroke(cx - 0.12f, 0.41f, inner, 0.53f)
                    stroke(cx + 0.12f, 0.41f, inner, 0.53f)
                }
                3 -> {
                    stroke(cx - 0.12f, 0.41f, outer, 0.51f)
                    stroke(cx + 0.12f, 0.41f, inner, 0.49f)
                }
                else -> {
                    stroke(cx - 0.12f, 0.41f, outer, 0.50f)
                    stroke(cx + 0.12f, 0.41f, inner, 0.49f)
                }
            }
            stroke(cx - 0.05f, 0.69f, cx - 0.09f, 0.85f); stroke(cx + 0.05f, 0.69f, cx + 0.09f, 0.85f)
            stroke(cx - 0.09f, 0.85f, cx - 0.13f, 0.90f); stroke(cx + 0.09f, 0.85f, cx + 0.13f, 0.90f)
        }
        adultFigure(0.31f, isLeft = true, armStyle = pose); adultFigure(0.69f, isLeft = false, armStyle = pose)
        if (pose == 2) stroke(0.49f, 0.53f, 0.51f, 0.53f, accent, 3f)
        if (pose == 4) { stroke(0.20f, 0.73f, 0.80f, 0.73f, accent, 2f); stroke(0.47f, 0.70f, 0.47f, 0.75f, ink, 1.5f); stroke(0.53f, 0.70f, 0.53f, 0.75f, ink, 1.5f) }; } }
@Composable
private fun ProjectCard(
    dateText: String,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val thumb by produceState<Bitmap?>(initialValue = null, item.thumbnailPath, item.updatedAt) {
        value = withContext(Dispatchers.IO) {
            item.thumbnailPath?.let { path ->
                runCatching {
                    if (File(path).exists()) BitmapFactory.decodeFile(path) else null
                }.getOrNull()
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
            .clickable(onClick = onOpen)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            val currentThumb = thumb
            if (currentThumb != null && !currentThumb.isRecycled) {
                Image(
                    bitmap = currentThumb.asImageBitmap(),
                    contentDescription = item.name,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(Icons.Filled.GridView, null, tint = Color(0xFFB5B9C8), modifier = Modifier.size(32.dp))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${item.widthPx}×${item.heightPx} · ${item.pageCount} pg",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(dateText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Project actions")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(text = { Text("Rename") }, leadingIcon = { Icon(Icons.Filled.Edit, null) }, onClick = { menuOpen = false; onRename() })
                    DropdownMenuItem(text = { Text("Duplicate") }, leadingIcon = { Icon(Icons.Filled.ContentCopy, null) }, onClick = { menuOpen = false; onDuplicate() })
                    DropdownMenuItem(text = { Text("Delete") }, leadingIcon = { Icon(Icons.Filled.Delete, null) }, onClick = { menuOpen = false; onDelete() })
                }
            }
        }
    }
}
