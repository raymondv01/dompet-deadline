package dompetdeadline.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

class TanggalTest {

    @Test
    void formatBerbahasaIndonesia() {
        assertEquals("5 Agu 2026", Tanggal.format(LocalDate.of(2026, 8, 5)));
        assertEquals("26 Nov 2026, 09:05", Tanggal.format(LocalDateTime.of(2026, 11, 26, 9, 5)));
        assertEquals("November 2026", Tanggal.format(YearMonth.of(2026, 11)));
    }

    @Test
    void parseMenerimaTigaFormat() {
        LocalDate harapan = LocalDate.of(2026, 11, 26);
        assertEquals(harapan, Tanggal.parse("2026-11-26"));
        assertEquals(harapan, Tanggal.parse("26/11/2026"));
        assertEquals(harapan, Tanggal.parse("26-11-2026"));
    }

    @Test
    void parseMenolakFormatLain() {
        assertThrows(IllegalArgumentException.class, () -> Tanggal.parse("besok"));
        assertThrows(IllegalArgumentException.class, () -> Tanggal.parse("31/02/2026"));
    }
}
