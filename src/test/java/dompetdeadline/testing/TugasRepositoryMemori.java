package dompetdeadline.testing;

import dompetdeadline.model.Tugas;
import dompetdeadline.repository.TugasRepository;
import java.util.ArrayList;
import java.util.List;

public class TugasRepositoryMemori implements TugasRepository {
    private final List<Tugas> data = new ArrayList<>();
    private long urutan = 0;

    @Override
    public List<Tugas> semua() {
        return new ArrayList<>(data);
    }

    @Override
    public Tugas simpan(Tugas tugas) {
        if (tugas.getId() == 0) {
            tugas.setId(++urutan);
            data.add(tugas);
        } else {
            for (int i = 0; i < data.size(); i++) {
                if (data.get(i).getId() == tugas.getId()) {
                    data.set(i, tugas);
                }
            }
        }
        return tugas;
    }

    @Override
    public void setSelesai(long id, boolean selesai) {
        for (Tugas t : data) {
            if (t.getId() == id) {
                t.setSelesai(selesai);
            }
        }
    }

    @Override
    public void hapus(long id) {
        data.removeIf(t -> t.getId() == id);
    }
}
