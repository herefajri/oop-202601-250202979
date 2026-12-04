package id.ac.upb.asetpinjam.jadwal;


import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * TODO minggu 7: true jika {@code baru} bentrok dengan peminjaman yang sudah ada untuk ASET YANG SAMA.
     * Definisi "bentrok" di batas waktu (selesai sama dengan mulai) adalah KEPUTUSAN ANDA (docs/asumsi.md).
     */
    public boolean bentrok(Peminjaman baru) {
        for (Peminjaman lama : daftar) {
            boolean asetSama = baru.getAset().getKode().equals(lama.getAset().getKode());
            boolean tumpangTindih = baru.getMulai().isBefore(lama.getSelesai()) && lama.getMulai().isBefore(baru.getSelesai());
            if (asetSama && tumpangTindih) {
                return true;
            }
        }
        return false;
    }

    /** TODO minggu 7: semua peminjaman, diurutkan menurut waktu mulai (gunakan Comparator). */
    public List<Peminjaman> semuaUrutMulai() {
        List<Peminjaman> salinan = new ArrayList<>(daftar);
        salinan.sort(Comparator.comparing(Peminjaman::getMulai));
        return List.copyOf(salinan);
    }

    /** TODO minggu 7: peminjaman dikelompokkan menurut kode aset. */
    public Map<String, List<Peminjaman>> perAset() {
        Map<String, List<Peminjaman>> hasil = new LinkedHashMap<>();
        for (Peminjaman p : daftar) { 
            String kode = p.getAset().getKode();
            hasil.computeIfAbsent(kode, k -> new ArrayList<>()).add(p);
        }
        return hasil;
    }

    /** TODO minggu 7: hapus peminjaman berdasarkan id. True jika ada yang terhapus. */
    public boolean hapus(String id) {
        return daftar.removeIf(p-> p.getId().equals(id));
    }

    /**
     * Memeriksa lalu menambahkan. Bentrok: {@link PeminjamanBentrokException}. Peminjam sudah
     * memegang {@link #kuotaLaptop()} laptop aktif (DISETUJUI atau DIPINJAM) dan mengajukan laptop
     * lagi: {@link KuotaHabisException}. Bila gagal, jadwal tidak berubah.
     */
    public void ajukan(Peminjaman baru) {
        if (baru == null) {
            throw new IllegalArgumentException("Peminjaman wajib diisi");
        }
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(baru.getAset().getKode());
        }
        if (baru.getAset().getJenis() == JenisAset.LAPTOP && laptopAktif(baru.getPeminjam()) >= kuotaLaptop) {
            throw new KuotaHabisException(baru.getPeminjam().id(), kuotaLaptop);
        }
        daftar.add(baru);
    }

    /** Jumlah laptop yang sedang aktif (DISETUJUI/DIPINJAM) milik peminjam tertentu. */
    private long laptopAktif(Peminjam peminjam) {
        return daftar.stream()
                .filter(p -> p.getPeminjam().id().equals(peminjam.id()))
                .filter(p -> p.getAset().getJenis() == JenisAset.LAPTOP)
                .filter(p -> p.getStatus() == StatusPeminjaman.DISETUJUI
                        || p.getStatus() == StatusPeminjaman.DIPINJAM)
                .count();
    }
}
