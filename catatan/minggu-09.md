# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan
Saya melengkapi tiga exception domain (`PeminjamanBentrokException`, `KuotaHabisException`, `StatusTidakSahException`) agar pesannya jelas dan menyebut data yang relevan. Saya juga mengisi `Peminjaman.ubahStatus` dengan tabel perpindahan status dari `docs/aturan-bisnis.md`, lalu mengisi `JadwalPeminjaman.ajukan` agar memeriksa bentrok dan kuota laptop sebelum menambah ke jadwal. Saya menambahkan tes keputusan sendiri di folder `mahasiswa/` dan mencatat asumsinya di `docs/asumsi.md`.

## Keputusan desain
- Perpindahan status divalidasi lebih dulu, baru status diubah. Jika tidak sah, `StatusTidakSahException` dilempar dan status lama tetap utuh.
- `ajukan` memeriksa bentrok lebih dulu, lalu kuota laptop, dan baru menambahkan. Dengan urutan ini, kegagalan tidak meninggalkan data setengah jadi.
- DIAJUKAN tidak dihitung dalam kuota karena aturan pasti hanya menyebut DISETUJUI dan DIPINJAM. Ini saya catat sebagai A-04.
- DITOLAK dan DIBATALKAN tetap menempati jadwal sampai dihapus lewat `hapus(id)`, karena `bentrok()` memeriksa seluruh riwayat di daftar. Ini saya catat sebagai A-05.
- Pesan exception memakai kode aset, id peminjam, angka kuota, serta status asal dan tujuan agar mudah ditelusuri saat gagal.

## Kendala
Bagian yang paling perlu dipikirkan adalah urutan pemeriksaan di `ajukan`: kalau kuota diperiksa sebelum bentrok, pengguna bisa mendapat pesan kuota padahal masalah utamanya bentrok. Saya memilih bentrok lebih dulu karena itu pelanggaran yang lebih langsung terlihat. Kendala lain adalah memastikan `minggu-aktif.txt` masih berisi 1, sehingga tes dijalankan dengan `.\scripts\uji.ps1 -Minggu 9` tanpa mengubah file milik dosen.

## Penggunaan AI
- Alat yang dipakai: OpenCode dengan model DeepSeek V4.1 Flash Free.
- Bagian yang dibantu AI: rancangan pesan ketiga exception, implementasi `Peminjaman.ubahStatus`, `JadwalPeminjaman.ajukan` beserta helper `laptopAktif`, dan kerangka tes `KeputusanMinggu09Test`.
- Prompt utama: "Gas minggu-09" lalu "kerjakan TODO minggu 9 sesuai docs/minggu-09.md dan aturan-bisnis, lalu jalankan tes".
- Yang saya ubah atau tolak dari saran AI: saya menolak menghitung DIAJUKAN dalam kuota karena bertentangan dengan aturan pasti nomor 5. Saya juga mempertahankan `bentrok()` yang tidak memfilter status agar perilaku minggu 7 tidak berubah, lalu mencatat konsekuensinya sebagai keputusan A-05.
- Satu hal yang saya pahami lebih baik sekarang: exception yang baik bukan hanya jenisnya benar, tetapi juga harus meninggalkan objek dalam keadaan konsisten dan pesannya harus memuat data yang cukup untuk menelusuri penyebab kegagalan.
