package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week10")
class AturanMahasiswaTest {

    @Test
    void factoryMenolakJenisNull() {
        assertThatThrownBy(() -> AsetFactory.buat(null, "X", "Y"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMembuatRuang() {
        var hasil = AsetFactory.buat(JenisAset.RUANG, "R-10", "Aula", "80");
        assertThat(hasil).isInstanceOf(Ruang.class);
        assertThat(((Ruang) hasil).getKapasitas()).isEqualTo(80);
    }

    @Test
    void factoryMembuatLaptop() {
        var hasil = AsetFactory.buat(JenisAset.LAPTOP, "L-10", "Laptop", "i7/32GB", "INV-10");
        assertThat(hasil).isInstanceOf(Laptop.class);
        assertThat(((Laptop) hasil).getNomorInventaris()).isEqualTo("INV-10");
    }

    @Test
    void factoryMembuatAlatLab() {
        // " tinggi " sengaja diberi spasi dan huruf kecil: membuktikan trim + toUpperCase.
        var hasil = AsetFactory.buat(JenisAset.ALAT_LAB, "T-10", "Mikroskop", "Lab Fisika", " tinggi ");
        assertThat(hasil).isInstanceOf(AlatLab.class);
        assertThat(((AlatLab) hasil).getTingkatRisiko()).isEqualTo(TingkatRisiko.TINGGI);
    }

    @Test
    void factoryMenolakJumlahAtributSalah() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", new String[0]))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "10", "20"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-1", "Laptop", "i7"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakMasukanTidakValid() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "delapan"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-1", "Aula", "-5"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab", "SANGAT-TINGGI"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Alat", "Lab", (String) null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananDendaMendelegasikanKeStrategi() {
        Aset a = new Ruang("R-1", "Aula", 10);
        assertThat(new LayananDenda((aset, hari) -> 42L).hitung(a, 3)).isEqualTo(42L);
        assertThat(new LayananDenda(new DendaFlat()).hitung(a, 3)).isEqualTo(a.hitungDenda(3));
    }

    @Test
    void dendaProgresifTidakLebihMurahDariFlat() {
        Aset a = new Ruang("R-1", "Aula", 10);
        LayananDenda flat = new LayananDenda(new DendaFlat());
        LayananDenda progresif = new LayananDenda(new DendaProgresif());

        assertThat(progresif.hitung(a, 0)).isZero();
        for (int hari = 1; hari <= 30; hari++) {
            assertThat(progresif.hitung(a, hari))
                    .as("hari ke-%d", hari)
                    .isGreaterThanOrEqualTo(flat.hitung(a, hari));
        }
        assertThat(progresif.hitung(a, 30)).isGreaterThan(flat.hitung(a, 30));
    }
}
