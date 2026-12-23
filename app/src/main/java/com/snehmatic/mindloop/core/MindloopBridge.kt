package com.snehmatic.mindloop.core

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.withContext
import mobile.Mobile
import org.json.JSONArray
import org.json.JSONObject

/**
 * Thin Kotlin wrapper over the gomobile-compiled Mindloop Go core.
 * All DB access runs on Dispatchers.IO so UI stays locked at 60/120fps.
 */
object MindloopBridge {

    private val _events = MutableSharedFlow<MindloopEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<MindloopEvent> = _events.asSharedFlow()

    fun emitToast(message: String, isError: Boolean = false) {
        _events.tryEmit(MindloopEvent.Toast(message, isError))
    }

    private suspend fun callRaw(action: String, payload: JSONObject = JSONObject()): Result<JSONObject> =
        withContext(Dispatchers.IO) {
            runCatching {
                val raw = Mobile.call(action, payload.toString())
                val env = JSONObject(raw)
                if (!env.optBoolean("ok", false)) {
                    throw IllegalStateException(env.optString("error", "Unknown Mindloop error"))
                }
                val evArr = env.optJSONArray("events")
                if (evArr != null) {
                    for (i in 0 until evArr.length()) {
                        when (evArr.optString(i)) {
                            "confetti" -> _events.tryEmit(MindloopEvent.Confetti)
                            "milestone" -> _events.tryEmit(MindloopEvent.Milestone)
                        }
                    }
                }
                env
            }
        }

    suspend fun getDashboard(): Result<DashboardData> = callRaw("dashboard.get").map { env ->
        val d = env.optJSONObject("data") ?: JSONObject()
        DashboardData(
            userName = d.optString("user_name"),
            totalPoints = d.optInt("total_points"),
            focusMinutesToday = d.optInt("focus_minutes_today"),
            activeFocus = d.optJSONObject("active_focus")?.toFocusItem(),
            currentIntent = d.optJSONObject("current_intent")?.toIntentItem(),
            currentQuest = d.optJSONObject("current_quest")?.toQuestItem(),
            pendingTasks = d.optJSONArray("pending_tasks").toTaskList(),
            activeHabits = d.optJSONArray("active_habits").toHabitList(),
        )
    }

    // --- Intents & Side Quests ---
    suspend fun setIntent(name: String): Result<IntentItem> =
        callRaw("intent.set", JSONObject().put("name", name)).map {
            it.getJSONObject("data").toIntentItem()
        }

    suspend fun completeIntent(id: Long): Result<Unit> =
        callRaw("intent.complete", JSONObject().put("id", id)).map { }

    suspend fun startQuest(title: String): Result<QuestItem> =
        callRaw("quest.start", JSONObject().put("title", title)).map {
            it.getJSONObject("data").toQuestItem()
        }

    suspend fun stopQuest(id: Long, note: String): Result<Unit> =
        callRaw("quest.stop", JSONObject().put("id", id).put("note", note)).map { }

    suspend fun listIntents(): Result<List<IntentItem>> =
        callRaw("intent.history").map { env ->
            val arr = env.optJSONArray("data") ?: JSONArray()
            buildList {
                for (i in 0 until arr.length()) add(arr.getJSONObject(i).toIntentItem())
            }
        }

    // --- Focus ---
    suspend fun getActiveFocus(): Result<FocusItem?> =
        callRaw("focus.getActive").map { env ->
            val d = env.optJSONObject("data")
            if (d == null || d.isNull("session")) null else d.getJSONObject("session").toFocusItem()
        }

    suspend fun startFocus(title: String): Result<FocusItem> =
        callRaw("focus.start", JSONObject().put("title", title)).map {
            it.getJSONObject("data").toFocusItem()
        }

    suspend fun pauseFocus(id: Long): Result<FocusItem> =
        callRaw("focus.pause", JSONObject().put("id", id)).map {
            it.getJSONObject("data").toFocusItem()
        }

    suspend fun resumeFocus(id: Long): Result<FocusItem> =
        callRaw("focus.resume", JSONObject().put("id", id)).map {
            it.getJSONObject("data").toFocusItem()
        }

