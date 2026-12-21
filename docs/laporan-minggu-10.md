# Laporan Minggu 10: Design Pattern dan Testing

Nama: Muhammad Fajri Abdullah
NIM: 250202979

## 1. Tujuan dan ruang lingkup

Minggu 10 saya mengerjakan penerapan design pattern Factory dan Strategy pada sistem Aset-Pinjam, lalu menulis unit test sendiri di folder `mahasiswa/`. Untuk Factory, pembuatan objek aset yang biasanya langsung memakai konstruktor saya pindahkan ke satu pintu yaitu `AsetFactory.buat`, supaya kalau nanti ada jenis aset baru tidak perlu mencari semua percabangan `if (jenis == ...)` di banyak tempat. Untuk Strategy, perhitungan denda dipisahkan dari `LayananDenda` lewat interface `AturanDenda`, jadi aturan denda bisa diganti tanpa mengubah `LayananDenda`. Setelah itu saya menambahkan 8 tes di `AturanMahasiswaTest` untuk membuktikan keputusan-keputusan yang sudah saya tulis di `docs/asumsi.md`.

## 2. Desain

### Factory: `AsetFactory`

Di `AsetFactory.buat` saya memakai `switch` expression dari `JenisAset` supaya semua jenis harus tertangani dan kalau ada yang terlewat compiler langsung memberi error. Sebelum masuk ke switch, `jenis` dan `atribut` dicek dulu tidak boleh null, lalu jumlah atributnya harus sesuai jenisnya. Untuk `RUANG`, `kapasitas` di-`parseInt` dan kalau gagal `NumberFormatException`-nya dibungkus menjadi `IllegalArgumentException` supaya error yang keluar seragam. Untuk `ALAT_LAB`, `tingkatRisiko` di-trim lalu diubah ke huruf besar dulu sebelum `TingkatRisiko.valueOf(...)`, jadi input seperti `" tinggi "` tetap diterima. Tapi nama yang memang tidak ada di enum seperti `"SANGAT-TINGGI"` tetap ditolak. Validasi isi seperti laboratorium kosong atau kapasitas negatif tidak saya taruh di factory karena itu sudah dikerjakan konstruktor masing-masing class, jadi factory hanya mengurus bentuk dan format input saja.

### Strategy: `LayananDenda`

`LayananDenda` tidak menghitung denda sendiri. Class ini hanya menyimpan `AturanDenda` yang dikirim lewat konstruktor dalam field `private final`, lalu method `hitung` memanggil `aturan.hitung(aset, hariTerlambat)`. Dengan cara ini `LayananDenda` tidak perlu tahu rumus denda yang dipakai, mau `DendaFlat`, `DendaProgresif`, atau lambda. Kalau aturannya null saya lempar `IllegalArgumentException` dari konstruktor supaya tidak terjadi `NullPointerException` di tengah jalan.

## 3. Hasil

Perintah yang dijalankan:

```powershell
.\scripts\uji.ps1 -Minggu 10
```

Keluaran terakhir:

