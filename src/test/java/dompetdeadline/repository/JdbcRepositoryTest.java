package dompetdeadline.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dompetdeadline.model.JenisKategori;
import dompetdeadline.model.Kategori;
import dompetdeadline.model.Prioritas;
import dompetdeadline.model.Transaksi;
import dompetdeadline.model.Tugas;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Uji integrasi: repository JDBC terhadap berkas SQLite sementara. */
class JdbcRepositoryTest {
    @TempDir
    Path folder;

    private JdbcKategoriRepository kategoriRepo;
    private JdbcTugasRepository tugasRepo;
    private JdbcTransaksiRepository transaksiRepo;

    @BeforeEach
    void siapkan() {
        Database database = new Database(folder.resolve("uji.db"));
        database.inisialisasi();
        kategoriRepo = new JdbcKategoriRepository(database);
        tugasRepo = new JdbcTugasRepository(database);
        transaksiRepo = new JdbcTransaksiRepository(database);
    }

    private Kategori kategoriPengeluaran() {
        for (Kategori k : kategoriRepo.semua()) {
            if (k.getJenis() == JenisKategori.PENGELUARAN) {
                return k;
            }
        }
        throw new IllegalStateException("kategori awal tidak ada");
    }

    private Tugas simpanTugas(String judul) {
        return tugasRepo.simpan(new Tugas(0, judul, "PBO", LocalDateTime.of(2026, 12, 1, 8, 30),
                Prioritas.TINGGI, false));
    }

    private Transaksi transaksi(long jumlah, Long tugasId) {
        Transaksi t = new Transaksi();
        t.setTanggal(LocalDate.of(2026, 11, 5));
        t.setJumlah(jumlah);
        t.setKategori(kategoriPengeluaran());
        t.setTugasId(tugasId);
        t.setCatatan("uji");
        return t;
    }

    @Test
    void kategoriAwalTersediaUntukPemasukanDanPengeluaran() {
        List<Kategori> semua = kategoriRepo.semua();
        assertFalse(semua.isEmpty());
        assertTrue(semua.stream().anyMatch(k -> k.getJenis() == JenisKategori.PEMASUKAN));
        assertTrue(semua.stream().anyMatch(k -> k.getJenis() == JenisKategori.PENGELUARAN));
    }

    @Test
    void inisialisasiDuaKaliTidakMenggandakanKategori() {
        int sebelum = kategoriRepo.semua().size();
        new Database(folder.resolve("uji.db")).inisialisasi();
        assertEquals(sebelum, kategoriRepo.semua().size());
    }

    @Test
    void tambahKategoriBaruMendapatIdDanBisaDibaca() {
        Kategori baru = kategoriRepo.tambah("Kos", JenisKategori.PENGELUARAN);
        assertTrue(baru.getId() > 0);
        assertTrue(kategoriRepo.semua().contains(baru));
    }

    @Test
    void tugasDisimpanDiubahDanDitandaiSelesai() {
        Tugas tugas = simpanTugas("Laporan");
        assertTrue(tugas.getId() > 0);

        tugas.setJudul("Laporan Akhir");
        tugas.setPrioritas(Prioritas.RENDAH);
        tugasRepo.simpan(tugas);
        tugasRepo.setSelesai(tugas.getId(), true);

        Tugas dibaca = tugasRepo.semua().get(0);
        assertEquals("Laporan Akhir", dibaca.getJudul());
        assertEquals(Prioritas.RENDAH, dibaca.getPrioritas());
        assertEquals(LocalDateTime.of(2026, 12, 1, 8, 30), dibaca.getTenggat());
        assertTrue(dibaca.isSelesai());
    }

    @Test
    void transaksiMenyimpanHubunganKeTugasDanBolehTanpaTugas() {
        Tugas tugas = simpanTugas("Laporan");
        transaksiRepo.simpan(transaksi(15_000, tugas.getId()));
        transaksiRepo.simpan(transaksi(7_000, null));

        List<Transaksi> semua = transaksiRepo.semua();
        assertEquals(2, semua.size());
        Transaksi terkait = semua.stream().filter(t -> t.getJumlah() == 15_000).findFirst().get();
        Transaksi bebas = semua.stream().filter(t -> t.getJumlah() == 7_000).findFirst().get();
        assertEquals(Long.valueOf(tugas.getId()), terkait.getTugasId());
        assertEquals("Laporan", terkait.getTugasJudul());
        assertNull(bebas.getTugasId());
    }

    @Test
    void transaksiDapatDiubahDanDihapus() {
        Transaksi t = transaksiRepo.simpan(transaksi(10_000, null));
        t.setJumlah(12_500);
        t.setCatatan("sudah diubah");
        transaksiRepo.simpan(t);

        Transaksi dibaca = transaksiRepo.semua().get(0);
        assertEquals(12_500, dibaca.getJumlah());
        assertEquals("sudah diubah", dibaca.getCatatan());

        transaksiRepo.hapus(t.getId());
        assertTrue(transaksiRepo.semua().isEmpty());
    }

    @Test
    void menghapusTugasMelepaskanTransaksiTanpaMenghapusnya() {
        Tugas tugas = simpanTugas("Laporan");
        transaksiRepo.simpan(transaksi(15_000, tugas.getId()));

        tugasRepo.hapus(tugas.getId());

        List<Transaksi> semua = transaksiRepo.semua();
        assertEquals(1, semua.size());
        assertNull(semua.get(0).getTugasId());
    }

    @Test
    void simpanBanyakDibatalkanSemuanyaBilaAdaSatuYangGagal() {
        Transaksi baik = transaksi(5_000, null);
        Transaksi rusak = transaksi(6_000, null);
        rusak.setKategori(new Kategori(9_999, "Tidak Ada", JenisKategori.PENGELUARAN));

        assertThrows(DataException.class, () -> transaksiRepo.simpanBanyak(Arrays.asList(baik, rusak)));
        assertTrue(transaksiRepo.semua().isEmpty());
    }
}