    suspend fun stopFocus(id: Long): Result<FocusItem> =
        callRaw("focus.stop", JSONObject().put("id", id)).map {
            it.getJSONObject("data").toFocusItem()
        }

    suspend fun listFocus(): Result<List<FocusItem>> =
        callRaw("focus.list").map { env ->
            val arr = env.optJSONArray("data") ?: JSONArray()
            buildList {
                for (i in 0 until arr.length()) add(arr.getJSONObject(i).toFocusItem())
            }
        }

    suspend fun deleteFocus(id: Long): Result<Unit> =
        callRaw("focus.delete", JSONObject().put("id", id)).map { }

    // --- Tasks & Subtasks ---
    suspend fun listTasks(): Result<List<TaskItem>> =
        callRaw("task.list").map { it.optJSONArray("data").toTaskList() }

    suspend fun createTask(title: String, intentId: Long? = null): Result<TaskItem> =
        callRaw(
            "task.create",
            JSONObject().put("title", title).apply {
                if (intentId != null) put("intent_id", intentId)
            }
        ).map { it.getJSONObject("data").toTaskItem() }

    suspend fun completeTask(id: Long): Result<Unit> =
        callRaw("task.complete", JSONObject().put("id", id)).map { }

    suspend fun deleteTask(id: Long): Result<Unit> =
        callRaw("task.delete", JSONObject().put("id", id)).map { }

    suspend fun createSubTask(taskId: Long, title: String): Result<SubTaskItem> =
        callRaw("subtask.create", JSONObject().put("task_id", taskId).put("title", title)).map {
            it.getJSONObject("data").toSubTaskItem()
        }

    suspend fun completeSubTask(id: Long): Result<Unit> =
        callRaw("subtask.complete", JSONObject().put("id", id)).map { }

    suspend fun deleteSubTask(id: Long): Result<Unit> =
        callRaw("subtask.delete", JSONObject().put("id", id)).map { }

    // --- Habits ---
    suspend fun listHabits(): Result<List<HabitItem>> =
        callRaw("habit.list").map { it.optJSONArray("data").toHabitList() }

    suspend fun createHabit(title: String, interval: String, targetCount: Int): Result<HabitItem> =
        callRaw(
            "habit.create",
            JSONObject()
                .put("title", title)
                .put("interval", interval)
                .put("target_count", targetCount)
        ).map { it.getJSONObject("data").toHabitItem() }

    suspend fun logHabit(id: Long): Result<HabitItem> =
        callRaw("habit.log", JSONObject().put("id", id)).map {
            it.getJSONObject("data").toHabitItem()
        }

    suspend fun unlogHabit(id: Long): Result<HabitItem> =
        callRaw("habit.unlog", JSONObject().put("id", id)).map {
            it.getJSONObject("data").toHabitItem()
        }

    suspend fun deleteHabit(id: Long): Result<Unit> =
        callRaw("habit.delete", JSONObject().put("id", id)).map { }

    // --- Quick Dump ---
    suspend fun createDump(content: String): Result<DumpItem> =
        callRaw("dump.create", JSONObject().put("content", content)).map {
            it.getJSONObject("data").toDumpItem()
        }

    suspend fun listDumps(): Result<List<DumpItem>> =
        callRaw("dump.list").map { env ->
            val arr = env.optJSONArray("data") ?: JSONArray()
            buildList {
                for (i in 0 until arr.length()) add(arr.getJSONObject(i).toDumpItem())
            }
        }

    suspend fun deleteDump(id: Long): Result<Unit> =
        callRaw("dump.delete", JSONObject().put("id", id)).map { }

    // --- Settings & Maintenance ---
    suspend fun getSettings(): Result<SettingsData> =
        callRaw("settings.get").map { env ->
            val d = env.optJSONObject("data") ?: JSONObject()
            SettingsData(
                name = d.optString("name"),
                mode = d.optString("mode", "local"),
                editorWideWidth = d.optBoolean("editor_wide_width"),
                gamification = d.optBoolean("gamification", true),
                totalPoints = d.optInt("total_points"),
            )
        }

