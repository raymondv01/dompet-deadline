package dompetdeadline.util;

/**
 * Menentukan batas atas dan jarak antar garis sumbu Y yang "bulat" (1, 2, 5, 10 x 10^n)
 * sehingga label sumbu mudah dibaca dan tidak bertumpuk.
 */
public final class SkalaGrafik {
    private static final int TARGET_GARIS = 5;

    private final long batas;
    private final long langkah;

    private SkalaGrafik(long batas, long langkah) {
        this.batas = batas;
        this.langkah = langkah;
    }

    public static SkalaGrafik untuk(long nilaiMaksimum) {
        if (nilaiMaksimum <= 0) {
            return new SkalaGrafik(1, 1);
        }
        double kasar = nilaiMaksimum / (double) TARGET_GARIS;
        double pangkat = Math.pow(10, Math.floor(Math.log10(kasar)));
        double sisa = kasar / pangkat;
        double bagus;
        if (sisa <= 1) {
            bagus = 1;
        } else if (sisa <= 2) {
            bagus = 2;
        } else if (sisa <= 5) {
            bagus = 5;
        } else {
            bagus = 10;
        }
        long langkah = Math.max(1, Math.round(bagus * pangkat));
        long batas = ((nilaiMaksimum + langkah - 1) / langkah) * langkah;
        return new SkalaGrafik(batas, langkah);
    }

    /** Nilai tertinggi pada sumbu Y (selalu >= nilai maksimum data). */
    public long getBatas() {
        return batas;
    }

    /** Selisih nilai antar garis. */
    public long getLangkah() {
        return langkah;
    }

    public int jumlahLangkah() {
        return (int) (batas / langkah);
    }
}
