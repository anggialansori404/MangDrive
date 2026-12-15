# Notes

- 2026-12-15: Project started by owner. Reference: caamer20/Telegram-Drive
  (concept) + attached Twinkle screenshots (design language).
  Android first, Material 3 Expressive, public repo for Actions.
  Gate: mockups approved before any UI code.
- 2026-12-15: GitHub App integration cannot create repositories (403);
  repo created via web UI. SSH key on this VM is not currently accepted by
  GitHub (publickey denied) — pushes go through the GitHub connector
  snapshot flow (UTF-8 text files) until the owner re-adds the VM key.
  Binary files (mockup PNGs) therefore live in the repo only after that,
  or via web upload.
