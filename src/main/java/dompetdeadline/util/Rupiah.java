package dompetdeadline.util;

import java.util.Locale;

/** Format dan parsing uang dalam rupiah. Semua nilai berupa bilangan bulat (long), tidak pernah double. */
public final class Rupiah {
    private static final long BATAS_MAKSIMAL = 1_000_000_000_000L;

    private Rupiah() {
    }

    /** 1250000 menjadi "1.250.000". */
    public static String angka(long nilai) {
        String digit = Long.toString(nilai);
        boolean negatif = digit.startsWith("-");
        if (negatif) {
            digit = digit.substring(1);
        }
        StringBuilder sb = new StringBuilder();
        int hitung = 0;
        for (int i = digit.length() - 1; i >= 0; i--) {
            sb.append(digit.charAt(i));
            hitung++;
            if (hitung % 3 == 0 && i > 0) {
                sb.append('.');
            }
        }
        sb.reverse();
        return negatif ? "-" + sb : sb.toString();
    }

    /** 1250000 menjadi "Rp 1.250.000". */
    public static String format(long nilai) {
        if (nilai < 0) {
            return "-Rp " + angka(-nilai);
        }
        return "Rp " + angka(nilai);
    }

    /** Bentuk singkat untuk label sumbu grafik: 1250000 menjadi "1,25 jt", 150000 menjadi "150 rb". */
    public static String ringkas(long nilai) {
        long mutlak = Math.abs(nilai);
        String tanda = nilai < 0 ? "-" : "";
        if (mutlak >= 1_000_000_000L) {
            return tanda + desimal(mutlak / 1_000_000_000d) + " M";
        }
        if (mutlak >= 1_000_000L) {
            return tanda + desimal(mutlak / 1_000_000d) + " jt";
        }
        if (mutlak >= 1_000L) {
            return tanda + desimal(mutlak / 1_000d) + " rb";
        }
        return tanda + mutlak;
    }

    private static String desimal(double nilai) {
        String teks = String.format(Locale.ROOT, "%.2f", nilai);
        teks = teks.replaceAll("0+$", "").replaceAll("\\.$", "");
        return teks.replace('.', ',');
    }

    /**
     * Membaca jumlah yang diketik pengguna. Menerima "25000", "25.000", atau "Rp 25.000".
     *
     * @throws IllegalArgumentException dengan pesan yang menjelaskan cara memperbaiki isian
     */
    public static long parse(String teks) {
        if (teks == null || teks.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Jumlah wajib diisi. Ketik angka dalam rupiah, contoh: 25000.");
        }
        String bersih = teks.trim().replaceAll("(?i)^rp\\.?", "").replace(" ", "").replace(".", "");
        if (!bersih.matches("\\d+")) {
            throw new IllegalArgumentException(
                    "Jumlah hanya boleh berisi angka bulat tanpa huruf atau koma. Contoh: 25000 atau 25.000.");
        }
        if (bersih.length() > 15) {
            throw new IllegalArgumentException("Jumlah terlalu besar. Maksimal Rp " + angka(BATAS_MAKSIMAL) + ".");
        }
        long nilai = Long.parseLong(bersih);
        if (nilai <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih besar dari 0.");
        }
        if (nilai > BATAS_MAKSIMAL) {
            throw new IllegalArgumentException("Jumlah terlalu besar. Maksimal Rp " + angka(BATAS_MAKSIMAL) + ".");
        }
        return nilai;
    }
}
