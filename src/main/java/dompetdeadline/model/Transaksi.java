package dompetdeadline.model;

import java.time.LocalDate;

/**
 * Satu catatan pemasukan atau pengeluaran. Jumlah selalu positif dalam rupiah (bilangan bulat);
 * arah uang ditentukan oleh jenis kategorinya. {@code id == 0} berarti belum disimpan.
 */
public class Transaksi {
    private long id;
    private LocalDate tanggal;
    private long jumlah;
    private Kategori kategori;
    private Long tugasId;        // boleh null
    private String tugasJudul;   // hanya untuk tampilan, hasil join
    private String catatan = "";

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public long getJumlah() {
        return jumlah;
    }

    public void setJumlah(long jumlah) {
        this.jumlah = jumlah;
    }

    public Kategori getKategori() {
        return kategori;
    }

    public void setKategori(Kategori kategori) {
        this.kategori = kategori;
    }

    public Long getTugasId() {
        return tugasId;
    }

    public void setTugasId(Long tugasId) {
        this.tugasId = tugasId;
    }

    public String getTugasJudul() {
        return tugasJudul;
    }

    public void setTugasJudul(String tugasJudul) {
        this.tugasJudul = tugasJudul;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan == null ? "" : catatan;
    }

    public JenisKategori getJenis() {
        return kategori == null ? null : kategori.getJenis();
    }

    public boolean isPengeluaran() {
        return getJenis() == JenisKategori.PENGELUARAN;
    }

    public boolean isPemasukan() {
        return getJenis() == JenisKategori.PEMASUKAN;
    }
}
