# MangDrive — Plan

## Reference analysis (caamer20/Telegram-Drive, checked 2026-12-15)

- Desktop-first app (Tauri + Rust + React), GPL-3.0, ~6.1k stars.
- Storage model: Saved Messages = home; Telegram channels presented as folders.
- Auth: user-supplied `api_id` / `api_hash` from my.telegram.org, then phone +
  code (+ cloud password). No shared credentials, no relay server.
- Per-object cap: 2,000,000,000 bytes (Telegram standard-account limit).
- Feature surface: grid/list, search, sort, multi-select, durable transfer
  queues with pause/resume/retry, previews (image/PDF/audio/video streaming),
  archives, folder sync (desktop), optional client-side encryption (TDENC2),
  local REST/WebDAV (desktop), Android share-sheet intake + foreground transfers.
- Android build exists upstream as a signed sideload APK (4.1.3), but it is a
  companion to the desktop product. MangDrive flips the priority: Android first,
  native, Material 3 Expressive.

## Decisions

| Topic | Decision | Why |
|---|---|---|
| Platform | Android first, phone-first | Owner's direction; desktop later if ever |
| Stack | Kotlin + Jetpack Compose | Material 3 Expressive is native-first (expressive components, motion, shapes ship in Compose Material3) |
| Telegram protocol | TDLib (official) | Handles MTProto, auth states, upload/download parts, flood-wait; battle-tested in Telegram's own clients |
| Design | Material 3 Expressive, seed-color theming | Owner's direction + attached reference (Twinkle-style: warm sage surfaces, deep moss primary, scalloped icon containers, wavy progress, pill nav indicator) |
| Repo | Public GitHub | Unlimited Actions minutes for APK builds |
| License | GPL-3.0 | Matches the reference project's spirit; clean-room code, no copying |
| UI language | Indonesian first, English included | Owner + target users |

## Architecture sketch

```
app/
  core/designsystem   theme (seed color -> M3 scheme), expressive components
  core/telegram       TDLib wrapper: auth state machine, chats, messages, files
  core/data           Room index (folders/files cache), transfer queue store
  feature/auth        api credentials -> phone -> code -> 2FA
  feature/files       folder list, file grid/list, search, selection, actions
  feature/transfers   queue UI, foreground service, notifications
  feature/preview     image / video (Media3) / PDF / audio
  feature/settings    appearance, account, storage & cache, about
```

Key rules:
- Credentials and session stay on-device; `api_hash` in Android Keystore-backed storage.
- Transfers are durable: queue persisted, survives process death, resumes.
- Local index is a cache, never the source of truth; Telegram is.
- No analytics, no relay, no ads in MVP.

## Storage tech stack

Cloud side (the actual files):
- **TDLib** (official Telegram Database Library, MTProto) — auth, message/file
  transfer, resumable up/download. No Bot API (20 MB bot limit), no relay server.
- Files live as Telegram messages/documents: **Saved Messages = home folder**,
  private channels = folders. Per-file cap 2,000,000,000 bytes (standard account).

Local side (on-device only):
- **Room** (SQLite) — file/folder index cache, transfer queue, favorites.
  Cache only; Telegram remains the source of truth.
- **DataStore** — settings: theme, seed color, navbar style, folder view.
- **Android Keystore**-backed encrypted storage — `api_hash` and session secrets.
- App-specific cache dir with LRU size cap — thumbnails (Coil), previews,
  partial downloads; user-visible downloads go through MediaStore/SAF.
- **WorkManager + foreground service** — durable transfer queue that survives
  process death, with progress notifications.

## Smoothness requirements (owner, 2026-12-15)

Animation and scrolling smoothness are acceptance criteria, not polish:
- Material 3 Expressive motion: spring physics (expressive MotionScheme),
  shared-element transitions into file detail, predictive back, animated
  nav indicator and wavy progress; Mang blink/wave on Canvas.
- 60/120 fps targets: LazyColumn/LazyGrid with stable keys, immutable UI
  models, deferred reads (graphicsLayer/derivedStateOf), no work on the
  main thread; TDLib progress events throttled before reaching the UI.
- Coil thumbnail pipeline with memory+disk cache and crossfade; Paging 3
  for large folders so lists never load everything at once.
- Baseline Profiles + R8 for startup; Macrobenchmark/jank checks in CI
  before releases; test on a mid-range device, not only flagship.

## Phases

### Phase 0 — Design (current)
- [x] Reference analysis, scope, architecture
- [x] Public repo created
- [x] Mockup v6 set **approved by owner 2026-12-15** (gate cleared, Phase 1 started)

### Phase 1 — Skeleton + auth
- Compose app shell with approved design system, navigation, theming (seed colors, dark/black)
- TDLib integration, login flow (api_id/hash -> phone -> code -> 2FA), session persistence
- GitHub Actions: debug APK on push, release `debug` tag
- **Split APK per ABI for BOTH debug and release** (owner, 2026-12-15): armeabi-v7a, arm64-v8a, x86_64; no universal APK

### Phase 2 — Files MVP
- Saved Messages + channel folders, create/rename folder (channel)
- File grid/list with thumbnails, search, sort, multi-select, rename/move/delete
- Upload via picker + share sheet; download to device; transfer queue with
  pause/resume/retry + foreground service + notifications

### Phase 3 — Preview + polish
- Image viewer, Media3 video (seek, PiP), PDF, audio player
- Appearance settings, storage/cache management, empty/error states
- Release signing, versioned releases

### Later (explicitly out of MVP)
- Folder sync, client-side encryption, >2 GB splitting, WebDAV/REST, desktop

## Acceptance for MVP
- Fresh install -> login with own api credentials -> see Saved Messages files
- Upload a 100 MB file from share sheet, kill the app mid-transfer, reopen: queue resumes
- Download and open image/video/PDF from inside the app
- Works in light, dark, and pure-black themes with at least 4 seed colors
- Debug APK installable from GitHub Actions artifacts / release