    suspend fun updateSettings(name: String, gamification: Boolean): Result<SettingsData> =
        callRaw(
            "settings.update",
            JSONObject().put("name", name).put("gamification", gamification)
        ).map { env ->
            val d = env.optJSONObject("data") ?: JSONObject()
            SettingsData(
                name = d.optString("name"),
                mode = d.optString("mode", "local"),
                editorWideWidth = d.optBoolean("editor_wide_width"),
                gamification = d.optBoolean("gamification", true),
                totalPoints = d.optInt("total_points"),
            )
        }

    suspend fun recalibrate(): Result<Unit> = callRaw("recalibrate").map { }

    suspend fun cleanSlate(type: String): Result<Unit> =
        callRaw("cleanslate", JSONObject().put("type", type)).map { }

    suspend fun backupExport(path: String): Result<String> =
        callRaw("backup.export", JSONObject().put("path", path)).map {
            it.getJSONObject("data").optString("path", path)
        }

    suspend fun backupImport(path: String): Result<Unit> =
        callRaw("backup.import", JSONObject().put("path", path)).map { }

    // --- JSON Parsers ---
    private fun JSONObject.toIntentItem() = IntentItem(
        id = optLong("id"),
        name = optString("name"),
        status = optString("status"),
        dueDate = optString("due_date"),
        endedAt = optString("ended_at"),
        createdAt = optString("created_at"),
    )

    private fun JSONObject.toQuestItem() = QuestItem(
        id = optLong("id"),
        title = optString("title"),
        status = optString("status"),
        note = optString("note"),
        endedAt = optString("ended_at"),
        createdAt = optString("created_at"),
    )

    private fun JSONObject.toFocusItem() = FocusItem(
        id = optLong("id"),
        title = optString("title"),
        status = optString("status"),
        durationMin = optDouble("duration_min", 0.0),
        pausedDurationSec = optInt("paused_duration_sec"),
        lastPausedAt = optString("last_paused_at"),
        endTime = optString("end_time"),
        rating = optInt("rating", -1),
        createdAt = optString("created_at"),
    )

    private fun JSONObject.toSubTaskItem() = SubTaskItem(
        id = optLong("id"),
        taskId = optLong("task_id"),
        title = optString("title"),
        status = optString("status"),
        position = optInt("position"),
    )

    private fun JSONObject.toTaskItem(): TaskItem {
        val subsArr = optJSONArray("sub_tasks") ?: JSONArray()
        val subs = buildList {
            for (i in 0 until subsArr.length()) add(subsArr.getJSONObject(i).toSubTaskItem())
        }
        return TaskItem(
            id = optLong("id"),
            title = optString("title"),
            status = optString("status"),
            intentId = if (isNull("intent_id") || !has("intent_id")) null else optLong("intent_id"),
            intentName = optString("intent_name"),
            focusSessionId = if (isNull("focus_session_id") || !has("focus_session_id")) null else optLong("focus_session_id"),
            focusSessionTitle = optString("focus_session_title"),
            position = optInt("position"),
            dueDate = optString("due_date"),
            subTasks = subs,
            createdAt = optString("created_at"),
        )
    }

    private fun JSONArray?.toTaskList(): List<TaskItem> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) add(getJSONObject(i).toTaskItem())
        }
    }

    private fun JSONObject.toHabitItem() = HabitItem(
        id = optLong("id"),
        title = optString("title"),
        description = optString("description"),
        interval = optString("interval", "daily"),
        targetCount = optInt("target_count", 1),
        actualCount = optInt("actual_count", 0),
        progressPct = optInt("progress_pct", 0),
        momentum = optInt("momentum", 0),
        endDate = optString("end_date"),
        isEnded = optBoolean("is_ended", false),
        createdAt = optString("created_at"),
    )

    private fun JSONArray?.toHabitList(): List<HabitItem> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) add(getJSONObject(i).toHabitItem())
        }
    }

    private fun JSONObject.toDumpItem() = DumpItem(
        id = optLong("id"),
        content = optString("content"),
        createdAt = optString("created_at"),
    )
}