```
AturanMahasiswaTest : Tests run: 8,  Failures: 0, Errors: 0, Skipped: 0
Minggu10PatternTest : Tests run: 7,  Failures: 0, Errors: 0, Skipped: 0
Tests run: 71, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Tangkapan layar: (tempel screenshot tes hijau di sini)
Tautan commit: (isi setelah commit dan push)

### Tes yang saya anggap paling penting

Dari 8 tes yang saya tulis, tiga yang menurut saya paling penting:

1. **`factoryMenolakMasukanTidakValid`** — menguji input `"delapan"`, `"-5"`, `"SANGAT-TINGGI"`, dan atribut null. Menurut saya ini penting karena input yang salah harus berakhir jadi `IllegalArgumentException` yang jelas, bukan error lain seperti `NumberFormatException` atau `NullPointerException` yang membingungkan pemanggil. Kalau bagian ini tidak dites, bisa saja nanti perubahan kecil membuat error yang keluar jadi beda.
2. **`dendaProgresifTidakLebihMurahDariFlat`** — menguji keputusan A-02 saya. Tes ini mengecek 0 hari hasilnya 0, lalu dari hari 1 sampai 30 denda progresif tidak boleh lebih murah dari denda flat, dan di hari ke-30 harus benar-benar lebih besar. Kalau nanti rumusnya berubah tanpa sengaja, tes ini langsung gagal.
3. **`layananDendaMendelegasikanKeStrategi`** — membuktikan `LayananDenda` benar-benar memakai strategi yang dikirim (saya tes pakai lambda `(aset, hari) -> 42L`) dan bukan menghitung sendiri. Ini yang membedakan Strategy dengan cuma menambah class baru.

## 4. Keputusan dan asumsi

- **Batas waktu bentrok (A-03):** Peminjaman 09:00-11:00 dan 11:00-13:00 pada aset yang sama saya anggap tidak bentrok, karena waktu selesai adalah batas akhir pemakaian dan tidak termasuk pemakaian. Tesnya ada di `BatasBentrokTest.selesaiSamaDenganMulai`.
- **Rumus denda progresif (A-02):** Denda progresif = denda flat x (1 + 0.1 x hari terlambat). Contoh laptop dengan tarif 6000 dan terlambat 1 hari: denda flat = 1 x 2 x 6000 = 12000, lalu denda progresif = 12000 x (1 + 0,1) = 13200. Tesnya ada di `AturanMahasiswaTest.dendaProgresifTidakLebihMurahDariFlat`.
- **Status dan kuota (A-04):** `DIAJUKAN` tidak dihitung dalam kuota karena pengajuan belum tentu diterima, hanya `DISETUJUI` dan `DIPINJAM` yang dihitung. `DITOLAK` dan `DIBATALKAN` tidak menempati jadwal. Tesnya ada di `KeputusanMinggu09Test`.
- **Penulisan tingkat risiko (A-05):** Input `tingkatRisiko` tidak harus persis huruf besar, `" tinggi "` diterima sebagai `TINGGI`, tapi nama yang tidak ada di enum tetap ditolak. Tesnya ada di `AturanMahasiswaTest.factoryMembuatAlatLab` dan `AturanMahasiswaTest.factoryMenolakMasukanTidakValid`.

## 5. Kendala dan solusi

- **Kendala yang dihadapi:** Saat membuat cabang `ALAT_LAB`, saya sempat menulis `new AlatLab(kode, nama, atribut[0], atribut[1])` padahal parameter terakhir harus `TingkatRisiko` bukan `String`, jadi code-nya tidak bisa di-compile. Saya juga sempat salah memakai `assertThatThrownBy` untuk tes yang seharusnya sukses, dan menulis `import id.ac.upb.asetpinjam.mahasiswa;` yang membuat compile error.
- **Solusi yang diterapkan:** Untuk `ALAT_LAB` saya parsing dulu `atribut[1]` dengan `TingkatRisiko.valueOf(...)` setelah di-trim dan diubah ke huruf besar, lalu hasilnya yang dikirim ke konstruktor. Untuk tes yang sukses saya ganti memakai `assertThat(hasil)` lalu cast ke tipe konkretnya sebelum memanggil getter. Import yang salah saya hapus karena class tes sudah berada di package yang sama. Pengecekan error ini dibantu AI sebagai korektor, tapi perbaikannya saya lakukan sendiri di editor.

## 6. Refleksi

Kalau mengulang minggu ini, saya akan menulis tes berbarengan dengan code, bukan setelah code-nya selesai. Waktu menulis tes setelah code jadi, saya sempat merasa semuanya sudah jelas benar, padahal kasus batas seperti angka negatif, enum yang tidak dikenal, dan atribut null baru kepikiran saat menulis tes. Ke depannya saya mau mulai dari daftar perilaku yang ingin dibuktikan dulu, baru menulis code-nya. Satu hal yang saya pahami lebih baik sekarang: tes itu bukan cuma formalitas supaya CI hijau, tapi cara saya menjaga keputusan desain sendiri supaya tidak berubah diam-diam.
