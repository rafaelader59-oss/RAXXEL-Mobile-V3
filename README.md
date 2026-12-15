# RAXXEL Mobile V3 — Hacker Terminal

A Kotlin + Jetpack Compose Android starter project with:
- Animated neon dashboard
- Live local UI uptime counter and project count
- Local demo terminal with a fixed safe command list
- Session-only project manager
- Demo-only admin screen
- Local-only Realm status simulator

## Safety and scope
The terminal is a fixed command interpreter. It does not execute Android/Linux shell commands. The Realm Lab does not connect to Minecraft, send network requests, crash servers, or kick players.

The admin screen uses the sample code `DEMO` solely to demonstrate navigation. It is not secure authentication and must not protect real accounts, secrets, or privileged actions.

Project names are held in memory for the current app session and are not saved permanently.

## Build using Termux + GitHub Actions

Termux is used to edit and manage the source files. The Android SDK build is run by GitHub Actions because a complete Android build toolchain is not reliably supported in standard Termux.

1. In Termux run:
   `pkg update && pkg upgrade`
   `pkg install git nano unzip`
   `termux-setup-storage`
2. Extract this ZIP and enter `RAXXEL_Mobile_V3`.
3. Create a GitHub repository and upload all project contents, including the hidden `.github` folder.
4. Open Actions and run **Build RAXXEL Mobile V3 APK**.
5. Download artifact `raxxel-mobile-v3-debug-apk`, extract it, then install `app-debug.apk`.

## Edit the app
`nano app/src/main/java/com/raxxel/mobile/MainActivity.kt`

Save in nano with Ctrl+O, Enter, Ctrl+X.

## Project settings
- App: RAXXEL Mobile
- Version: 3.0
- Language: Kotlin
- UI: Jetpack Compose + Material 3
- minSdk: 23
- compileSdk / targetSdk: 35
