<div align="center">

<img src="assets/logo.png" alt="Vint" width="140"/>

# Vint

**Your music, without limits.**

A modern Android music app built with Jetpack Compose. Stream, download, and organize your favorite music — all in one place.

<br/>

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material3-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-26-orange?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)

[![Ko-fi](https://img.shields.io/badge/Support%20on%20Ko--fi-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/davidsimbaec)
[![Download APK](https://img.shields.io/badge/Download%20APK-0097A7?style=for-the-badge&logo=android&logoColor=white)](https://github.com/david-simba/vint-beats/releases/latest)

</div>

---

## About

Vint is a music streaming and library app for Android. It streams audio using NewPipe Extractor as the primary source with a custom backend as fallback, and now comes with an **AI DJ**, **playlist import** from Spotify and YouTube Music, offline downloads, synced lyrics and a home screen widget — all in a redesigned, dark, vintage-inspired UI.

Vint has no accounts and collects no personal data: your profile, favorites, playlists and downloads live only on your device.

---

<div align="center">
  <img src="assets/vint-portada.png" alt="Vint — Your music, without limits"/>
</div>

---

## What's new

The app was redesigned from the ground up and gained several big features:

- **New look** — new hummingbird logo and launcher icon, new bottom navigation icons, and redesigned Home, Search, Library, Profile, Edit profile, About and Terms screens
- **AI DJ** — an immersive screen with an animated hummingbird that picks songs from your favorite artists, reads an intro, plays the set and talks between tracks. Tap the hummingbird to change direction, or ask for something specific
- **Playlist import** — bring your playlists from **Spotify** and **YouTube Music** with a preview, live progress and a result screen
- **New onboarding** — five steps: welcome and profile, choose your artists, For you, import playlists, and support Vint
- **Offline mode** — an offline playlist on Home, no-connection states and an audio cache by track
- **Background downloads** — powered by WorkManager, with a progress notification and a failure alert
- **Mini player** — the DJ hummingbird opens the DJ screen, and the progress bar has a thumb
- **Profile** — slides in from the left, with Share Vint, Report a problem, Privacy policy and Terms & Conditions pages
- **Home** — "The best of your artists" and "Fans also listen to" playlist cards, plus your artists and radio

---

## Features

<div align="center">
  <img src="assets/vint-functions.png" alt="Home, player, synced lyrics and Explore"/>
</div>

- **AI DJ** — Songs picked for you, with spoken intros and outros between tracks
- **Playlist import** — From Spotify and YouTube Music, song by song
- **Search** — Find tracks, artists and albums, and explore by mood and genre
- **Streaming** — High-bitrate audio via NewPipe Extractor with backend fallback
- **Downloads** — Save songs offline in `.m4a` format with real-time progress, in the background
- **Offline mode** — Offline playlist and clear no-connection states
- **Favorites** — Mark and access your favorite tracks instantly
- **Playlists** — Create and manage personal playlists with custom covers
- **Synced Lyrics** — Real-time scrolling lyrics via LrcLib
- **Queue & History** — Full playback queue management with shuffle and history
- **Home Screen Widget** — Now Playing widget with media controls
- **Equalizer** — System equalizer integration
- **Auto-download Favorites** — Automatically download songs when favorited
- **Dynamic Palette** — UI accent colors extracted from album art
- **Profile** — Personalized profile with avatar or photo and display name
- **Language Support** — Available in English and Spanish

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin 2.0 |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM + Clean Architecture |
| Dependency Injection | Hilt |
| Database | Room |
| Preferences | DataStore |
| Networking | Retrofit + OkHttp |
| Audio Extraction | NewPipe Extractor |
| Media Playback | Media3 (ExoPlayer) + MediaSession + custom streaming backend |
| Image Loading | Coil |
| Security | AndroidX Security Crypto |
| Background work | WorkManager |
| Widget | Glance AppWidget |
| Navigation | Jetpack Navigation Compose |

---

## Architecture

```
app/                # Application, DI setup, NavGraph + Screen routes, DJ screen
core/
├── common/         # Shared utilities
├── data/           # Repositories
├── database/       # Room
├── designsystem/   # Theme, shared components and resources
├── model/          # Domain models
├── network/        # Retrofit / OkHttp
└── ui/             # Shared UI building blocks
feature/            # One module per screen area
├── home/
├── search/
├── player/
├── library/        # Library, playlists and playlist import
├── album/
├── artist/
├── playlist/
├── profile/        # Profile, About, Terms, Privacy, Share, Report
└── onboarding/
```

Each feature follows the pattern: `data` → `domain` → `ui`, with Hilt injecting dependencies across layers.

---

## Streaming Architecture

Vint uses a hybrid streaming architecture designed for reliability and availability.

**Primary Source**

Audio metadata and stream extraction are handled through [NewPipe Extractor](https://github.com/TeamNewPipe/NewPipeExtractor), allowing Vint to retrieve playable audio streams without relying on the official YouTube API.

**Fallback Backend**

When extraction fails, rate limits are reached, or a stream becomes unavailable, Vint automatically falls back to a custom backend service that resolves and delivers alternative stream sources. This improves playback reliability and reduces interruptions for users.

> **Note:** The fallback backend is experimental and may change, be replaced, or become temporarily unavailable as the project evolves.

**Download Pipeline**

Downloads are processed through the same streaming infrastructure and stored locally in `.m4a` format, enabling offline playback while preserving metadata and artwork when available.

This architecture allows Vint to balance independence, performance, and resilience while keeping the user experience seamless.

```
User
  │
  ▼
Vint App
  │
  ├── NewPipe Extractor ──── Primary stream source
  │       │
  │       └── (on failure)
  │
  └── Custom Backend ──────── Fallback stream source
          │
          └── Stream Resolution → Audio Playback / Download
```

---

## Support

If you find Vint useful, consider supporting development:

[![Ko-fi](https://img.shields.io/badge/Support%20on%20Ko--fi-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/davidsimbaec)

---

## Legal

Vint is free software, licensed under the **GNU General Public License v3.0 or later** (GPL-3.0-or-later). Copyright © 2026 David Simba. You may use, study, modify and redistribute it under the terms of that license; see [`LICENSE`](LICENSE) for the full text.

The license covers the source code. The Vint name, logo and brand artwork are **not** licensed for reuse: see [`NOTICE.md`](NOTICE.md) for what is excluded and for third-party licenses.

Third-party libraries used by Vint remain under their own licenses; the GPL requirement comes from NewPipe Extractor, which is GPL-3.0-or-later.

The application does not host, store, or distribute copyrighted audio content. Vint acts as a client that retrieves publicly available information and media streams from third-party sources.

All trademarks, music, artwork, and other copyrighted materials remain the property of their respective owners.

---

<div align="center">

Made by **[David Simba](https://vint-music.vercel.app/app)** · © 2026 Vint

</div>
