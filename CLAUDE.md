# Mindloop Android Project Context (AGENTS.md)

## Project Overview
**`mindloop-app`** is the official native Android companion for [Mindloop](https://github.com/snehmatic/mindloop). It provides a local-first, offline-capable, distraction-free mobile workflow built with **Kotlin + Jetpack Compose**, powered directly by Mindloop's **embedded Go core** (`gomobile` + pure-Go SQLite).

All domain rules (Momentum Index decay, pause/resume focus duration math, gamification points & milestones, NLP date parsing, AI prompts/chunking, backup/restore) live in **`snehmatic/mindloop`**. This repository owns **only** the native Android UI, OS integrations, and APK build/release pipeline.

**Key Technologies:**
*   **UI:** Kotlin `2.1.20` + Jetpack Compose (BOM `2025.05.00`) + Material 3 (OLED Dark / Teal / Orange theme)
*   **Navigation:** Jetpack Navigation Compose (`2.8.9`)
*   **Core Engine:** Embedded Go `1.26.6` library compiled via `gomobile bind` (`app/libs/mindloop.aar`)
*   **Database:** Pure-Go SQLite (`github.com/glebarez/sqlite`) stored inside app-private `filesDir`
*   **Security:** Hardware-backed Android Keystore AES/GCM key protecting encrypted AI tokens
*   **Build & Release:** Gradle `8.11.1` / AGP `8.9.1` on GitHub Actions (`ubuntu-latest`), distributed via GitHub Releases + [Obtainium](https://github.com/ImranR98/Obtainium)

## Architecture & Repository Layout
*   `app/src/main/java/com/snehmatic/mindloop/`:
    *   `MindloopApp.kt`: Generates/loads Keystore-wrapped 32-byte key and initializes `Mobile.init(filesDir, encKey)`.
    *   `MainActivity.kt`: Edge-to-edge scaffold, 5-tab bottom navigation, Quick Dump FAB, confetti/milestone overlays, NavHost.
    *   `core/Models.kt`: Kotlin DTOs mirroring `snehmatic/mindloop/mobile/types.go`.
    *   `core/MindloopBridge.kt`: Thread-safe coroutine wrapper (`Dispatchers.IO`) around `mobile.Mobile.call(action, json)` + `SharedFlow` event bus.
    *   `service/FocusTimerService.kt`: Foreground Service (`specialUse`) displaying live Focus Timer notification with Pause / Resume / Stop actions.
    *   `receiver/ShareReceiverActivity.kt`: `ACTION_SEND` (`text/plain`) receiver saving shared snippets straight to Quick Dump.
    *   `ui/theme/Theme.kt`: Brand palette (Teal `#0D9488` / `#2DD4BF`, Orange `#F97316`, OLED `#050B14`), typography, shapes.
    *   `ui/components/Components.kt`: `MindloopCard`, `MomentumRing`, `QuickDumpSheet`, `ConfettiOverlay`, `MilestoneDialog`, `EmptyStateCard`.
    *   `ui/screens/`: `HomeScreen`, `FocusScreen`, `TasksScreen`, `HabitsScreen`, `HabitDetailScreen`, `JournalScreen`, `NotesScreen`, `VoidScreen`, `SummaryScreen`, `MoreAndSettingsScreens`.
*   `app/src/main/res/`: Adaptive vector infinity-loop launcher icon, theme, strings.
*   `.github/workflows/android.yml`: Builds Go `.aar` via `gomobile`, signs release APK (when secrets exist), uploads artifact, publishes GitHub Release on `v*` tags.
*   `docs/`: Official documentation hub (`FEATURES.md`, `ARCHITECTURE.md`, `BRIDGE_CONTRACT.md`, `RELEASES.md`, `ROADMAP.md`).

## Cross-Repo Development Rules
*   **Never duplicate business logic in Kotlin.** If a feature needs new persistence, aggregation, or domain rules, add it to `snehmatic/mindloop` (`internal/core/*` + `mobile/`) first, test with `go test ./mobile/...`, then expose it in `core/Models.kt` and `core/MindloopBridge.kt`.
*   **Bridge compatibility:** Keep `mobile.Call(action, payloadJSON)` strictly backward-compatible. Return the uniform `{"ok": bool, "data": ..., "events": [...], "error": "..."}` envelope.
*   **Document bridge changes:** Update [docs/BRIDGE_CONTRACT.md](docs/BRIDGE_CONTRACT.md) whenever actions or DTO fields change.

## Building, Testing & Verification
*   **No Android Studio required.** CI builds APKs on `ubuntu-latest` for every push, PR, and `v*` tag.
*   **Triggering a build:** Push to `main` or open a PR; monitor with `gh run watch <run-id> --repo snehmatic/mindloop-app --exit-status`.
*   **Publishing a release:** Push an annotated tag `git tag -a vX.Y.Z -m "..." && git push origin vX.Y.Z`.
*   **Debugging on a real device:** `adb install -r mindloop-vX.Y.Z.apk` and `adb logcat | grep -iE "Mindloop|GoLog|AndroidRuntime"`.
*   **Go 1.26 / NDK gotchas (do NOT remove from CI):**
    *   `go get -tool golang.org/x/mobile/cmd/gobind` is required by `gomobile bind` in Go 1.26.
    *   `-androidapi=26` must match `minSdk = 26`.
    *   `CGO_LDFLAGS="-Wl,-z,max-page-size=16384"` is required for Android 15+/16+ 16 KB memory page-size compatibility.

## Security & Secrets Hygiene
*   **NEVER commit** `.jks`, `.keystore`, `.apk`, `.aar`, or `local.properties` files.
*   Release signing uses 4 GitHub Repository Secrets: `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`.
*   Do **not** change `applicationId` (`com.snehmatic.mindloop`) or signing keys casually — Android will refuse in-place updates and force an uninstall (wiping the user's local SQLite DB).

## Agent & Contributor Workflow
*   **Before changes:** Read the issue/request, check whether it affects Kotlin UI, Android Manifest/services, `MindloopBridge`, CI, `snehmatic/mindloop/mobile`, or docs.
*   **UI craft:** Preserve Mindloop's calm, anti-shame aesthetic (Teal/Orange/OLED dark, crisp hairline borders, generous spacing, tabular timer digits, real haptic feedback on completions).
*   **Docs with features:** Update `README.md`, `docs/FEATURES.md`, `docs/BRIDGE_CONTRACT.md`, `docs/ROADMAP.md`, and `docs/ARCHITECTURE.md` alongside user-facing changes.
*   **Verification:** Always verify the GitHub Actions APK build goes green after code/config changes, and manually validate Markdown links for docs-only PRs. Do not claim device tests were run if you only verified CI compilation.
*   **Pull requests:** Follow `.github/PULL_REQUEST_TEMPLATE.md` and `CONTRIBUTING.md`. Include screenshots for UI changes and note any changes required in `snehmatic/mindloop`.
