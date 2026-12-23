# Mindloop Android

<p align="center">
  <img src="docs/img/logo-readme.svg" width="200" alt="Mindloop Logo">
</p>

<p align="center">
  <a href="https://github.com/snehmatic/mindloop-app/actions/workflows/android.yml"><img src="https://github.com/snehmatic/mindloop-app/actions/workflows/android.yml/badge.svg" alt="CI Status"></a>
  <a href="https://github.com/snehmatic/mindloop-app/releases"><img src="https://img.shields.io/github/v/release/snehmatic/mindloop-app" alt="Release Version"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/snehmatic/mindloop-app" alt="License"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-0D9488?logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-2DD4BF?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
</p>

**Mindloop Android** is the official native Android companion for [**Mindloop**](https://github.com/snehmatic/mindloop) — local-first, ADHD-friendly workflow management in your pocket.

Built with **Kotlin + Jetpack Compose** for a crisp, OLED-first native experience and powered directly by Mindloop's **embedded Go 1.26 core** (`gomobile` + pure-Go SQLite). No servers, no subscriptions, no accounts, and **100% offline-first**.

## Table of Contents
- [Highlights](#highlights)
- [Getting Started](#getting-started)
  - [Option 1: Obtainium (Recommended — Auto-Updates)](#option-1-obtainium-recommended--auto-updates)
  - [Option 2: Direct APK Download](#option-2-direct-apk-download)
  - [Option 3: Build via GitHub Actions (No Android Studio Needed)](#option-3-build-via-github-actions-no-android-studio-needed)
- [Documentation](#documentation)
- [Privacy & Sync](#privacy--sync)
- [Development & AI Agents](#development--ai-agents)
- [License](#license)

## Highlights
- **Calm Command Center:** Today's single-threaded Intent, Side Quests, focus minutes, pending tasks, daily habits, and one-tap Fresh Start recalibration.
- **Focus Timer + Lock-Screen Controls:** Live breathing timer ring with a native **Foreground Service notification** (`Pause` / `Resume` / `Stop`).
- **Anti-Shame Habits:** Momentum Index rings (10% decay/missed day instead of brittle streaks) + scrollable **365-day native `Canvas` Activity Heatmap**.
- **Tasks, Subtasks & AI Chunker:** Natural language dates (`go-naturaldate`), expandable subtasks, and one-tap AI decomposition into micro-steps.
- **Journal, Notes & The Void:** Mood-tagged reflections, AI auto-generated drafts, searchable labeled notes, and a fullscreen `#050505` **4-4-4 breathing sanctuary** with wakelock & synthesized 440 Hz singing bowl chime.
- **Summary & Peak Hours:** `7D` / `30D` / `1Y` ranges with **4 native Compose `Canvas` charts** (Focus, Habits, Points, 24-hour Peak Productivity).
- **Quick Dump FAB & Android Share Sheet:** Capture stray thoughts in one tap from the FAB or share text straight from any app (`ACTION_SEND`).
- **Zero-Cost, Open Source & Local-First:** Built and signed automatically on GitHub Actions, distributed via GitHub Releases.

## Getting Started

### Option 1: Obtainium (Recommended — Auto-Updates)
Feels like an app store — completely free, no Play Store account required.

1. Install **[Obtainium](https://github.com/ImranR98/Obtainium/releases)** on your Android phone.
2. Tap **Add App** and paste:
   ```text
   https://github.com/snehmatic/mindloop-app
   ```
3. Tap **Add** → **Install**. Obtainium automatically notifies you and installs future updates in-place whenever a new `v*` release is published.

### Option 2: Direct APK Download
Download the latest signed `mindloop-v*.apk` from the **[Releases Page](https://github.com/snehmatic/mindloop-app/releases)** and install it on your phone (Android 8.0+ / `arm64-v8a`).

### Option 3: Build via GitHub Actions (No Android Studio Needed)
You do **not** need Android Studio installed locally to build or customize Mindloop Android:
1. Fork this repository.
2. Follow the one-time signing key setup in **[docs/RELEASES.md](docs/RELEASES.md)** (4 GitHub Repository Secrets).
3. Push a tag (e.g., `v0.2.1`) — GitHub Actions (`ubuntu-latest`, free tier) compiles the Go core `.aar` via `gomobile`, signs the APK, and publishes a Release automatically.

## Documentation

* **[Features](docs/FEATURES.md)**: Full guide to every screen, chart, heatmap, and native Android integration.
* **[Architecture](docs/ARCHITECTURE.md)**: Two-repo Go-core design, Android Keystore encryption, OS services, and CI pipeline.
* **[Bridge Contract](docs/BRIDGE_CONTRACT.md)**: Complete reference for `mobile.Call(action, payloadJSON)` actions, payloads, and events.
* **[Releasing & Signing Guide](docs/RELEASES.md)**: Keystore setup, tagging releases, Obtainium auto-updates, and `adb` debugging.
* **[Roadmap](docs/ROADMAP.md)**: Shipped milestones (`v0.1.0`, `v0.2.0`) and planned directions (`v0.3+`).
* **[Contributing](CONTRIBUTING.md)**: Guidelines for human contributors and AI-assisted PRs.
* **[Agent Context](AGENTS.md)**: Project instructions for AI coding agents (mirrored in `AGENT.md`, `CLAUDE.md`, and `GEMINI.md`).
* **[Core Repository](https://github.com/snehmatic/mindloop)**: Go CLI, local Web UI, REST API, and shared domain logic.

## Privacy & Sync
- **100% On-Device Storage:** All intents, focus sessions, habits, tasks, journals, notes, quick dumps, and points are stored locally in SQLite inside Android's sandboxed `filesDir`.
- **Hardware-Backed Encryption:** Optional AI provider API tokens (Gemini, OpenAI, Custom/Ollama) are encrypted with a random 32-byte key wrapped by **`AndroidKeyStore`**.
- **Portable Backups:** Use **More → Settings → Export / Restore** (native Android file picker) to move your full JSON backup between your phone and the desktop/CLI version of Mindloop.
- **No Telemetry / No Tracking:** Mindloop only reaches the network if you explicitly tap *Motivate Me* or invoke configured AI features.

## Development & AI Agents
All domain logic stays in [`snehmatic/mindloop`](https://github.com/snehmatic/mindloop) — never duplicate business rules in Kotlin.

Before opening a PR (human or AI-assisted), please review:
- **[AGENTS.md](AGENTS.md)** — project layout, cross-repo rules, `gomobile` / Go 1.26 flags, and verification workflow.
- **[CONTRIBUTING.md](CONTRIBUTING.md)** — UI standards, docs sync expectations, and PR checklist.
- **[CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)** — community standards.

## License
Licensed under the **[Apache License 2.0](LICENSE)** — matching [`snehmatic/mindloop`](https://github.com/snehmatic/mindloop).
