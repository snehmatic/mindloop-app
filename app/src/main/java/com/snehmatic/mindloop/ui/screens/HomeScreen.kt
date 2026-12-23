package com.snehmatic.mindloop.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.snehmatic.mindloop.core.DashboardData
import com.snehmatic.mindloop.core.MindloopBridge
import com.snehmatic.mindloop.ui.components.EmptyStateCard
import com.snehmatic.mindloop.ui.components.MindloopCard
import com.snehmatic.mindloop.ui.components.MomentumRing
import com.snehmatic.mindloop.ui.theme.Amber500
import com.snehmatic.mindloop.ui.theme.LocalMindloopExtras
import com.snehmatic.mindloop.ui.theme.Orange500
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    refreshSignal: Int,
    onNavigateToFocus: () -> Unit,
    onNavigateToIntent: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToHabits: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val extras = LocalMindloopExtras.current

    var dashboard by remember { mutableStateOf(DashboardData()) }
    var showRecalibrate by remember { mutableStateOf(false) }

    fun reload() {
        scope.launch {
            MindloopBridge.getDashboard()
                .onSuccess { dashboard = it }
                .onFailure { MindloopBridge.emitToast(it.message ?: "Failed to load dashboard", true) }
        }
    }

    LaunchedEffect(refreshSignal) { reload() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header + Points badge
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (dashboard.userName.isNotBlank()) "Hey, ${dashboard.userName}" else "Mindloop",
                        style = MaterialTheme.typography.headlineLarge,
                    )
                    Text(
                        text = "Your calm command center.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Amber500.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Amber500.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Amber500,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            "${dashboard.totalPoints} pts",
                            style = MaterialTheme.typography.labelLarge,
                            color = Amber500,
                        )
                    }
                }
            }
        }

        // Active Focus Banner
        dashboard.activeFocus?.let { focus ->
            item {
                MindloopCard(
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                    onClick = onNavigateToFocus,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = if (focus.status == "paused") Icons.Rounded.PauseCircle else Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (focus.status == "paused") "FOCUS PAUSED" else "FOCUSING NOW",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = focus.title,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                        }
                        Button(onClick = onNavigateToFocus) {
                            Text("Open")
                        }
                    }
                }
            }
        }

        // Hero Card: Side Quest or Today's Intent
        item {
            val quest = dashboard.currentQuest
            val intent = dashboard.currentIntent
            when {
                quest != null -> {
                    MindloopCard(
                        borderColor = Amber500.copy(alpha = 0.65f),
                        onClick = onNavigateToIntent,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = Amber500, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("ACTIVE SIDE QUEST", style = MaterialTheme.typography.labelSmall, color = Amber500)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(quest.title, style = MaterialTheme.typography.headlineMedium)
                        if (intent != null) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Main intent paused: ${intent.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onNavigateToIntent,
                            colors = ButtonDefaults.buttonColors(containerColor = Amber500),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Return to Quest", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                intent != null -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                        onClick = onNavigateToIntent,
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = if (extras.isDark) 0.22f else 0.14f),
                                            MaterialTheme.colorScheme.surface,
                                        )
                                    )
                                )
                                .padding(18.dp),
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.GpsFixed,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "TODAY'S INTENT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(intent.name, style = MaterialTheme.typography.headlineMedium)
                                if (intent.dueDate.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "Due ${intent.dueDate}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
                else -> {
                    EmptyStateCard(
                        icon = Icons.Rounded.GpsFixed,
                        title = "No intent set yet",
                        subtitle = "Pick one thing that matters today.",
                        actionLabel = "Set Intent",
                        onAction = onNavigateToIntent,
                    )
                }
            }
        }

        // Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MindloopCard(
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToFocus,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("FOCUS TODAY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("${dashboard.focusMinutesToday} min", style = MaterialTheme.typography.headlineMedium)
                }
                MindloopCard(
                    modifier = Modifier.weight(1f),
                    borderColor = Orange500.copy(alpha = 0.35f),
                    onClick = { showRecalibrate = true },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Orange500, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("FRESH START", style = MaterialTheme.typography.labelSmall, color = Orange500)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Recalibrate", style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        // Pending Tasks Preview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Pending Tasks", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onNavigateToTasks) { Text("View all") }
            }
            if (dashboard.pendingTasks.isEmpty()) {
                MindloopCard {
                    Text(
                        "All clear! Enjoy the breathing room.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                MindloopCard {
                    dashboard.pendingTasks.take(5).forEachIndexed { idx, task ->
                        if (idx > 0) Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    scope.launch {
                                        MindloopBridge.completeTask(task.id).onSuccess { reload() }
                                    }
                                },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = "Complete task",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                task.title,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // Daily Habits Check-In
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Daily Habits", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onNavigateToHabits) { Text("View all") }
            }
            if (dashboard.activeHabits.isEmpty()) {
                MindloopCard {
                    Text(
                        "No habits yet. Start tiny today.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    dashboard.activeHabits.take(6).forEach { habit ->
                        val done = habit.actualCount >= habit.targetCount
                        MindloopCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    MomentumRing(momentum = habit.momentum)
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = habit.title,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                                            ),
                                            color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            "${habit.actualCount} / ${habit.targetCount} · ${habit.interval}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                if (done) {
                                    OutlinedButton(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            scope.launch {
                                                MindloopBridge.unlogHabit(habit.id).onSuccess { reload() }
                                            }
                                        },
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = extras.success, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Done")
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            scope.launch {
                                                MindloopBridge.logHabit(habit.id).onSuccess { reload() }
                                            }
                                        },
                                    ) {
                                        Text("Check in")
                                    }
                                }
                            }
                            if (habit.targetCount > 1) {
                                Spacer(Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { (habit.progressPct / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRecalibrate) {
        AlertDialog(
            onDismissRequest = { showRecalibrate = false },
            title = { Text("Emergency Recalibrate") },
            text = { Text("Clear overdue task dates and preserve your habit momentum so you can start fresh without shame.") },
            confirmButton = {
                Button(
                    onClick = {
                        showRecalibrate = false
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        scope.launch {
                            MindloopBridge.recalibrate()
                                .onSuccess {
                                    MindloopBridge.emitToast("Fresh start ready.")
                                    reload()
                                }
                                .onFailure { MindloopBridge.emitToast(it.message ?: "Failed", true) }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Orange500),
                ) {
                    Text("Start Fresh")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRecalibrate = false }) { Text("Cancel") }
            },
        )
    }
}
