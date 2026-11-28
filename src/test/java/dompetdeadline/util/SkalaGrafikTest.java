package dompetdeadline.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SkalaGrafikTest {

    @Test
    void batasSelaluMenampungNilaiMaksimum() {
        long[] contoh = {1, 7, 99, 100, 125_000, 4_300_000, 999_999_999};
        for (long nilai : contoh) {
            SkalaGrafik skala = SkalaGrafik.untuk(nilai);
            assertTrue(skala.getBatas() >= nilai, "batas harus >= " + nilai);
            assertEquals(0, skala.getBatas() % skala.getLangkah());
        }
    }

    @Test
    void langkahBerupaAngkaBulatDanJumlahGarisWajar() {
        SkalaGrafik skala = SkalaGrafik.untuk(125_000);
        assertEquals(50_000, skala.getLangkah());
        assertEquals(150_000, skala.getBatas());
        assertEquals(3, skala.jumlahLangkah());

        SkalaGrafik besar = SkalaGrafik.untuk(4_300_000);
        assertEquals(1_000_000, besar.getLangkah());
        assertEquals(5_000_000, besar.getBatas());
    }

    @Test
    void nilaiNolTidakMenyebabkanPembagianNol() {
        SkalaGrafik skala = SkalaGrafik.untuk(0);
        assertEquals(1, skala.getLangkah());
        assertEquals(1, skala.getBatas());
    }
}
