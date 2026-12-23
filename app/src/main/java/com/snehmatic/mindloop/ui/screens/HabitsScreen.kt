package com.snehmatic.mindloop.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.snehmatic.mindloop.core.HabitItem
import com.snehmatic.mindloop.core.MindloopBridge
import com.snehmatic.mindloop.ui.components.EmptyStateCard
import com.snehmatic.mindloop.ui.components.MindloopCard
import com.snehmatic.mindloop.ui.components.MomentumRing
import com.snehmatic.mindloop.ui.theme.LocalMindloopExtras
import kotlinx.coroutines.launch

@Composable
fun HabitsScreen(
    refreshSignal: Int,
    onOpenHabit: (Long) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val extras = LocalMindloopExtras.current

    var habits by remember { mutableStateOf<List<HabitItem>>(emptyList()) }
    var showCreate by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var interval by remember { mutableStateOf("daily") }
    var target by remember { mutableIntStateOf(1) }

    fun reload() {
        scope.launch {
            MindloopBridge.listHabits()
                .onSuccess { habits = it }
                .onFailure { MindloopBridge.emitToast(it.message ?: "Failed to load habits", true) }
        }
    }

    LaunchedEffect(refreshSignal) { reload() }

    val active = habits.filter { !it.isEnded }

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
                    Text("Habits", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "Anti-shame momentum. Consistency over streaks.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(onClick = { showCreate = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New")
                }
            }
        }

        if (active.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Repeat,
                    title = "No habits yet",
                    subtitle = "Start small. One tiny win a day builds real momentum.",
                    actionLabel = "Create Habit",
                    onAction = { showCreate = true },
                )
            }
        } else {
            items(active, key = { it.id }) { habit ->
                val done = habit.actualCount >= habit.targetCount
                MindloopCard(onClick = { onOpenHabit(habit.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            MomentumRing(momentum = habit.momentum, size = 42.dp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(habit.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${habit.actualCount}/${habit.targetCount} · ${habit.interval.replaceFirstChar { it.uppercase() }}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (done) {
                            OutlinedButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    scope.launch { MindloopBridge.unlogHabit(habit.id).onSuccess { reload() } }
                                },
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = extras.success, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Undo")
                            }
                        } else {
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    scope.launch { MindloopBridge.logHabit(habit.id).onSuccess { reload() } }
                                },
                            ) {
                                Text("Log")
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LinearProgressIndicator(
                            progress = { (habit.progressPct / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp)),
                        )
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                scope.launch { MindloopBridge.deleteHabit(habit.id).onSuccess { reload() } }
                            },
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete habit",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Create Habit") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = { Text("e.g. Read 10 pages") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("daily" to "Daily", "weekly" to "Weekly").forEach { (key, label) ->
                            FilterChip(
                                selected = interval == key,
                                onClick = { interval = key },
                                label = { Text(label) },
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("Target:", style = MaterialTheme.typography.bodyLarge)
                        OutlinedButton(onClick = { if (target > 1) target-- }) { Text("−") }
                        Text("$target", style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(onClick = { target++ }) { Text("+") }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = title.trim()
                        if (trimmed.isNotEmpty()) {
                            showCreate = false
                            val createInterval = interval
                            val createTarget = target
                            title = ""
                            target = 1
                            scope.launch {
                                MindloopBridge.createHabit(trimmed, createInterval, createTarget)
                                    .onSuccess { reload() }
                            }
                        }
                    },
                    enabled = title.isNotBlank(),
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreate = false }) { Text("Cancel") }
            },
        )
    }
}
