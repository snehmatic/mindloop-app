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
