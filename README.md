# Mindloop Android (`mindloop-app`)

Native Android companion for [Mindloop](https://github.com/snehmatic/mindloop) built with **Kotlin + Jetpack Compose** and powered directly by Mindloop's **embedded Go core** (`gomobile` + pure-Go SQLite).

- **100% offline-first & local:** Your data lives in an on-device SQLite database inside Android app storage.
- **\$0 forever:** Built and signed automatically on GitHub Actions (`ubuntu-latest`), distributed via GitHub Releases.
- **No Android Studio required.**

## Install & Auto-Update (Recommended: Obtainium)
1. Install [Obtainium](https://github.com/ImranR98/Obtainium/releases) on your Android phone.
2. Tap **Add App** and paste `https://github.com/snehmatic/mindloop-app`.
3. Obtainium automatically downloads new APK releases whenever a `v*` tag is pushed!

## Current Features (v0.2.0 — Full Core Parity)
- **Home Command Center:** Greeting, lifetime points pill, active focus banner, active intent/side quest hero card, focus time today, pending task check-offs, daily habit check-ins with animated **Momentum Rings**, and **Fresh Start** recalibration.
- **Focus Timer + Lock-Screen Notification:** Circular breathing ring, tabular-numeral timer with Pause / Resume / Stop, session history, and a native **Foreground Service notification** with one-tap controls.
- **Tasks & Subtasks + AI Chunker:** Segmented filters (`To-Do` / `Done` / `All`), natural language dates (via Go core), expandable subtasks, haptic check-offs, and **AI Chunk** magic-wand decomposition.
- **Habits + 365-Day Activity Heatmap:** Daily/weekly habits, animated Momentum Rings, progress bars, check-in / undo, streak badge, and GitHub-style scrollable native `Canvas` heatmap.
- **Intent & Side Quests:** Single-threaded intent that pauses cleanly during side quests, plus **Motivate Me** quote fetch.
- **Journal & Notes:** Mood filters, Markdown capture, label search, and **AI Auto-Generate** journal drafts.
- **The Void:** Fullscreen OLED `#050505` 5/10/15m 4-4-4 breathing circle, `FLAG_KEEP_SCREEN_ON`, breath-phase haptics, and synthesized 440Hz singing bowl chime.
- **Summary & Peak Hours:** `7D` / `30D` / `1Y` range chips, KPI grid, habit consistency bars, and **4 native Compose `Canvas` charts** (Focus, Habits, Points, Peak Productivity Hours).
- **Quick Dump FAB & Android Share Sheet:** Instant bottom-sheet brain-dump capture with haptics/confetti, plus **`ACTION_SEND`** support so text shared from any app lands straight in Mindloop.
- **Settings, AI & Backup:** Profile name, OLED Dark / Light / System theme, gamification toggle, **AI Configuration** (Gemini, OpenAI, Custom/Ollama encrypted via Android Keystore), JSON backup Export & Restore.

## Roadmap (v0.3+)
- Home Screen Widgets (Jetpack Glance: Active Intent, Habits, Quick Dump)
- Gentle daily reminder notifications (WorkManager)
- Optional Tailscale / BYODB remote sync mode

## Consistent Release Signing (One-Time Setup)
Keeping the same signing key lets future APKs update in place without uninstalling (preserving your local DB).

```bash
keytool -genkeypair -v \
  -keystore mindloop-release.jks \
  -alias mindloop \
  -keyalg RSA -keysize 2048 -validity 10000

base64 -i mindloop-release.jks | pbcopy
```

Add these GitHub repository secrets in **Settings → Secrets and variables → Actions**:
- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS` (`mindloop`)
- `ANDROID_KEY_PASSWORD`

*(Never commit `mindloop-release.jks` to git! Back it up in your password manager.)*
