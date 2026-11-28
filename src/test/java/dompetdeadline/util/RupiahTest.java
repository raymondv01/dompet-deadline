package dompetdeadline.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RupiahTest {

    @Test
    void formatMemberiPemisahRibuan() {
        assertEquals("Rp 0", Rupiah.format(0));
        assertEquals("Rp 999", Rupiah.format(999));
        assertEquals("Rp 1.250.000", Rupiah.format(1_250_000));
        assertEquals("-Rp 15.000", Rupiah.format(-15_000));
    }

    @Test
    void ringkasUntukLabelSumbu() {
        assertEquals("500", Rupiah.ringkas(500));
        assertEquals("150 rb", Rupiah.ringkas(150_000));
        assertEquals("12,5 rb", Rupiah.ringkas(12_500));
        assertEquals("1,25 jt", Rupiah.ringkas(1_250_000));
        assertEquals("2 M", Rupiah.ringkas(2_000_000_000L));
    }

    @Test
    void parseMenerimaBeberapaBentukPenulisan() {
        assertEquals(25_000L, Rupiah.parse("25000"));
        assertEquals(25_000L, Rupiah.parse("25.000"));
        assertEquals(1_250_000L, Rupiah.parse("  Rp 1.250.000 "));
    }

    @Test
    void parseMenolakIsianKosongHurufDanDesimal() {
        IllegalArgumentException kosong = assertThrows(IllegalArgumentException.class, () -> Rupiah.parse("  "));
        assertTrue(kosong.getMessage().contains("wajib diisi"));
        assertThrows(IllegalArgumentException.class, () -> Rupiah.parse("dua puluh"));
        assertThrows(IllegalArgumentException.class, () -> Rupiah.parse("12,5"));
        assertThrows(IllegalArgumentException.class, () -> Rupiah.parse("-5000"));
    }

    @Test
    void parseMenolakNolDanAngkaTerlaluBesar() {
        IllegalArgumentException nol = assertThrows(IllegalArgumentException.class, () -> Rupiah.parse("0"));
        assertTrue(nol.getMessage().contains("lebih besar dari 0"));
        IllegalArgumentException besar = assertThrows(IllegalArgumentException.class,
                () -> Rupiah.parse("99999999999999999999"));
        assertTrue(besar.getMessage().contains("terlalu besar"));
    }
}
