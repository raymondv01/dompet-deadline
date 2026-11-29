package dompetdeadline.service;

import java.util.List;

/** Ringkasan hasil impor CSV. */
public class HasilImpor {
    private final int berhasil;
    private final List<String> galat;
    private final int tugasTidakDitemukan;

    public HasilImpor(int berhasil, List<String> galat, int tugasTidakDitemukan) {
        this.berhasil = berhasil;
        this.galat = galat;
        this.tugasTidakDitemukan = tugasTidakDitemukan;
    }

    public int getBerhasil() {
        return berhasil;
    }

    /** Pesan untuk setiap baris yang dilewati. */
    public List<String> getGalat() {
        return galat;
    }

    public int getTugasTidakDitemukan() {
        return tugasTidakDitemukan;
    }
}
