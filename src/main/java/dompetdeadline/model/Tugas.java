package dompetdeadline.model;

import java.time.LocalDateTime;

/** Tugas kuliah dengan tenggat. {@code id == 0} berarti belum disimpan ke database. */
public class Tugas {
    private long id;
    private String judul;
    private String mataKuliah;
    private LocalDateTime tenggat;
    private Prioritas prioritas = Prioritas.SEDANG;
    private boolean selesai;

    /** Total pengeluaran yang terkait tugas ini. Diisi oleh service, tidak disimpan di tabel tugas. */
    private long totalBiaya;

    public Tugas() {
    }

    public Tugas(long id, String judul, String mataKuliah, LocalDateTime tenggat,
                 Prioritas prioritas, boolean selesai) {
        this.id = id;
        this.judul = judul;
        this.mataKuliah = mataKuliah;
        this.tenggat = tenggat;
        this.prioritas = prioritas;
        this.selesai = selesai;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getMataKuliah() {
        return mataKuliah;
    }

    public void setMataKuliah(String mataKuliah) {
        this.mataKuliah = mataKuliah;
    }

    public LocalDateTime getTenggat() {
        return tenggat;
    }

    public void setTenggat(LocalDateTime tenggat) {
        this.tenggat = tenggat;
    }

    public Prioritas getPrioritas() {
        return prioritas;
    }

    public void setPrioritas(Prioritas prioritas) {
        this.prioritas = prioritas;
    }

    public boolean isSelesai() {
        return selesai;
    }

    public void setSelesai(boolean selesai) {
        this.selesai = selesai;
    }

    public long getTotalBiaya() {
        return totalBiaya;
    }

    public void setTotalBiaya(long totalBiaya) {
        this.totalBiaya = totalBiaya;
    }

    @Override
    public String toString() {
        return judul;
    }
}
