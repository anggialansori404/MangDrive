# MangDrive

Android-first cloud storage drive powered by your own Telegram account.
Saved Messages is your home folder, and Telegram channels you pick become
folders — browse, upload, download, preview, and organize files from your
phone with a Material 3 Expressive interface.

> Status: **Phase 1 skeleton built** (design v6 approved by owner
> 2026-12-15). App shell, design system, theming, navbar styles, Mang
> mascot, and the auth flow UI/state machine are in. The native TDLib
> layer is **not linked yet** — see "What is real vs stub" below.

## Why

Telegram already gives every account generous cloud storage (per-file limit
2 GB for standard accounts). MangDrive turns that storage into a focused
file workspace instead of a chat history you scroll through.

MangDrive is an independent project, not affiliated with Telegram FZ-LLC.
It connects directly to Telegram with credentials you provide
(`api_id` / `api_hash` from [my.telegram.org](https://my.telegram.org)); 
there is no MangDrive relay server and no separate account.

## Inspiration

Concept inspired by [caamer20/Telegram-Drive](https://github.com/caamer20/Telegram-Drive)
(desktop-first, Tauri/Rust/React). MangDrive is a clean-room, Android-first
take on the same idea: native Kotlin + Jetpack Compose, Material 3
Expressive design. No code is copied from that project.
Design source of truth: [m3.material.io](https://m3.material.io/) (see
`DESIGN.md`); mockups in `docs/mockups/`.

## Build

Requirements: JDK 17, Android SDK platform 35 + build-tools 35.0.0.

```bash
./gradlew assembleDebug     # split APKs per ABI, see below
./gradlew assembleRelease   # split APKs per ABI (unsigned for now)
```

APKs are **split per ABI** for both debug and release (no universal APK):
`MangDrive-<version>-arm64-v8a-debug.apk` (most modern phones),
`...-armeabi-v7a-...` (older 32-bit), `...-x86_64-...` (emulators),
in `app/build/outputs/apk/<buildType>/`.

CI: `.github/workflows/android-debug.yml` builds debug splits on every push
to `main`, uploads them as artifacts, and publishes them to the `debug`
prerelease. `android-release.yml` does the same for release splits on
`v*` tags (unsigned until signing secrets are configured).

## Tech stack & versions

Verified against Google Maven / Maven Central metadata on 2026-12-15:

| Piece | Version | Note |
|---|---|---|
| Gradle (wrapper) | 8.14.3 | |
| Android Gradle Plugin | 8.13.2 | latest stable 8.x |
| Kotlin + Compose compiler | 2.2.20 | Java 17, minSdk 26, compile/targetSdk 35 |
| Compose BOM | 2025.09.01 | |
| Material 3 | 1.4.0 | Latest stable allowing compileSdk 35; 1.5.0 requires compileSdk 37/AGP 9.1. 1.4.0 carries the Expressive APIs (`MaterialExpressiveTheme`, `MotionScheme`, `ShortNavigationBar`) |
| activity-compose | 1.10.1 | |
| DataStore Preferences | 1.1.7 | settings persistence |
| kotlinx-coroutines | 1.10.2 | |

Planned next: TDLib native, Room index, Coil thumbnails, Media3 preview,
WorkManager transfer queue (see `PLAN.md`).

## What is real vs stub (Phase 1)

Real:
- Full app shell matching mockup v6: Berkas (contained search, storage
  summary, folder list), Isi folder (grid/list, filter chips, file detail
  sheet), Transfer (animated wavy progress), Favorit empty state, Lainnya,
  Tampilan, Masuk — with realistic sample data.
- Theming: 6 seed colors, system/light/dark, pure-black, Material You
  dynamic color; every color via `MaterialTheme.colorScheme` roles.
  Settings persist in DataStore.
- 7 navbar styles (Standar flexible, Double-hump default, Scoop, Flowing,
  Scalloped, Dome, Floating pill), selectable with mini previews in
  Tampilan, persisted, applied app-wide.
- Mang mascot as Compose Canvas vector (wave/hold/heart/sleep, blink +
  wave animation), colored entirely from colorScheme roles — dynamic
  color recolors him.
- Expressive motion: `MaterialExpressiveTheme` + `MotionScheme.expressive()`
  spring tokens for nav indicator, screen transitions, progress.
- Auth flow UI + state machine (`TdClient` abstraction mirroring TDLib
  AuthorizationState), api_hash stored AES-256-GCM encrypted with an
  Android Keystore key.

Stub (honest):
- **TDLib native is not linked.** No usable TDLib Android artifact exists
  on Maven Central (checked 2026-12-15: `org.drinkless` has zero
  artifacts; `ca.denisab85:tdlib` is an old desktop jar without Android
  AAR/native libs). `StubTdClient` therefore reports "TDLib belum
  terhubung" on login submit and never fakes success. Next step: build
  TDLib from source in CI (or vendor the official AAR) and implement
  `TdClient` for real.
- File/folder/transfer data is sample data; upload/download/preview
  actions are placeholders until TDLib + Room land (Phase 2).
- "Mode demo" entry on the login screen is explicitly labelled sample
  data, not a login.

## Planned MVP (Android)

- Sign in with your own Telegram `api_id` / `api_hash`, phone number,
  login code, and 2FA password when enabled
- Saved Messages as the home folder; selected channels as folders
- Grid/list browsing, filename search, sorting, multi-select
- Upload (including Android share-sheet intake) and download with a
  durable transfer queue, pause/resume/retry, foreground-service transfers
- Preview: images, video playback, PDF, audio
- Rename, move, delete where Telegram permits
- Appearance: system/light/dark + pure-black, seed colors, navbar styles
- Indonesian and English UI

Later, only after the Android app is solid: folder sync, client-side
encryption, desktop/web companions.

## License

GPL-3.0. See `LICENSE`.
