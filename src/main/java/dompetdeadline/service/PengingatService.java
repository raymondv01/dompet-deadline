package dompetdeadline.service;

import dompetdeadline.model.Tugas;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Memilih tugas yang perlu diingatkan dan mengingat mana yang sudah diingatkan, sehingga notifikasi
 * yang sama tidak muncul berulang. Kunci pengingat memuat tenggat; jika tenggat diubah, tugas itu
 * boleh diingatkan lagi.
 */
public class PengingatService {
    private final TugasService tugasService = new TugasService();
    private final Set<String> sudahDiingatkan = new HashSet<>();

    /** Tugas mendesak yang belum pernah diingatkan. Memanggil ini menandai hasilnya sebagai sudah diingatkan. */
    public List<Tugas> pilihBaru(List<Tugas> daftar, LocalDateTime sekarang) {
        List<Tugas> hasil = new ArrayList<>();
        for (Tugas t : daftar) {
            if (tugasService.mendesak(t, sekarang) && sudahDiingatkan.add(kunci(t))) {
                hasil.add(t);
            }
        }
        hasil.sort((a, b) -> a.getTenggat().compareTo(b.getTenggat()));
        return hasil;
    }

    private String kunci(Tugas t) {
        return t.getId() + "|" + t.getTenggat();
    }
}
