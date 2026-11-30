<div align="center">

<img src="assets/icon.png" alt="YT Downloader Logo" width="100" style="margin-bottom: 12px;" />

# YT Downloader

### Fast, elegant and lightweight open-source Android downloader & offline media player for YouTube and YouTube Music.

[![Latest Release](https://img.shields.io/github/v/release/Pontropy/yt-downloader-android?style=for-the-badge&logo=github&color=10B981&labelColor=18181b)](https://github.com/Pontropy/yt-downloader-android/releases/latest)
[![Platform](https://img.shields.io/badge/Platform-Android%20(ARM64%20%7C%20ARMv7%20%7C%20x86__64)-blue?style=for-the-badge&logo=android&logoColor=white&color=0ea5e9&labelColor=18181b)](https://github.com/Pontropy/yt-downloader-android/releases/latest)
[![Tech Stack](https://img.shields.io/badge/Tech-Kotlin%20%7C%20Compose%20%7C%20Media3-8b5cf6?style=for-the-badge&logo=kotlin&logoColor=white&labelColor=18181b)](https://github.com/Pontropy/yt-downloader-android)
[![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge&color=22c55e&labelColor=18181b)](LICENSE)

<br/>

[📥 **Download Latest APK**](https://github.com/Pontropy/yt-downloader-android/releases/latest) • [📄 **Releases**](https://github.com/Pontropy/yt-downloader-android/releases)

<br/>

</div>

---

## ✨ Overview

**YT Downloader** is a modern, privacy-focused open-source Android video & music downloader, YouTube discovery client, and offline media player. Powered by **Nothing OS** AMOLED black design by default (with 6 extra themes including Material You), it combines direct downloads up to **4K (2160p)** from **YouTube** and **YouTube Music**, built-in video & author search with full channel profile pages, an organized offline library with custom playlists, and a Media3 player with custom multi-band EQ, subtitles, and a sleep timer.

Designed with a **Zero-Server / Local-First** philosophy: all probing, searching, channel browsing, and downloading happen directly on your device without intermediate servers. Your library, favorites, playlists, search history, custom quick tags, saved folders, and optional `cookies.txt` never leave your phone.

---

## 🚀 Key Features

- 🔎 **Built-In Search & Author Profiles**:
  - Search directly across **YouTube**, **YT Music**, and **Authors (Channels)** without leaving the app.
  - **Expandable Search History Drawer**: smoothly drops down from the search bar when focused/typed and auto-collapses when submitting or scrolling.
  - **Customizable Quick Query Tags**: one-tap custom query chips beneath the search bar with a built-in editor (add, rename, reorder, delete, or reset tags).
  - **Author Header Cards & Channel Profiles**: matched channels display their profile banner ("header art"), avatar, handle, subscriber count, and verified badge; tapping opens the full channel profile with **Latest (`Новое`)** and **Popular (`Популярное`)** tabs.
  - **YouTube-Style Metadata**: rounded relative upload dates (days, weeks, months, years, and live status), view counts, and durations parsed reliably from both modern and classic YouTube layouts.
- 🔍 **Smart Format & Language Probing**: Instant pre-download inspection showing only qualities actually available for each video or track:
  - **Video (`.mp4`)**: `360p`, `720p`, `1080p`, `2K (1440p)`, `4K (2160p)`, and `Max MP4` with hardware-friendly `H.264` / `VP9` codec priority.
  - **Audio / YouTube Music**: `MP3`, `FLAC`, `M4A`, and `OPUS` with embedded cover artwork and metadata tags.
  - **Audio Track & Subtitle Control**: Choose original audio without forced auto-dubbing or pick any available dubbed language track (`ru`, `en`, `uk`, `es`, `de`, `fr`, `ja`, and more), plus automatic `.srt` subtitles.
- 📋 **Playlists, Concurrent Queue & Share Sheet**: Download full YouTube playlists or cherry-pick specific tracks, run 1–3 concurrent downloads, paste links automatically from clipboard, or share directly from YouTube via the Android Share Sheet (`ACTION_SEND`).
- 🎨 **Nothing OS Default Theme & Unified Rounded UI**: Ships with **Nothing OS** (true AMOLED black + signature Nothing Red accent) as the default theme and unified Material 3 rounded geometry across all screens, plus **Tokyo Night**, **Crimson Black**, **Material 3 Dark / Light**, **Matrix Cyber**, and **Material You Dynamic Color** (Android 12+).
- 🎚️ **Offline Media Player, Custom EQ & Subtitles**:
  - Powered by **AndroidX Media3 (ExoPlayer)** with video & background audio playback, **Picture-in-Picture (PiP)**, playback speed control, shuffle/repeat, **live `.srt`/`.vtt` subtitle rendering**, and a configurable **Sleep Timer** (countdown or stop after current track).
  - Built-in **Multi-Band Equalizer & Loudness Booster** with presets (*Normal, Bass Boost, Vocal, Rock, Electronic*) plus custom band sliders.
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
