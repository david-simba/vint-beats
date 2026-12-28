# Contributing styles

A **style** is a complete skin for the app: a color palette, a typeface and, optionally, a custom player layout.
Users pick one in **Profile → Style** and it is applied app-wide, live, without restarting.

This document is for developers who want to add a style, whether in their own fork or as a pull request. It describes the
style system and exactly what to change. Read [ARCHITECTURE.md](ARCHITECTURE.md) and [DEVELOPMENT.md](DEVELOPMENT.md)
first for the project layout, setup and code conventions; section 7 explains how to contribute a style back.

The **Futuristic** style
(`id = "futuristic"`) is the reference implementation: it overrides all three axes (colors, typography, player layout), so
every extension point is demonstrated in real code.

| Style | `id` | Palette | Body font | Display font | Player layout |
|---|---|---|---|---|---|
| Vint (default) | `vint` | near-black, red accent | Manrope | Manrope | `Classic` |
| Futuristic | `futuristic` | midnight blue, cyan accent | Exo 2 | Orbitron | `Futuristic` |

> Module map: styles live in `:core:designsystem` (`theme/`), the choice is persisted in `:core:data`, the picker is in
> `:feature:profile`, and player layouts are in `:feature:player`.

---

## 1. Architecture

```
StylePicker (feature:profile)
   └─ ProfileViewModel.setStyle(id) ─▶ OnboardingPreferences.setStyleId(id)      DataStore key "style_id", default "vint"
                                                       │ Flow<String>
MainActivity ── prefs.styleId ─▶ vintStyleById(id) ─▶ VintBeatsTheme(style)
                                                       │
                          CompositionLocalProvider(LocalVintStyle provides style)
                                                       │
            ┌──────────────────────┬───────────────────┴──────────────┐
   VintTheme.colors        VintTheme.displayFont             VintTheme.playerLayout
   (all screens)           (opt-in per Text)                 (PlayerScreen `when`)
```

- `VintStyle` is an `@Immutable` data class: `id`, `colors: VintColors`, `fontFamily`, `displayFontFamily`,
  `playerLayout: PlayerLayoutKind`.
- `VintBeatsTheme` provides the style through `LocalVintStyle` (a `staticCompositionLocalOf`, so a style change
  recomposes the whole tree) and builds the Material `Typography` from `style.fontFamily` via `vintTypography(family)`.
- `MainActivity` reads the persisted id **synchronously for the first frame** (`runBlocking { prefs.styleId.first() }` as
  the `initialValue`) to avoid flashing the default style on cold start. Keep it that way.
- `vintStyleById(id)` falls back to `VintStyleVint` for unknown ids. A style that is removed in a later release
  therefore degrades gracefully instead of crashing.

Screens must read style values only through `VintTheme` (`colors`, `displayFont`, `playerLayout`). They never import a
concrete style.

---

## 2. The style contract

Source: `core/designsystem/src/main/java/com/davidsimba/vintbeats/core/designsystem/theme/Style.kt`

```kotlin
@Immutable
data class VintStyle(
    val id: String,                       // persisted; must be unique and stable
    val colors: VintColors,
    val fontFamily: FontFamily,           // all text, through MaterialTheme.typography
    val displayFontFamily: FontFamily,    // opt-in: Text(fontFamily = VintTheme.displayFont)
    val playerLayout: PlayerLayoutKind,
)

enum class PlayerLayoutKind { Classic, Futuristic }
```

### `VintColors`

All fields are required (no defaults), so the compiler forces every style to define every token.

| Token | Role | Futuristic | Vint |
|---|---|---|---|
| `page` | Screen background | `#05080F` | `#0E0E10` |
| `surface` | Cards and panels over `page` | `#0B1424` | `#1C1C1F` |
| `raised` | Elements over a card: chips, fields, boxed icons | `#12203A` | `#27272A` |
| `outline` | Borders and dividers | `#1E3A5F` | `#3F3F46` |
| `ink` | Primary text and icons | `#E6F7FF` | `#F4F4F5` |
| `muted` | Secondary text | `#7F9BB8` | `#A1A1AA` |
| `mutedDeep` | Tertiary text, dimmed icons | `#566F8A` | `#71717A` |
| `soft` | Lighter secondary text (labels that must stay legible) | `#B7D3E8` | `#D4D4D8` |
| `danger` | Errors, destructive actions | `#FF5C7A` | `#E5484D` |
| `accent` | Brand color: primary buttons, selection, progress | `#22D3EE` | `#CC4444` |
| `accentLight` | Accent text: now-playing title, links | `#67E8F9` | `#E87070` |
| `accentDeep` | Pressed states, gradients | `#0E7490` | `#AA2828` |
| `onAccent` | Content drawn **on** `accent` | `#02131A` | `#FFFFFF` |
| `gradientTop` → `gradientBottom` | Page gradient, top to bottom (`pageGradient` brush) | `#0A1530` → `#05080F` | `#1C1C1C` → `#0D0D0D` |

