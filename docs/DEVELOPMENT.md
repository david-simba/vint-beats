# Development guide

How to set up, build, run, extend and release the Android app. For how the code is organized read
[ARCHITECTURE.md](ARCHITECTURE.md); for the dependency set read [LIBRARIES.md](LIBRARIES.md).

---

## 1. Prerequisites

| Requirement | Notes |
|---|---|
| Android Studio | A recent stable release that supports Android Gradle Plugin 8.13 |
| JDK 17 | Gradle and the Kotlin toolchain target 17 (Android Studio's bundled JBR works) |
| Android SDK | Platform 36 and build tools; an emulator or device with Android 8.0 (API 26) or newer |
| Git | |
| A reachable Vint backend | Local or hosted; see [section 3](#3-pointing-the-app-at-a-backend) |

The Gradle wrapper (`./gradlew`) downloads Gradle 8.14.3 on first use. No other global tools are needed.

---

## 2. First build

```bash
git clone <repository-url>
cd vint-beats
# create local.properties (see the keys below); Android Studio adds sdk.dir for you
./gradlew :app:assembleDebug
./gradlew :app:installDebug                    # with a device or emulator connected
```

`local.properties` is read by `app/build.gradle.kts` and is **git-ignored**, as are `*.jks` and `*.keystore`. Never commit
it. Supported keys:

| Key | Used by | Default | Purpose |
|---|---|---|---|
| `sdk.dir` | Android Gradle Plugin | written by Android Studio | Path to the Android SDK |
| `BACKEND_URL` | `BuildConfig.BACKEND_URL` | `http://10.0.2.2:3000` | Base URL of the Vint backend, no trailing slash |
| `KEYSTORE_PATH` | release signing | empty | Path to the release keystore |
| `KEYSTORE_PASSWORD` | release signing | empty | Keystore password |
| `KEY_ALIAS` | release signing | empty | Key alias |
| `KEY_PASSWORD` | release signing | empty | Key password |

A debug build needs only `sdk.dir`, plus `BACKEND_URL` if you are not using the default.

---

## 3. Pointing the app at a backend

The catalog (search, artists, albums, mixes, lyrics), Jam rooms, the DJ and the update check all go through the backend,
so the app is only partly useful without one.

| Scenario | `BACKEND_URL` |
|---|---|
| Backend running on your computer, app on the **Android emulator** | `http://10.0.2.2:3000` (the emulator's alias for the host) |
| Backend on your computer, app on a **physical device** on the same Wi‑Fi | `http://<your-LAN-ip>:3000` |
| Hosted backend | `https://<host>`, no trailing slash |

Cleartext HTTP is allowed in the manifest so the first two cases work. The backend lives in its own repository
(`vint-backend`, NestJS). After changing `BACKEND_URL`, rebuild: it is a `BuildConfig` constant, not a runtime setting.

Hosted instances on free tiers can take a while to answer the first request after being idle, so a slow first load is not
necessarily an app bug.

---

## 4. Everyday commands

| Task | Command |
|---|---|
| Build a debug APK | `./gradlew :app:assembleDebug` |
| Install on the connected device | `./gradlew :app:installDebug` |
| Build one module | `./gradlew :feature:player:assembleDebug` |
| Check style | `./gradlew ktlintCheck` |
| Fix style automatically | `./gradlew ktlintFormat` |
| Local unit tests | `./gradlew testDebugUnitTest` |
| Instrumented tests | `./gradlew :app:connectedDebugAndroidTest` |
| Clean | `./gradlew clean` |

Use `--parallel --build-cache` for faster incremental builds. Debug output lands in
`app/build/outputs/apk/debug/app-debug.apk`.

**Style rules.** `.editorconfig` starts with every ktlint rule disabled and enables them one at a time. Right now only
`no-unused-imports` is on, and some existing imports are unused, so `ktlintCheck` fails until `ktlintFormat` is run.

---

## 5. Code conventions

- **Language.** All identifiers, resource names and routes are in English. User-facing text goes in string resources.
- **No comments.** Source files carry no comments (line, block or KDoc). Express intent with names and small functions.
- **Strings.** Every user-facing string is defined in both `values/strings.xml` (English) and `values-es/strings.xml`
  (Spanish), in the module that owns the screen.
- **Design tokens.** Use `VintTheme.colors.*`, `Spacing`, `Radius` and `TextSize`; do not hard-code colors, dp or sp in
  screens.
- **Feature isolation.** A feature module never depends on another feature. Cross-screen navigation is passed in as lambdas
  and wired in `:app`'s `NavGraph`.
- **State.** One `ViewModel` per screen exposes immutable state as `StateFlow`; screens collect it with
  `collectAsStateWithLifecycle()`. Side effects live in the `ViewModel` or a repository, not in composables.
- **Repositories.** Declare an interface, implement it in `*Impl`, and bind it with Hilt (`@Binds` in a module).
- **Visibility.** Prefer `internal` or `private` for anything not used outside its module.
- **Commits.** Conventional Commits, as in the history: `feat`, `fix`, `refactor`, `style`, `perf`, `lint`, `chore`,
  `docs`, with an optional scope, for example `feat(search): keep the last 16 recent searches`. Keep one concern per commit.
- **Branches.** `main` is the stable branch. Work on topic branches such as `feat/<topic>` or `fix/<topic>` and merge when
  the change builds and has been tried on a device.

---

## 6. Recipes

### 6.1 Add a screen to an existing feature

1. In `feature/<name>/ui/` add `<Screen>.kt`, `<Screen>ViewModel.kt` (`@HiltViewModel`) and `<Screen>UiState.kt`.
2. Expose navigation as lambda parameters on the screen composable (`onBack`, `onOpenAlbum`, …).
3. In `:app`, add a `data object` to `navigation/Screen.kt` (with a route builder if it takes arguments) and a
   `composable(...)` entry in `navigation/NavGraph.kt` that passes real navigation into those lambdas.
4. Add strings to both locales and a skeleton that mirrors the final layout.

### 6.2 Add a new feature module

1. Create `feature/<name>/build.gradle.kts`:

   ```kotlin
   plugins { id("vint.android.feature") }
   android { namespace = "com.davidsimba.vintbeats.feature.<name>" }
   dependencies {
       implementation(project(":core:model"))
       implementation(project(":core:common"))
       implementation(project(":core:designsystem"))
       implementation(project(":core:data"))
       implementation(project(":core:ui"))
   }
   ```
2. Register it in `settings.gradle.kts` (`include(":feature:<name>")`) and add `implementation(project(":feature:<name>"))`
   to `app/build.gradle.kts`.
3. Follow the folder layout in [ARCHITECTURE.md](ARCHITECTURE.md#3-feature-modules).

### 6.3 Add a backend call

1. Add a function to `BackendService` that builds the path, parses the JSON and returns a model type from `:core:model`
   (add the model class if needed).
2. Call it from a repository (through the matching `YouTube*Service` facade if one exists), never from a composable.
3. Handle failure by returning an empty list or `null` and mapping that to an error or empty `UiState`.

### 6.4 Change the local database

1. Edit or add an entity in `core/database/.../entity/` and its DAO in `dao/`; register the entity in `VintBeatsDatabase`.
2. **Increase `version`** and add a `Migration` in `Migrations.kt`, then register it in `DatabaseModule`. Schemas are not
   exported, so a missing migration crashes on update for existing users.
3. Expose the data through a repository in `:core:data`.

### 6.5 Add a design token or component

- Tokens (`Spacing`, `Radius`, `TextSize`, colors) live in `core/designsystem/.../theme/`. Add the value there and use it
  everywhere instead of literals.
- Reusable components live in `core/designsystem/.../components/`. Add a skeleton variant if the component loads data.

---

## 7. Releasing

1. **Version.** In `app/build.gradle.kts` raise `versionCode` (integer, always increasing) and set `versionName`
   (`MAJOR.MINOR.PATCH`). Commit it on its own: `chore(release): bump version to X.Y.Z`.
2. **Sign.** Make sure `local.properties` has the four `KEYSTORE_*` / `KEY_*` entries.
3. **Build.** `./gradlew :app:assembleRelease`. Minification is currently off (`isMinifyEnabled = false`), so the release
   build keeps full names; ProGuard rules are in `app/proguard-rules.pro` for when it is enabled.
4. **Verify on a device.** Install the release APK over the previous one and check: first launch, playback of several
   songs, background playback with the screen off, a download, Jam and the DJ.
5. **Publish.** Make the APK downloadable over HTTPS and update the version information served by the backend.
   The app calls `GET /app/version?current=<versionName>` and expects `latestVersion`, `minVersion`, `updateUrl`,
   `releaseNotes`, `updateAvailable` and `forceUpdate`. The update URL **must** start with `https://`; the app refuses
   anything else.
6. **Release notes.** Written in English, grouped as New, Improvements and Fixes.

The in-app updater downloads the APK, then asks Android to install it. Users must allow installs from the app
(`REQUEST_INSTALL_PACKAGES`).

---

## 8. Troubleshooting

| Symptom | Likely cause and what to do |
|---|---|
| Songs do not play or stop after a few seconds | Stream extraction broke: update NewPipe Extractor (see [LIBRARIES.md](LIBRARIES.md#5-maintenance-notes)); check Logcat for the tag `YTStreamService` |
| Everything loads empty or errors | Wrong or unreachable `BACKEND_URL`; check the URL, that the backend is running, and that you rebuilt after editing it |
| `10.0.2.2` does not work on a real phone | That alias exists only in the emulator; use your computer's LAN address |
| Build fails with "Could not find com.github.TeamNewPipe…" | JitPack unreachable; retry or check the network |
| `ktlintCheck` fails | Unused imports; run `./gradlew ktlintFormat` |
| App crashes after updating the database | Missing or wrong Room migration |
| Release build fails at signing | `KEYSTORE_PATH` empty or wrong in `local.properties` |
| Downloads stay "in progress" after a crash | They are reset on the next launch (`resetStuckDownloads`); relaunch the app |
