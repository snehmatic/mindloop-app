# Releasing & Signing Guide

Mindloop Android publishes **signed release APKs** automatically via **GitHub Actions** (`ubuntu-latest`, \$0 cost) and distributes them through **GitHub Releases** — no Google Play Developer fee required.

## One-Time Signing Key Setup

Android requires every update to be signed with the **same** keystore to install in-place without uninstalling (which would wipe your local SQLite database).

1. **Install JDK 17** (if you don't already have `keytool`):
   ```bash
   brew install --cask temurin@17
   ```
2. **Generate your keystore outside any git repository:**
   ```bash
   mkdir -p ~/.mindloop/android-signing && cd ~/.mindloop/android-signing
   keytool -genkeypair -v \
     -keystore mindloop-release.jks \
     -alias mindloop \
     -keyalg RSA -keysize 2048 -validity 10000
   ```
   > Save the keystore file and password in your password manager! Never commit `.jks` files to git.
3. **Encode to Base64:**
   ```bash
   base64 -i mindloop-release.jks | pbcopy
   ```
4. **Add 4 Repository Secrets** in GitHub → **Settings → Secrets and variables → Actions → Repository secrets**:
   - `ANDROID_KEYSTORE_BASE64` — Base64 output from step 3
   - `ANDROID_KEYSTORE_PASSWORD` — keystore password
   - `ANDROID_KEY_ALIAS` — `mindloop`
   - `ANDROID_KEY_PASSWORD` — key password (same as keystore password if you pressed Enter)

## Publishing a New Release

1. Verify `main` is green in [GitHub Actions](https://github.com/snehmatic/mindloop-app/actions).
2. Create and push an annotated SemVer tag:
   ```bash
   git tag -a v0.2.1 -m "Mindloop Android v0.2.1 — summary of changes"
   git push origin v0.2.1
   ```
3. GitHub Actions automatically:
   - Runs `go test ./mobile/...` against `snehmatic/mindloop`
   - Builds `mindloop.aar` via `gomobile bind` (`arm64`, API 26, 16 KB page-size aligned)
   - Signs `mindloop-v0.2.1.apk` using your repository secrets
   - Publishes a GitHub Release with auto-generated release notes

## Auto-Updating on Your Phone (Obtainium)

1. Install **[Obtainium](https://github.com/ImranR98/Obtainium/releases)**.
2. Tap **Add App** and paste:
   ```text
   https://github.com/snehmatic/mindloop-app
   ```
3. Tap **Add** → **Install**. Obtainium checks GitHub Releases and notifies you whenever a new `v*` tag ships.

## Debugging & Troubleshooting

- **Install fails with "App not installed as package appears to be invalid" / signature mismatch:**
  You previously installed a debug-signed APK (from a dev workflow run) and are now installing a release-signed APK (or vice versa). Export your JSON backup inside Mindloop first, uninstall the old app once, install the release APK, and restore your backup.
- **Inspect runtime logs over USB / Wireless Debugging:**
  ```bash
  brew install --cask android-platform-tools
  adb devices
  adb logcat | grep -iE "Mindloop|GoLog|AndroidRuntime"
  ```
- **CI note on `gomobile` + Go 1.26:**
  Keep `go get -tool golang.org/x/mobile/cmd/gobind`, `-androidapi=26`, and `CGO_LDFLAGS="-Wl,-z,max-page-size=16384"` in `.github/workflows/android.yml`.
