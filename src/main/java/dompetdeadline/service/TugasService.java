package dompetdeadline.service;

import dompetdeadline.model.Tugas;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Logika seputar tenggat tugas. Waktu "sekarang" selalu dikirim sebagai parameter agar mudah diuji. */
public class TugasService {
    public static final Duration BATAS_MENDESAK = Duration.ofHours(24);

    /** Tugas belum selesai dan tenggatnya sudah lewat. */
    public boolean terlambat(Tugas tugas, LocalDateTime sekarang) {
        return !tugas.isSelesai() && tugas.getTenggat().isBefore(sekarang);
    }

    /** Tugas belum selesai dan tenggatnya jatuh dalam 24 jam ke depan (termasuk tepat sekarang). */
    public boolean mendesak(Tugas tugas, LocalDateTime sekarang) {
        if (tugas.isSelesai()) {
            return false;
        }
        LocalDateTime tenggat = tugas.getTenggat();
        return !tenggat.isBefore(sekarang) && !tenggat.isAfter(sekarang.plus(BATAS_MENDESAK));
    }

    /** Beberapa tugas aktif dengan tenggat paling dekat (yang terlambat ikut muncul paling atas). */
    public List<Tugas> tenggatTerdekat(List<Tugas> daftar, int jumlah) {
        List<Tugas> aktif = new ArrayList<>();
        for (Tugas t : daftar) {
            if (!t.isSelesai()) {
                aktif.add(t);
            }
        }
        aktif.sort(Comparator.comparing(Tugas::getTenggat).thenComparing(Tugas::getPrioritas));
        return new ArrayList<>(aktif.subList(0, Math.min(jumlah, aktif.size())));
    }

    /** Teks sisa waktu, misalnya "dalam 5 jam 20 menit" atau "terlambat 2 hari". */
    public String deskripsiSisaWaktu(LocalDateTime tenggat, LocalDateTime sekarang) {
        Duration selisih = Duration.between(sekarang, tenggat);
        boolean lewat = selisih.isNegative();
        long menit = selisih.abs().toMinutes();
        if (menit < 1) {
            return "sekarang";
        }
        String durasi;
        long hari = menit / 1440;
        long jam = (menit % 1440) / 60;
        long sisaMenit = menit % 60;
        if (hari > 0) {
            durasi = hari + " hari" + (jam > 0 ? " " + jam + " jam" : "");
        } else if (jam > 0) {
            durasi = jam + " jam" + (sisaMenit > 0 ? " " + sisaMenit + " menit" : "");
        } else {
            durasi = sisaMenit + " menit";
        }
        return lewat ? "terlambat " + durasi : "dalam " + durasi;
    }
}
