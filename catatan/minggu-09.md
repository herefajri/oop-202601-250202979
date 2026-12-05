# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan
Mengerjakan tiga exception: `StatusTidakSahException` untuk perpindahan status asal dan tujuan yang tidak sesuai aturan bisnis, `PeminjamanBentrokException` untuk jadwal bentrok, dan `KuotaHabisException` untuk kuota laptop yang habis. Pengisian `Peminjaman.ubahStatus` ditujukan agar memvalidasi transisi status dan `JadwalPeminjaman.ajukan` ditujukan untuk memeriksa bentrok dan kuota sebelum melakukan penambahan data. Penyesuaian bentrok agar status `DITOLAK` dan `DIBATALKAN` tidak memenuhi jadwal. Menulis `KeputusanMinggu09Test`.

## Keputusan desain
- Status `DIBATALKAN` dan `DITOLAK` tidak menempati jadwal, karena peminjaman dibatalkan, otomatis waktu atau jam pinjam kosong, dan sebaiknya digunakan oleh peminjam lain.
- `DIAJUKAN` tidak dihitung kuota, karena diajukan belum memiliki kepastian `DISETUJUI` atau `DITOLAK`.

## Kendala
- **Kendala yang dihadapi:** Kebingungan membedakan aturan jadwal dan kuota dan masalah seperti kesalahan pemasukkan `tujuan` terhadap `asal` yang berbeda
- **Solusi yang diterapkan:** Pemisahan aturan berdasarkan tes pembatalan pemakaian ruang dan tes kuota pemakaian laptop/aset. Pengecekkan error yang dibantu dengan AI pada bagian pengisian `asal` dan `tujuan` di bagian method `bolehPindah`.

## Penggunaan AI
- **Alat yang dipakai:** DeepSeek
- **Bagian yang dibantu AI:** Penjelasan konsep, review code, dan Error Checking.
- **Prompt utama:**
    - Penjelasan menggunakan 3 metode, penjelasan secara formal, sederhana, analogi. Nanti misalkan list itu bagimana, pakai analogi, dan contoh kodenya dalam konteks analogi. 
    - Kenapa perlu mengubah konstruktor dan menambah method baru, padahal di docs tidak disebut?.
    - Apa maksud masih menempati jadwal? Kalau peminjaman di jam 9 - 11 dibatalkan, apakah masih dianggap terpakai atau terjadwal?.
- **Yang saya ubah atau tolak dari saran AI, dan alasannya:** Bantuan untuk menyelesaikan semuanya, memilih menggunakan penulisan manual sebagai sarana memahami dengan praktek dan dibantu di beberapa aspek oleh AI.
- **Satu hal yang saya pahami lebih baik sekarang:**
Exception pada praktikum ini menerapkan terkait penampilan error seperti exeption pada umumnya, namun hal ini dibersamai dengan menjaga konsistensi keadaan objek, status dalam aturan bisnis (terutama bagian aturan jadwal dan kuota), dan juga keputusan akan bentrok.
