package com.snehmatic.mindloop.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.snehmatic.mindloop.core.MindloopBridge
import com.snehmatic.mindloop.core.TaskItem
import com.snehmatic.mindloop.ui.components.EmptyStateCard
import com.snehmatic.mindloop.ui.components.MindloopCard
import com.snehmatic.mindloop.ui.theme.LocalMindloopExtras
import kotlinx.coroutines.launch

@Composable
fun TasksScreen(refreshSignal: Int) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val extras = LocalMindloopExtras.current

    var tasks by remember { mutableStateOf<List<TaskItem>>(emptyList()) }
    var filter by remember { mutableStateOf("pending") }
    var showAddDialog by remember { mutableStateOf(false) }
    var newTaskTitle by remember { mutableStateOf("") }
    var expandedTaskIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var subtaskInputs by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var chunkingTaskId by remember { mutableStateOf<Long?>(null) }

    fun reload() {
        scope.launch {
            MindloopBridge.listTasks()
                .onSuccess { tasks = it }
                .onFailure { MindloopBridge.emitToast(it.message ?: "Failed to load tasks", true) }
        }
    }

    LaunchedEffect(refreshSignal) { reload() }

    val filtered = remember(tasks, filter) {
        when (filter) {
            "pending" -> tasks.filter { it.status != "completed" }
            "completed" -> tasks.filter { it.status == "completed" }
            else -> tasks
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Tasks", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "Break work down. Natural dates work too.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(onClick = { showAddDialog = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("pending" to "To-Do", "completed" to "Done", "all" to "All").forEach { (key, label) ->
                    FilterChip(
                        selected = filter == key,
                        onClick = { filter = key },
                        label = { Text(label) },
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Checklist,
                    title = if (filter == "pending") "No pending tasks" else "Nothing here yet",
                    subtitle = "Add a quick task and break it into bite-sized steps.",
                    actionLabel = "Add Task",
                    onAction = { showAddDialog = true },
                )
            }
        } else {
            items(filtered, key = { it.id }) { task ->
                val isDone = task.status == "completed"
                val expanded = expandedTaskIds.contains(task.id)
                MindloopCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = {
                                if (!isDone) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    scope.launch {
                                        MindloopBridge.completeTask(task.id).onSuccess { reload() }
                                    }
                                }
                            },
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = "Complete task",
                                tint = if (isDone) extras.success else MaterialTheme.colorScheme.primary,
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                            )
                            val meta = listOfNotNull(
                                task.intentName.takeIf { it.isNotBlank() },
                                task.dueDate.takeIf { it.isNotBlank() }?.let { "Due $it" },
                                if (task.subTasks.isNotEmpty()) "${task.subTasks.count { it.status == "completed" }}/${task.subTasks.size} subtasks" else null,
                            ).joinToString(" · ")
                            if (meta.isNotBlank()) {
                                Text(
                                    meta,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (!isDone) {
                            IconButton(
                                enabled = chunkingTaskId != task.id,
                                onClick = {
                                    chunkingTaskId = task.id
                                    expandedTaskIds = expandedTaskIds + task.id
                                    scope.launch {
                                        MindloopBridge.aiChunk("task", task.id)
                                            .onSuccess { created ->
                                                chunkingTaskId = null
                                                MindloopBridge.emitToast("Added ${created.size} micro-steps!")
                                                reload()
                                            }
                                            .onFailure {
                                                chunkingTaskId = null
                                                MindloopBridge.emitToast(it.message ?: "Configure AI token in Settings", true)
                                            }
                                    }
                                },
                            ) {
                                if (chunkingTaskId == task.id) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(
                                        Icons.Rounded.AutoFixHigh,
                                        contentDescription = "AI Chunk into micro-steps",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                        IconButton(onClick = {
                            expandedTaskIds = if (expanded) expandedTaskIds - task.id else expandedTaskIds + task.id
                        }) {
                            Icon(
                                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = "Subtasks",
                            )
                        }
                        IconButton(onClick = {
                            scope.launch { MindloopBridge.deleteTask(task.id).onSuccess { reload() } }
                        }) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete task",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    AnimatedVisibility(visible = expanded) {
                        Column(modifier = Modifier.padding(top = 10.dp, start = 12.dp)) {
                            task.subTasks.forEach { st ->
                                val stDone = st.status == "completed"
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (!stDone) {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                scope.launch {
                                                    MindloopBridge.completeSubTask(st.id).onSuccess { reload() }
                                                }
                                            }
                                        },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (stDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = "Complete subtask",
                                            tint = if (stDone) extras.success else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Text(
                                        st.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            textDecoration = if (stDone) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(
                                        onClick = {
                                            scope.launch { MindloopBridge.deleteSubTask(st.id).onSuccess { reload() } }
                                        },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                val input = subtaskInputs[task.id] ?: ""
                                OutlinedTextField(
                                    value = input,
                                    onValueChange = { subtaskInputs = subtaskInputs + (task.id to it) },
                                    placeholder = { Text("Add subtask...") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    onClick = {
                                        val title = input.trim()
                                        if (title.isNotEmpty()) {
                                            scope.launch {
                                                MindloopBridge.createSubTask(task.id, title).onSuccess {
                                                    subtaskInputs = subtaskInputs + (task.id to "")
                                                    reload()
                                                }
                                            }
                                        }
                                    },
                                ) {
                                    Text("Add")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New Task") },
            text = {
                OutlinedTextField(
                    value = newTaskTitle,
                    onValueChange = { newTaskTitle = it },
                    placeholder = { Text("e.g. Review PR tomorrow") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val title = newTaskTitle.trim()
                        if (title.isNotEmpty()) {
                            showAddDialog = false
                            newTaskTitle = ""
                            scope.launch {
                                MindloopBridge.createTask(title).onSuccess { reload() }
                            }
                        }
                    },
                    enabled = newTaskTitle.isNotBlank(),
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            },
        )
    }
}
