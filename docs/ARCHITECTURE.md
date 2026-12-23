# Mindloop Android Architecture

<p align="center">
  <img src="img/logo-readme.svg" width="160" alt="Mindloop Logo">
</p>

**Mindloop Android** uses a **two-repo, Go-core architecture**: all business logic stays in [`snehmatic/mindloop`](https://github.com/snehmatic/mindloop) and compiles cleanly into an Android `.aar` library, while **`mindloop-app`** delivers a true native **Kotlin + Jetpack Compose** experience.

## System Overview

```mermaid
flowchart LR
    subgraph Core["snehmatic/mindloop (Go 1.26)"]
        Domain["internal/core/* (Intent, Focus, Habit, Task, Journal, Note, Quest, Dump, Summary, Points, Backup, AI)"]
        DB["Pure-Go SQLite (glebarez/sqlite)"]
        Mobile["mobile/ JSON Bridge (Init, Close, Ping, Call)"]
        Domain --> Mobile
        DB --> Mobile
    end

    subgraph App["snehmatic/mindloop-app (Android)"]
        AAR["app/libs/mindloop.aar"]
        AppInit["MindloopApp (Android Keystore + Init)"]
        Bridge["MindloopBridge.kt (Coroutines IO + Event Flow)"]
        UI["Jetpack Compose UI (Material 3 OLED Teal/Orange)"]
        OS["OS Integrations (FocusTimerService, ShareReceiverActivity, SAF, AudioTrack, WakeLock)"]
        AppInit --> AAR
        Bridge --> AAR
        UI --> Bridge
        OS --> Bridge
    end

    Mobile -->|"gomobile bind (arm64, API 26, 16KB aligned)"| AAR
```

## Why Embedded Go Core + Native Compose (Instead of WebView / Rewrite)?
1. **Zero duplicated business logic:** Momentum decay, wall-clock pause/resume math, NLP date parsing (`go-naturaldate`), gamification milestones, AI prompts, and schema migrations live in **one** tested Go codebase.
2. **Pure-Go SQLite (`github.com/glebarez/sqlite`):** Compiles cleanly for `android/arm64` with zero CGO SQLite headaches and stores everything locally in app-private storage.
3. **True 120Hz native feel:** Spring-animated sheets, crisp Compose `Canvas` charts & 365-day heatmap, real haptics, lock-screen Focus Timer controls, Share Sheet receiver, and OLED dark mode — things a WebView/PWA cannot replicate.
4. **\$0 total cost:** Builds and signs automatically on free GitHub Actions `ubuntu-latest` runners.

## Layers in `mindloop-app`

### 1. Application & Security (`MindloopApp.kt`)
- Creates (or loads) a 256-bit AES/GCM master key inside **`AndroidKeyStore`**.
- Uses that master key to encrypt/decrypt a random 32-byte ASCII secret stored in private `SharedPreferences`.
- Calls `Mobile.init(filesDir.absolutePath, encKey)` so SQLite (`mindloop_local.db`), `user_config.yaml`, and encrypted AI tokens live strictly inside Android's sandboxed app storage.

### 2. Async Bridge (`core/MindloopBridge.kt`, `core/Models.kt`)
- Executes every `Mobile.call(action, payloadJSON)` call on **`Dispatchers.IO`** so Compose frames stay jank-free.
- Parses the uniform `{ "ok", "data", "events", "error" }` JSON envelope via Android's built-in `org.json` (fast builds, zero extra serialization plugin overhead).
- Emits `"confetti"`, `"milestone"`, and toast notifications onto a `SharedFlow<MindloopEvent>` collected once in `MainActivity.kt`.

### 3. Native OS Integrations
- **`service/FocusTimerService.kt`:** `FOREGROUND_SERVICE_SPECIAL_USE` notification updated every second while active, exposing **Pause / Resume / Stop** `PendingIntent`s directly from the lock screen.
- **`receiver/ShareReceiverActivity.kt`:** Translucent `ACTION_SEND` (`text/plain`) activity that saves shared text straight into `dump.create` and closes immediately with a confirmation toast.
- **Storage Access Framework (SAF):** `CreateDocument` / `OpenDocument` launchers let Settings export and import JSON backups without broad storage permissions.
- **The Void (`VoidScreen.kt`):** Uses `FLAG_KEEP_SCREEN_ON` and synthesizes a 440 Hz bell envelope directly via `AudioTrack`.

### 4. Presentation (`ui/`)
- **Material 3 Theme (`ui/theme/Theme.kt`):** Mirrors Mindloop's exact Teal (`#0D9488` / `#2DD4BF`), Action Orange (`#F97316`), and deep OLED Dark (`#050B14`) palette with subtle `1.dp` hairline borders.
- **5-Tab Bottom Navigation:** Home, Focus, Tasks, Habits, More (with More hosting Intent, Journal, Notes, The Void, Summary, Quick Dumps, Settings).
- **Persistent Quick Dump FAB** visible on all primary tabs.
- **Zero third-party chart dependencies:** `MomentumRing`, 365-day `HabitDetailScreen` heatmap, `BarSeriesChart`, `LineSeriesChart`, and `ConfettiOverlay` are all lightweight native Compose `Canvas` composables.

## Build & Release Pipeline (`.github/workflows/android.yml`)
1. Checks out `mindloop-app` and `snehmatic/mindloop` (`main`).
2. Installs Go (from `mindloop-core/go.mod`), Java 17 (Temurin), Android SDK 35 & NDK `27.2.12479018`.
3. Runs `go test ./mobile/...`, registers `gobind` tool dependency (`go get -tool golang.org/x/mobile/cmd/gobind`), and executes:
   ```bash
   CGO_LDFLAGS="-Wl,-z,max-page-size=16384" \
   gomobile bind -v -target=android/arm64 -androidapi=26 -o ../app/libs/mindloop.aar ./mobile
   ```
4. Builds `gradle assembleRelease` (signed with your keystore secrets on `v*` tags).
5. Uploads the APK artifact on every push and publishes a **GitHub Release** on every `v*` tag (picked up automatically by Obtainium).
