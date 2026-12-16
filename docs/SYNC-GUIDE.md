# Panduan Sinkron Folder MangDrive

Sinkron Folder mencadangkan satu folder lokal di HP ke satu folder
Telegram (channel/grup/Pesan Tersimpan), **unggah saja**. Berkas di
Telegram tidak pernah dihapus atau ditimpa oleh sinkronisasi.

## Cara pakai

1. Buka **Lainnya → Sinkron Folder → Tambah mapping**.
2. Pilih folder lokal lewat pemilih folder Android (SAF). Izin baca
   disimpan persisten, jadi mapping tetap jalan setelah app ditutup
   atau HP restart.
3. Pilih folder Telegram tujuan, atur:
   - **Wi-Fi saja** — sinkron otomatis hanya jalan di jaringan
     unmetered (Wi-Fi).
   - **Interval** — 1, 6, atau 24 jam.
4. Mapping tersimpan dan langsung dijadwalkan.

## Preview sebelum jalan

Tombol **Preview** membandingkan folder lokal dengan isi folder
Telegram tujuan (nama + ukuran berkas), lalu menampilkan rencana:

| Rencana | Arti |
|---|---|
| Unggah | Berkas lokal yang belum ada di Telegram |
| Lewati | Nama dan ukuran sama persis — dianggap sudah tersinkron |
| Konflik | Nama sama tetapi ukuran berbeda, atau berkas > 2 GB |

**Konflik tidak pernah ditimpa diam-diam.** Berkas konflik dilewati
dan dilaporkan di preview; putuskan sendiri (ganti nama salah satu,
atau unggah manual). Berkas di atas batas Telegram 2 GB dilewati
sampai fitur pemecahan berkas besar tersedia.

Tombol **Sinkronkan** menjalankan rencana yang sama tanpa preview.
Subfolder ikut dipindai (rekursif); struktur subfolder tidak dibuat
ulang di Telegram — semua berkas masuk ke folder tujuan yang sama.

## Sinkron otomatis

Mapping berjalan periodik lewat WorkManager sesuai interval dan
pengaturan Wi-Fi saja, termasuk saat app tidak dibuka. Worker
memulihkan sesi Telegram dari kredensial tersimpan. Hasilnya tercatat
di **Riwayat** sebagai "Sinkron otomatis ke <folder>", dan kartu
mapping menampilkan waktu sinkron terakhir + jumlah berkas.

Jadwal dipasang saat mapping dibuat, diperbarui setiap app dibuka,
dan dibatalkan saat mapping dihapus. Menghapus mapping tidak
menghapus berkas apa pun, lokal maupun di Telegram.

## Keamanan & batasan

- Arah satu arah (unggah saja): penghapusan lokal **tidak**
  menghapus salinan di Telegram, dan sebaliknya.
- Perbandingan memakai nama + ukuran, bukan hash isi. Berkas yang
  isinya berubah tetapi ukuran dan namanya sama akan dianggap sudah
  tersinkron.
- Batas per berkas 2.000.000.000 byte (batas akun Telegram standar).
- Pemindaian remote dibatasi 5.000 berkas per folder tujuan.
- Unggahan sinkron masuk antrean transfer tahan-restart: bila app
  mati di tengah, unggahan dilanjutkan saat app dibuka lagi.
- Tetap simpan cadangan terpisah untuk berkas penting. MangDrive
  bukan pengganti backup teruji.
