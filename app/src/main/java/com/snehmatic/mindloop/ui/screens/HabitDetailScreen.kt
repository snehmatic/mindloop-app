package com.snehmatic.mindloop.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.snehmatic.mindloop.core.HabitDetailData
import com.snehmatic.mindloop.core.MindloopBridge
import com.snehmatic.mindloop.ui.components.MindloopCard
import com.snehmatic.mindloop.ui.components.MomentumRing
import com.snehmatic.mindloop.ui.theme.Amber500
import com.snehmatic.mindloop.ui.theme.LocalMindloopExtras
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HabitDetailScreen(
    habitId: Long,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val extras = LocalMindloopExtras.current
    var detail by remember { mutableStateOf<HabitDetailData?>(null) }

    LaunchedEffect(habitId) {
        scope.launch {
            MindloopBridge.getHabitDetail(habitId)
                .onSuccess { detail = it }
                .onFailure { MindloopBridge.emitToast(it.message ?: "Failed to load habit", true) }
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
                Text(detail?.habit?.title ?: "Habit Trends", style = MaterialTheme.typography.headlineMedium)
            }
        }

        detail?.let { d ->
            item {
                MindloopCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MomentumRing(momentum = d.habit.momentum, size = 58.dp, strokeWidth = 6.dp)
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text("MOMENTUM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${d.habit.momentum}%", style = MaterialTheme.typography.headlineMedium)
                                Text(
                                    "${d.habit.interval.replaceFirstChar { it.uppercase() }} · Target ${d.habit.targetCount}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Amber500.copy(alpha = 0.14f),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Amber500)
                                Text("${d.streak}", style = MaterialTheme.typography.titleLarge, color = Amber500)
                                Text("STREAK", style = MaterialTheme.typography.labelSmall, color = Amber500)
                            }
                        }
                    }
                }
            }

            item {
                val primary = MaterialTheme.colorScheme.primary
                val emptyCell = if (extras.isDark) Color(0xFF162238) else Color(0xFFE2E8F0)
                val scrollState = rememberScrollState()
                val weeks = 53
                val formatter = remember { DateTimeFormatter.ISO_LOCAL_DATE }
                val today = remember { LocalDate.now() }
                val startDate = remember { today.minusDays((weeks * 7L) - 1L) }

                LaunchedEffect(d.heatmap) {
                    scrollState.scrollTo(scrollState.maxValue)
                }

                MindloopCard {
                    Text("Activity Heatmap", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Last 12 months · ${d.heatmap.values.count { it > 0 }} active days",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(14.dp))

                    Box(modifier = Modifier.fillMaxWidth().horizontalScroll(scrollState)) {
                        val cell = 13.dp
                        val gap = 4.dp
                        val totalW = (cell + gap) * weeks
                        val totalH = (cell + gap) * 7
                        Canvas(modifier = Modifier.width(totalW).height(totalH)) {
                            val cellPx = cell.toPx()
                            val stepPx = (cell + gap).toPx()
                            val radius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            for (w in 0 until weeks) {
                                for (row in 0 until 7) {
                                    val date = startDate.plusDays((w * 7 + row).toLong())
                                    if (date.isAfter(today)) continue
                                    val ratio = d.heatmap[date.format(formatter)] ?: 0.0
                                    val color = when {
                                        ratio <= 0.0 -> emptyCell
                                        ratio < 0.35 -> primary.copy(alpha = 0.30f)
                                        ratio < 0.70 -> primary.copy(alpha = 0.55f)
                                        ratio < 1.0 -> primary.copy(alpha = 0.80f)
                                        else -> primary
                                    }
                                    drawRoundRect(
                                        color = color,
                                        topLeft = Offset(w * stepPx, row * stepPx),
                                        size = Size(cellPx, cellPx),
                                        cornerRadius = radius,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text("Less", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        listOf(emptyCell, primary.copy(0.3f), primary.copy(0.55f), primary.copy(0.8f), primary).forEach { c ->
                            Box(modifier = Modifier.size(12.dp).background(c, RoundedCornerShape(3.dp)))
                        }
                        Text("More", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
