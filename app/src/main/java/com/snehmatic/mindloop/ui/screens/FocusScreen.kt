package com.snehmatic.mindloop.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.snehmatic.mindloop.core.FocusItem
import com.snehmatic.mindloop.core.MindloopBridge
import com.snehmatic.mindloop.service.FocusTimerService
import com.snehmatic.mindloop.ui.components.MindloopCard
import com.snehmatic.mindloop.ui.theme.LocalMindloopExtras
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import kotlin.math.roundToInt

@Composable
fun FocusScreen(refreshSignal: Int) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val extras = LocalMindloopExtras.current

    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { FocusTimerService.sync(context) }

    fun syncNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            FocusTimerService.sync(context)
        }
    }

    var activeSession by remember { mutableStateOf<FocusItem?>(null) }
    var history by remember { mutableStateOf<List<FocusItem>>(emptyList()) }
    var titleInput by remember { mutableStateOf("") }
    var elapsedSec by remember { mutableLongStateOf(0L) }

    fun reload() {
        scope.launch {
            MindloopBridge.getActiveFocus().onSuccess { activeSession = it }
            MindloopBridge.listFocus().onSuccess { history = it }
        }
    }

    LaunchedEffect(refreshSignal) { reload() }

    LaunchedEffect(activeSession) {
        val s = activeSession ?: run {
            elapsedSec = 0L
            return@LaunchedEffect
        }
        val createdMs = runCatching { Instant.parse(s.createdAt).toEpochMilli() }.getOrElse { System.currentTimeMillis() }
        val pausedAtMs = if (s.lastPausedAt.isNotBlank()) runCatching { Instant.parse(s.lastPausedAt).toEpochMilli() }.getOrNull() else null

        while (true) {
            val nowMs = System.currentTimeMillis()
            var ms = nowMs - createdMs - (s.pausedDurationSec * 1000L)
            if (s.status == "paused" && pausedAtMs != null) {
                ms -= (nowMs - pausedAtMs)
            }
            elapsedSec = (ms / 1000L).coerceAtLeast(0L)
            if (s.status != "active") break
            delay(500L)
        }
    }

    val breathe = rememberInfiniteTransition(label = "focus_breathe")
    val glowAlpha by breathe.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(2600), RepeatMode.Reverse),
        label = "glow_alpha",
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text("Focus", style = MaterialTheme.typography.headlineLarge)
            Text(
                "One deep-work block at a time.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            val s = activeSession
            MindloopCard(
                borderColor = if (s != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else null,
            ) {
                if (s != null) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val primary = MaterialTheme.colorScheme.primary
                        Box(modifier = Modifier.size(220.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    color = primary.copy(alpha = if (s.status == "active") 0.14f * glowAlpha else 0.08f),
                                    radius = size.minDimension / 2f,
                                )
                                drawCircle(
                                    color = extras.border,
                                    radius = size.minDimension / 2f - 14.dp.toPx(),
                                    style = Stroke(width = 8.dp.toPx()),
                                )
                                val sweep = ((elapsedSec % 3600L) / 3600f) * 360f
                                drawArc(
                                    color = if (s.status == "paused") extras.warning else primary,
                                    startAngle = -90f,
                                    sweepAngle = sweep.coerceAtLeast(4f),
                                    useCenter = false,
                                    topLeft = androidx.compose.ui.geometry.Offset(14.dp.toPx(), 14.dp.toPx()),
                                    size = androidx.compose.ui.geometry.Size(
                                        size.width - 28.dp.toPx(),
                                        size.height - 28.dp.toPx(),
                                    ),
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round),
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (s.status == "paused") "PAUSED" else "FOCUSING",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (s.status == "paused") extras.warning else primary,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = formatElapsed(elapsedSec),
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Text(s.title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (s.status == "paused") {
                                Button(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        scope.launch {
                                            MindloopBridge.resumeFocus(s.id).onSuccess {
                                                syncNotification()
                                                reload()
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f).height(50.dp),
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Resume")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        scope.launch {
                                            MindloopBridge.pauseFocus(s.id).onSuccess {
                                                syncNotification()
                                                reload()
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f).height(50.dp),
                                ) {
                                    Icon(Icons.Rounded.Pause, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Pause")
                                }
                            }
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    scope.launch {
                                        MindloopBridge.stopFocus(s.id).onSuccess {
                                            FocusTimerService.stop(context)
                                            reload()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = extras.danger),
                                modifier = Modifier.weight(1f).height(50.dp),
                            ) {
                                Icon(Icons.Rounded.Stop, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Stop")
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("Ready to dive in?", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            placeholder = { Text("What are you working on?") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                val t = titleInput.trim()
                                if (t.isNotEmpty()) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    scope.launch {
                                        MindloopBridge.startFocus(t)
                                            .onSuccess {
                                                titleInput = ""
                                                syncNotification()
                                                reload()
                                            }
                                            .onFailure { MindloopBridge.emitToast(it.message ?: "Failed", true) }
                                    }
                                }
                            },
                            enabled = titleInput.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Start Focus Session", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text("Recent Sessions", style = MaterialTheme.typography.titleLarge)
        }

        val ended = history.filter { it.status == "ended" }
        if (ended.isEmpty()) {
            item {
                MindloopCard {
                    Text(
                        "No completed focus sessions yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(ended, key = { it.id }) { session ->
                MindloopCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(session.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${session.durationMin.roundToInt()} min",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(
                            onClick = {
                                scope.launch { MindloopBridge.deleteFocus(session.id).onSuccess { reload() } }
                            }
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete session",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatElapsed(totalSeconds: Long): String {
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return if (h > 0) "%02d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}
