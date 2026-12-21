# VGL PHYCHO PANNEL

An independent, **100% offline** Android gaming companion demo built with **Kotlin**, **Jetpack Compose**, **Material 3**, real Android permission APIs, and a bundled **C++17 JNI** native demo engine architecture (`app/src/main/cpp/`).

> **Important:** This app does **not** use Firebase, any cloud backend, or the `INTERNET` permission. Login is strictly local demo storage (not verified identity authentication). It does **not** connect to, modify, inject into, or automate Free Fire or any other app/game.

---

## Project Configuration Overview

| Setting | Value |
| :--- | :--- |
| **Application ID** | `com.aistudio.vglpanel.krmxpt` |
| **Namespace** | `com.example` |
| **minSdk / targetSdk / compileSdk** | `24` / `37` / `37.0` |
| **Gradle Wrapper** | `9.3.1` |
| **Android Gradle Plugin (AGP)** | `9.1.1` |
| **Kotlin** | `2.4.21` |
| **JDK (Build)** | `21` (Temurin) |
| **Java Bytecode Target** | `11` |
| **Native Engine (C++ / JNI)** | `app/src/main/cpp/` (`CMake 3.22.1`, auto-enabled when NDK + CMake are installed) |

---

## Debug APK vs Release APK

| Type | File Name | Signing | Best Used For |
| :--- | :--- | :--- | :--- |
| **Debug APK** | `VGL-PHYCHO-PANNEL-debug.apk` | Temporary Android debug key generated inside CI (never committed) | Testing, previewing, quick installs |
| **Signed Release APK** | `VGL-PHYCHO-PANNEL-release.apk` | Your private upload keystore stored safely in **GitHub Secrets** | Public sharing via GitHub Releases |

---

## Automated APK Build (GitHub Actions)

Workflow file: `.github/workflows/android-build.yml`

- Triggers automatically on every **push** to `main` / `master`, every **version tag** (`v*`), every **Pull Request**, and manually via **Actions → Run workflow**.
- Automatically sets up **JDK 21**, **Gradle cache**, **Android SDK (API 37 & Build Tools 37.0.0)**, and compiles **Debug APK** (plus **Signed Release APK** when signing secrets are configured).
- Always uploads APKs as **GitHub Actions Artifacts**.
- On failure, uploads **`android-build-error-logs`** artifact with the full `--stacktrace` log.
- On version tags (`v1.0.0`, etc.) or manual run with **`publish_release = true`**, automatically creates a **GitHub Release** with downloadable `.apk` files.

---

## Release Signing Setup (Optional, Recommended for Public Releases)

Never commit `.jks` keystores or passwords to GitHub! Instead, store them in **GitHub Secrets**:

1. Generate your upload keystore locally with alias **`upload`** (matching `app/build.gradle.kts`):
   ```bash
   keytool -genkeypair -v -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Convert the keystore to Base64:
   - **Linux / macOS:**
     ```bash
     base64 -w 0 my-upload-key.jks > keystore.b64
     ```
   - **Windows PowerShell:**
     ```powershell
     [Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks")) | Set-Content keystore.b64
     ```
3. In your GitHub repo, go to **Settings → Secrets and variables → Actions → New repository secret**, and add:
   - `KEYSTORE_BASE64` — contents of `keystore.b64` (delete `keystore.b64` locally afterward)
   - `STORE_PASSWORD` — keystore password
   - `KEY_PASSWORD` — key password

> Without these secrets, GitHub Actions still builds and uploads the **Debug APK** cleanly without failing.

---

## Publishing to GitHub & Downloading the APK

### 1. Push Code to a New GitHub Repository
```bash
git init
git add .
git commit -m "Initial commit: VGL PHYCHO PANNEL"
git branch -M main
git remote add origin https://github.com/<USERNAME>/<REPO_NAME>.git
git push -u origin main
```

### 2. Download APK from GitHub Actions Artifacts
1. Open your repository on GitHub → **Actions** tab.
2. Click the latest **Android APK Build & Release** run (green checkmark).
3. Scroll to **Artifacts** and download **`VGL-PHYCHO-PANNEL-debug-apk`** (or **`VGL-PHYCHO-PANNEL-release-apk`**).
4. Extract the `.zip` file to get the installable `.apk`.

### 3. Share Publicly via GitHub Releases
Push a version tag:
```bash
git tag v1.0.0
git push origin v1.0.0
```
GitHub Actions automatically creates a public **Release** under the **Releases** tab with the `.apk` attached so anyone can download it directly without signing into Actions.

---

## Build Locally in Android Studio
1. Open this folder in **Android Studio** (JDK 21 bundled).
2. Install **NDK** and **CMake 3.22.1** from **SDK Manager → SDK Tools** if you want `libvgl_engine.so` compiled from `app/src/main/cpp/`.
3. Sync Gradle and run **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
