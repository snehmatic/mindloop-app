package com.snehmatic.mindloop.core

data class IntentItem(
    val id: Long,
    val name: String,
    val status: String,
    val dueDate: String = "",
    val endedAt: String = "",
    val createdAt: String = "",
)

data class QuestItem(
    val id: Long,
    val title: String,
    val status: String,
    val note: String = "",
    val endedAt: String = "",
    val createdAt: String = "",
)

data class FocusItem(
    val id: Long,
    val title: String,
    val status: String,
    val durationMin: Double,
    val pausedDurationSec: Int,
    val lastPausedAt: String = "",
    val endTime: String = "",
    val rating: Int = -1,
    val createdAt: String = "",
)

data class SubTaskItem(
    val id: Long,
    val taskId: Long,
    val title: String,
    val status: String,
    val position: Int,
)

data class TaskItem(
    val id: Long,
    val title: String,
    val status: String,
    val intentId: Long? = null,
    val intentName: String = "",
    val focusSessionId: Long? = null,
    val focusSessionTitle: String = "",
    val position: Int = 0,
    val dueDate: String = "",
    val subTasks: List<SubTaskItem> = emptyList(),
    val createdAt: String = "",
)

data class HabitItem(
    val id: Long,
    val title: String,
    val description: String = "",
    val interval: String = "daily",
    val targetCount: Int = 1,
    val actualCount: Int = 0,
    val progressPct: Int = 0,
    val momentum: Int = 0,
    val endDate: String = "",
    val isEnded: Boolean = false,
    val createdAt: String = "",
)

data class DumpItem(
    val id: Long,
    val content: String,
    val createdAt: String = "",
)

data class HabitDetailData(
    val habit: HabitItem,
    val streak: Int = 0,
    val heatmap: Map<String, Double> = emptyMap(),
    val totalLogs: Int = 0,
)

data class JournalItem(
    val id: Long,
    val title: String,
    val content: String,
    val mood: String = "neutral",
    val createdAt: String = "",
    val updatedAt: String = "",
)

data class NoteItem(
    val id: Long,
    val title: String,
    val content: String,
    val labels: String = "",
    val createdAt: String = "",
    val updatedAt: String = "",
)

data class QuoteData(
    val text: String,
    val author: String,
)

data class FocusStatsData(
    val totalSessions: Int = 0,
    val totalDuration: String = "0 mins",
    val rawDuration: Double = 0.0,
    val longestSession: String = "0 mins",
)

data class HabitStatItem(
    val habitName: String,
    val completionRate: Double,
    val logsTracked: Int,
    val logsCompleted: Int,
)

data class IntentStatItem(
    val intentName: String,
    val status: String,
)

data class SummaryData(
    val dateRange: String = "",
    val totalPoints: Int = 0,
    val focus: FocusStatsData = FocusStatsData(),
    val habits: List<HabitStatItem> = emptyList(),
    val intents: List<IntentStatItem> = emptyList(),
    val tasksCompleted: Int = 0,
    val labels: List<String> = emptyList(),
    val dailyFocus: List<Double> = emptyList(),
    val dailyHabits: List<Int> = emptyList(),
    val dailyPoints: List<Int> = emptyList(),
    val peakHours: List<Int> = List(24) { 0 },
)

data class AISettingsData(
    val provider: String = "gemini",
    val model: String = "",
    val hasToken: Boolean = false,
    val baseUrl: String = "",
)

data class GeneratedJournalData(
    val title: String,
    val content: String,
)

data class DashboardData(
    val userName: String = "",
    val totalPoints: Int = 0,
    val focusMinutesToday: Int = 0,
    val activeFocus: FocusItem? = null,
    val currentIntent: IntentItem? = null,
    val currentQuest: QuestItem? = null,
    val pendingTasks: List<TaskItem> = emptyList(),
    val activeHabits: List<HabitItem> = emptyList(),
)

data class SettingsData(
    val name: String = "",
    val mode: String = "local",
    val editorWideWidth: Boolean = false,
    val gamification: Boolean = true,
    val totalPoints: Int = 0,
)

sealed class MindloopEvent {
    data object Confetti : MindloopEvent()
    data object Milestone : MindloopEvent()
    data class Toast(val message: String, val isError: Boolean = false) : MindloopEvent()
}
