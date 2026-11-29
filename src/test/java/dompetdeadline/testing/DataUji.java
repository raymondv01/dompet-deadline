package dompetdeadline.testing;

import dompetdeadline.model.JenisKategori;
import dompetdeadline.model.Kategori;
import dompetdeadline.model.Prioritas;
import dompetdeadline.model.Transaksi;
import dompetdeadline.model.Tugas;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Pembuat data contoh untuk unit test. */
public final class DataUji {
    public static final Kategori UANG_SAKU = new Kategori(1, "Uang Saku", JenisKategori.PEMASUKAN);
    public static final Kategori MAKAN = new Kategori(2, "Makan & Minum", JenisKategori.PENGELUARAN);
    public static final Kategori CETAK = new Kategori(3, "Cetak & Fotokopi", JenisKategori.PENGELUARAN);

    private DataUji() {
    }

    public static Transaksi transaksi(long id, LocalDate tanggal, long jumlah, Kategori kategori, Long tugasId) {
        Transaksi t = new Transaksi();
        t.setId(id);
        t.setTanggal(tanggal);
        t.setJumlah(jumlah);
        t.setKategori(kategori);
        t.setTugasId(tugasId);
        return t;
    }

    public static Tugas tugas(long id, String judul, LocalDateTime tenggat, boolean selesai) {
        return new Tugas(id, judul, "Pemrograman Berorientasi Objek", tenggat, Prioritas.SEDANG, selesai);
    }
}
