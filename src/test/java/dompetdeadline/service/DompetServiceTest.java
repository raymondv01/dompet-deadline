package dompetdeadline.service;

import static dompetdeadline.testing.DataUji.tugas;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dompetdeadline.model.JenisKategori;
import dompetdeadline.model.Kategori;
import dompetdeadline.model.Transaksi;
import dompetdeadline.model.Tugas;
import dompetdeadline.testing.KategoriRepositoryMemori;
import dompetdeadline.testing.TransaksiRepositoryMemori;
import dompetdeadline.testing.TugasRepositoryMemori;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DompetServiceTest {
    @TempDir
    Path folder;

    private DompetService service;
    private Kategori uangSaku;
    private Kategori cetak;

    @BeforeEach
    void siapkan() {
        TugasRepositoryMemori tugasRepo = new TugasRepositoryMemori();
        service = new DompetService(new KategoriRepositoryMemori(), tugasRepo, new TransaksiRepositoryMemori(tugasRepo));
        uangSaku = service.tambahKategori("Uang Saku", JenisKategori.PEMASUKAN);
        cetak = service.tambahKategori("Cetak & Fotokopi", JenisKategori.PENGELUARAN);
    }

    private Transaksi buatTransaksi(LocalDate tanggal, long jumlah, Kategori kategori, Long tugasId) {
        Transaksi t = new Transaksi();
        t.setTanggal(tanggal);
        t.setJumlah(jumlah);
        t.setKategori(kategori);
        t.setTugasId(tugasId);
        return t;
    }

    private Tugas simpanTugas(String judul, LocalDateTime tenggat) {
        return service.simpanTugas(tugas(0, judul, tenggat, false));
    }

    @Test
    void simpanTransaksiMenolakJumlahNolDenganPesanYangJelas() {
        Transaksi t = buatTransaksi(LocalDate.of(2026, 11, 1), 0, cetak, null);
        ValidasiException e = assertThrows(ValidasiException.class, () -> service.simpanTransaksi(t));
        assertTrue(e.getMessage().contains("lebih besar dari 0"));
    }

    @Test
    void simpanTransaksiMenolakTanpaKategori() {
        Transaksi t = buatTransaksi(LocalDate.of(2026, 11, 1), 5_000, null, null);
        assertThrows(ValidasiException.class, () -> service.simpanTransaksi(t));
    }

    @Test
    void simpanTransaksiMenolakTahunTidakMasukAkal() {
        Transaksi t = buatTransaksi(LocalDate.of(26, 11, 1), 5_000, cetak, null);
        ValidasiException e = assertThrows(ValidasiException.class, () -> service.simpanTransaksi(t));
        assertEquals("tanggal", e.getBidang());
        assertTrue(e.getMessage().contains("Tahun"));
    }

    @Test
    void simpanTugasMenolakJudulKosong() {
        Tugas t = tugas(0, "   ", LocalDateTime.of(2026, 12, 1, 8, 0), false);
        ValidasiException e = assertThrows(ValidasiException.class, () -> service.simpanTugas(t));
        assertTrue(e.getMessage().contains("Judul"));
    }

    @Test
    void tambahKategoriMenolakNamaKembarTanpaMemperhatikanHurufBesar() {
        assertThrows(ValidasiException.class, () -> service.tambahKategori("  cetak & FOTOKOPI ", JenisKategori.PENGELUARAN));
        // nama sama tetapi jenis berbeda masih boleh
        assertNotNull(service.tambahKategori("Cetak & Fotokopi", JenisKategori.PEMASUKAN));
    }

    @Test
    void daftarTugasMengisiTotalBiayaDariPengeluaranTerkait() {
        Tugas laporan = simpanTugas("Laporan", LocalDateTime.of(2026, 12, 1, 8, 0));
        service.simpanTransaksi(buatTransaksi(LocalDate.of(2026, 11, 5), 15_000, cetak, laporan.getId()));
        service.simpanTransaksi(buatTransaksi(LocalDate.of(2026, 11, 6), 10_000, cetak, laporan.getId()));
        service.simpanTransaksi(buatTransaksi(LocalDate.of(2026, 11, 6), 99_000, uangSaku, laporan.getId())); // pemasukan

        assertEquals(25_000, service.daftarTugas().get(0).getTotalBiaya());
    }

    @Test
    void ringkasanMenghitungSisaUangTenggatTerdekatDanBiayaTugasAktif() {
        Tugas aktif = simpanTugas("Aktif", LocalDateTime.of(2026, 12, 1, 8, 0));
        Tugas selesai = simpanTugas("Selesai", LocalDateTime.of(2026, 12, 2, 8, 0));
        service.tandaiSelesai(selesai.getId(), true);
        service.simpanTransaksi(buatTransaksi(LocalDate.of(2026, 11, 1), 1_000_000, uangSaku, null));
        service.simpanTransaksi(buatTransaksi(LocalDate.of(2026, 11, 2), 40_000, cetak, aktif.getId()));
        service.simpanTransaksi(buatTransaksi(LocalDate.of(2026, 11, 3), 60_000, cetak, selesai.getId()));

        RingkasanDashboard r = service.ringkasan(YearMonth.of(2026, 11));

        assertEquals(900_000, r.getSisaUang());
        assertEquals(1, r.getTenggatTerdekat().size());
        assertEquals("Aktif", r.getTenggatTerdekat().get(0).getJudul());
        assertEquals(40_000, r.getTotalBiayaTugasAktif());
    }

    @Test
    void eksporLaluImporDiBasisDataBaruMenghasilkanDataSama() throws IOException {
        Tugas laporan = simpanTugas("Laporan Praktikum", LocalDateTime.of(2026, 12, 1, 8, 0));
        Transaksi t = buatTransaksi(LocalDate.of(2026, 11, 5), 15_000, cetak, laporan.getId());
        t.setCatatan("Cetak, jilid");
        service.simpanTransaksi(t);
        Path berkas = folder.resolve("transaksi.csv");
        assertEquals(1, service.eksporCsv(berkas));
        assertTrue(Files.size(berkas) > 0);

        // basis data baru yang hanya berisi tugas dengan judul sama, tanpa kategori
        TugasRepositoryMemori tugasBaru = new TugasRepositoryMemori();
        DompetService baru = new DompetService(new KategoriRepositoryMemori(), tugasBaru, new TransaksiRepositoryMemori(tugasBaru));
        Tugas tugasBaruSimpan = baru.simpanTugas(tugas(0, "Laporan Praktikum", LocalDateTime.of(2026, 12, 1, 8, 0), false));

        HasilImpor hasil = baru.imporCsv(berkas);

        assertEquals(1, hasil.getBerhasil());
        assertEquals(0, hasil.getGalat().size());
        Transaksi masuk = baru.daftarTransaksi().get(0);
        assertEquals("Cetak & Fotokopi", masuk.getKategori().getNama());
        assertEquals(JenisKategori.PENGELUARAN, masuk.getJenis());
        assertEquals(15_000, masuk.getJumlah());
        assertEquals("Cetak, jilid", masuk.getCatatan());
        assertEquals(tugasBaruSimpan.getId(), (long) masuk.getTugasId());
    }

    @Test
    void imporMelaporkanTugasYangTidakDitemukan() throws IOException {
        Path berkas = folder.resolve("masuk.csv");
        Files.write(berkas, ("tanggal,kategori,jenis,jumlah,tugas_terkait,catatan\n"
                + "2026-11-05,Cetak,Pengeluaran,5000,Tugas Hantu,\n").getBytes(java.nio.charset.StandardCharsets.UTF_8));

        HasilImpor hasil = service.imporCsv(berkas);

        assertEquals(1, hasil.getBerhasil());
        assertEquals(1, hasil.getTugasTidakDitemukan());
    }
}
