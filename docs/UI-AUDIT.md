# UI Audit — 2026-12-15 (v0.6.0)

Temuan & perbaikan:
1. Preview mengunduh berkas penuh otomatis tanpa tanya -> sekarang tampil info
   berkas + pilihan "Unduh & pratinjau" / "Unduh ke Download saja".
   Berkas yang sudah ada lokal langsung tampil.
2. Thumbnail tidak membedakan sudah/belum diunduh -> badge ikon unduh.
3. Lainnya: angka penyimpanan palsu (48,2 GB / 312 MB) -> cache asli +
   tombol bersihkan. Baris mati Keamanan/Dukung/Bahasa dihapus.
   Tentang sekarang dialog asli.
4. Daftar folder kosong saat gagal muat terlihat seperti "belum ada folder"
   -> pesan koneksi + petunjuk muat ulang.
5. Header Lainnya selalu "Mode demo" -> status koneksi asli (v0.4.0).

Belum (butuh screenshot Sir untuk verifikasi visual): navbar style selector,
grid/list di layar kecil, detail sheet, transfer card, Masuk QR.
