package dompetdeadline.service;

import static dompetdeadline.testing.DataUji.CETAK;
import static dompetdeadline.testing.DataUji.UANG_SAKU;
import static dompetdeadline.testing.DataUji.transaksi;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dompetdeadline.model.JenisKategori;
import dompetdeadline.model.Transaksi;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class CsvServiceTest {
    private final CsvService csv = new CsvService();

    private String ekspor(List<Transaksi> daftar) throws IOException {
        StringWriter penulis = new StringWriter();
        csv.ekspor(daftar, penulis);
        return penulis.toString();
    }

    @Test
    void eksporMenuliskanHeaderDanSemuaKolomWajib() throws IOException {
        Transaksi t = transaksi(1, LocalDate.of(2026, 11, 5), 15_000, CETAK, 10L);
        t.setTugasJudul("Laporan Praktikum");
        t.setCatatan("Cetak 30 halaman");

        String[] baris = ekspor(Arrays.asList(t)).split("\r\n");
        assertEquals("\uFEFFtanggal,kategori,jenis,jumlah,tugas_terkait,catatan", baris[0]);
        assertEquals("2026-11-05,Cetak & Fotokopi,Pengeluaran,15000,Laporan Praktikum,Cetak 30 halaman", baris[1]);
    }

    @Test
    void eksporMengutipKomaDanTandaKutipDalamCatatan() throws IOException {
        Transaksi t = transaksi(1, LocalDate.of(2026, 11, 5), 20_000, CETAK, null);
        t.setCatatan("Kertas \"A4\", 2 rim");

        String hasil = ekspor(Arrays.asList(t));
        assertTrue(hasil.contains("\"Kertas \"\"A4\"\", 2 rim\""));
    }

    @Test
    void eksporLaluBacaMengembalikanDataYangSama() throws IOException {
        Transaksi a = transaksi(1, LocalDate.of(2026, 11, 1), 1_500_000, UANG_SAKU, null);
        a.setCatatan("Kiriman bulanan, dari ibu");
        Transaksi b = transaksi(2, LocalDate.of(2026, 11, 5), 15_000, CETAK, 10L);
        b.setTugasJudul("Laporan, Bab 1");
        b.setCatatan("Baris pertama\nBaris kedua");

        CsvService.HasilBaca hasil = csv.baca(new StringReader(ekspor(Arrays.asList(a, b))));

        assertEquals(0, hasil.getGalat().size());
        assertEquals(2, hasil.getBaris().size());
        BarisCsv satu = hasil.getBaris().get(0);
        assertEquals(LocalDate.of(2026, 11, 1), satu.getTanggal());
        assertEquals(JenisKategori.PEMASUKAN, satu.getJenis());
        assertEquals(1_500_000, satu.getJumlah());
        assertEquals("Kiriman bulanan, dari ibu", satu.getCatatan());
        assertNull(satu.getJudulTugas());
        BarisCsv dua = hasil.getBaris().get(1);
        assertEquals("Laporan, Bab 1", dua.getJudulTugas());
        assertEquals("Baris pertama\nBaris kedua", dua.getCatatan());
    }

    @Test
    void bacaMelewatiBarisBermasalahDanMenjelaskanAlasannya() throws IOException {
        String isi = "tanggal,kategori,jenis,jumlah,tugas_terkait,catatan\n"
                + "2026-11-01,Makan,Pengeluaran,12000,,Siang\n"
                + "besok,Makan,Pengeluaran,12000,,Tanggal salah\n"
                + "2026-11-02,Makan,Pengeluaran,-500,,Jumlah negatif\n"
                + "2026-11-03,Makan,Hadiah,5000,,Jenis salah\n";
        CsvService.HasilBaca hasil = csv.baca(new StringReader(isi));

        assertEquals(1, hasil.getBaris().size());
        assertEquals(3, hasil.getGalat().size());
        assertTrue(hasil.getGalat().get(0).startsWith("Data ke-2"));
    }

    @Test
    void bacaMenolakBerkasTanpaKolomWajib() {
        ValidasiException e = assertThrows(ValidasiException.class,
                () -> csv.baca(new StringReader("nama,harga\nA,1000\n")));
        assertTrue(e.getMessage().contains("tanggal"));
    }

    @Test
    void bacaMenolakBerkasKosong() {
        assertThrows(ValidasiException.class, () -> csv.baca(new StringReader("")));
    }

    @Test
    void bacaMenerimaKolomOpsionalTidakAda() throws IOException {
        String isi = "tanggal,kategori,jenis,jumlah\r\n26/11/2026,Transportasi,pengeluaran,\"10.000\"\r\n";
        CsvService.HasilBaca hasil = csv.baca(new StringReader(isi));
        assertEquals(1, hasil.getBaris().size());
        assertEquals(10_000, hasil.getBaris().get(0).getJumlah());
        assertEquals("", hasil.getBaris().get(0).getCatatan());
    }
}
