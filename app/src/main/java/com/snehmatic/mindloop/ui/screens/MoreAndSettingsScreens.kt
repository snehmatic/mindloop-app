package com.snehmatic.mindloop.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.snehmatic.mindloop.BuildConfig
import com.snehmatic.mindloop.core.DashboardData
import com.snehmatic.mindloop.core.DumpItem
import com.snehmatic.mindloop.core.MindloopBridge
import com.snehmatic.mindloop.core.SettingsData
import com.snehmatic.mindloop.ui.components.EmptyStateCard
import com.snehmatic.mindloop.ui.components.MindloopCard
import com.snehmatic.mindloop.ui.theme.Amber500
import com.snehmatic.mindloop.ui.theme.LocalMindloopExtras
import com.snehmatic.mindloop.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun MoreScreen(
    onOpenIntent: () -> Unit,
    onOpenDumps: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("More", style = MaterialTheme.typography.headlineLarge)
            Text(
                "Everything Mindloop, right in your pocket.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item { MoreRow(Icons.Rounded.GpsFixed, "Intent & Side Quests", "Single-threaded focus & interruptions", onOpenIntent) }
        item { MoreRow(Icons.Rounded.Bolt, "Quick Dumps", "Review thoughts captured on the fly", onOpenDumps) }
        item { MoreRow(Icons.Rounded.Settings, "Settings & Backup", "Name, OLED theme, JSON export/import", onOpenSettings) }

        item {
            Spacer(Modifier.height(8.dp))
            Text(
                "COMING IN v0.2 – v0.3",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item { MoreRow(Icons.Rounded.Book, "Journal", "Mood + Markdown + AI drafts", onClick = null, soon = true) }
        item { MoreRow(Icons.Rounded.NoteAlt, "Notes", "Labels + live Markdown notes", onClick = null, soon = true) }
        item { MoreRow(Icons.Rounded.SelfImprovement, "The Void", "5/10/15m breathing + wakelock chime", onClick = null, soon = true) }
        item { MoreRow(Icons.Rounded.BarChart, "Summary & Peak Hours", "Native charts + habit heatmap", onClick = null, soon = true) }
        item { MoreRow(Icons.Rounded.AutoAwesome, "AI Chunker & Assistant", "Gemini, OpenAI & custom models", onClick = null, soon = true) }
    }
}

@Composable
private fun MoreRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)?,
    soon: Boolean = false,
) {
    MindloopCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (soon) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (soon) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (!soon) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun IntentScreen(refreshSignal: Int, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    var dashboard by remember { mutableStateOf(DashboardData()) }
    var intentInput by remember { mutableStateOf("") }
    var questInput by remember { mutableStateOf("") }
    var questNote by remember { mutableStateOf("") }
    var showQuestDialog by remember { mutableStateOf(false) }

    fun reload() {
        scope.launch { MindloopBridge.getDashboard().onSuccess { dashboard = it } }
    }

    LaunchedEffect(refreshSignal) { reload() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Back") }
                Text("Intent & Side Quests", style = MaterialTheme.typography.headlineMedium)
            }
        }

        item {
            val quest = dashboard.currentQuest
            val intent = dashboard.currentIntent
            when {
                quest != null -> {
                    MindloopCard(borderColor = Amber500.copy(alpha = 0.6f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = Amber500)
                            Spacer(Modifier.width(8.dp))
                            Text("ACTIVE SIDE QUEST", style = MaterialTheme.typography.labelSmall, color = Amber500)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(quest.title, style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = questNote,
                            onValueChange = { questNote = it },
                            placeholder = { Text("What did you accomplish?") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch {
                                    MindloopBridge.stopQuest(quest.id, questNote.trim()).onSuccess {
                                        questNote = ""
                                        reload()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Amber500),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Complete Quest & Resume Intent")
                        }
                    }
                }
                intent != null -> {
                    MindloopCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)) {
                        Text("TODAY'S INTENT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text(intent.name, style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch { MindloopBridge.completeIntent(intent.id).onSuccess { reload() } }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Mark Intent Complete")
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { showQuestDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Start a Side Quest")
                        }
                    }
                }
                else -> {
                    MindloopCard {
                        Text("What are we focusing on today?", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = intentInput,
                            onValueChange = { intentInput = it },
                            placeholder = { Text("e.g. Ship v0.1 by Friday") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val t = intentInput.trim()
                                if (t.isNotEmpty()) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    scope.launch {
                                        MindloopBridge.setIntent(t).onSuccess {
                                            intentInput = ""
                                            reload()
                                        }
                                    }
                                }
                            },
                            enabled = intentInput.isNotBlank(),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Set Intent")
                        }
                    }
                }
            }
        }
    }

    if (showQuestDialog) {
        AlertDialog(
            onDismissRequest = { showQuestDialog = false },
            title = { Text("Start Side Quest") },
            text = {
                OutlinedTextField(
                    value = questInput,
                    onValueChange = { questInput = it },
                    placeholder = { Text("e.g. Debugging production issue") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val t = questInput.trim()
                        if (t.isNotEmpty()) {
                            showQuestDialog = false
                            questInput = ""
                            scope.launch { MindloopBridge.startQuest(t).onSuccess { reload() } }
                        }
                    },
                    enabled = questInput.isNotBlank(),
                ) { Text("Start Quest") }
            },
            dismissButton = {
                TextButton(onClick = { showQuestDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
fun DumpsScreen(refreshSignal: Int, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var dumps by remember { mutableStateOf<List<DumpItem>>(emptyList()) }

    fun reload() {
        scope.launch { MindloopBridge.listDumps().onSuccess { dumps = it } }
    }

    LaunchedEffect(refreshSignal) { reload() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Back") }
                Text("Quick Dumps", style = MaterialTheme.typography.headlineMedium)
            }
        }
        if (dumps.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Bolt,
                    title = "Mind is clear",
                    subtitle = "Tap the + button anytime to dump a stray thought.",
                )
            }
        } else {
            items(dumps, key = { it.id }) { dump ->
                MindloopCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(dump.content, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            scope.launch { MindloopBridge.deleteDump(dump.id).onSuccess { reload() } }
                        }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete dump")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    onBack: () -> Unit,
    onDataChanged: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extras = LocalMindloopExtras.current

    var settings by remember { mutableStateOf(SettingsData()) }
    var nameInput by remember { mutableStateOf("") }
    var gamification by remember { mutableStateOf(true) }
    var showCleanConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        MindloopBridge.getSettings().onSuccess {
            settings = it
            nameInput = it.name
            gamification = it.gamification
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val tmp = File(context.cacheDir, "mindloop-export.json")
            MindloopBridge.backupExport(tmp.absolutePath).onSuccess {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        tmp.inputStream().use { input -> input.copyTo(out) }
                    }
                }
                MindloopBridge.emitToast("Backup exported!")
            }.onFailure { MindloopBridge.emitToast(it.message ?: "Export failed", true) }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val tmp = File(context.cacheDir, "mindloop-import.json")
            withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    tmp.outputStream().use { out -> input.copyTo(out) }
                }
            }
            MindloopBridge.backupImport(tmp.absolutePath).onSuccess {
                MindloopBridge.emitToast("Backup restored!")
                onDataChanged()
            }.onFailure { MindloopBridge.emitToast(it.message ?: "Restore failed", true) }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Back") }
                Text("Settings", style = MaterialTheme.typography.headlineMedium)
            }
        }

        item {
            MindloopCard {
                Text("Profile", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Your name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Gamification", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Points, confetti & milestones",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = gamification, onCheckedChange = { gamification = it })
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        scope.launch {
                            MindloopBridge.updateSettings(nameInput.trim(), gamification)
                                .onSuccess {
                                    settings = it
                                    MindloopBridge.emitToast("Settings saved.")
                                    onDataChanged()
                                }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Save Preferences")
                }
            }
        }

        item {
            MindloopCard {
                Text("Appearance", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        ThemeMode.DARK to "OLED Dark",
                        ThemeMode.LIGHT to "Light",
                        ThemeMode.SYSTEM to "System",
                    ).forEach { (mode, label) ->
                        FilterChip(
                            selected = themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            label = { Text(label) },
                        )
                    }
                }
            }
        }

        item {
            MindloopCard {
                Text("Data & Backup", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Stored locally on your phone (SQLite). Export JSON anytime to sync with your laptop.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { exportLauncher.launch("mindloop-backup.json") },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export")
                    }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Restore")
                    }
                }
            }
        }

        item {
            MindloopCard(borderColor = extras.danger.copy(alpha = 0.4f)) {
                Text("Danger Zone", style = MaterialTheme.typography.titleMedium, color = extras.danger)
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showCleanConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = extras.danger),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Delete All Data")
                }
            }
        }

        item {
            Text(
                "Mindloop Android v${BuildConfig.VERSION_NAME} · Embedded Go Core",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }

    if (showCleanConfirm) {
        AlertDialog(
            onDismissRequest = { showCleanConfirm = false },
            title = { Text("Delete Everything?") },
            text = { Text("This permanently clears all local intents, focus sessions, habits, tasks, notes, journals, dumps, and points.") },
            confirmButton = {
                Button(
                    onClick = {
                        showCleanConfirm = false
                        scope.launch {
                            MindloopBridge.cleanSlate("all").onSuccess {
                                MindloopBridge.emitToast("All data cleared.")
                                onDataChanged()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = extras.danger),
                ) { Text("Delete Everything") }
            },
            dismissButton = {
                TextButton(onClick = { showCleanConfirm = false }) { Text("Cancel") }
            },
        )
    }
}
