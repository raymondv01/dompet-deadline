package dompetdeadline.testing;

import dompetdeadline.model.Transaksi;
import dompetdeadline.model.Tugas;
import dompetdeadline.repository.TransaksiRepository;
import dompetdeadline.repository.TugasRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TransaksiRepositoryMemori implements TransaksiRepository {
    private final List<Transaksi> data = new ArrayList<>();
    private final TugasRepository tugasRepo;
    private long urutan = 0;

    public TransaksiRepositoryMemori(TugasRepository tugasRepo) {
        this.tugasRepo = tugasRepo;
    }

    @Override
    public List<Transaksi> semua() {
        List<Tugas> tugas = tugasRepo.semua();
        for (Transaksi t : data) {
            t.setTugasJudul(null);
            if (t.getTugasId() != null) {
                for (Tugas g : tugas) {
                    if (g.getId() == t.getTugasId()) {
                        t.setTugasJudul(g.getJudul());
                    }
                }
            }
        }
        List<Transaksi> hasil = new ArrayList<>(data);
        hasil.sort(Comparator.comparing(Transaksi::getTanggal).thenComparingLong(Transaksi::getId).reversed());
        return hasil;
    }

    @Override
    public Transaksi simpan(Transaksi transaksi) {
        if (transaksi.getId() == 0) {
            transaksi.setId(++urutan);
            data.add(transaksi);
        } else {
            for (int i = 0; i < data.size(); i++) {
                if (data.get(i).getId() == transaksi.getId()) {
                    data.set(i, transaksi);
                }
            }
        }
        return transaksi;
    }

    @Override
    public void simpanBanyak(List<Transaksi> daftar) {
        for (Transaksi t : daftar) {
            simpan(t);
        }
    }

    @Override
    public void hapus(long id) {
        data.removeIf(t -> t.getId() == id);
    }
}
