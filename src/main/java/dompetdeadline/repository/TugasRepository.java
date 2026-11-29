package dompetdeadline.repository;

import dompetdeadline.model.Tugas;
import java.util.List;

public interface TugasRepository {
    List<Tugas> semua();

    /** Menyimpan tugas baru (id 0) atau memperbarui tugas lama. Mengembalikan tugas dengan id terisi. */
    Tugas simpan(Tugas tugas);

    void setSelesai(long id, boolean selesai);

    void hapus(long id);
}
