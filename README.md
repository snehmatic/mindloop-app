# Mindloop Android (`mindloop-app`)

Native Android companion for [Mindloop](https://github.com/snehmatic/mindloop) built with **Kotlin + Jetpack Compose** and powered directly by Mindloop's **embedded Go core** (`gomobile` + pure-Go SQLite).

- **100% offline-first & local:** Your data lives in an on-device SQLite database inside Android app storage.
- **\$0 forever:** Built and signed automatically on GitHub Actions (`ubuntu-latest`), distributed via GitHub Releases.
- **No Android Studio required.**

## Install & Auto-Update (Recommended: Obtainium)
1. Install [Obtainium](https://github.com/ImranR98/Obtainium/releases) on your Android phone.
2. Tap **Add App** and paste `https://github.com/snehmatic/mindloop-app`.
3. Obtainium automatically downloads new APK releases whenever a `v*` tag is pushed!

## Current Features (v0.1.0)
- **Home Command Center:** Greeting, lifetime points pill, active focus banner, active intent/side quest hero card, focus time today, pending task check-offs, daily habit check-ins with animated **Momentum Rings**, and **Fresh Start** recalibration.
- **Focus Timer:** Circular breathing ring, tabular-numeral timer with Pause / Resume / Stop, session history.
- **Tasks & Subtasks:** Segmented filters (`To-Do` / `Done` / `All`), natural language dates (via Go core), expandable subtasks, haptic check-offs.
- **Habits:** Daily/weekly habits, target counts, animated Momentum Rings, progress bars, check-in / undo.
- **Intent & Side Quests:** Single-threaded intent that pauses cleanly when you launch a side quest and resumes on completion.
- **Quick Dump FAB:** Instant bottom-sheet brain-dump capture with haptics & confetti bursts.
- **Settings & Backup:** Profile name, OLED Dark / Light / System theme, gamification toggle, JSON backup Export & Restore (Android file picker), Android Keystore-backed key for encrypting AI tokens.

## Roadmap (v0.2+)
- Focus Timer Foreground Service persistent notification (lock-screen Pause/Resume/Stop)
- Journal (mood + mobile Markdown editor + AI drafts)
- Notes (labels + search)
- The Void (5/10/15m breathing + wakelock + singing bowl chime)
- Summary charts (Focus, Habits, Points, Peak Hours) + Habit 365-day Heatmap
- Android Share Sheet target (`ACTION_SEND` → Quick Dump) & Home Screen Widgets (Glance)
- AI Chunker & provider settings (Gemini, OpenAI, Custom)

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
