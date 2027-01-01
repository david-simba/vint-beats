<div align="center">

<img src="assets/logo.png" alt="Vint" width="140"/>

# Vint

**Your music, without limits.**

A modern Android music app built with Jetpack Compose. Stream, download, and organize your favorite music — all in one place.

<br/>

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material3-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-26-orange?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![License](https://img.shields.io/badge/License-GPL--3.0--or--later-blue?style=for-the-badge)](LICENSE)

[![Ko-fi](https://img.shields.io/badge/Support%20on%20Ko--fi-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/davidsimbaec)
[![Download APK](https://img.shields.io/badge/Download%20APK-0097A7?style=for-the-badge&logo=android&logoColor=white)](https://github.com/david-simba/vint-beats/releases/latest)

</div>

---

## About

Vint is a music streaming and library app for Android. It streams audio using NewPipe Extractor as the primary source with a custom backend as fallback, and brings together an **AI DJ**, shared **Jam** listening rooms, **playlist import** from Spotify and YouTube Music, background downloads, offline playback, synced lyrics and a home screen widget — all in a dark, vintage-inspired UI.

Vint has no accounts and collects no personal data: your profile, favorites, playlists, downloads and listening stats live only on your device.

New releases and their notes are on the [Releases page](https://github.com/david-simba/vint-beats/releases).

---

<div align="center">
  <img src="assets/vint-portada.png" alt="Vint — Your music, without limits"/>
</div>

---

## Features

<div align="center">
  <img src="assets/vint-functions.png" alt="Home, player, synced lyrics and Explore"/>
</div>

### Listen

- **Streaming** — High-bitrate audio resolved on the device with NewPipe Extractor, with an automatic backend fallback
- **Full player** — Shuffle, repeat, seek, favorite, and a mini player that stays above the navigation bar
- **Synced lyrics** — Real-time scrolling lyrics, from the Vint backend with LRCLIB as fallback
- **Queue & history** — See what plays next, reorder or remove songs by dragging, and go back through what you played
- **Background playback** — Media notification, lock-screen and Bluetooth controls, and a **Now Playing widget** for the home screen
- **Now playing everywhere** — The song that is playing is highlighted with an accent title and animated equalizer bars in every list
- **Dynamic palette** — Headers and the player take their colors from the album art

### Discover

- **Home** — Quick-access tiles, a **For you** mix you can play in one tap, recently played albums, *The best of your artists*, *Fans also listen to*, your artists and artist radios
- **Search** — Songs, artists and albums, recent searches, and exploring by mood and genre
- **Artist pages** — A *Popular* card with the top songs, the full discography (albums, singles and EPs), a best-of mix and an artist radio
- **Albums, playlists, radios and mixes** — Each opens in its own screen with the cover, a vinyl record behind it and Play and Shuffle buttons

### Your library

- **Favorites** — Like a song to keep it one tap away
- **Playlists** — Create and edit your own, with custom covers and drag-to-reorder
- **Saved music** — Save albums, artists and mixes
- **Playlist import** — Bring your playlists from **Spotify** and **YouTube Music** with a preview, live progress and a result screen
- **Downloads** — Save songs as `.m4a` in a background queue that downloads one song at a time, with a single progress notification, and optionally download your favorites automatically
- **Offline mode** — An offline section on Home and clear no-connection states; downloaded songs play without a connection

### Together

- **Jam** — Listen at the same time with friends: create a room, share the code or link, and everyone can add songs and control playback
- **AI DJ** *(beta)* — An immersive screen with an animated hummingbird that picks songs from your favorite artists, speaks an intro, plays the set and talks between tracks. Ask for something specific or tap the hummingbird to change direction. The service depends on free AI models and can occasionally fail

### Yours

- **Profile** — Choose a robot avatar or your own photo and a display name; your avatar is one tap away on every main tab
- **Listening stats** — Your most played artists and songs, stored only on your device and only if you turn them on
- **Onboarding** — Five quick steps: welcome and profile, choose your artists, *For you*, import playlists and support Vint
- **In-app updates** — Vint tells you when a new version is available and installs it from the app
- **Language support** — English and Spanish

---

## Make it yours: styles and contributions

Vint is built so the way it looks can be extended by the community. A **style** is a complete skin made of three independent parts:

| Part | What it controls |
|---|---|
| Colors | The 15 semantic color tokens: background, cards, text, accent, gradients and more |
| Typography | The font of the whole app and, optionally, a separate font for large titles |
| Player layout | An entirely different design for the full-screen player, built on a stable contract |

Users pick a style in **Profile → Style** and it applies instantly across the app. Adding one means declaring a `VintStyle` and, if you want, a font and a player layout.

> **Status:** the style system is developed on the [`feat/implement-app-styles`](https://github.com/david-simba/vint-beats/tree/feat/implement-app-styles) branch and is not part of `main` yet. The step-by-step guide, with the **Futuristic** style as a working example, is
> [`docs/CONTRIBUTING_STYLES.md`](https://github.com/david-simba/vint-beats/blob/feat/implement-app-styles/docs/CONTRIBUTING_STYLES.md).

### Contributing

Contributions are welcome, from new styles and player layouts to fixes and features.

1. Fork the repository and create a topic branch (`feat/<topic>` or `fix/<topic>`).
2. Follow the conventions in [`docs/DEVELOPMENT.md`](docs/DEVELOPMENT.md): English identifiers, no comments in source, design tokens instead of raw values, strings in English and Spanish, and Conventional Commits.
3. Make sure `./gradlew :app:assembleDebug` passes and try the change on a device or emulator.
4. Open a pull request describing the change, with screenshots for anything visual.

Contributions are accepted under the project license (GPL-3.0-or-later). The Vint name, logo and artwork are not part of that license; see [`NOTICE.md`](NOTICE.md).

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin 2.4 |
| UI | Jetpack Compose, Material 3 |
| Architecture | Multi-module, MVVM (`ViewModel` + `StateFlow`) with a repository layer |
| Dependency Injection | Hilt |
| Database | Room |
| Preferences | DataStore |
| Networking | OkHttp + Gson |
| Audio Extraction | NewPipe Extractor |
| Media Playback | Media3 (ExoPlayer) + MediaSession, with a 200 MB audio cache |
| Image Loading | Coil, plus Palette for dynamic colors |
| Background work | WorkManager |
| Widget | Glance AppWidget |
| Navigation | Jetpack Navigation Compose |

Every dependency, its version and where it is used is listed in [`docs/LIBRARIES.md`](docs/LIBRARIES.md).

---

## Architecture

```
app/                # Application, DI wiring, NavGraph + Screen routes, DJ, Jam client, in-app updater
core/
├── model/          # Plain domain models shared by every module
├── common/         # Small shared helpers and contracts
├── designsystem/   # Theme tokens, fonts, reusable components, skeletons
├── ui/             # Shared Compose building blocks that need data
├── network/        # Backend, Jam and lyrics clients (OkHttp)
├── database/       # Room entities, DAOs and migrations
└── data/           # Repositories, downloads, stream resolution, preferences
feature/            # One module per screen area, independent of each other
├── home/
├── search/
├── album/
├── artist/
├── playlist/       # Playlists, radios, mixes and "For you"
├── library/        # Favorites, downloads, offline, playlists and import
├── player/         # Player, mini player, lyrics, queue, Jam room and widget
├── profile/        # Profile, stats, About, Terms, Privacy, Share, Report
└── onboarding/
build-logic/        # Convention plugins shared by all modules
```

Feature modules never depend on each other: they share only `core` modules, and `app` connects them. The player is isolated behind a small contract that `app` implements, so it knows nothing about the library, downloads or the network. The full picture, with diagrams, is in [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

---

## Streaming Architecture

Vint uses a hybrid streaming architecture designed for reliability and availability.

**Primary Source**

Stream extraction is handled on the device through [NewPipe Extractor](https://github.com/TeamNewPipe/NewPipeExtractor), allowing Vint to retrieve playable audio streams without relying on the official YouTube API. The catalog (search, artists, albums, mixes and radios) is served by the Vint backend.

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

## Getting started

```bash
git clone https://github.com/david-simba/vint-beats.git
cd vint-beats
./gradlew :app:assembleDebug
```

You need Android Studio, JDK 17 and the Android SDK 36. Point the app at a backend by setting `BACKEND_URL` in `local.properties`; the setup, build commands, release process and troubleshooting are in [`docs/DEVELOPMENT.md`](docs/DEVELOPMENT.md).

---

## Documentation

| Document | What it covers |
|---|---|
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Modules, layers, data sources, the player contract, navigation, downloads, Jam and the DJ |
| [`docs/LIBRARIES.md`](docs/LIBRARIES.md) | Every dependency with its version, module and purpose, plus maintenance notes |
| [`docs/DEVELOPMENT.md`](docs/DEVELOPMENT.md) | Environment, build, conventions, recipes, release and troubleshooting |
| [`CONTRIBUTING_STYLES.md`](https://github.com/david-simba/vint-beats/blob/feat/implement-app-styles/docs/CONTRIBUTING_STYLES.md) | Creating and contributing styles and player layouts (on the styles branch) |
| [`NOTICE.md`](NOTICE.md) | Copyright, brand assets and third-party licenses |

---

## Support

If you find Vint useful, consider supporting development:

[![Ko-fi](https://img.shields.io/badge/Support%20on%20Ko--fi-FF5E5B?style=for-the-badge&logo=ko-fi&logoColor=white)](https://ko-fi.com/davidsimbaec)

---

## Legal

Vint is free software, licensed under the **GNU General Public License v3.0 or later** (GPL-3.0-or-later). Copyright © 2027 David Simba. You may use, study, modify and redistribute it under the terms of that license; see [`LICENSE`](LICENSE) for the full text.

The license covers the source code. The Vint name, logo and brand artwork are **not** licensed for reuse: see [`NOTICE.md`](NOTICE.md) for what is excluded and for third-party licenses.

Third-party libraries used by Vint remain under their own licenses; the GPL requirement comes from NewPipe Extractor, which is GPL-3.0-or-later.

The application does not host, store, or distribute copyrighted audio content. Vint acts as a client that retrieves publicly available information and media streams from third-party sources.

All trademarks, music, artwork, and other copyrighted materials remain the property of their respective owners.

---

<div align="center">

Made by **[David Simba](https://vint-music.vercel.app/app)** · © 2027 Vint

</div>
