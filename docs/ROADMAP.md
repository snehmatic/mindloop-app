# Mindloop Android Roadmap

## Shipped

### `v0.1.0` — Foundation & Core Daily Loop
- Embedded Go `1.26` + pure-Go SQLite core compiled via `gomobile` (16 KB page-size aligned)
- Native Kotlin + Jetpack Compose Material 3 UI (OLED Dark / Light / System)
- Hardware-backed Android Keystore encryption key
- Home Command Center, Focus Timer, Tasks & Subtasks, Habits (Momentum Rings), Intent & Side Quests, Quick Dump FAB, Settings & JSON Backup/Restore
- Free GitHub Actions CI/CD pipeline (`ubuntu-latest`)

### `v0.2.0` — Full Core Parity & Native Superpowers
- **Focus Timer Foreground Service** persistent notification (lock-screen Pause / Resume / Stop)
- **Android Share Sheet** receiver (`ACTION_SEND` `text/plain` → Quick Dump)
- **Habit Detail** screen with streak badge & scrollable **365-day native `Canvas` Heatmap**
- **Journal** (mood filters, Markdown editor, AI auto-generate) & **Notes** (labels, search)
- **The Void** (fullscreen `#050505`, 4-4-4 breathing circle, `FLAG_KEEP_SCREEN_ON`, breath-phase haptics, synthesized 440 Hz singing bowl chime)
- **Summary & Peak Hours** (4 native Compose `Canvas` charts + `7D` / `30D` / `1Y` ranges)
- **AI Settings** (Gemini / OpenAI / Custom) + **AI Chunk** magic wand on Tasks + **Motivate Me** quote
- Signed official GitHub Release pipeline ready for Obtainium auto-updates

## Planned (`v0.3+`)

- **UI Polish & Device Feedback:** Refinements based on daily real-phone usage (animations, spacing, drag-and-drop task reordering, rich Markdown toolbar/preview in Journal & Notes)
- **Home Screen Widgets (Jetpack Glance):**
  - Today's Intent card
  - Quick Habit check-in list
  - One-tap Quick Dump launcher
- **Gentle Anti-Shame Reminders (WorkManager):** Optional local daily nudge (e.g., evening journal closure)
- **Optional Sync Mode:** Connect to a self-hosted Mindloop server over **Tailscale** or **PostgreSQL BYODB** while keeping local SQLite as default
- **CI Modernization:** Upgrade `actions/setup-java` to `v5` and Node 24-compatible action majors; pin `snehmatic/mindloop` core ref to tagged releases
- **Real Screenshots:** Add polished OLED dark & light screenshots to `docs/img/`

## Intentionally Out of Scope (for Now)
- **Google Play Store publishing:** \$25 fee + 12-tester/14-day closed test requirement — unnecessary for personal/open-source distribution via GitHub Releases + Obtainium.
- **CLI-only features:** Bubbletea TUI (`mindloop dash`) and `~/.mindloop/hooks/` shell script execution remain desktop/CLI-only.
