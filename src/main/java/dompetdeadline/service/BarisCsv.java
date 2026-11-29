package dompetdeadline.service;

import dompetdeadline.model.JenisKategori;
import java.time.LocalDate;

/** Satu baris data CSV yang sudah dibaca dan divalidasi, belum dihubungkan ke objek database. */
public class BarisCsv {
    private final LocalDate tanggal;
    private final String namaKategori;
    private final JenisKategori jenis;
    private final long jumlah;
    private final String judulTugas;
    private final String catatan;

    public BarisCsv(LocalDate tanggal, String namaKategori, JenisKategori jenis, long jumlah,
                    String judulTugas, String catatan) {
        this.tanggal = tanggal;
        this.namaKategori = namaKategori;
        this.jenis = jenis;
        this.jumlah = jumlah;
        this.judulTugas = judulTugas;
        this.catatan = catatan;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public JenisKategori getJenis() {
        return jenis;
    }

    public long getJumlah() {
        return jumlah;
    }

    public String getJudulTugas() {
        return judulTugas;
    }

    public String getCatatan() {
        return catatan;
    }
}
