# Go ↔ Android Bridge Contract

The Android app talks to Mindloop's Go core (`snehmatic/mindloop/mobile`) through a minimal `gomobile`-compatible API.

## Exported Go Functions

| Function | Description |
| :--- | :--- |
| `Init(dataDir string, encKey string) error` | Opens/migrates `mindloop_local.db` inside `dataDir`, sets config override & AES-GCM encryption key, initializes all domain services. |
| `Close() error` | Closes the SQLite connection cleanly. |
| `Ping() string` | Returns `{"ok":true,"data":{"initialized":bool,"version":"..."}}`. |
| `Call(action string, payloadJSON string) string` | Dispatches a named action and always returns a JSON envelope. |

## Response Envelope

```json
{
  "ok": true,
  "data": { },
  "events": ["confetti", "milestone"],
  "error": ""
}
```

- When `ok` is `false`, `error` contains a human-readable error message.
- `events` triggers UI celebrations/haptics in `MindloopBridge.kt` (`"confetti"`, `"milestone"`).

## Actions Reference

### Dashboard
| Action | Payload | Returns |
| :--- | :--- | :--- |
| `dashboard.get` | `{}` | `DashboardDTO` (user name, total points, focus minutes today, active focus, intent/quest, pending tasks, active habits) |

### Intent, Side Quests & Quotes
| Action | Payload | Returns |
| :--- | :--- | :--- |
| `intent.get` | `{}` | `{ current_intent, current_quest, tasks }` |
| `intent.set` | `{ "name": "..." }` | `IntentDTO` (supports natural language dates) |
| `intent.update` | `{ "id": 1, "name": "..." }` | `IntentDTO` |
| `intent.complete` | `{ "id": 1 }` | `IntentDTO` + celebration events |
| `intent.resume` | `{ "id": 1 }` | `IntentDTO` |
| `intent.delete` | `{ "id": 1 }` | `{ "deleted": true }` |
| `intent.history` | `{}` | `IntentDTO[]` |
| `quest.start` | `{ "title": "..." }` | `QuestDTO` (auto-pauses active intent) |
| `quest.stop` | `{ "id": 1, "note": "..." }` | `QuestDTO` (auto-resumes paused intent) + events |
| `quest.delete` | `{ "id": 1 }` | `{ "deleted": true }` |
| `quest.list` | `{}` | `QuestDTO[]` |
| `quote.get` | `{}` | `{ "q": "...", "a": "..." }` |

### Focus Sessions
| Action | Payload | Returns |
| :--- | :--- | :--- |
| `focus.getActive` | `{}` | `{ session: FocusDTO \| null, tasks: TaskDTO[] }` |
| `focus.start` | `{ "title": "..." }` | `FocusDTO` |
| `focus.pause` | `{ "id": 1 }` | `FocusDTO` |
| `focus.resume` | `{ "id": 1 }` | `FocusDTO` |
| `focus.stop` | `{ "id": 1 }` | `FocusDTO` + celebration events |
| `focus.update` | `{ "id": 1, "title": "...", "rating": 8 }` | `FocusDTO` |
| `focus.delete` | `{ "id": 1 }` | `{ "deleted": true }` |
| `focus.list` | `{}` | `FocusDTO[]` |

### Tasks & Subtasks
| Action | Payload | Returns |
| :--- | :--- | :--- |
| `task.list` | `{}` | `TaskDTO[]` |
| `task.create` | `{ "title": "...", "intent_id": null, "focus_session_id": null }` | `TaskDTO` (supports NLP dates) |
| `task.complete` | `{ "id": 1 }` | `{ "completed": true }` + celebration events |
| `task.delete` | `{ "id": 1 }` | `{ "deleted": true }` |
| `task.reorder` | `{ "ids": [3, 1, 2] }` | `{ "reordered": true }` |
| `subtask.create` | `{ "task_id": 1, "title": "..." }` | `SubTaskDTO` |
| `subtask.complete` | `{ "id": 1 }` | `{ "completed": true }` + celebration events |
| `subtask.delete` | `{ "id": 1 }` | `{ "deleted": true }` |
| `subtask.reorder` | `{ "ids": [2, 1] }` | `{ "reordered": true }` |

