# Gap analysis vs caamer20/Telegram-Drive

Studied 2026-12-15 from the reference README (desktop 4.6.0 / Android
4.1.3). MangDrive is Android-first, clean-room; desktop-only items
(REST API, WebDAV, tray, Folder Sync desktop) are out of scope.

## Implemented (through v0.8.0, 2026-12-15)
- Saved Messages home + channel/group/forum folders, create folder
  (private channel), rename, hide/show
- Grid/list, search, filter, sort, thumbnails, pagination (load more)
- Upload to a chosen chat/folder (picker in upload sheet), photo/video,
  from URL, share-sheet intake; download to Downloads, share, delete
- Move/copy between folders, multi-select + bulk actions
- Favorites, live transfers, foreground-service notification,
  pause/cancel download
- Preview image (zoom/pan) / video (ExoPlayer) / audio / PDF / ZIP
  browse+extract; preview asks before downloading
- QR login, SOCKS5/HTTP proxy, themes/dynamic color, 7 navbar styles

## Not yet implemented
1. Durable transfer queue: pause/resume/retry surviving app restart
   (WorkManager), upload pause/cancel
2. >2 GB file splitting (reference TDMP1) + reassembly on download
3. Optional client-side encryption (reference TDENC2)
4. Video extras: PiP, resume position, playback speed UI, subtitles
5. Folder delete (leave/delete channel), custom folder groups,
   whole-folder ZIP upload/download
6. Rename file (caption edit), collections, saved searches,
   media timeline, continue watching, offline packs
7. Storage cleanup / duplicate finder, settings backup via
   Saved Messages, adjustable card size, persistent sort, EN locale
8. Room index cache + Paging, Baseline Profiles (performance)
9. Release signing with private key (still debug key) before any
   store/public release
