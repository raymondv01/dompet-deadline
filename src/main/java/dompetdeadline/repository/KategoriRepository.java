package dompetdeadline.repository;

import dompetdeadline.model.JenisKategori;
import dompetdeadline.model.Kategori;
import java.util.List;

public interface KategoriRepository {
    List<Kategori> semua();

    Kategori tambah(String nama, JenisKategori jenis);
}
