# Libraries and tooling

Every third-party dependency of the Android app, why it is there and where it is used. Versions are the ones in
`gradle/libs.versions.toml` (the single source of truth) unless noted. See [ARCHITECTURE.md](ARCHITECTURE.md) for how the
pieces fit together.

---

## 1. Toolchain

| Tool | Version | Notes |
|---|---|---|
| Kotlin | 2.4.21 | JVM target 17; Compose compiler plugin ships with Kotlin |
| Android Gradle Plugin | 8.13.2 | |
| Gradle (wrapper) | 8.14.3 | Kotlin DSL and a version catalog |
| KSP | 2.3.16 | Annotation processing for Hilt and Room |
| Java | 17 | `sourceCompatibility` / `targetCompatibility` |
| ktlint Gradle plugin | 14.2.0 (`org.jlleitschuh.gradle.ktlint`) | Applied to every module; rules are in `.editorconfig` |
| Android SDK | `compileSdk 36`, `targetSdk 36`, `minSdk 26` | Android 8.0+ |

Convention plugins live in `build-logic/convention` (`vint.android.library`, `.compose`, `.hilt`, `.feature`).

---

## 2. Runtime libraries

### 2.1 UI

| Library | Version | Modules | Used for |
|---|---|---|---|
| Jetpack Compose BOM | 2024.09.00 | all UI modules | Pins `ui`, `ui-graphics`, `ui-tooling(-preview)`, `material3`, `material-icons-extended` |
| Material 3 | via BOM | app, designsystem, features | Components base; screens are styled through the project's own tokens (`VintTheme`) |
| Material Icons Extended | via BOM | designsystem, player, app | Icon set |
| Activity Compose | 1.13.0 | app, common, player | `setContent`, back handling, activity result contracts |
| Navigation Compose | 2.7.7 | app | The single `NavHost` and typed route builders |
| Lifecycle Runtime KTX | 2.10.0 | app, features, ui | Lifecycle-aware state collection |
| Core KTX | 1.18.0 | app, designsystem, features | Android extensions |
| Core SplashScreen | 1.0.1 (declared in `app/build.gradle.kts`) | app | Launch screen API |
| Coil Compose | 2.6.0 | app, network, designsystem, artist, home, library, onboarding, player, profile, search | Image loading and caching (covers, avatars, thumbnails) |
| AndroidX Palette | 1.0.0 | designsystem, player | Dominant color from album art for headers and the player background |
| Android Image Cropper (`com.vanniktech`) | 4.6.0 | common, app | Cropping profile photos and playlist covers |
| Reorderable (`sh.calvin.reorderable`) | 2.4.0 | player | Drag-to-reorder in the queue and when editing a playlist |
| Jetpack Glance (`appwidget`, `material3`) | 1.1.0 | player | The "Now playing" home-screen widget |

### 2.2 Media

| Library | Version | Used for |
|---|---|---|
| Media3 ExoPlayer | 1.4.1 | Audio playback engine inside `PlaybackService` |
| Media3 Session | 1.4.1 | `MediaSessionService`, media notification, lock-screen and Bluetooth controls |
| Media3 DataSource | 1.4.1 | `CacheDataSource` with a custom HTTP data source |
| Media3 Database | 1.4.1 | `StandaloneDatabaseProvider` backing the `SimpleCache` (200 MB LRU audio cache) |

### 2.3 Dependency injection and background work

