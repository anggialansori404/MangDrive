# MangDrive

Android-first cloud storage drive powered by your own Telegram account.
Saved Messages is your home folder, and Telegram channels you pick become
folders — browse, upload, download, preview, and organize files from your
phone with a Material 3 Expressive interface.

> Status: **design phase**. UI/UX mockups v2 (with Mang, the vector mascot) are in `docs/mockups/` and must
> be approved before the app UI is built. See `PLAN.md` and `DESIGN.md`.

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

## Planned MVP (Android)

- Sign in with your own Telegram `api_id` / `api_hash`, phone number,
  login code, and 2FA password when enabled
- Saved Messages as the home folder; selected channels as folders
- Grid/list browsing, filename search, sorting, multi-select
- Upload (including Android share-sheet intake) and download with a
  durable transfer queue, pause/resume/retry, foreground-service transfers
- Preview: images, video playback, PDF, audio
- Rename, move, delete where Telegram permits
- Appearance: system/light/dark + pure-black theme, seed-color schemes
- Indonesian and English UI

Later, only after the Android app is solid: folder sync, client-side
encryption, desktop/web companions.

## Tech

- Kotlin, Jetpack Compose, Material 3 Expressive (`androidx.compose.material3`)
- TDLib (official Telegram Database Library) for MTProto auth and transfers
- Room for local index/queue state, DataStore for settings
- GitHub Actions (public repo) builds debug/release APKs

## Mockups

Design v2 (awaiting approval): see `docs/mockups/` and `DESIGN.md`.

## License

GPL-3.0. See `LICENSE`.