### Habits
| Action | Payload | Returns |
| :--- | :--- | :--- |
| `habit.list` | `{}` | `HabitCardDTO[]` |
| `habit.getDetail` | `{ "id": 1 }` | `HabitDetailDTO` (`habit`, `streak`, `heatmap`, `total_logs`) |
| `habit.create` | `{ "title": "...", "description": "", "interval": "daily", "target_count": 1, "end_date": "" }` | `HabitCardDTO` |
| `habit.update` | `{ "id": 1, ... }` | `HabitCardDTO` |
| `habit.log` | `{ "id": 1 }` | `HabitCardDTO` + celebration events (when target met) |
| `habit.unlog` | `{ "id": 1 }` | `HabitCardDTO` |
| `habit.delete` | `{ "id": 1 }` | `{ "deleted": true }` |

### Journal, Notes & Quick Dump
| Action | Payload | Returns |
| :--- | :--- | :--- |
| `journal.list` | `{}` | `JournalDTO[]` |
| `journal.get` | `{ "id": 1 }` | `JournalDTO` |
| `journal.create` | `{ "title": "...", "content": "...", "mood": "happy" }` | `{ "created": true }` + events |
| `journal.update` | `{ "id": 1, "title": "...", "content": "...", "mood": "..." }` | `JournalDTO` |
| `journal.delete` | `{ "id": 1 }` | `{ "deleted": true }` |
| `note.list` | `{}` | `NoteDTO[]` |
| `note.get` | `{ "id": 1 }` | `NoteDTO` |
| `note.create` | `{ "title": "...", "content": "...", "labels": "a,b" }` | `NoteDTO` |
| `note.update` | `{ "id": 1, "title": "...", "content": "...", "labels": "..." }` | `NoteDTO` |
| `note.delete` | `{ "id": 1 }` | `{ "deleted": true }` |
| `dump.create` | `{ "content": "..." }` | `DumpDTO` + `"confetti"` event |
| `dump.list` | `{}` | `DumpDTO[]` |
| `dump.delete` | `{ "id": 1 }` | `{ "deleted": true }` |

### Summary, AI, Settings & Backup
| Action | Payload | Returns |
| :--- | :--- | :--- |
| `summary.get` | `{ "start": "YYYY-MM-DD", "end": "YYYY-MM-DD" }` (optional, defaults to last 7d) | `SummaryDTO` |
| `ai.settings.get` | `{}` | `AISettingsDTO` (`has_token` only — token never leaked) |
| `ai.settings.save` | `{ "provider": "gemini", "model": "...", "token": "...", "base_url": "" }` | `AISettingsDTO` |
| `ai.models.list` | `{}` | `{ "models": [...] }` |
| `ai.test` | `{ "provider": "...", "model": "...", "token": "...", "base_url": "" }` | `{ "message": "Connection successful!" }` |
| `ai.chunk` | `{ "type": "task" \| "intent", "id": 1 }` | `{ "created": [...] }` |
| `ai.journal.generate` | `{ "period": "daily" \| "weekly" \| "yearly" }` | `{ "title": "...", "content": "..." }` |
| `settings.get` | `{}` | `SettingsDTO` |
| `settings.update` | `{ "name": "...", "gamification": true, "editor_wide_width": false, "points_config": { ... } }` | `SettingsDTO` |
| `recalibrate` | `{}` | `{ "recalibrated": true }` |
| `cleanslate` | `{ "type": "intent" \| "focus" \| "habits" \| "journal" \| "notes" \| "dumps" \| "all" }` | `{ "cleared": true }` |
| `backup.export` | `{ "path": "/abs/path.json" }` | `{ "path": "..." }` |
| `backup.import` | `{ "path": "/abs/path.json" }` | `{ "imported": true }` |

> Source of truth: [`snehmatic/mindloop/mobile/`](https://github.com/snehmatic/mindloop/tree/main/mobile).
