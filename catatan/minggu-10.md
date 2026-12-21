# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Pengerjaan minggu 10 meliputi penerapan pola Factory dan Strategy lalu dilanjutkan dengan penulisan unit test di folder `mahasiswa/`. Pada `AsetFactory.buat` dibuat satu pintu pembuatan aset sesuai `JenisAset` dengan `switch` expression; `RUANG` membutuhkan atribut kapasitas, `LAPTOP` membutuhkan spesifikasi dan nomorInventaris, sedangkan `ALAT_LAB` membutuhkan laboratorium dan tingkatRisiko. Validasi `jenis` dan `atribut` null, jumlah atribut, parsing angka, dan konversi enum `TingkatRisiko` dibungkus menjadi `IllegalArgumentException`. Pada `LayananDenda`, `AturanDenda` disimpan dalam field `private final` lewat konstruktor dan method `hitung` mendelegasikan ke `aturan.hitung(aset, hariTerlambat)`. Penulisan 8 tes dilakukan di `AturanMahasiswaTest` dengan `@Tag("week10")`, mencakup pembuatan ketiga jenis aset, penolakan input tidak valid, delegasi Strategy, dan rumus denda progresif. Selain itu ditambahkan entri A-05 di `docs/asumsi.md` dan laporan singkat `docs/laporan-minggu-10.md`.

## Keputusan desain
- Pada `AsetFactory`, validasi isi seperti laboratorium kosong dan kapasitas negatif tidak diulang di factory karena sudah ditangani konstruktor `AlatLab` dan `Ruang`; factory hanya mengurus jumlah atribut dan format input.
- Pada `ALAT_LAB`, `tingkatRisiko` di-trim lalu diubah ke huruf besar dengan `.toUpperCase()` sebelum `TingkatRisiko.valueOf(...)`, sehingga input seperti `" tinggi "` diterima sebagai `TINGGI`, tetapi nama enum yang tidak ada tetap ditolak. Keputusan ini dicatat di `docs/asumsi.md` sebagai A-05.
- Strategy disuntikkan lewat konstruktor `LayananDenda` dan disimpan dalam field `final`; aturan null ditolak dengan `IllegalArgumentException` supaya tidak muncul `NullPointerException` saat `hitung` dipanggil. Pertukaran aturan dilakukan dengan membuat `LayananDenda` baru dengan aturan lain (`DendaFlat`/`DendaProgresif`), bukan mengubah field.
- Tes denda progresif mengikuti keputusan A-02 (denda flat x (1 + 0,1 x hari)), dengan pengecekan 0 hari = 0, tidak lebih murah dari flat untuk hari 1 sampai 30, dan lebih besar pada hari ke-30.

## Kendala
- **Kendala yang dihadapi:** Penulisan cabang `ALAT_LAB` sempat mengirim `atribut[1]` bertipe `String` langsung ke konstruktor `AlatLab` padahal parameter terakhir bertipe `TingkatRisiko`, sehingga compile gagal. Terjadi juga kesalahan penulisan `import id.ac.upb.asetpinjam.mahasiswa;` yang dianggap bukan class, tertinggalnya tanda `:` setelah blok `case`, dan penggunaan `assertThatThrownBy` untuk kasus yang seharusnya sukses sehingga `getKapasitas` tidak bisa dipanggil pada hasil AssertJ. Jumlah tes di folder `mahasiswa/` juga sempat baru 4 sampai 6 padahal checker menuntut minimal 9 `@Test`.
- **Solusi yang diterapkan:** `atribut[1]` diparsing dulu dengan `TingkatRisiko.valueOf(atribut[1].trim().toUpperCase())` dibungkus `try/catch`, import yang salah dihapus, dan sintaks switch dirapikan. Tes yang seharusnya sukses diganti menjadi `assertThat(hasil).isInstanceOf(Ruang.class)` lalu cast untuk memanggil `getKapasitas()`. Kekurangan tes ditambahkan hingga `AturanMahasiswaTest` berisi 8 tes. Pengecekan error dan koreksi dibantu AI, sedangkan perbaikan dilakukan sendiri di editor.

## Penggunaan AI
- **Alat yang dipakai:** DeepSeek
- **Bagian yang dibantu AI:**
    - Pemahaman konsep Factory dan Strategy serta hubungannya dengan `AturanDenda` yang sudah ada.
    - Review dan koreksi `AsetFactory` (cabang `RUANG` diberi contoh, `ALAT_LAB` dikoreksi setelah salah tipe) serta `LayananDenda.hitung`.
    - Penambahan tes terakhir di `AturanMahasiswaTest` (`factoryMenolakMasukanTidakValid`, `layananDendaMendelegasikanKeStrategi`, `dendaProgresifTidakLebihMurahDariFlat`) dan perapian nama method.
    - Penyusunan entri A-05 pada `docs/asumsi.md` dan draf `docs/laporan-minggu-10.md`.
- **Prompt utama:**
    - "Bisa bantu saya memahami week 10 dengan pendekatan yang lebih inovatif? sebelumnya kita pakai metode Standar, Sederhana, Analogi, dan QnS... sekarang kita ubah dimana pembahasannya dimulai dari pembahasan umum nya lalu lanjut ke kodingannya."
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** Penolakan dilakukan terhadap pengubahan file kode secara langsung sebelum deadline; `AsetFactory` dan `LayananDenda` ditulis dan diperbaiki sendiri dulu, AI hanya dipakai untuk review dan menunjukkan kesalahan. Draf laporan minggu 10 juga diminta ditulis ulang karena bahasa yang dipakai terasa formal dan tidak sesuai gaya catatan sebelumnya.
- **Satu hal yang saya pahami lebih baik sekarang:** Factory memusatkan pembuatan objek dan parsing input di satu tempat, sedangkan Strategy memisahkan algoritma denda dari pemakainya lewat interface yang disuntikkan lewat konstruktor. Unit test dipakai untuk membuktikan keputusan yang sudah ditulis di `docs/asumsi.md`, bukan sekadar membuat CI hijau.
