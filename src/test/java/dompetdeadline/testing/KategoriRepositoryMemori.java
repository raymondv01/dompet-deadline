package dompetdeadline.testing;

import dompetdeadline.model.JenisKategori;
import dompetdeadline.model.Kategori;
import dompetdeadline.repository.KategoriRepository;
import java.util.ArrayList;
import java.util.List;

/** Repository di memori untuk pengujian: tanpa database. */
public class KategoriRepositoryMemori implements KategoriRepository {
    private final List<Kategori> data = new ArrayList<>();
    private long urutan = 0;

    @Override
    public List<Kategori> semua() {
        return new ArrayList<>(data);
    }

    @Override
    public Kategori tambah(String nama, JenisKategori jenis) {
        Kategori baru = new Kategori(++urutan, nama, jenis);
        data.add(baru);
        return baru;
    }
}
