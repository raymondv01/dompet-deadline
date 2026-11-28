package dompetdeadline.model;

import java.util.Objects;

/** Kategori transaksi, misalnya "Makan & Minum" (pengeluaran) atau "Uang Saku" (pemasukan). */
public class Kategori {
    private final long id;
    private final String nama;
    private final JenisKategori jenis;

    public Kategori(long id, String nama, JenisKategori jenis) {
        this.id = id;
        this.nama = nama;
        this.jenis = jenis;
    }

    public long getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public JenisKategori getJenis() {
        return jenis;
    }

    @Override
    public String toString() {
        return nama;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Kategori)) {
            return false;
        }
        Kategori lain = (Kategori) o;
        return id == lain.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
