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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snehmatic.mindloop.core.JournalItem
import com.snehmatic.mindloop.core.MindloopBridge
import com.snehmatic.mindloop.ui.components.EmptyStateCard
import com.snehmatic.mindloop.ui.components.MindloopCard
import kotlinx.coroutines.launch

private val moods = listOf(
    "neutral" to "Neutral",
    "happy" to "Happy",
    "calm" to "Calm",
    "energetic" to "Energetic",
    "sad" to "Sad",
)

@Composable
fun JournalScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    var entries by remember { mutableStateOf<List<JournalItem>>(emptyList()) }
    var moodFilter by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<JournalItem?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var showAiDialog by remember { mutableStateOf(false) }
    var generating by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var mood by remember { mutableStateOf("neutral") }

    fun reload() {
        scope.launch {
            MindloopBridge.listJournal()
                .onSuccess { entries = it }
                .onFailure { MindloopBridge.emitToast(it.message ?: "Failed to load journal", true) }
        }
    }

    LaunchedEffect(Unit) { reload() }

    val filtered = remember(entries, moodFilter) {
        if (moodFilter.isBlank()) entries else entries.filter { it.mood == moodFilter }
    }

    fun openNew(prefillTitle: String = "", prefillContent: String = "") {
        editing = null
        title = prefillTitle
        content = prefillContent
        mood = "neutral"
        showEditor = true
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Back") }
                    Text("Journal", style = MaterialTheme.typography.headlineMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { showAiDialog = true }) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Button(onClick = { openNew() }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New")
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(selected = moodFilter == "", onClick = { moodFilter = "" }, label = { Text("All") })
                }
                items(moods) { (k, label) ->
                    FilterChip(selected = moodFilter == k, onClick = { moodFilter = k }, label = { Text(label) })
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Book,
                    title = "No journal entries yet",
                    subtitle = "Close the loop on your day with a short reflection.",
                    actionLabel = "Write Entry",
                    onAction = { openNew() },
                )
            }
        } else {
            items(filtered, key = { it.id }) { entry ->
                MindloopCard(onClick = {
                    editing = entry
                    title = entry.title
                    content = entry.content
                    mood = entry.mood
                    showEditor = true
                }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${entry.mood.replaceFirstChar { it.uppercase() }} · ${entry.createdAt.take(10)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(onClick = {
                            scope.launch { MindloopBridge.deleteJournal(entry.id).onSuccess { reload() } }
                        }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        entry.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(if (editing == null) "New Journal Entry" else "Edit Entry") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(moods) { (k, label) ->
                            FilterChip(selected = mood == k, onClick = { mood = k }, label = { Text(label) })
                        }
                    }
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("Reflection (Markdown)") },
                        minLines = 5,
                        maxLines = 10,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank() && content.isNotBlank(),
                    onClick = {
                        val existing = editing
                        showEditor = false
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        scope.launch {
                            val res = if (existing == null) {
                                MindloopBridge.createJournal(title.trim(), content, mood)
                            } else {
                                MindloopBridge.updateJournal(existing.id, title.trim(), content, mood).map { }
                            }
                            res.onSuccess { reload() }
                                .onFailure { MindloopBridge.emitToast(it.message ?: "Save failed", true) }
                        }
                    },
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text("Cancel") } },
        )
    }

    if (showAiDialog) {
        AlertDialog(
            onDismissRequest = { if (!generating) showAiDialog = false },
            title = { Text("AI Auto-Generate") },
            text = {
                if (generating) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        Text("Reflecting on your activity...")
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Generate a draft from your Mindloop activity:")
                        listOf("daily" to "Today", "weekly" to "This Week", "yearly" to "This Year").forEach { (period, label) ->
                            OutlinedButton(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    generating = true
                                    scope.launch {
                                        MindloopBridge.generateAIJournal(period)
                                            .onSuccess {
                                                generating = false
                                                showAiDialog = false
                                                openNew(it.title, it.content)
                                            }
                                            .onFailure {
                                                generating = false
                                                showAiDialog = false
                                                MindloopBridge.emitToast(it.message ?: "Configure AI token in Settings", true)
                                            }
                                    }
                                },
                            ) { Text(label) }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                if (!generating) TextButton(onClick = { showAiDialog = false }) { Text("Cancel") }
            },
        )
    }
}