Constraints to validate when picking values:

- `ink` on `page` and on `surface` ≥ 4.5:1 (WCAG AA). `muted` on `surface` ≥ 4.5:1 for body-size text.
- `onAccent` on `accent` ≥ 4.5:1. Light accents (cyan, orange, yellow) need a near-black `onAccent`
  (Futuristic uses `#02131A`); dark accents (Vint red) use white.
- `page` < `surface` < `raised` must be visually distinguishable, otherwise cards and chips disappear.
- `accentLight` is used as **text** on `surface` (the now-playing title in every list). Check its contrast there.

---

## 3. Implementation steps

Steps 1 and 2 are required. 3 and 4 are optional and independent.

### 3.1 Declare the style and register it (required)

In `Style.kt`:

```kotlin
val VintStyleMine = VintStyle(
    id = "mine",
    fontFamily = SoraFontFamily,
    displayFontFamily = SoraFontFamily,
    playerLayout = PlayerLayoutKind.Classic,
    colors = VintColors(/* every token */),
)

val VintStyles = listOf(VintStyleVint, VintStyleFuturistic, VintStyleMine)   // list order = picker order
```

The picker is data driven: `StylePicker` renders one option per entry in `VintStyles` and draws its preview
(page color, ink/muted bars, surface block, accent dot, selection border) from `style.colors`. No preview asset is
needed.

> `id` is written to DataStore. Never rename an `id` after a release: users who selected it would silently fall back
> to `vint`.

### 3.2 Localized name in the picker (required)

`StylePicker` receives the label from the caller (`nameOf`), so the name is resolved in `ProfileScreen.kt`:

```kotlin
nameOf = { style ->
    stringResource(
        when (style.id) {
            "futuristic" -> R.string.profile_style_futuristic
            "mine"   -> R.string.profile_style_mine      // add
            else     -> R.string.profile_style_vint
        },
    )
},
```

Add the string in both locales:

```xml
<!-- feature/profile/src/main/res/values/strings.xml -->
<string name="profile_style_mine">My style</string>
<!-- feature/profile/src/main/res/values-es/strings.xml -->
<string name="profile_style_mine">Mi estilo</string>
```

If this step is skipped nothing crashes: the `else` branch labels the option "Vint". Verify the label.

### 3.3 Custom typography (optional)

1. Add the font file under `core/designsystem/src/main/res/font/`. Resource names must be lowercase with underscores
   (`exo2_variable.ttf`, `orbitron_variable.ttf`). Confirm the license allows bundling (both are SIL OFL).
2. Declare the `FontFamily` in `Type.kt`. With a **variable font** one file covers every weight by binding each
   `FontWeight` to a `wght` axis value:

```kotlin
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
val OrbitronFontFamily = FontFamily(
    listOf(
        FontWeight.Normal to 400, FontWeight.Medium to 500, FontWeight.SemiBold to 600,
        FontWeight.Bold to 700, FontWeight.ExtraBold to 800,
    ).map { (weight, value) ->
        Font(R.font.orbitron_variable, weight, variationSettings = FontVariation.Settings(FontVariation.weight(value)))
    },
)
```

3. Reference it from the style: `fontFamily = ExoFontFamily`, `displayFontFamily = OrbitronFontFamily`.

How the two fonts are applied:

- `fontFamily` reaches all text implicitly: `VintBeatsTheme` rebuilds `MaterialTheme.typography` with
  `vintTypography(style.fontFamily)` (memoized on the family).
- `displayFontFamily` is **opt-in**. Only text that sets `fontFamily = VintTheme.displayFont` uses it. Today that is the
  title and chips of the Futuristic player. To use it elsewhere, add the parameter to that `Text`.
- Type *sizes* are not part of a style. Sizes come from the shared `TextSize` scale, so a wider font may need a
  smaller step in a tight spot rather than a different scale.

### 3.4 Custom player layout (optional)

1. Add the enum entry and select it in the style:

```kotlin
enum class PlayerLayoutKind { Classic, Futuristic, Mine }
// VintStyleMine: playerLayout = PlayerLayoutKind.Mine
```

2. Create `feature/player/src/main/java/.../ui/MinePlayerLayout.kt` with this signature:

```kotlin
@Composable
fun MinePlayerLayout(state: PlayerUiState, actions: PlayerActions)
```

3. Wire it in `PlayerScreen.kt`. The `when` is exhaustive, so the build fails until every enum entry is handled:

```kotlin
when (VintTheme.playerLayout) {
    PlayerLayoutKind.Classic -> ClassicPlayerLayout(state = state, actions = actions)
    PlayerLayoutKind.Futuristic  -> FuturisticPlayerLayout(state = state, actions = actions)
    PlayerLayoutKind.Mine    -> MinePlayerLayout(state = state, actions = actions)
}
```

