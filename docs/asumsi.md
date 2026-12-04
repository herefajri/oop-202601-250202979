# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: (isi)
- Alasan: (isi)
- Dampak ke kode: (isi)
- Tes yang membuktikan: (isi)

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.

## A-02: Rumus Progresif
- Pertanyaan: Bagaimana sistem denda progresif?
- Keputusan: Denda Progresif diharuskan lebih besar daripada `dendaFlat`. Saya menggunakan rumus ( Denda Flat x ( 1 + 0.1 * hari keterlambatan)) menjadikannya denda 10%. 
- Alasan: Rumus ini cukup sederhana dan memenuhi syarat dimana semakin besar keterlambatan, denda yang dibayarkan juga semaki besar.
- Dampak ke kode: `DendaProgresif.hitung()`, ambil contoh saja laptop dengan NIM saya "9" bertarif 6000. 
    - Denda Flat = hariTerlambat * 2 * Varian.aktif().denda... (mengambil denda sesuai angka terakhir nim yaitu 6000).
    - Kita ambil hari terlambatnya adalah 1 hari, Denda Flat = 1 * 2 * 6000 => 12000.
    - Maka Denda Progresif = 12000 * (1 + 0,1) => (12000 * ( 1 + 0.1 * 1)) => 13.200 (bertambah 10%.).
Dengan demikian, berdampak ke kode dan juga output. 
- Tes yang membuktikan: Minggu05AbstraksiTest.java

## A-03: Batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: Saya memilih tidak bentrok.
- Alasan: Saya menggunakan sistem demikian sebagai antisipasi bilamana `kuotaLaptop` dengan id yang sama dipinjam dalam waktu bersamaan, dan ini akan menyebabkan masalah bilamana ada 2 orang yang ingin meminjam aset yang sama di waktu yang sama. Saya juga memilih waktu selesai sebagai batas akhir penggunaan, dan bukan termasuk penggunaan, misalnya close laptop. Risiko seperti tidak adanya jeda bisa dimitigasi dengan peminjam menyelesaikan sebelum batas. 
- Dampak ke kode: JadwalPeminjaman.bentrok(); baru.getMulai().isBefore(lama.getSelesai()) dan lama.getMulai().isBefore(baru.getSelesai()).
- Tes yang membuktikan: BatasBentrokTest.selesaiSamaDenganMulai

## A-04: DIAJUKAN tidak dihitung dalam kuota laptop
- Pertanyaan: Apakah pengajuan berstatus DIAJUKAN dihitung dalam kuota laptop?
- Keputusan: Tidak. Kuota hanya menghitung laptop berstatus DISETUJUI atau DIPINJAM.
- Alasan: Mengikuti aturan pasti nomor 5 di `docs/aturan-bisnis.md`. Pengajuan yang belum disetujui belum tentu menjadi peminjaman aktif, sehingga tidak adil bila langsung memakan kuota. Kuota diperiksa saat `ajukan`, yaitu saat status masih DIAJUKAN; yang dihitung adalah peminjaman lain milik peminjam yang sama yang sudah aktif.
- Dampak ke kode: `JadwalPeminjaman.ajukan()` dan `JadwalPeminjaman.laptopAktif()`; filter status DISETUJUI/DIPINJAM.
- Tes yang membuktikan: `KeputusanMinggu09Test.pengajuanDiajukanTidakDihitungDalamKuota`

## A-05: DITOLAK dan DIBATALKAN masih menempati jadwal
- Pertanyaan: Apakah peminjaman berstatus DITOLAK atau DIBATALKAN masih menempati jadwal?
- Keputusan: Ya, keduanya tetap ada di daftar dan masih dianggap bentrok selama belum dihapus dengan `hapus(id)`.
- Alasan: Daftar jadwal menyimpan riwayat pengajuan, bukan hanya peminjaman aktif. `bentrok()` sengaja tidak memfilter status agar perilakunya sederhana dan konsisten dengan minggu 7. Bila slot ingin dilepas, pemanggil harus menghapus record secara eksplisit, sehingga tidak ada penghapusan riwayat diam-diam.
- Dampak ke kode: `JadwalPeminjaman.bentrok()` memeriksa semua isi `daftar`; `ajukan()` memanggil `bentrok()` sebelum menambah.
- Tes yang membuktikan: `KeputusanMinggu09Test.pengajuanDitolakMasihMenempatiJadwal` dan `KeputusanMinggu09Test.pengajuanDibatalkanMasihMenempatiJadwal`