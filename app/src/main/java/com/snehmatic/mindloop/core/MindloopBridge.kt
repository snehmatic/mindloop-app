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

    suspend fun getHabitDetail(id: Long): Result<HabitDetailData> =
        callRaw("habit.getDetail", JSONObject().put("id", id)).map { env ->
            val d = env.getJSONObject("data")
            val hmObj = d.optJSONObject("heatmap") ?: JSONObject()
            val hm = buildMap<String, Double> {
                val keys = hmObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    put(k, hmObj.optDouble(k, 0.0))
                }
            }
            HabitDetailData(
                habit = d.getJSONObject("habit").toHabitItem(),
                streak = d.optInt("streak", 0),
                heatmap = hm,
                totalLogs = d.optInt("total_logs", 0),
            )
        }

    // --- Quote ---
    suspend fun fetchQuote(): Result<QuoteData> =
        callRaw("quote.get").map { env ->
            val d = env.getJSONObject("data")
            QuoteData(text = d.optString("q"), author = d.optString("a"))
        }

    // --- Journal ---
    suspend fun listJournal(): Result<List<JournalItem>> =
        callRaw("journal.list").map { env ->
            val arr = env.optJSONArray("data") ?: JSONArray()
            buildList { for (i in 0 until arr.length()) add(arr.getJSONObject(i).toJournalItem()) }
        }

    suspend fun createJournal(title: String, content: String, mood: String): Result<Unit> =
        callRaw(
            "journal.create",
            JSONObject().put("title", title).put("content", content).put("mood", mood)
        ).map { }

    suspend fun updateJournal(id: Long, title: String, content: String, mood: String): Result<JournalItem> =
        callRaw(
            "journal.update",
            JSONObject().put("id", id).put("title", title).put("content", content).put("mood", mood)
        ).map { it.getJSONObject("data").toJournalItem() }

    suspend fun deleteJournal(id: Long): Result<Unit> =
        callRaw("journal.delete", JSONObject().put("id", id)).map { }

    // --- Notes ---
    suspend fun listNotes(): Result<List<NoteItem>> =
        callRaw("note.list").map { env ->
            val arr = env.optJSONArray("data") ?: JSONArray()
            buildList { for (i in 0 until arr.length()) add(arr.getJSONObject(i).toNoteItem()) }
        }

    suspend fun createNote(title: String, content: String, labels: String): Result<NoteItem> =
        callRaw(
            "note.create",
            JSONObject().put("title", title).put("content", content).put("labels", labels)
        ).map { it.getJSONObject("data").toNoteItem() }

    suspend fun updateNote(id: Long, title: String, content: String, labels: String): Result<NoteItem> =
        callRaw(
            "note.update",
            JSONObject().put("id", id).put("title", title).put("content", content).put("labels", labels)
        ).map { it.getJSONObject("data").toNoteItem() }

    suspend fun deleteNote(id: Long): Result<Unit> =
        callRaw("note.delete", JSONObject().put("id", id)).map { }

    // --- Summary ---
    suspend fun getSummary(start: String = "", end: String = ""): Result<SummaryData> =
        callRaw(
            "summary.get",
            JSONObject().apply {
                if (start.isNotBlank() && end.isNotBlank()) {
                    put("start", start)
                    put("end", end)
                }
            }
        ).map { env ->
            val d = env.optJSONObject("data") ?: JSONObject()
            val fObj = d.optJSONObject("focus") ?: JSONObject()
            val hArr = d.optJSONArray("habits") ?: JSONArray()
            val iArr = d.optJSONArray("intents") ?: JSONArray()
            val labelsArr = d.optJSONArray("labels") ?: JSONArray()
            val dfArr = d.optJSONArray("daily_focus") ?: JSONArray()
            val dhArr = d.optJSONArray("daily_habits") ?: JSONArray()
            val dpArr = d.optJSONArray("daily_points") ?: JSONArray()
            val phArr = d.optJSONArray("peak_hours") ?: JSONArray()

            SummaryData(
                dateRange = d.optString("date_range"),
                totalPoints = d.optInt("total_points"),
                focus = FocusStatsData(
                    totalSessions = fObj.optInt("TotalSessions"),
                    totalDuration = fObj.optString("TotalDuration", "0 mins"),
                    rawDuration = fObj.optDouble("RawDuration", 0.0),
                    longestSession = fObj.optString("LongestSession", "0 mins"),
                ),
                habits = buildList {
                    for (i in 0 until hArr.length()) {
                        val o = hArr.getJSONObject(i)
                        add(
                            HabitStatItem(
                                habitName = o.optString("HabitName"),
                                completionRate = o.optDouble("CompletionRate", 0.0),
                                logsTracked = o.optInt("LogsTracked"),
                                logsCompleted = o.optInt("LogsCompleted"),
                            )
                        )
                    }
                },
                intents = buildList {
                    for (i in 0 until iArr.length()) {
                        val o = iArr.getJSONObject(i)
                        add(IntentStatItem(o.optString("IntentName"), o.optString("Status")))
                    }
                },
                tasksCompleted = d.optInt("tasks_completed"),
                labels = buildList { for (i in 0 until labelsArr.length()) add(labelsArr.optString(i)) },
                dailyFocus = buildList { for (i in 0 until dfArr.length()) add(dfArr.optDouble(i, 0.0)) },
                dailyHabits = buildList { for (i in 0 until dhArr.length()) add(dhArr.optInt(i, 0)) },
                dailyPoints = buildList { for (i in 0 until dpArr.length()) add(dpArr.optInt(i, 0)) },
                peakHours = buildList {
                    for (i in 0 until 24) add(if (i < phArr.length()) phArr.optInt(i, 0) else 0)
                },
            )
        }

    // --- AI ---
    suspend fun getAISettings(): Result<AISettingsData> =
        callRaw("ai.settings.get").map { env ->
            val d = env.optJSONObject("data") ?: JSONObject()
            AISettingsData(
                provider = d.optString("provider", "gemini"),
                model = d.optString("model"),
                hasToken = d.optBoolean("has_token"),
                baseUrl = d.optString("base_url"),
            )
        }

    suspend fun saveAISettings(provider: String, model: String, token: String, baseUrl: String): Result<AISettingsData> =
        callRaw(
            "ai.settings.save",
            JSONObject()
                .put("provider", provider)
                .put("model", model)
                .put("token", token)
                .put("base_url", baseUrl)
        ).map { env ->
            val d = env.optJSONObject("data") ?: JSONObject()
            AISettingsData(
                provider = d.optString("provider", provider),
                model = d.optString("model", model),
                hasToken = d.optBoolean("has_token"),
                baseUrl = d.optString("base_url", baseUrl),
            )
        }

    suspend fun listAIModels(): Result<List<String>> =
        callRaw("ai.models.list").map { env ->
            val arr = env.optJSONObject("data")?.optJSONArray("models") ?: JSONArray()
            buildList { for (i in 0 until arr.length()) add(arr.optString(i)) }
        }

    suspend fun testAIConnection(provider: String, model: String, token: String, baseUrl: String): Result<String> =
        callRaw(
            "ai.test",
            JSONObject()
                .put("provider", provider)
                .put("model", model)
                .put("token", token)
                .put("base_url", baseUrl)
        ).map { env -> env.optJSONObject("data")?.optString("message") ?: "Connected!" }

    suspend fun aiChunk(type: String, id: Long): Result<List<String>> =
        callRaw("ai.chunk", JSONObject().put("type", type).put("id", id)).map { env ->
            val arr = env.optJSONObject("data")?.optJSONArray("created") ?: JSONArray()
            buildList { for (i in 0 until arr.length()) add(arr.optString(i)) }
        }

    suspend fun generateAIJournal(period: String): Result<GeneratedJournalData> =
        callRaw("ai.journal.generate", JSONObject().put("period", period)).map { env ->
            val d = env.getJSONObject("data")
            GeneratedJournalData(d.optString("title"), d.optString("content"))
        }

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

    private fun JSONObject.toJournalItem() = JournalItem(
        id = optLong("id"),
        title = optString("title"),
        content = optString("content"),
        mood = optString("mood", "neutral"),
        createdAt = optString("created_at"),
        updatedAt = optString("updated_at"),
    )

    private fun JSONObject.toNoteItem() = NoteItem(
        id = optLong("id"),
        title = optString("title"),
        content = optString("content"),
        labels = optString("labels"),
        createdAt = optString("created_at"),
        updatedAt = optString("updated_at"),
    )
}