#### The layout contract

A layout is a pure function of `PlayerUiState` that reports user intent through `PlayerActions`. It must **not**
reference `PlaybackViewModel`, `Player` instances or navigation. This is what keeps layouts interchangeable.

```kotlin
data class PlayerUiState(
    currentTrack, nextTrack, previousTrack: Track?,
    isPlaying, isLoading: Boolean,
    positionMs, durationMs: Long,
    syncedLyrics: List<LyricLine>, isLoadingLyrics: Boolean,
    queue: List<Track>, isQueueLoading: Boolean, canReorderQueue: Boolean,
    isFavorite, isDownloading, hasLocalFile: Boolean,
    repeatMode: Int,            // Player.REPEAT_MODE_OFF / ONE / ALL
    shuffleEnabled: Boolean,
    coverAsBackground: Boolean, // user setting; a layout may ignore it (Futuristic does)
    topBarName: String?, inJam: Boolean,
)

class PlayerActions(
    onBack, onOpenOptions, onTopBarClick: (() -> Unit)?, onToggleFavorite,
    onSeek: (Long) -> Unit, onTogglePlayPause, onSkipPrevious, onSkipNext,
    onForceSkipPrevious,        // swipe back: always goes to the previous track
    onToggleRepeat, onToggleShuffle,
    onQueueTrackClick: (Track) -> Unit, onReorderQueue: (from: Int, to: Int) -> Unit,
    onRemoveFromQueue: (Track) -> Unit, onArtistClick: (Track) -> Unit,
)
```

`isLoading` means the stream is not ready: show `--:--` and a zero position (see `FuturisticPlayerLayout`).

#### Reuse these building blocks

All are in `feature/player/.../ui` and are shared by `Classic` and `Futuristic`:

| Component | Use it for | Notes |
|---|---|---|
| `PlayerTopBar(onBack, onMoreOptions, playingFromName, onPlayingFromClick)` | Back button, "playing from", options menu | Tints with `VintTheme.colors.ink`; put a scrim behind it if drawn over a cover |
| `PlayerCover(current/next/previousImageUrl, offsetX, componentWidth, shape, elevated)` | Cover art with the neighbor covers that slide in during a swipe | Takes any `Shape`; `elevated = false` removes the drop shadow |
| `Modifier.playerSwipeGesture(offsetX, componentWidth, hasNext, hasPrevious, enabled, scope, onSkipNext, onSkipPrevious)` | Swipe to change track | Apply to the **root** container, drive it with an `Animatable<Float>` and pass `enabled = !showLyrics` |
| `LyricsProgressBar(positionMs, durationMs, onSeek, color)` | Seek bar (`internal` to `:feature:player`) | Pass `color = colors.accent` |
| `PlayerLyricsScreen(...)` | Full-screen synced lyrics | Pass `backgroundColor`; animate it with `AnimatedVisibility` and handle `BackHandler` |
| `PlayerQueueCard(...)` in a `BottomSheet` | "Up next" queue with reorder/remove | Gate reordering with `state.canReorderQueue` |
| `formatTime(ms)` | `m:ss` | |

Reusing these keeps swipe-to-skip, lyrics, queue reordering and Jam behavior identical across layouts.

Layout checklist:
- Use `Modifier.statusBarsPadding()` / `navigationBarsPadding()` (edge-to-edge is on). A full-bleed cover may extend
  behind the status bar, but then the top bar needs its own `statusBarsPadding()`.
- Fit one screen height without scrolling at 1080×2400 and at a small device (360×640 dp). Use `Spacer(weight(1f))`
  for flexible space instead of fixed gaps.
- Touch targets ≥ 48 dp (`IconButton`, or a 44 dp `clickable` with `Role.Button`).
- Provide `contentDescription` for icon-only controls (the existing `R.string.lyrics_*` / `player_*` strings).

---

## 4. Reference: how Futuristic is built

| Effect | File | Technique |
|---|---|---|
| Midnight blue / cyan palette | `Style.kt` → `VintStyleFuturistic.colors` | Token values only |
| Body typeface | `Type.kt` → `ExoFontFamily` | `fontFamily` (variable font) |
| Title typeface | `Type.kt` → `OrbitronFontFamily` | `displayFontFamily`, read as `VintTheme.displayFont` |
| Hexagonal play button | `Shapes.kt` → `HexagonShape` | `GenericShape`, points at left and right |
| Background grid | `FuturisticPlayerLayout.kt` | `drawBehind` + `drawLine` every 44 dp, `accent` at 7 % alpha |
| Cut-corner cover with lit border | `FuturisticPlayerLayout.kt` | `CutCornerShape` passed to `PlayerCover` + `border(1.5.dp, colors.accent, shape)` |
| Uppercase glowing title | `FuturisticPlayerLayout.kt` | `uppercase()` + `TextStyle(shadow = Shadow(accent, blurRadius))` |
| Glowing play button | `FuturisticPlayerLayout.kt` | `shadow(18.dp, HexagonShape, ambientColor = accent, spotColor = accent)` |
| Lyrics and queue on one screen | `FuturisticPlayerLayout.kt` | Two chips → `PlayerLyricsScreen` overlay and a `BottomSheet` with `PlayerQueueCard` |