| Library | Version | Used for |
|---|---|---|
| Hilt (`hilt-android`, compiler) | 2.61 | Dependency injection (see note on plugin version in [section 5](#5-maintenance-notes)) |
| Hilt Gradle plugin | 2.58 | Applied through `vint.android.hilt` |
| AndroidX Hilt Navigation Compose | 1.2.0 | `hiltViewModel()` in composables |
| AndroidX Hilt Work + compiler | 1.2.0 | `@HiltWorker` for `DownloadWorker` |
| WorkManager (`work-runtime-ktx`) | 2.9.1 | The sequential download queue and its foreground notification |

### 2.4 Persistence

| Library | Version | Used for |
|---|---|---|
| Room (`runtime`, `ktx`, `compiler`) | 2.8.5 | Local database: favorites, downloads, playlists, saved items, history, stats |
| DataStore Preferences | 1.1.1 | User preferences and onboarding state |

### 2.5 Networking and data

| Library | Version | Modules | Used for |
|---|---|---|---|
| OkHttp | 4.12.0 | network, data | HTTP client for the backend, LRCLIB and the SSE stream of Jam rooms |
| OkHttp Logging Interceptor | 4.12.0 | network | Request logging |
| Gson | 2.10.1 | network | Parsing JSON (`JsonParser` / `JsonObject`) into model types |
| NewPipe Extractor | `v0.27.2` via JitPack (`com.github.TeamNewPipe:NewPipeExtractor`) | data | Resolving the playable audio stream for a video id, on the device |
| kotlinx-coroutines-android | 1.9.0 | common, network, data, database, player, ui | Coroutines and `Flow` |

> NewPipe Extractor is the most volatile dependency: when YouTube changes its pages, stream extraction can break until the
> extractor is updated. See [section 5](#5-maintenance-notes).

External services the app talks to: the Vint backend (configured by `BACKEND_URL`), [LRCLIB](https://lrclib.net) for
lyrics fallback, and YouTube's media servers for audio.

---

## 3. Test libraries

| Library | Version | Used for |
|---|---|---|
| JUnit | 4.13.2 | Local unit tests |
| AndroidX Test JUnit | 1.3.0 | Instrumented tests |
| Espresso Core | 3.7.0 | Instrumented UI tests |
| Compose UI Test (`ui-test-junit4`, `ui-test-manifest`) | via BOM | Compose tests |

Only the template examples (`ExampleUnitTest`, `ExampleInstrumentedTest`) exist today.

---

## 4. Repositories

Declared in `settings.gradle.kts` with `FAIL_ON_PROJECT_REPOS` (no per-module repositories):

- Google Maven (restricted to `com.android*`, `com.google*`, `androidx*`)
- Maven Central
- Gradle Plugin Portal (plugins only)
- **JitPack**, required for NewPipe Extractor

---

## 5. Maintenance notes

Things to keep an eye on, found while documenting the dependency set.

1. **Declared but unused.** The catalog defines `retrofit` and `retrofit-gson` (2.11.0) and `security-crypto`
   (1.1.0-alpha06), but no module references them and no source imports them. The app uses OkHttp directly. They can be
   removed from the catalog.
2. **Hilt plugin vs library.** The Hilt Gradle plugin is `2.58` (`hilt`) while the runtime and compiler are `2.61`
   (`hiltLib`). The two normally track the same version; aligning them avoids subtle mismatches.
3. **Compose BOM age.** The BOM is `2024.09.00` while other AndroidX artifacts are much newer. Bump the BOM deliberately and
   re-test the screens that use animation and lazy lists.
4. **NewPipe Extractor.** After every bump, test playback of several songs, a download and a fresh install with an empty
   cache. Keep the version pinned (do not use `latest`).
5. **Versions outside the catalog's `[versions]` block.** `core-splashscreen` and the NewPipe Extractor coordinate are
   written directly in `build.gradle.kts` files, and `palette` and `hilt-navigation-compose` carry a literal version in
   the catalog. Moving them to `[versions]` entries keeps every version in one place.
6. **Alpha artifact.** `security-crypto 1.1.0-alpha06` is an alpha release. It is unused, which is another reason to
   remove it.
7. **ktlint.** Only `no-unused-imports` is enabled in `.editorconfig`, and the project currently reports unused imports
   (run `./gradlew ktlintCheck`; `./gradlew ktlintFormat` removes them).

---

## 6. How to change a dependency

1. Edit the version in `gradle/libs.versions.toml` (add a new `[versions]` entry and a `[libraries]` alias if it is new).
2. Reference it as `libs.<alias>` from the module's `build.gradle.kts`. Use `api(...)` only when the type appears in the
   module's public API; otherwise `implementation(...)`.
3. Build and run: `./gradlew :app:assembleDebug`.
4. For Media3, NewPipe, Room or Hilt upgrades, also exercise playback, downloads and a Room migration respectively.
