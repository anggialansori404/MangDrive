# MangDrive — Telegram Cloud Storage for Android

[![Downloads](https://img.shields.io/github/downloads/anggialansori404/MangDrive/total)](https://github.com/anggialansori404/MangDrive/releases) [![License](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE) ![Platform](https://img.shields.io/badge/platform-Android-lightgrey)

![MangDrive — Telegram cloud storage for Android](docs/social-preview.png)

**MangDrive turns your Telegram account into free cloud storage for Android** — a Telegram file manager and drive app with folders, upload, download, and preview. *Aplikasi penyimpanan cloud Telegram untuk Android: Pesan Tersimpan dan channel menjadi folder.*

Android-first cloud storage drive powered by your own Telegram account.
Saved Messages is your home folder, and Telegram channels/groups you pick
become folders — browse, upload, download, preview, and organize files
from your phone with a Material 3 Expressive interface.

> Status: **v1.0.5** (2026-12-16). Real TDLib login, full drive
> features, OTA self-update from GitHub releases. TDLib via the pinned
> `dev.g000sha256:tdl-coroutines` artifact behind an internal seam.

## Screenshots

| Files | Folder | Transfers | More | Appearance |
|---|---|---|---|---|
| ![Files](docs/screenshots/berkas.png) | ![Folder](docs/screenshots/isi-folder.png) | ![Transfers](docs/screenshots/transfer.png) | ![More](docs/screenshots/lainnya.png) | ![Appearance](docs/screenshots/tampilan.png) |

## Features

- **Login** — api_id/api_hash + phone + code + 2FA, QR login, session
  auto-restore, SOCKS5/HTTP proxy settings.
- **Folders** — Saved Messages (pinned) + channels, supergroups, forums
  and basic groups as folders, with Telegram chat-photo avatars, media
  counts, rename, hide, delete (leave chat), create folder (private
  channel).
- **Files** — real thumbnails, search, filter chips (Semua/Foto/Video/
  Dokumen/Audio), persistent sort, grid/list, pagination ("Muat lebih
  banyak"), not-downloaded badge.
- **Upload** — file picker, photo, URL; searchable destination selector
  (save to any folder/chat); share-sheet intake from other apps.
- **Download** — single + parallel bulk download with in-place progress
  dialog (hideable, continues in background), saved neatly to
  `Download/MangDrive/<folder name>/`, pause/cancel, foreground transfer
  service with notifications.
- **Preview** — image (pinch zoom), video (ExoPlayer, speed control,
  resume position), audio, PDF, ZIP browse + extract. Preview never
  auto-downloads: you choose "Unduh & pratinjau" or save only.
- **Organize** — multi-select bulk actions (favorite/download/move/
  delete, icon-only bar), move/copy between folders, rename (caption),
  favorites, delete with confirmation.
- **Folder Sync** — upload-only backup of a local folder (SAF) to a
  Telegram folder, preview plan, conflicts never overwritten,
  periodic via WorkManager. Guide: `docs/SYNC-GUIDE.md`.
- **Encryption** — optional client-side AES-256-GCM uploads
  (`.mangenc`, passphrase in More → Encryption passphrase,
  Keystore-protected); downloads decrypt automatically.
- **Video extras** — Picture-in-Picture and sidecar `.srt`/`.vtt`
  subtitles from the same folder.
- **Bilingual** — Bahasa Indonesia / English (Appearance → Language).
- **Large files** — uploads over 2 GB are split into
  `.mangpartNNN` parts and reassembled on download.
- **Riwayat (history)** — uploads and saves recorded with details,
  filterable, survives app updates, delete downloaded files from history.
- **OTA updates** — auto-check on launch + manual check, changelog
  dialog with Download/Later, download progress bar, installs in place.
- **Appearance** — Material 3 Expressive, seed colors, Material You
  dynamic color, light/dark/pure-black, 7 navbar styles (wavy variants
  mark the active menu by icon color only), 14 icon shapes (Standar =
  bare icon), dynamic-color mascot "Mang", Telegram profile photo.

## Why

Telegram already gives every account generous cloud storage (per-file
limit 2 GB for standard accounts). MangDrive turns that storage into a
focused file workspace instead of a chat history you scroll through.

MangDrive is an independent project, not affiliated with Telegram
FZ-LLC. It connects directly to Telegram with credentials you provide
(`api_id` / `api_hash` from [my.telegram.org](https://my.telegram.org));
there is no MangDrive relay server and no separate account.

## Inspiration & credit

Concept inspired by
[caamer20/Telegram-Drive](https://github.com/caamer20/Telegram-Drive)
(desktop-first, Tauri/Rust/React). MangDrive is a clean-room,
Android-first take on the same idea: native Kotlin + Jetpack Compose,
Material 3 Expressive design. No code is copied from that project.
Design source of truth: [m3.material.io](https://m3.material.io/)
(see `DESIGN.md`).

Developer: **Anggi Al Ansori (Kang Anggi)**.

## Download

Split-ABI debug APKs (armeabi-v7a / arm64-v8a / x86_64) are published
to the [`debug` prerelease](../../releases/tag/debug) on every green
build, named `MangDrive-<version>-<commit>-<abi>-debug.apk`. Installed
apps update themselves via OTA from the same release.

## Build

Requirements: JDK 17, Android SDK platform 35 + build-tools 35.0.0.

```bash
./gradlew assembleDebug
```

CI builds split debug + release APKs on GitHub Actions (push to `main`
or `ci/**`). Release builds currently use the committed debug keystore;
a private release key is required before any store/public release.

## Roadmap / not yet


optional client-side encryption, PiP/subtitles, folder groups,
whole-folder ZIP, collections/saved searches, Room index. See
`docs/GAP-ANALYSIS.md`.

## License

GPL-3.0 — see `LICENSE`.

---

## Bahasa Indonesia

MangDrive adalah penyimpanan cloud Android berbasis akun Telegram
sendiri. Pesan Tersimpan menjadi folder utama; channel/grup Telegram
menjadi folder. Jelajahi, unggah, unduh, pratinjau, dan atur berkas
dari HP dengan antarmuka Material 3 Expressive.

Fitur utama: login TDLib (kode + 2FA + QR + proxy), folder dari
channel/grup/forum, unggah (berkas/foto/tautan, tujuan bisa dicari),
unduh paralel ke `Download/MangDrive/<folder>/`, pratinjau
gambar/video (PiP + subtitle)/audio/PDF/ZIP, aksi bulk, favorit,
riwayat, Sinkron Folder otomatis (panduan: `docs/SYNC-GUIDE.md`),
berkas >2 GB dipecah otomatis, enkripsi client-side AES-256-GCM,
pembaruan OTA dengan changelog, tampilan Material 3 Expressive
(7 gaya navbar, 14 bentuk ikon, warna dinamis), dan antarmuka
dwibahasa Indonesia/Inggris.

MangDrive proyek independen, tidak berafiliasi dengan Telegram
FZ-LLC. Konsep terinspirasi
[caamer20/Telegram-Drive](https://github.com/caamer20/Telegram-Drive);
implementasi clean-room Android oleh **Anggi Al Ansori (Kang Anggi)**.
Lisensi GPL-3.0.

---

## More from MangDev

- [JagaPC](https://github.com/anggialansori404/JagaPC) — second-layer antivirus for Windows, USB & download protection
- [MangDrive](https://github.com/anggialansori404/MangDrive) — Telegram cloud storage for Android
- [MangArus](https://github.com/anggialansori404/MangArus) — internet speed meter & data-usage monitor for Android
- [MangCopy](https://github.com/anggialansori404/MangCopy) — fast, reliable file copy for Windows, a TeraCopy alternative
