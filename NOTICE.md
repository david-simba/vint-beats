# Notice

Vint
Copyright (C) 2026 David Simba

This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License
as published by the Free Software Foundation, either version 3 of the License, or (at your option) any later version.

This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied
warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU General Public License for more details.

You should have received a copy of the GNU General Public License along with this program (see [`LICENSE`](LICENSE)). If
not, see <https://www.gnu.org/licenses/>.

---

## Why GPL

Vint uses [NewPipe Extractor](https://github.com/TeamNewPipe/NewPipeExtractor), which is licensed under
GPL-3.0-or-later. An application that includes it is distributed under the GPL as a whole, so Vint's source code and the
APKs built from it are GPL-3.0-or-later too.

If you distribute a modified Vint, you must make the corresponding source code available under the same license and keep
the copyright and license notices.

---

## What the license does not cover

The GPL applies to the source code. The following are **not** granted for reuse and remain all rights reserved by the
copyright holder:

- The **Vint** name and any confusingly similar name.
- The Vint logo, the hummingbird mascot and the other brand artwork, including:
  - `assets/` (logo, cover and promotional images)
  - `core/designsystem/src/main/res/drawable-nodpi/ic_vint_logo.png` and `ic_vint_logo_outline.png`
  - `core/designsystem/src/main/res/drawable-nodpi/dj_colibri_activo.png` and `dj_colibri_inactivo.png`

If you publish a fork, replace these assets and rename the app so it cannot be mistaken for the original.

---

## Third-party software

Vint is built on third-party components that keep their own licenses. The most relevant:

| Component | License |
|---|---|
| NewPipe Extractor | GPL-3.0-or-later |
| AndroidX (Compose, Navigation, Room, DataStore, WorkManager, Lifecycle, Media3, Glance, Palette), Hilt, OkHttp, Gson, Coil, Kotlin and coroutines | Apache License 2.0 |
| Manrope, Exo 2 and Orbitron typefaces | SIL Open Font License 1.1 |

The complete dependency list, including Android Image Cropper and Reorderable, is in
[`docs/LIBRARIES.md`](docs/LIBRARIES.md). Check each project for its exact license text before redistributing.

Vint does not host, store or distribute copyrighted audio. It is a client that retrieves publicly available information
and streams from third-party sources. Music, artwork and trademarks of third parties remain the property of their owners.
