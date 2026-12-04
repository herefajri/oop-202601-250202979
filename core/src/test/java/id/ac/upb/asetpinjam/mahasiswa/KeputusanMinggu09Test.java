package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DIBATALKAN;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DISETUJUI;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DITOLAK;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Keputusan saya untuk aturan ambigu minggu 9 (lihat docs/asumsi.md A-04):
 * DIAJUKAN tidak dihitung dalam kuota, dan DITOLAK/DIBATALKAN masih menempati jadwal.
 */
@Tag("week9")
class KeputusanMinggu09Test {

    @Test
    void pengajuanDiajukanTidakDihitungDalamKuota() {
        int kuota = Varian.aktif().kuotaLaptop;
        JadwalPeminjaman jadwal = new JadwalPeminjaman(kuota);
        Peminjam budi = peminjam("P-BUDI");

        for (int i = 1; i <= kuota; i++) {
            jadwal.ajukan(pinjam("k" + i, budi, laptop("L-" + i), 8, 9));
        }

        // Semua masih DIAJUKAN, jadi kuota belum terpakai dan pengajuan berikutnya tetap boleh.
        assertThatCode(() -> jadwal.ajukan(pinjam("k-extra", budi, laptop("L-EXTRA"), 8, 9)))
                .doesNotThrowAnyException();
        assertThat(jadwal.semuaUrutMulai()).hasSize(kuota + 1);
    }

    @Test
    void pengajuanDitolakMasihMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjaman ditolak = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        ditolak.ubahStatus(DITOLAK);
        jadwal.tambah(ditolak);

        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 10, 12);
        assertThatThrownBy(() -> jadwal.ajukan(baru))
                .isInstanceOf(PeminjamanBentrokException.class)
                .hasMessageContaining("R-1");
        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }

    @Test
    void pengajuanDibatalkanMasihMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(Varian.aktif().kuotaLaptop);
        Peminjaman dibatalkan = pinjam("1", peminjam("P1"), ruang("R-1"), 9, 11);
        dibatalkan.ubahStatus(DISETUJUI);
        dibatalkan.ubahStatus(DIBATALKAN);
        jadwal.tambah(dibatalkan);

        Peminjaman baru = pinjam("2", peminjam("P2"), ruang("R-1"), 10, 12);
        assertThatThrownBy(() -> jadwal.ajukan(baru))
                .isInstanceOf(PeminjamanBentrokException.class)
                .hasMessageContaining("R-1");
        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }
}
