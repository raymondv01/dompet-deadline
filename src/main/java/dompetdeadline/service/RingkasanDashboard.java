package dompetdeadline.service;

import dompetdeadline.model.Tugas;
import java.time.YearMonth;
import java.util.List;

/** Data yang ditampilkan pada dashboard satu layar. */
public class RingkasanDashboard {
    private final YearMonth bulan;
    private final long totalPemasukan;
    private final long totalPengeluaran;
    private final List<Tugas> tenggatTerdekat;
    private final long totalBiayaTugasAktif;

    public RingkasanDashboard(YearMonth bulan, long totalPemasukan, long totalPengeluaran,
                              List<Tugas> tenggatTerdekat, long totalBiayaTugasAktif) {
        this.bulan = bulan;
        this.totalPemasukan = totalPemasukan;
        this.totalPengeluaran = totalPengeluaran;
        this.tenggatTerdekat = tenggatTerdekat;
        this.totalBiayaTugasAktif = totalBiayaTugasAktif;
    }

    public YearMonth getBulan() {
        return bulan;
    }

    public long getTotalPemasukan() {
        return totalPemasukan;
    }

    public long getTotalPengeluaran() {
        return totalPengeluaran;
    }

    public long getSisaUang() {
        return totalPemasukan - totalPengeluaran;
    }

    public List<Tugas> getTenggatTerdekat() {
        return tenggatTerdekat;
    }

    public long getTotalBiayaTugasAktif() {
        return totalBiayaTugasAktif;
    }
}
