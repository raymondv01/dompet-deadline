package dompetdeadline.service;

import static dompetdeadline.testing.DataUji.CETAK;
import static dompetdeadline.testing.DataUji.MAKAN;
import static dompetdeadline.testing.DataUji.UANG_SAKU;
import static dompetdeadline.testing.DataUji.transaksi;
import static dompetdeadline.testing.DataUji.tugas;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import dompetdeadline.model.Transaksi;
import dompetdeadline.model.Tugas;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class KeuanganServiceTest {
    private static final YearMonth NOVEMBER = YearMonth.of(2026, 11);
    private final KeuanganService service = new KeuanganService();

    private List<Transaksi> contoh() {
        return Arrays.asList(
                transaksi(1, LocalDate.of(2026, 11, 1), 1_500_000, UANG_SAKU, null),
                transaksi(2, LocalDate.of(2026, 11, 3), 25_000, MAKAN, null),
                transaksi(3, LocalDate.of(2026, 11, 5), 15_000, CETAK, 10L),
                transaksi(4, LocalDate.of(2026, 11, 7), 10_000, CETAK, 10L),
                transaksi(5, LocalDate.of(2026, 11, 9), 30_000, MAKAN, 20L),
                transaksi(6, LocalDate.of(2026, 10, 30), 500_000, UANG_SAKU, null),   // bulan lain
                transaksi(7, LocalDate.of(2026, 10, 31), 99_000, MAKAN, 10L));        // bulan lain
    }

    @Test
    void sisaUangHanyaMenghitungBulanYangDipilih() {
        assertEquals(1_500_000, service.totalPemasukan(contoh(), NOVEMBER));
        assertEquals(80_000, service.totalPengeluaran(contoh(), NOVEMBER));
        assertEquals(1_420_000, service.sisaUang(contoh(), NOVEMBER));
    }

    @Test
    void sisaUangBisaNegatifBilaPengeluaranLebihBesar() {
        List<Transaksi> daftar = Arrays.asList(
                transaksi(1, LocalDate.of(2026, 11, 1), 100_000, UANG_SAKU, null),
                transaksi(2, LocalDate.of(2026, 11, 2), 250_000, MAKAN, null));
        assertEquals(-150_000, service.sisaUang(daftar, NOVEMBER));
    }

    @Test
    void sisaUangKosongBilaTidakAdaTransaksi() {
        assertEquals(0, service.sisaUang(Arrays.<Transaksi>asList(), NOVEMBER));
    }

    @Test
    void pengeluaranPerKategoriDiurutkanDariTerbesar() {
        Map<String, Long> hasil = service.pengeluaranPerKategori(contoh(), NOVEMBER);
        assertEquals(Arrays.asList("Makan & Minum", "Cetak & Fotokopi"), List.copyOf(hasil.keySet()));
        assertEquals(55_000L, (long) hasil.get("Makan & Minum"));
        assertEquals(25_000L, (long) hasil.get("Cetak & Fotokopi"));
        assertFalse(hasil.containsKey("Uang Saku"));
    }

    @Test
    void biayaPerTugasHanyaMenjumlahkanPengeluaranYangBerTugas() {
        Map<Long, Long> biaya = service.biayaPerTugas(contoh());
        assertEquals(2, biaya.size());
        assertEquals(124_000L, (long) biaya.get(10L));  // 15.000 + 10.000 + 99.000 (semua bulan)
        assertEquals(30_000L, (long) biaya.get(20L));
    }

    @Test
    void totalBiayaTugasAktifMengabaikanTugasSelesai() {
        LocalDateTime tenggat = LocalDateTime.of(2026, 12, 1, 12, 0);
        List<Tugas> daftar = Arrays.asList(
                tugas(10, "Laporan", tenggat, false),
                tugas(20, "Makalah", tenggat, true));
        assertEquals(124_000, service.totalBiayaTugasAktif(daftar, service.biayaPerTugas(contoh())));
    }
}
