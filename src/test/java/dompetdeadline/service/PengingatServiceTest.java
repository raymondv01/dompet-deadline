package dompetdeadline.service;

import static dompetdeadline.testing.DataUji.tugas;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dompetdeadline.model.Tugas;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class PengingatServiceTest {
    private static final LocalDateTime SEKARANG = LocalDateTime.of(2026, 11, 27, 10, 0);

    @Test
    void tugasYangSamaTidakDiingatkanBerulangKali() {
        PengingatService pengingat = new PengingatService();
        List<Tugas> daftar = Arrays.asList(tugas(1, "Laporan", SEKARANG.plusHours(3), false));

        assertEquals(1, pengingat.pilihBaru(daftar, SEKARANG).size());
        assertTrue(pengingat.pilihBaru(daftar, SEKARANG.plusMinutes(1)).isEmpty());
        assertTrue(pengingat.pilihBaru(daftar, SEKARANG.plusMinutes(2)).isEmpty());
    }

    @Test
    void tugasDenganTenggatDiubahBolehDiingatkanLagi() {
        PengingatService pengingat = new PengingatService();
        assertEquals(1, pengingat.pilihBaru(
                Arrays.asList(tugas(1, "Laporan", SEKARANG.plusHours(3), false)), SEKARANG).size());

        List<Tugas> setelahDiubah = Arrays.asList(tugas(1, "Laporan", SEKARANG.plusHours(6), false));
        assertEquals(1, pengingat.pilihBaru(setelahDiubah, SEKARANG).size());
    }

    @Test
    void hanyaTugasMendesakYangDipilih() {
        PengingatService pengingat = new PengingatService();
        List<Tugas> daftar = Arrays.asList(
                tugas(1, "Mendesak", SEKARANG.plusHours(2), false),
                tugas(2, "Masih lama", SEKARANG.plusDays(3), false),
                tugas(3, "Sudah selesai", SEKARANG.plusHours(1), true),
                tugas(4, "Sudah lewat", SEKARANG.minusHours(1), false));
        List<Tugas> hasil = pengingat.pilihBaru(daftar, SEKARANG);
        assertEquals(1, hasil.size());
        assertEquals("Mendesak", hasil.get(0).getJudul());
    }

    @Test
    void tugasBaruYangMuncul_belakanganTetapDiingatkan() {
        PengingatService pengingat = new PengingatService();
        Tugas pertama = tugas(1, "Pertama", SEKARANG.plusHours(2), false);
        pengingat.pilihBaru(Arrays.asList(pertama), SEKARANG);

        Tugas kedua = tugas(2, "Kedua", SEKARANG.plusHours(4), false);
        List<Tugas> hasil = pengingat.pilihBaru(Arrays.asList(pertama, kedua), SEKARANG.plusMinutes(1));
        assertEquals(1, hasil.size());
        assertEquals("Kedua", hasil.get(0).getJudul());
    }
}
