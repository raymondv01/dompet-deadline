package dompetdeadline.service;

import static dompetdeadline.testing.DataUji.tugas;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dompetdeadline.model.Tugas;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class TugasServiceTest {
    private static final LocalDateTime SEKARANG = LocalDateTime.of(2026, 11, 27, 10, 0);
    private final TugasService service = new TugasService();

    @Test
    void tugasDalam24JamTergolongMendesak() {
        assertTrue(service.mendesak(tugas(1, "A", SEKARANG.plusHours(5), false), SEKARANG));
        assertTrue(service.mendesak(tugas(2, "B", SEKARANG.plusHours(24), false), SEKARANG));
    }

    @Test
    void tugasLebihDari24JamTidakMendesak() {
        assertFalse(service.mendesak(tugas(1, "A", SEKARANG.plusHours(24).plusMinutes(1), false), SEKARANG));
        assertFalse(service.mendesak(tugas(2, "B", SEKARANG.plusDays(5), false), SEKARANG));
    }

    @Test
    void tugasSelesaiTidakPernahMendesak() {
        assertFalse(service.mendesak(tugas(1, "A", SEKARANG.plusHours(2), true), SEKARANG));
    }

    @Test
    void tugasYangTenggatnyaLewatTergolongTerlambatBukanMendesak() {
        Tugas lewat = tugas(1, "A", SEKARANG.minusHours(3), false);
        assertTrue(service.terlambat(lewat, SEKARANG));
        assertFalse(service.mendesak(lewat, SEKARANG));
        assertFalse(service.terlambat(tugas(2, "B", SEKARANG.minusHours(3), true), SEKARANG));
    }

    @Test
    void tenggatTerdekatMengambilTigaTugasAktifTerawal() {
        List<Tugas> daftar = Arrays.asList(
                tugas(1, "Jauh", SEKARANG.plusDays(10), false),
                tugas(2, "Sudah selesai", SEKARANG.plusHours(1), true),
                tugas(3, "Besok", SEKARANG.plusDays(1), false),
                tugas(4, "Lusa", SEKARANG.plusDays(2), false),
                tugas(5, "Kemarin", SEKARANG.minusDays(1), false));
        List<Tugas> hasil = service.tenggatTerdekat(daftar, 3);
        assertEquals(3, hasil.size());
        assertEquals("Kemarin", hasil.get(0).getJudul());
        assertEquals("Besok", hasil.get(1).getJudul());
        assertEquals("Lusa", hasil.get(2).getJudul());
    }

    @Test
    void tenggatTerdekatBolehKurangDariTiga() {
        List<Tugas> daftar = Arrays.asList(tugas(1, "Satu-satunya", SEKARANG.plusDays(1), false));
        assertEquals(1, service.tenggatTerdekat(daftar, 3).size());
    }

    @Test
    void deskripsiSisaWaktuMudahDibaca() {
        assertEquals("dalam 5 jam 20 menit", service.deskripsiSisaWaktu(SEKARANG.plusMinutes(320), SEKARANG));
        assertEquals("dalam 2 jam", service.deskripsiSisaWaktu(SEKARANG.plusHours(2), SEKARANG));
        assertEquals("dalam 15 menit", service.deskripsiSisaWaktu(SEKARANG.plusMinutes(15), SEKARANG));
        assertEquals("dalam 3 hari 4 jam", service.deskripsiSisaWaktu(SEKARANG.plusDays(3).plusHours(4), SEKARANG));
        assertEquals("terlambat 2 hari", service.deskripsiSisaWaktu(SEKARANG.minusDays(2), SEKARANG));
        assertEquals("sekarang", service.deskripsiSisaWaktu(SEKARANG.plusSeconds(20), SEKARANG));
    }
}
