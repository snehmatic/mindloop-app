# Mindloop Android Features

<p align="center">
  <img src="img/logo-readme.svg" width="160" alt="Mindloop Logo">
</p>

Mindloop Android brings the full local-first [Mindloop](https://github.com/snehmatic/mindloop) workflow to your pocket with a native **Kotlin + Jetpack Compose** interface, **zero servers required**, and **100% offline SQLite persistence**.

## Table of Contents
- [Home Command Center](#home-command-center)
- [Focus Timer & Lock-Screen Controls](#focus-timer--lock-screen-controls)
- [Tasks, Subtasks & AI Chunker](#tasks-subtasks--ai-chunker)
- [Habits, Momentum Rings & Heatmap](#habits-momentum-rings--heatmap)
- [Intent & Side Quests](#intent--side-quests)
- [Journal & AI Drafts](#journal--ai-drafts)
- [Notes](#notes)
- [The Void](#the-void)
- [Summary & Peak Hours](#summary--peak-hours)
- [Quick Dump FAB & Share Sheet](#quick-dump-fab--share-sheet)
- [Gamification & Haptics](#gamification--haptics)
- [Settings, AI & Backup](#settings-ai--backup)

## Home Command Center
Your calm, low-friction daily overview:
- Greeting header + lifetime **Points** pill.
- Live **Active Focus** banner (tap to jump straight back to your timer).
- Hero **Today's Intent** card — automatically swaps to **Active Side Quest** when an interruption is in progress.
- **Focus Minutes Today** card + one-tap **Fresh Start** (Emergency Recalibrate).
- Interactive **Pending Tasks** check-off list and **Daily Habits** check-in cards with animated **Momentum Rings**.

## Focus Timer & Lock-Screen Controls
- Circular breathing glow + tabular-numeral countdown (`tnum`) so digits never jitter.
- **Start / Pause / Resume / Stop** with accurate wall-clock math in Go (`PausedDuration` & `LastPausedAt`).
- Native **Android Foreground Service notification** (`FocusTimerService`) keeps your active session visible on the lock screen and notification shade with one-tap **Pause / Resume / Stop** controls.
- Completed session history with duration readout and delete support.

## Tasks, Subtasks & AI Chunker
- Segmented filter chips: **To-Do**, **Done**, and **All**.
- **Natural Language Date Parsing** handled by the Go core (`go-naturaldate`), e.g. *"Review PR tomorrow"*.
- Expandable **Subtasks** with independent completion and creation right inside each card.
- **AI Chunk** magic-wand icon (`AutoFixHigh`) decomposes any pending task into 3–5 actionable micro-steps via your configured AI provider.

## Habits, Momentum Rings & Heatmap
- Create **Daily** or **Weekly** habits with configurable target counts.
- **Anti-Shame Momentum Engine**: 10% decay per missed day instead of brittle binary streaks, visualized with an animated circular **Momentum Ring**.
- One-tap **Log / Undo** with crisp haptic feedback and progress bar.
- Tap any habit card to open **Habit Detail**: current streak badge, momentum score, and a **53-week GitHub-style Activity Heatmap** rendered with native Compose `Canvas` (auto-scrolled to today).

## Intent & Side Quests
- Set a single-threaded **Today's Intent** to anchor your attention.
- Launch a **Side Quest** when interruptions hit — your main intent automatically pauses and resumes cleanly when you complete the quest.
- **Motivate Me** button fetches an inspirational quote on demand.

## Journal & AI Drafts
- Mood filter chips (`Neutral`, `Happy`, `Calm`, `Energetic`, `Sad`).
- Clean modal editor for Markdown reflections (create, edit, delete).
- **AI Auto-Generate** builds a reflective draft from your **Today**, **This Week**, or **This Year** Mindloop summary so you can review/edit before saving.

## Notes
- Fast note capture with title, comma-separated **labels**, and Markdown body.
- Instant search across titles, content, and labels.
- Rendered label chips on every card.

## The Void
- Distraction-free fullscreen **`#050505`** breathing room (bottom nav auto-hidden).
- **5m / 10m / 15m** sessions with a smooth **4-4-4 breathing circle** (*Inhale / Hold / Exhale*).
- Keeps your screen softly awake (`FLAG_KEEP_SCREEN_ON`) while inside The Void.
- Gentle haptic pulse on each breath phase transition.
- Synthesized **440 Hz singing bowl chime** via Android `AudioTrack` when your session completes (zero bundled audio bloat).

## Summary & Peak Hours
- Date range chips: **7 Days**, **30 Days**, and **1 Year**.
- KPI hero grid: Total Points, Tasks Done, Focus Time, Sessions.
- **4 native Compose `Canvas` charts**:
  1. **Focus Minutes** bar chart
  2. **Habits Completed** area/line chart
  3. **Points Earned** area/line chart
  4. **Peak Productivity Hours** (24-bucket bar chart, 12 AM – 11 PM)
- Habit consistency breakdown with progress bars.

## Quick Dump FAB & Share Sheet
- Persistent orange **`+` Quick Dump FAB** opens an instant bottom sheet from any main tab so stray thoughts never hijack your flow.
- **Android Share Sheet (`ACTION_SEND`)**: highlight text or a link in Chrome, Reddit, WhatsApp, or any app → **Share → Mindloop Quick Dump** saves straight to your local SQLite DB.
- Review and clear captured thoughts anytime under **More → Quick Dumps**.

## Gamification & Haptics
- Earn points for focus sessions, habits, intents, side quests, tasks, subtasks, and journal entries (toggleable in Settings).
- Native haptic ticks on meaningful actions.
- Custom Compose **Confetti particle burst** and full-screen **Milestone Celebration** modal driven by the Go core's `"events"` array.

## Settings, AI & Backup
- Profile name + **Gamification** toggle.
- Appearance selector: **OLED Dark**, **Light**, or **System** (persisted locally).
- **AI Configuration**: **Google Gemini**, **OpenAI**, or **Custom** (Ollama / LM Studio / OpenAI-compatible). Tokens are encrypted with a random 32-byte key wrapped by the **hardware-backed Android Keystore**.
- **JSON Backup & Restore**: Uses Android's native Storage Access Framework file picker — export/import your full DB (including `BrainDump` quick dumps!) to move data between your laptop and phone.
- **Danger Zone**: Delete all local data with confirmation.
