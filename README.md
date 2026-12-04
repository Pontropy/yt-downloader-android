<div align="center">

<img src="assets/icon.png" alt="YT Downloader Logo" width="100" style="margin-bottom: 12px;" />

# YT Downloader

### Fast, elegant and lightweight open-source Android downloader & offline media player for YouTube and YouTube Music.

[![Latest Release](https://img.shields.io/github/v/release/Pontropy/yt-downloader-android?style=for-the-badge&logo=github&color=10B981&labelColor=18181b)](https://github.com/Pontropy/yt-downloader-android/releases/latest)
[![Platform](https://img.shields.io/badge/Platform-Android%20(ARM64%20%7C%20ARMv7%20%7C%20x86__64)-blue?style=for-the-badge&logo=android&logoColor=white&color=0ea5e9&labelColor=18181b)](https://github.com/Pontropy/yt-downloader-android/releases/latest)
[![Tech Stack](https://img.shields.io/badge/Tech-Kotlin%20%7C%20Compose%20%7C%20Media3-8b5cf6?style=for-the-badge&logo=kotlin&logoColor=white&labelColor=18181b)](https://github.com/Pontropy/yt-downloader-android)
[![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge&color=22c55e&labelColor=18181b)](LICENSE)

<br/>

[📥 **Download Latest APK**](https://github.com/Pontropy/yt-downloader-android/releases/latest) • [📄 **Releases**](https://github.com/Pontropy/yt-downloader-android/releases) • 🖥️ **Desktop Edition (`YT Downloader`)**: *Private Testing*

<br/>

</div>

> [!IMPORTANT]
> **Project Moved & Unified (`v0.4.0+` Android & `v1.0.0+` Windows Desktop):** Development has moved to the unified repository **[Pontropy/yt-downloader](https://github.com/Pontropy/yt-downloader)**. Release **`v0.3.1`** here is a migration bridge that updates OTA downloads to pull future releases directly from `Pontropy/yt-downloader`.

---

## ✨ Overview

**YT Downloader** is a modern, privacy-focused open-source Android video & music downloader, YouTube discovery client, and offline/online media player. Powered by **Nothing OS** AMOLED black design by default (with 6 extra themes including Material You), it combines direct downloads up to **4K (2160p)** from **YouTube** and **YouTube Music**, channel subscriptions with WorkManager background checks, instant **1080p 60fps** online preview streaming before downloading, built-in video & author search with full channel profile pages, SponsorBlock ad-segment skipping, and a Media3 gesture player with multi-band EQ, subtitles, and a sleep timer.

Designed with a **Zero-Server / Local-First** philosophy: all probing, searching, channel browsing, subscription checks, and downloading happen directly on your device without intermediate servers. Your library, subscriptions, favorites, playlists, search history, custom quick tags, saved folders, and optional `cookies.txt` never leave your phone.

---

## 🚀 Key Features

- 🔎 **Built-In Search, Subscriptions & Author Profiles**:
  - Search directly across **YouTube**, **YT Music**, **Authors (Channels)**, and your **Subscriptions (`Подписки`)** feed without leaving the app.
  - **In-App Channel Subscriptions**: Subscribe to creators right from channel cards or profiles, browse a unified chronological subscriptions feed, and toggle per-channel auto-download.
  - **Scheduled Background Channel Checks (WorkManager)**: Automatically check subscribed channels every 12 or 24 hours (with optional Wi-Fi-only constraint), get Android notifications for new uploads, and optionally auto-enqueue new releases in 1080p.
  - **Expandable Search History Drawer & Customizable Quick Tags**: smoothly expands from the search bar and lets you add, rename, reorder, delete, or reset one-tap query chips.
  - **Author Header Cards & Channel Profiles**: matched channels display their profile banner ("header art"), avatar, handle, subscriber count, and verified badge; tapping opens the full channel profile with **Latest (`Новое`)** and **Popular (`Популярное`)** tabs.
  - **YouTube-Style Metadata**: rounded relative upload dates (days, weeks, months, years, and live status), view counts, and durations.
- ▶️ **Instant Online Streaming Preview (up to 1080p 60fps)**:
  - Tap any video thumbnail in Search, Subscriptions, or Channel Profiles to resolve and stream it immediately inside the built-in Media3 player (`MergingMediaSource` for 1080p/60fps DASH H.264/VP9 + M4A/Opus audio) without downloading first, with a one-tap Download button right in the player top bar.
- ✂️ **SponsorBlock Integration**:
  - Enable automatic sponsor segment removal (`--sponsorblock-remove sponsor`) globally in Settings or toggle it per download inside the format picker.
- 🔍 **Smart Format & Language Probing**: Instant pre-download inspection showing only qualities actually available for each video or track:
  - **Video (`.mp4`)**: `360p`, `720p`, `1080p`, `2K (1440p)`, `4K (2160p)`, and `Max MP4` with hardware-friendly `H.264` / `VP9` codec priority.
  - **Audio / YouTube Music**: `MP3`, `FLAC`, `M4A`, and `OPUS` with embedded cover artwork and metadata tags.
  - **Audio Track & Subtitle Control**: Choose original audio without forced auto-dubbing or pick any available dubbed language track (`ru`, `en`, `uk`, `es`, `de`, `fr`, `ja`, and more), plus automatic `.srt` subtitles.
- 📋 **Playlists, Concurrent Queue & Share Sheet**: Download full YouTube playlists or cherry-pick specific tracks, run 1–3 concurrent downloads, paste links automatically from clipboard, or share directly from YouTube via the Android Share Sheet (`ACTION_SEND`).
- 🎨 **Nothing OS Default Theme & Unified Rounded UI**: Ships with **Nothing OS** (true AMOLED black + signature Nothing Red accent) as the default theme and unified Material 3 rounded geometry across all screens, plus **Tokyo Night**, **Crimson Black**, **Material 3 Dark / Light**, **Matrix Cyber**, and **Material You Dynamic Color** (Android 12+).
- 🎚️ **Gesture Media Player, Immersive Fullscreen, Custom EQ & Subtitles**:
  - Powered by **AndroidX Media3 (ExoPlayer)** with video gestures (**double-tap left/right** to seek `±10s`, **double-tap center** play/pause, **left vertical swipe** for per-window brightness, **right vertical swipe** for media volume with on-screen HUD) and **immersive landscape fullscreen** with auto-hiding controls and automatic portrait restoration on exit.
  - Supports **Picture-in-Picture (PiP)**, playback speed control, shuffle/repeat, **live `.srt`/`.vtt` subtitle rendering**, a configurable **Sleep Timer**, and a built-in **Multi-Band Equalizer & Loudness Booster**.
  - Full offline media library with search, play-next queue, favorites, custom user playlists, and flexible export to public `Downloads` / `Movies` / `Music` or custom folders via Android SAF.
- 🔄 **In-App Updates (GitHub Releases)**: Check for new releases, read release notes, download updated APKs directly inside Settings, and update `yt-dlp` on-device.
- 🎧 **Native Android Foreground Services**:
  - Full **Android MediaSession** integration: persistent artwork, title, artist, and seekbar progress in the notification shade and lock screen.
  - Media button controls support for wired and Bluetooth headphones.
  - Dedicated background download service with live progress and speed notifications.
- 📱 **Edge-to-Edge & Gesture Navigation**: Built with safe-area insets accommodating punch-hole camera cutouts and system navigation gesture bars cleanly.
- 🔒 **Privacy-First & Clean**:
  - Zero advertisement banners or interruptions.
  - Zero telemetry, tracking, or analytical reporting.
  - Zero mandatory accounts or paid gates (optional local Netscape `cookies.txt` import only when YouTube requests sign-in).

---

## 📸 Screenshots

<div align="center">

<img src="assets/screenshots/home.png" width="210" alt="Download Screen" />
&nbsp;&nbsp;
<img src="assets/screenshots/search.png" width="210" alt="Search & Author Card Screen" />
&nbsp;&nbsp;
<img src="assets/screenshots/profile.png" width="210" alt="Author Profile Screen" />
&nbsp;&nbsp;
<img src="assets/screenshots/settings.png" width="210" alt="Settings Screen" />

</div>

---

## 📦 Download & Installation

Pre-built, ready-to-install Android packages are available directly from the **[Releases](https://github.com/Pontropy/yt-downloader-android/releases)** page:

| Platform | Package Format | Architecture | Download Link |
| :--- | :--- | :--- | :--- |
| **Android (8.0+)** | `APK` | `Universal (arm64-v8a + armeabi-v7a + x86_64 + x86)` | [**Download YT Downloader APK**](https://github.com/Pontropy/yt-downloader-android/releases/latest) |

> [!NOTE]
> When installing the APK manually outside of an app store, you may need to grant permission to "Install unknown apps" in your Android system security settings.

---

## 📄 License

This project is licensed under the open-source **MIT License**. See the [LICENSE](LICENSE) file for complete details.

<div align="center">
<sub>Crafted with ❤️ by <a href="https://github.com/Pontropy">Pontropy</a>.</sub>
</div>
