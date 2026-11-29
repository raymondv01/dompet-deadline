package dompetdeadline.service;

import dompetdeadline.model.Kategori;
import dompetdeadline.model.Tugas;
import java.util.List;

/** Daftar pilihan yang dibutuhkan formulir transaksi (kategori dan tugas). */
public class PilihanForm {
    private final List<Kategori> kategori;
    private final List<Tugas> tugas;

    public PilihanForm(List<Kategori> kategori, List<Tugas> tugas) {
        this.kategori = kategori;
        this.tugas = tugas;
    }

    public List<Kategori> getKategori() {
        return kategori;
    }

    public List<Tugas> getTugas() {
        return tugas;
    }
}
