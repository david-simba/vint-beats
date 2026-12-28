# Architecture

Vint is a native Android music app written in Kotlin with Jetpack Compose. It streams music from YouTube Music, keeps a
local library (favorites, playlists, downloads, history), and adds social and AI features (Jam rooms, a DJ).

This document describes how the Android app is organized and how its main flows work. Library choices and versions are
in [LIBRARIES.md](LIBRARIES.md); build, release and contribution rules are in [DEVELOPMENT.md](DEVELOPMENT.md).

| | |
|---|---|
| Application id | `com.davidsimba.vintbeats` |
| Language / UI | Kotlin 2.4, Jetpack Compose (Material 3) |
| SDK levels | `minSdk 26`, `targetSdk 36`, `compileSdk 36` |
| JVM target | 17 |
| Build | Gradle (Kotlin DSL), version catalog, convention plugins in `build-logic` |
| DI | Hilt |
| Backend | Separate NestJS service (`vint-backend`) reached over HTTPS |

---

## 1. Big picture

```
┌───────────────────────────────────────────── Android app ─────────────────────────────────────────────┐
│                                                                                                        │
│   :app  (Application, MainActivity, NavGraph, DI wiring, DJ, Jam client, update installer)             │
│     │                                                                                                  │
│     ├── :feature:*   one module per area: home, search, album, artist, playlist, library,              │
│     │                profile, onboarding, player      (Compose screens + ViewModels + repositories)    │
│     │                                                                                                  │
│     └── :core:*      model · common · designsystem · ui · network · database · data                    │
│                                                                                                        │
└───────────────┬─────────────────────────────────────────────┬──────────────────────────┬──────────────┘
                │ HTTPS (OkHttp)                              │ on-device                │ HTTPS
        ┌───────▼────────┐                          ┌─────────▼─────────┐        ┌───────▼───────┐
        │ Vint backend   │                          │ NewPipe Extractor │        │ LRCLIB        │
        │ (NestJS)       │                          │ (stream URLs)     │        │ (lyrics)      │
        └────────────────┘                          └───────────────────┘        └───────────────┘
```

Three ideas shape the whole codebase:

1. **Feature modules are independent of each other.** A feature never depends on another feature. They share only
   `:core:*` modules, and `:app` is the only place that knows all of them and connects them (navigation, DI bindings).
2. **State flows down, events flow up.** Each screen has a `ViewModel` that exposes immutable state as `StateFlow`;
   composables render it and report user actions back as callbacks.
3. **The player is isolated behind a contract.** `:feature:player` does not know the library, downloads or the network.
   It talks to small interfaces, and `:app` provides the implementations.

---

## 2. Modules

### 2.1 Dependency graph

```mermaid
graph TD
    app[":app"]

    subgraph feature
        player[":feature:player"]
        home[":feature:home"]
        search[":feature:search"]
        album[":feature:album"]
        artist[":feature:artist"]
        playlist[":feature:playlist"]
        library[":feature:library"]
        profile[":feature:profile"]
        onboarding[":feature:onboarding"]
    end

    subgraph core
        ui[":core:ui"]
        data[":core:data"]
        network[":core:network"]
        database[":core:database"]
        designsystem[":core:designsystem"]
        common[":core:common"]
        model[":core:model"]
    end

    app --> feature
    app --> core
    feature --> ui
    feature --> designsystem
    feature --> common
    ui --> data
    ui --> designsystem
    data --> network
    data --> database
    data --> common
    network --> model
    database --> model
    common --> model
    designsystem --> model
    data --> model
```

