package com.cacaofarm.assistant.presentation.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cacaofarm.assistant.data.local.entity.FarmTaskEntity
import com.cacaofarm.assistant.presentation.CacaoAppViewModel
import com.cacaofarm.assistant.presentation.components.*
import com.cacaofarm.assistant.presentation.theme.*
import com.cacaofarm.assistant.util.*
import kotlinx.coroutines.launch

@Composable
fun CalendarScreen(vm: CacaoAppViewModel, onBack: () -> Unit, openAddOnMount: Boolean = false) {
    val tasks by vm.tasks.collectAsStateWithLifecycle()
    val farms by vm.farms.collectAsStateWithLifecycle()
    val selectedFarmId by vm.selectedFarmId.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var showAdd by remember { mutableStateOf(false) }
    var filterDone by remember { mutableStateOf("Pending") }

    LaunchedEffect(openAddOnMount) { if (openAddOnMount) showAdd = true }

    val filtered = when (filterDone) {
        "Pending" -> tasks.filter { !it.isCompleted }
        "Completed" -> tasks.filter { it.isCompleted }
        else -> tasks
    }

    Scaffold(
        topBar = { SubScreenTopBar("Farm Calendar & Tasks", onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, contentDescription = "Add farm task")
            }
        }
    ) { pad ->
        Column(modifier = Modifier.fillMaxSize().padding(pad)) {
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Pending", "Completed", "All").forEach { f ->
                    FilterChip(selected = filterDone == f, onClick = { filterDone = f }, label = { Text(f) })
                }
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (filtered.isEmpty()) {
                    item { EmptyFarmState("No Tasks Here", "Schedule pruning, harvesting, fermentation turning, pest checks, and fertilizer rounds.", "Add Activity") { showAdd = true } }
                }
                items(filtered, key = { it.id }) { t ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Checkbox(checked = t.isCompleted, onCheckedChange = { vm.toggleTask(t.id, it) })
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    t.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    textDecoration = if (t.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Text("${t.category} • Due ${formatDate(t.dueDateMillis)} • ${t.recurrence}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (t.assignedWorker.isNotBlank()) Text("Assigned: ${t.assignedWorker}", style = MaterialTheme.typography.bodySmall, color = ForestGreen)
                            }
                            StatusPill(t.priority, when (t.priority) { "High" -> ErrorRed; "Medium" -> HarvestGold; else -> SecondaryGreen })
                            IconButton(onClick = { scope.launch { vm.repository.deleteTask(t.id) } }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete task", tint = ErrorRed)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }

    if (showAdd && farms.isNotEmpty()) {
        val cats = listOf("Pruning", "Harvesting", "Fertilizer", "Pest Inspection", "Grass Cutting", "Irrigation", "Sanitation", "Soil Sampling", "Maintenance", "Fermentation", "Drying", "Payroll", "Custom")
        var title by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf(cats.first()) }
        var priority by remember { mutableStateOf("Medium") }
        var recurrence by remember { mutableStateOf("None") }
        var worker by remember { mutableStateOf("") }
        var daysAhead by remember { mutableStateOf("2") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Farm Activity") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CacaoTextField(title, { title = it }, "Activity Title *")
                    CacaoDropdownField("Category", cat, cats, { cat = it })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CacaoDropdownField("Priority", priority, listOf("Low", "Medium", "High"), { priority = it }, Modifier.weight(1f))
                        CacaoDropdownField("Repeat", recurrence, listOf("None", "Daily", "Weekly", "Monthly"), { recurrence = it }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CacaoTextField(daysAhead, { daysAhead = it }, "Due in (days)", Modifier.weight(1f))
                        CacaoTextField(worker, { worker = it }, "Worker", Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(enabled = title.isNotBlank(), onClick = {
                    val d = (daysAhead.toIntOrNull() ?: 0).coerceAtLeast(0)
                    val due = nowMillis() + d * 86_400_000L
                    scope.launch {
                        vm.repository.saveTask(FarmTaskEntity(newUuid(), selectedFarmId.ifEmpty { farms.first().id }, "", title.trim(), cat, "", worker.trim(), nowMillis(), due, priority, recurrence))
                        vm.showMessage("Farm task scheduled")
                    }
                    showAdd = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}
