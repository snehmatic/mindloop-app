# Contributing to Mindloop Android

Thanks for helping make **Mindloop Android** better! This repo is intentionally lean, local-first, and easy to reason about.

## Before You Start

- Search existing issues and pull requests in both `mindloop-app` and [`snehmatic/mindloop`](https://github.com/snehmatic/mindloop).
- Identify which layer your change touches:
  - **UI / Compose screens** (`app/src/main/java/com/snehmatic/mindloop/ui/`)
  - **Android OS integrations** (notifications, Share Sheet, Keystore, widgets)
  - **Bridge / Go core** (`core/MindloopBridge.kt` and `snehmatic/mindloop/mobile/`)
  - **CI / Release pipeline** (`.github/workflows/android.yml`)
  - **Documentation** (`README.md`, `docs/`)
- If you are using an AI coding agent, point it at [`AGENTS.md`](AGENTS.md) before making edits.

## Architecture Rule of Thumb

**Domain logic belongs in Go (`snehmatic/mindloop`), not duplicated in Kotlin.**
If you need new calculations, persistence, or migrations, add them to `snehmatic/mindloop` with unit tests first, then expose them cleanly through `mobile/` and consume them in `MindloopBridge.kt`.

## Local Setup & Verification

You do **not** need Android Studio to contribute:

- **Docs-only changes:** Check all relative Markdown links and formatting.
- **Kotlin / Compose changes:** Open a PR and let GitHub Actions compile the full `gomobile` `.aar` + APK automatically (CI takes ~3 minutes with cache).
- **Optional local device testing:** Install `android-platform-tools` (`brew install --cask android-platform-tools`), enable USB/Wireless debugging on your phone, then use `adb install -r` and `adb logcat | grep -iE "Mindloop|GoLog|AndroidRuntime"`.

## UI & UX Standards

- Keep the **anti-shame, low-friction** tone consistent with Mindloop's philosophy.
- Support both **OLED Dark** and **Light** themes via `MaterialTheme.colorScheme` and `LocalMindloopExtras` — avoid hardcoding colors unless intentional (e.g. `#050505` in The Void).
- Use **haptic feedback** thoughtfully on meaningful completions (habit check-ins, task done, quick dump capture, focus start/stop).
- Keep touch targets comfortable (`≥ 44dp`) and respect edge-to-edge system bar / keyboard insets (`imePadding()`).

## Documentation

Update the matching doc whenever user-facing behavior or contracts change:

- `README.md` — top-level highlights, install flow, badges, and doc links
- `docs/FEATURES.md` — user-facing screens & Android-native features
- `docs/ARCHITECTURE.md` — layer structure, services, security, or build changes
- `docs/BRIDGE_CONTRACT.md` — `mobile.Call` actions, payloads, DTOs, or events
- `docs/RELEASES.md` — signing, tagging, or Obtainium changes
- `docs/ROADMAP.md` — shipped milestones and upcoming plans
- `AGENTS.md` (and its mirrors `AGENT.md`, `CLAUDE.md`, `GEMINI.md`) — agent guidance

## Pull Requests

Please include:

- A concise summary of what changed and why.
- Verification notes (CI run link, unit tests, or real-device checks performed).
- Screenshots or screen recordings for UI changes.
- Any paired PR/commit required in `snehmatic/mindloop`.
- Any checks intentionally skipped (e.g., no physical device test).

Never commit keystores (`.jks`, `.keystore`), `.apk` files, `.aar` binaries, or API tokens.