Commits that introduced it (branch `feat/implement-new-style`), useful as a diff-by-diff example:
`2d66afb` colors from theme tokens · `3a2d3f6` style picker · `683fc69` per-style fonts · `0d2cf11` Futuristic player layout.

---

## 5. Rules that keep styles working

- **Colors**: read `VintTheme.colors.*`. No `Color(0xFF…)`, `Color.White` or `Color.Black` in screens. The only
  accepted exception is content over images (for example, a scrim over album art).
- **Dimensions**: use `Spacing`, `Radius` and `TextSize`. Styles change look and feel, not layout metrics.
- **New semantic color**: add it to `VintColors` and set it in **every** style. The missing-argument compile error is
  the safety net.
- **Now-playing state** (`TrackCard`, album rows, artist "Popular", search results) uses `accentLight` for the title
  and `NowPlayingBars`. Check both read well on `surface` with your palette.
- Do not branch on `style.id` outside the picker label. If a screen needs to look different per style, add a field to
  `VintStyle` and read it through `VintTheme`.

### Known limitations

- Some screens still use fixed colors (parts of Jam and of the artist page use `Color.White`), so they assume a
  **dark** style. Light styles need those migrated to tokens first.
- The Profile option "Cover as background" has no effect with the Futuristic layout (`coverAsBackground` is ignored).
- The mini player tint is derived from the current cover, not from the style.
- `displayFontFamily` is only consumed by the Futuristic player today.

---

## 6. Verification

```bash
./gradlew :app:assembleDebug
```

1. Profile → Style: the new card appears with the right label; select it.
2. Walk through Home, Search, Jam, DJ and Library, then a playlist, an album and an artist page.
3. Play a track: check the accent title and equalizer bars in lists, the mini player, and the full player
   (cover, progress, controls, **Lyrics**, **Up next**, swipe to skip).
4. Switch the device language (en/es) and check the picker label.
5. Kill and relaunch: the style persists and there is no default-style flash on the first frame.
6. Switch back to `Vint` and confirm nothing regressed.

---

## 7. Contributing your style

Vint is licensed under the **GPL-3.0-or-later** (see [`LICENSE`](../LICENSE) and [`NOTICE.md`](../NOTICE.md)). In practice:

- You can build any style or player layout in your own fork and distribute it, as long as the result stays under the GPL
  and its source is available.
- A style you contribute through a pull request is accepted under the same license, so the project can include and
  redistribute it. Do not submit code you do not have the right to license that way.
- The Vint name, logo and brand artwork are **not** covered by the license. Do not use them as assets in your style, and in
  a public fork rename the app and replace them (see `NOTICE.md`).

### What to include in a pull request

1. The style: colors (all 15 tokens), optional fonts and optional player layout, following section 3.
2. The picker label in both languages (`values` and `values-es`).
3. Any new font file under `core/designsystem/src/main/res/font/`, only if its license allows redistribution and
   modification (SIL Open Font License, Apache 2.0 or MIT). Add it to the third-party table in `NOTICE.md` with its
   license. Do not add fonts you only have a personal or commercial license for.
4. No artwork you do not own or that is not under a compatible license. Prefer drawing with Compose shapes, gradients
   and canvas, like the grid and hexagon of the Futuristic player.
5. Screenshots of Home, a collection, the player and the Profile picker with your style selected.

### Checklist

- [ ] `./gradlew :app:assembleDebug` passes and the verification steps in section 6 were done on a device or emulator.
- [ ] No comments in source files and English identifiers (see the conventions in `DEVELOPMENT.md`). The comments in the
      snippets of this document are explanatory only; do not copy them.
- [ ] No raw colors, dp or sp in screens: tokens only (section 5).
- [ ] Text and icons meet the contrast limits of section 2 on `page`, `surface` and `accent`.
- [ ] The existing styles still look and behave the same.
- [ ] Style `id` is lowercase, unique and final: it is stored on users' devices.
- [ ] `./gradlew ktlintFormat` was run.

### What reviewers look for

- That the style works across the whole app and not only on the screens shown in the screenshots.
- That a player layout depends only on `PlayerUiState` and `PlayerActions`, and reuses the shared player components.
- That a new layout is usable at small sizes and with the system font scale increased.
- That no per-style `if` was added to a screen outside the picker label.
