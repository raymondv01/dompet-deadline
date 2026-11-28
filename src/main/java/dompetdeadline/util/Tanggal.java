package dompetdeadline.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Date;

/** Format tanggal berbahasa Indonesia dan konversi antara java.time dan java.util.Date (untuk JSpinner). */
public final class Tanggal {
    private static final String[] BULAN = {
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };
    private static final String[] BULAN_SINGKAT = {
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    };
    private static final DateTimeFormatter[] FORMAT_MASUKAN = {
        DateTimeFormatter.ISO_LOCAL_DATE,
        DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT),
        DateTimeFormatter.ofPattern("d-M-uuuu").withResolverStyle(ResolverStyle.STRICT)
    };

    private Tanggal() {
    }

    public static String namaBulan(int bulan) {
        return BULAN[bulan - 1];
    }

    public static String[] semuaNamaBulan() {
        return BULAN.clone();
    }

    /** Contoh: "26 Nov 2026". */
    public static String format(LocalDate tanggal) {
        if (tanggal == null) {
            return "";
        }
        return tanggal.getDayOfMonth() + " " + BULAN_SINGKAT[tanggal.getMonthValue() - 1] + " " + tanggal.getYear();
    }

    /** Contoh: "26 Nov 2026, 14:30". */
    public static String format(LocalDateTime waktu) {
        if (waktu == null) {
            return "";
        }
        return format(waktu.toLocalDate()) + String.format(", %02d:%02d", waktu.getHour(), waktu.getMinute());
    }

    /** Contoh: "November 2026". */
    public static String format(YearMonth bulan) {
        return namaBulan(bulan.getMonthValue()) + " " + bulan.getYear();
    }

    public static Date keDate(LocalDateTime waktu) {
        return Date.from(waktu.atZone(ZoneId.systemDefault()).toInstant());
    }

    public static Date keDate(LocalDate tanggal) {
        return keDate(tanggal.atStartOfDay());
    }

    public static LocalDateTime keLocalDateTime(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault()).withSecond(0).withNano(0);
    }

    public static LocalDate keLocalDate(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault()).toLocalDate();
    }

    /** Membaca tanggal berformat yyyy-MM-dd, dd/MM/yyyy, atau dd-MM-yyyy. */
    public static LocalDate parse(String teks) {
        String bersih = teks == null ? "" : teks.trim();
        for (DateTimeFormatter format : FORMAT_MASUKAN) {
            try {
                return LocalDate.parse(bersih, format);
            } catch (DateTimeParseException abaikan) {
                // coba format berikutnya
            }
        }
        throw new IllegalArgumentException(
                "Tanggal \"" + bersih + "\" tidak valid. Gunakan format 2026-11-26 atau 26/11/2026.");
    }
}
