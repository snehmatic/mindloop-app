package com.snehmatic.mindloop.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.snehmatic.mindloop.core.MindloopBridge
import com.snehmatic.mindloop.core.SummaryData
import com.snehmatic.mindloop.ui.components.MindloopCard
import com.snehmatic.mindloop.ui.theme.Amber500
import com.snehmatic.mindloop.ui.theme.Emerald500
import com.snehmatic.mindloop.ui.theme.LocalMindloopExtras
import com.snehmatic.mindloop.ui.theme.Orange500
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun SummaryScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val extras = LocalMindloopExtras.current
    var rangeKey by remember { mutableStateOf("7d") }
    var summary by remember { mutableStateOf(SummaryData()) }
    val fmt = remember { DateTimeFormatter.ISO_LOCAL_DATE }

    fun load(key: String) {
        val today = LocalDate.now()
        val start = when (key) {
            "30d" -> today.minusDays(29)
            "year" -> today.minusDays(364)
            else -> today.minusDays(6)
        }
        scope.launch {
            MindloopBridge.getSummary(start.format(fmt), today.format(fmt))
                .onSuccess { summary = it }
                .onFailure { MindloopBridge.emitToast(it.message ?: "Failed to load summary", true) }
        }
    }

    LaunchedEffect(rangeKey) { load(rangeKey) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Back") }
                Column {
                    Text("Summary", style = MaterialTheme.typography.headlineMedium)
                    if (summary.dateRange.isNotBlank()) {
                        Text(summary.dateRange, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("7d" to "7 Days", "30d" to "30 Days", "year" to "1 Year").forEach { (k, label) ->
                    FilterChip(selected = rangeKey == k, onClick = { rangeKey = k }, label = { Text(label) })
                }
            }
        }

        // KPI Grid
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiCard("TOTAL POINTS", "${summary.totalPoints}", Amber500, Modifier.weight(1f))
                KpiCard("TASKS DONE", "${summary.tasksCompleted}", extras.success, Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KpiCard("FOCUS TIME", summary.focus.totalDuration, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                KpiCard("SESSIONS", "${summary.focus.totalSessions}", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            }
        }

        // Focus Chart
        item {
            MindloopCard {
                Text("Focus Minutes", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                BarSeriesChart(
                    values = summary.dailyFocus.map { it.toFloat() },
                    barColor = MaterialTheme.colorScheme.primary,
                    trackColor = extras.border,
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                )
            }
        }

        // Habits & Points Line Charts
        item {
            MindloopCard {
                Text("Habits Completed", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                LineSeriesChart(
                    values = summary.dailyHabits.map { it.toFloat() },
                    lineColor = Emerald500,
                    gridColor = extras.border,
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                )
            }
        }

        item {
            MindloopCard {
                Text("Points Earned", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                LineSeriesChart(
                    values = summary.dailyPoints.map { it.toFloat() },
                    lineColor = Amber500,
                    gridColor = extras.border,
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                )
            }
        }

        // Peak Hours 24-bar Chart
        item {
            MindloopCard {
                Text("Peak Productivity Hours", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Tasks completed by hour of day (12 AM – 11 PM).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                BarSeriesChart(
                    values = summary.peakHours.map { it.toFloat() },
                    barColor = Orange500,
                    trackColor = extras.border,
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                )
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("12 AM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("6 AM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("12 PM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("6 PM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("11 PM", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        // Habit Consistency List
        if (summary.habits.isNotEmpty()) {
            item {
                MindloopCard {
                    Text("Habit Consistency", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    summary.habits.forEachIndexed { idx, h ->
                        if (idx > 0) Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(h.habitName, style = MaterialTheme.typography.bodyLarge)
                            Text("${h.completionRate.roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (h.completionRate / 100.0).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    MindloopCard(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, color = accent)
    }
}

@Composable
private fun BarSeriesChart(
    values: List<Float>,
    barColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val count = values.size.coerceAtLeast(1)
        val maxVal = (values.maxOrNull() ?: 0f).coerceAtLeast(1f)
        val gap = (size.width / count) * 0.28f
        val barWidth = (size.width / count) - gap
        val baseline = size.height

        drawLine(trackColor, Offset(0f, baseline), Offset(size.width, baseline), strokeWidth = 2f)

        values.forEachIndexed { i, v ->
            val ratio = (v / maxVal).coerceIn(0f, 1f)
            val barH = if (v > 0f) (ratio * (size.height - 8f)).coerceAtLeast(6f) else 3f
            val x = i * (barWidth + gap) + gap / 2f
            drawRoundRect(
                color = if (v > 0f) barColor else trackColor.copy(alpha = 0.45f),
                topLeft = Offset(x, baseline - barH),
                size = Size(barWidth.coerceAtLeast(2f), barH),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            )
        }
    }
}

@Composable
private fun LineSeriesChart(
    values: List<Float>,
    lineColor: Color,
    gridColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        drawLine(gridColor, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = 2f)
        if (values.isEmpty()) return@Canvas
        val maxVal = (values.maxOrNull() ?: 0f).coerceAtLeast(1f)
        val stepX = if (values.size <= 1) 0f else size.width / (values.size - 1)
        val pts = values.mapIndexed { i, v ->
            val x = i * stepX
            val y = size.height - ((v / maxVal) * (size.height - 16f)) - 4f
            Offset(x, y)
        }

        val linePath = Path().apply {
            moveTo(pts.first().x, pts.first().y)
            pts.drop(1).forEach { lineTo(it.x, it.y) }
        }
        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(pts.last().x, size.height)
            lineTo(pts.first().x, size.height)
            close()
        }
        drawPath(fillPath, color = lineColor.copy(alpha = 0.14f))
        drawPath(
            linePath,
            color = lineColor,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        if (pts.size <= 31) {
            pts.forEach { drawCircle(color = lineColor, radius = 3.5.dp.toPx(), center = it) }
        }
    }
}