`:feature:player` is the only feature that does **not** declare `:core:data`; see [section 5](#5-the-player).

### 2.2 What each module owns

| Module | Responsibility |
|---|---|
| `:app` | `VintBeatsApp` (Hilt application, NewPipe init), `MainActivity`, the single `NavGraph`, `Screen` routes, bottom bar, DI bindings that implement the player contract, the DJ screen, the Jam client, and the in-app updater UI. |
| `:core:model` | Plain Kotlin data classes shared everywhere: `Track`, `Album`, `Artist`, `PlaylistDetail`, `LyricLine`, `SavedTrack`, `RecentTrack`, `HomeSection`, `DjSession`, `JamRoom`… No Android dependencies. |
| `:core:common` | Small cross-cutting helpers: `Connectivity`, `SnackbarController`, `QueueController`, `TrackCollection` (a list of tracks that opens as a screen: radio, mix, "For you"), the image-crop contract. |
| `:core:designsystem` | Theme tokens (`VintTheme.colors`, `Spacing`, `Radius`, `TextSize`), fonts, and reusable components: track cards, collection header with the spinning vinyl, skeletons, buttons, avatar, bottom sheets, equalizer bars. |
| `:core:ui` | Compose-aware building blocks shared by features that need data: `CollectionPlaybackState` (which track is active/playing), `TrackActionsViewModel` (favorite, download, add to playlist), `ProfileAvatar`. |
| `:core:network` | `BackendService` (REST client for the Vint backend), `JamService` (REST + server-sent events), `LrcLibService` (lyrics fallback), OkHttp wiring (`NetworkModule`). |
| `:core:database` | Room database `VintBeatsDatabase` (version 4), entities, DAOs and migrations. |
| `:core:data` | Repositories and the logic around them: library, downloads (WorkManager), stream resolution (NewPipe), search, recents, listening stats, playlist import, app update check, and DataStore preferences. |
| `:feature:*` | One user-facing area each. See [section 3](#3-feature-modules). |

### 2.3 Build logic

Convention plugins in `build-logic/convention` keep module build files tiny:

| Plugin id | Applies |
|---|---|
| `vint.android.library` | Android library + Kotlin, `compileSdk 36`, `minSdk 26`, Java/Kotlin 17 |
| `vint.android.compose` | Compose compiler plugin, BOM, UI, Material 3, tooling |
| `vint.android.hilt` | KSP + Hilt and its compiler |
| `vint.android.feature` | Library + Compose + Hilt + core-ktx, lifecycle, `hilt-navigation-compose` |

A feature module's `build.gradle.kts` is therefore only a namespace and its project dependencies.

---

## 3. Feature modules

Every feature follows the same internal shape (the folders it needs, no more):

```
feature/<name>/src/main/java/com/davidsimba/vintbeats/feature/<name>/
├── data/      Repository interface + implementation + Hilt module (only if the feature has its own data)
├── domain/    Use-case style logic and small domain types (only in home and search)
└── ui/
    ├── <Name>Screen.kt       composable, stateless apart from UI-only state
    ├── <Name>ViewModel.kt    @HiltViewModel, exposes StateFlow
    ├── <Name>UiState.kt      sealed/data state: Loading · Success · Error
    └── components/           composables used only by this screen
```

| Feature | Screens |
|---|---|
| `home` | Home feed: quick access tiles, "For you" card, recently played, personalized playlists per artist, radios |
| `search` | Explore categories, active search with recent searches, results (songs, artists, albums) |
| `album`, `artist` | Album detail; artist page (Popular, discography with "See all", mixes and radio) |
| `playlist` | Remote playlists and `TrackCollectionScreen` (radio, mixes, "For you") with the vinyl header |
| `library` | Library home, Favorites, Downloads, Offline, user playlists (create, edit, add songs), import from Spotify or YouTube Music |
| `profile` | Profile, settings, stats, about, terms, privacy, share, report a problem, updates |
| `onboarding` | First-run flow: welcome (name, avatar), pick favorite artists, "For you" preview, import playlists, support |
| `player` | Full player, mini player, lyrics, queue, Jam room screen, playback service, home-screen widget |

A `ViewModel` calls repositories (interfaces from its own `data/` or from `:core:data`) and maps results to a `UiState`.
Screens collect state with `collectAsStateWithLifecycle()`.

---

## 4. Data layer

### 4.1 Sources of truth

| Data | Where it lives | Access |
|---|---|---|
| Favorites, downloaded files, user playlists, saved albums/artists/mixes, recents, listening stats | **Room** (`VintBeatsDatabase`) | DAOs → repositories in `:core:data` |
| Profile name, avatar, onboarding flag, "auto-download favorites", "analytics enabled", "cover as background" | **DataStore** (`OnboardingPreferences`) | `Flow` properties and `suspend` setters |
| Catalog: search, artists, albums, mixes, radios, home feed, categories, lyrics | **Backend** (`BackendService`) | REST, JSON parsed into `:core:model` types |
| Playable audio URL | **NewPipe Extractor** on the device, with the backend `/stream/{id}` proxy as fallback | `YouTubeStreamService` |
| Audio bytes already played | **ExoPlayer `SimpleCache`**, 200 MB LRU in `cacheDir/audio_cache` | Media3 `CacheDataSource` |
| Downloaded songs | Files in the app's internal storage (`filesDir`), tracked in Room (`SavedTrackEntity`) | `TrackRepository` |

Room tables: `saved_tracks`, `playlists` and `playlist_track_cross_ref`, `saved_albums`, `saved_artists`, `saved_mixes`,
`recently_played`, `recently_played_albums`, `recent_collections` and `listening_stats`. Schema changes are handled by
explicit migrations (`MIGRATION_1_2` … `MIGRATION_3_4`); `exportSchema` is off.

### 4.2 Network

`BackendService` is the single entry point to the Vint backend. It runs requests on `Dispatchers.IO` and parses JSON into
model types. Endpoints it calls:

| Area | Paths |
|---|---|
| Search | `/search/songs`, `/search/albums`, `/search/artists` (`?q=&limit=`) |
| Artist | `/artist/{id}`, `/artist/{id}/discography`, `/artist/{id}/singles`, `/artist/{id}/songs` |
| Album, queue | `/album/{id}`, `/queue/{videoId}` |
| Explore | `/explore`, `/explore/{categoryId}`, `/playlist/{id}` |
| Home | `/home/mix/{artistId}`, `/home/radio/{artistId}` |
| Lyrics | `/lyrics?title=&artist=` |
| Import | `/spotify/playlist?url=` |
| DJ | `/dj/session`, `/dj/next` |
| Updates | `/app/version?current=` |
| Streaming fallback | `/stream/{videoId}` (used as a URL, not through `BackendService` requests) |

The `YouTube*Service` classes in `:core:network` (`YouTubeSearchService`, `YouTubeArtistService`,
`YouTubeAlbumService`, `YouTubeQueueService`, `YouTubeLyricsService`) are thin facades over `BackendService`. Repositories
depend on those facades, not on the backend client directly.

The backend URL is a build-time constant: `BuildConfig.BACKEND_URL`, set from `local.properties` (see
[DEVELOPMENT.md](DEVELOPMENT.md)) and injected by `AppConfigModule`. `NetworkModule` provides two OkHttp clients (one
for the backend, one for YouTube Music requests), a logging interceptor and the Coil `ImageLoader`.

Lyrics resolve in two steps: the backend first, then LRCLIB, returning time-synced `LyricLine`s.

### 4.3 Repositories

Repositories are interfaces with an `*Impl`, bound in Hilt modules (`TrackDataModule`, `SearchModule`, `ImportModule`,
`AlbumModule`, …). Notable ones:

- `TrackRepository`: favorites, downloads state, saved tracks, offline playback paths.
- `PlaylistRepository`, `SavedAlbumRepository`, `SavedArtistRepository`, `SavedMixRepository`: the user's library.
- `RecentlyPlayedRepository`, `RecentlyPlayedAlbumsRepository`, `RecentCollectionsRepository`: history for Home and Library.
- `ListeningStatsRepository`: per-song and per-artist listening time, stored only on the device and only when enabled.
- `ImportRepository` (`RoutingImportRepository` → Spotify or YouTube Music): imports a public playlist by link.
- `AppUpdateRepository`: checks the latest version with the backend, downloads the APK and exposes its state.

### 4.4 Downloads

```
UI ──▶ TrackActionsViewModel ──▶ DownloadScheduler.enqueueAll(tracks)
                                     │  WorkManager unique chain "download_queue", APPEND_OR_REPLACE
                                     ▼
                              DownloadWorker (one per track, runs in order)
                                     │  setForeground → ONE notification "N of M"
                                     ▼
                              TrackDownloader ─▶ file in app storage ─▶ Room (SavedTrackEntity)
```

- Albums and playlists are queued as a **sequential chain**, so only one song downloads at a time and a failure does not
  break the chain.
- Constraint: network connected. Progress is published through `DownloadProgressStore`; UI shows per-collection counters.
- On app start, `VintBeatsApp` calls `resetStuckDownloads()` to recover tracks left mid-download by a process death.

### 4.5 Listening stats and privacy

`PlaybackViewModel` reports listening time only while the `analytics_enabled` preference is on; `AppPlaybackObserver` then
records it in Room through `ListeningStatsRepository`. Stats are never sent anywhere: they stay on the device.

---

## 5. The player

The player is the most self-contained part of the app.

```
:feature:player                                        :app
┌────────────────────────────────────┐        ┌───────────────────────────────────┐
│ PlayerScreen ─ ClassicPlayerLayout │        │ PlayerBindings.kt (Hilt @Binds)   │
│ MiniPlayer · Lyrics · Queue · Jam  │        │  AppStreamResolver  → NewPipe     │
│ PlaybackViewModel                  │  uses  │  AppLyricsProvider  → backend     │
│   │                                │ ─────▶ │  AppUpNextProvider  → backend     │
│   ▼                                │ contract│ AppArtistLookup     → backend     │
│ PlaybackService (MediaSessionService)       │  AppPlayerLibrary   → TrackRepo   │
│   └─ ExoPlayer + SimpleCache       │        │  AppPlayerSettings  → DataStore   │
│ NowPlayingWidget (Glance)          │        │  AppPlaybackObserver→ stats/recents│
└────────────────────────────────────┘        └───────────────────────────────────┘
```

`feature/player/.../contract/PlayerContract.kt` defines the interfaces the player needs:

| Interface | Purpose |
|---|---|
| `StreamResolver` | `resolve(trackId)` → playable URL; `prefetch`; `invalidate` |
| `LyricsProvider` | time-synced lyrics for a title and artist |
| `UpNextProvider` | the automatic queue after the current track |
| `ArtistLookup` | resolve an artist id from a name, for "go to artist" |
| `PlayerLibrary` | favorite status, toggle favorite, request a download, local file path |
| `PlayerSettings` | "cover as background", analytics flag |
| `PlaybackObserver` | callbacks when a track starts or is listened to |
| `JamClient` (`JamClient.kt`) | create, join, command and observe a Jam room |

`:app` implements them in `PlayerBindings.kt` and `BackendJamClient.kt`, so the player can be changed or tested without
the rest of the app.

Key mechanics:

- **Service.** `PlaybackService` is a Media3 `MediaSessionService` hosting the `ExoPlayer` and `MediaSession`. It owns the
  media notification and keeps playback alive in the background.
- **Stream resolution.** The URL is resolved just in time by `StreamResolver` (NewPipe, falling back to the backend
  proxy), prefetched for the next track, and invalidated if playback fails.
- **Cache.** Audio is cached under the track id as the custom cache key, so `AudioCacheIndex` can answer "is this song
  fully cached?" for offline-aware UI.
- **Offline.** Downloaded files play from disk; the Offline screen lists what plays without a connection.
- **Queue.** Queue reordering uses `reorderable`. In a Jam room reordering is disabled (`canReorderQueue = false`).
- **UI state.** `PlayerScreen` builds `PlayerUiState` and `PlayerActions` and hands them to a layout composable, so a
  layout never touches the `ViewModel` directly.
- **Widget.** `NowPlayingWidget` (Jetpack Glance) mirrors the current track and offers play/pause, next and previous.
  Its buttons send intents to `PlaybackService` (`ACTION_PLAY_PAUSE`, `ACTION_SKIP_NEXT`, `ACTION_SKIP_PREVIOUS`).

---

## 6. Navigation

One `NavHost` in `:app` (`navigation/NavGraph.kt`). Routes are declared once as a sealed class in `Screen.kt`, each with
a route-builder that URL-encodes its arguments:

```kotlin
data object Album : Screen("album/{browseId}") { fun route(browseId: String) = "album/${Uri.encode(browseId)}" }
```

- **Tabs** (bottom bar): Home, Search, Jam, DJ, Library. Tapping a tab pops back to its root if it is already on the back
  stack, otherwise navigates to it with `saveState` and `restoreState`.
- **Detail routes** (`Artist`, `Album`, `Playlist`, `Collection`, `UserPlaylist`, …) are pushed on top of the tabs.
- **Player** is its own route; the **mini player** sits above the bottom bar and is hidden on the player, profile, stats,
  about and other full-screen routes.
- Features expose lambdas (`onAlbumSelected`, `onProfileClick`, …); only `NavGraph` turns them into routes, which is what
  keeps features independent.
- `MainActivity` also routes intent extras from notifications into the graph: tapping the media notification opens the
  player and tapping the download notification opens Downloads. The manifest declares no deep-link filters.

---

## 7. Dependency injection

Hilt, single `SingletonComponent` scope for infrastructure:

- `NetworkModule` (OkHttp clients, logging, image loader), `DatabaseModule` (Room + DAOs), `CacheModule` (ExoPlayer `SimpleCache`,
  `CacheDataSource.Factory`), `AppConfigModule`, and one module per repository group.
- `@HiltViewModel` for every screen `ViewModel`; screens obtain them with `hiltViewModel()`.
- `@HiltWorker` for `DownloadWorker`; `VintBeatsApp` provides the `HiltWorkerFactory` to WorkManager.
- The player contract is bound with `@Binds` in `:app`.

---

## 8. Cross-cutting concerns

**Theming and design tokens.** Screens never use raw values. Colors come from `VintTheme.colors`, spacing from
`Spacing`, corners from `Radius` and font sizes from `TextSize`. Reusable pieces (`TrackCard`, `CollectionHeader`,
skeleton blocks, `NowPlayingBars`) live in `:core:designsystem`.

**Loading states.** Each screen has a skeleton that mirrors its final layout (`CollectionSkeleton`, `QuickMixSkeleton`,
…) instead of a spinner.

**"Now playing" state.** `CollectionPlaybackState` (in `:core:ui`) answers `isActive(trackId)` and `isPlaying(trackId)`
and is passed to lists, so the active row shows an accent title and animated bars in every list.

**Connectivity.** `Connectivity` exposes the online state; `MainActivity` provides it to the tree and screens such as
Home and Search retry automatically when the connection returns. The Offline screen lists what plays without a connection.

**Localization.** English (`values/`) and Spanish (`values-es/`). Every user-facing string exists in both.

**App updates.** `AppUpdateRepository` asks the backend for the latest version, shows a dialog or a Profile entry, downloads
the APK with progress, and hands it to the system installer through `ApkInstaller` and a `FileProvider`
(`REQUEST_INSTALL_PACKAGES`).

**DJ (beta).** `DjViewModel` requests a session from the backend (`/dj/session`, then `/dj/next` to continue). A
`DjSession` carries an `intro`, a list of `DjItem`s, an `outro` and a `fallback` flag. The tracks play through the normal
player and the DJ speaks the text with Android `TextToSpeech` (`DjSpeaker`). The backend builds sessions with AI models. It is labeled BETA in the UI because the service depends on free AI models and can fail.

**Jam.** A room is a server-side queue. The client creates a room (or joins with a code or link), sends commands over REST and listens to
server-sent events at `/jam/{id}/events`; `BackendJamClient` adapts this to the player's `JamClient` contract.

---

## 9. Permissions and components

| Permission | Why |
|---|---|
| `INTERNET`, `ACCESS_NETWORK_STATE` | Streaming, API calls, connectivity |
| `POST_NOTIFICATIONS` | Media and download notifications |
| `FOREGROUND_SERVICE`, `..._MEDIA_PLAYBACK` | Background playback |
| `FOREGROUND_SERVICE_DATA_SYNC` | Downloads in the foreground |
| `REQUEST_INSTALL_PACKAGES` | Installing downloaded updates |

The manifest declares `PlaybackService`, the download worker's foreground service type (`dataSync`), a `FileProvider`
for the APK installer and the widget receiver. `usesCleartextTraffic` is enabled so debug builds can reach a local
backend over HTTP.

---

## 10. Where to look for…

| I want to… | Start at |
|---|---|
| Add or change an API call | `core/network/.../BackendService.kt` |
| Change what is stored locally | `core/database/` (entity, DAO, **migration**, bump `version`) |
| Change playback behavior | `feature/player/.../PlaybackViewModel.kt`, `PlaybackService.kt` |
| Change how a stream is found | `core/data/.../stream/YouTubeStreamService.kt`, `app/.../player/PlayerBindings.kt` |
| Change downloads | `core/data/.../download/` |
| Add a route or a tab | `app/.../navigation/Screen.kt`, `NavGraph.kt`, `navbar/BottomNavBar.kt` |
| Change colors, spacing or text sizes | `core/designsystem/.../theme/` |
| Add a reusable component | `core/designsystem/.../components/` |
