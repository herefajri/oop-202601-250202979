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

## A-04: Status terkait DIAJUKAN dan DITOLAK/DIBATALKAN
- Pertanyaan: Apakah DIAJUKAN dihitung dalam kuota? Apakah DITOLAK/DIBATALKAN masih menempati jadwal?
- Keputusan: DIAJUKAN tidak dihitung status DIAJUKAN dalam kuota, hanya status DISETUJUI dan DIPINJAM yang dihitung dalam kuota. DITOLAK/DIBATALKAN tidak menempati jadwal.
- Alasan: DIAJUKAN belum berarti DITERIMA, ada probabilitas DITOLAK, maka jika tidak ada kepastian, ada baiknya tidak memasukkannya dalam hitungan kuota. DITOLAK dan DIBATALKAN juga didesain tidak menempati jadwal karena jadwal kosong seharusnya diisi bukan diterantarkan.
- Dampak ke kode: `JadwalPeminjaman.ajukan` menghitung kuota hanya dari status DISETUJUI atau DIPINJAM. `JadwalPeminjaman.bentrok` mengabaikan status DITOLAK dan DIBATALKAN.
- Tes yang membuktikan: `KeputusanMinggu09Test.diajukanTidakDihitungKuota`, `KeputusanMinggu09Test.dibatalkanTidakMenghalangiJadwalBaru`, `KeputusanMinggu09Test.ditolakTidakMenghalangiJadwalBaru`.

## A-05: Penulisan tingkat risiko di AsetFactory
- Pertanyaan: Apakah input tingkat risiko untuk `ALAT_LAB` harus persis huruf besar semua seperti nama enum `TingkatRisiko`, atau boleh ditulis dengan huruf kecil dan spasi berlebih?
- Keputusan: Tidak mewajibkan input persis huruf besar. `AsetFactory` memangkas spasi lalu mengubahnya ke huruf besar dulu (`trim().toUpperCase()`) sebelum memanggil `TingkatRisiko.valueOf(...)`, jadi contoh seperti `"tinggi"`, `"Tinggi"`, dan `" tinggi "` semuanya dianggap `TINGGI`. Tapi nama yang memang tidak ada di enum seperti `"SANGAT-TINGGI"` tetap ditolak dengan `IllegalArgumentException`.
- Alasan: Input yang diketik manusia sering tidak konsisten huruf besar-kecilnya dan terkadang tidak sengaja memberi spasi. Menormalkan input di satu pintu (factory) lebih aman daripada membiarkan pemanggil menebak format yang benar, dan ini tidak mengubah aturan bisnis karena hasil akhirnya tetap salah satu nilai `TingkatRisiko`. Nilai yang tidak dikenal tetap ditolak supaya tidak diam-diam dipaksa masuk menjadi risiko lain.
- Dampak ke kode: `AsetFactory.buat` cabang `ALAT_LAB` memakai `atribut[1].trim().toUpperCase()` sebelum `TingkatRisiko.valueOf(...)`, lalu membungkus kegagalan enum menjadi `IllegalArgumentException`.
- Tes yang membuktikan: `AturanMahasiswaTest.factoryMembuatAlatLab`, `AturanMahasiswaTest.factoryMenolakMasukanTidakValid`.