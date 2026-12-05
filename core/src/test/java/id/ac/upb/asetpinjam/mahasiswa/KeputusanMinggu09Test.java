package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week9")
class KeputusanMinggu09Test {

    @Test 
    void dibatalkanTidakMenghalangiJadwalBaru() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);

        Peminjaman lama = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        jadwal.tambah(lama);
        lama.ubahStatus(StatusPeminjaman.DISETUJUI);
        lama.ubahStatus(StatusPeminjaman.DIBATALKAN);

        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);

        assertThatCode(() -> jadwal.ajukan(baru)). doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(2);

    }
        
    @Test 
    void ditolakTidakMenghalangiJadwalBaru() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);

        Peminjaman lama = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        jadwal.tambah(lama);
        lama.ubahStatus(StatusPeminjaman.DITOLAK);

        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 9, 11);

        assertThatCode(() -> jadwal.ajukan(baru)). doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }
    
    @Test 
    void diajukanTidakDihitungKuota() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        var udin = peminjam("P-UDIN");

        for (int nomor =1; nomor <= kuota; nomor++) {
            Peminjaman p = pinjam("d" + nomor, udin, laptop("L-" + nomor), 8, 9);
            jadwal.tambah(p);
        }

        Peminjaman lagi = pinjam("lebih", udin, laptop("L-LEBIH"), 13, 14);

        assertThatCode(() -> jadwal.ajukan(lagi)).doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(kuota + 1);

    }
}