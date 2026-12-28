# Tic-Tac-Toe Android Home-Screen Widget

A native Android home-screen widget (`AppWidgetProvider` in Kotlin) that lets you play Tic-Tac-Toe directly on your home screen.

## Features
- **3×3 tappable grid** right on your home screen
- **vs AI (Unbeatable minimax)** and **2 Players** toggle button
- **Live scoreboard** (`X`, `D`, `O`) persisted across reboots via `SharedPreferences`
- **Winning row/column/diagonal highlight**
- **Light & Dark mode** automatic support (`values/` and `values-night/`)

## How to Install on Your Phone
1. Open the `tic-tac-toe-widget/` folder in **Android Studio**.
2. Wait for Gradle to sync (if Android Studio asks to generate a Gradle wrapper, accept it).
3. Connect your Android phone via USB (with **USB debugging** enabled) or pick an emulator.
4. Click **Run ▶** to install the app on your phone.
5. On your phone's home screen, **long-press an empty spot → Widgets → Tic-Tac-Toe**, and drag it onto your home screen.
