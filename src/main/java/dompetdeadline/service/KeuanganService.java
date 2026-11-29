package dompetdeadline.service;

import dompetdeadline.model.Transaksi;
import dompetdeadline.model.Tugas;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Logika perhitungan keuangan. Tidak menyentuh database atau Swing, sehingga mudah diuji. */
public class KeuanganService {

    public long totalPemasukan(List<Transaksi> daftar, YearMonth bulan) {
        long total = 0;
        for (Transaksi t : daftar) {
            if (t.isPemasukan() && YearMonth.from(t.getTanggal()).equals(bulan)) {
                total += t.getJumlah();
            }
        }
        return total;
    }

    public long totalPengeluaran(List<Transaksi> daftar, YearMonth bulan) {
        long total = 0;
        for (Transaksi t : daftar) {
            if (t.isPengeluaran() && YearMonth.from(t.getTanggal()).equals(bulan)) {
                total += t.getJumlah();
            }
        }
        return total;
    }

    /** Sisa uang sebuah bulan = total pemasukan dikurangi total pengeluaran bulan itu. */
    public long sisaUang(List<Transaksi> daftar, YearMonth bulan) {
        return totalPemasukan(daftar, bulan) - totalPengeluaran(daftar, bulan);
    }

    /** Pengeluaran per nama kategori pada satu bulan, diurutkan dari yang terbesar. */
    public Map<String, Long> pengeluaranPerKategori(List<Transaksi> daftar, YearMonth bulan) {
        Map<String, Long> jumlah = new HashMap<>();
        for (Transaksi t : daftar) {
            if (t.isPengeluaran() && YearMonth.from(t.getTanggal()).equals(bulan)) {
                jumlah.merge(t.getKategori().getNama(), t.getJumlah(), Long::sum);
            }
        }
        List<Map.Entry<String, Long>> urut = new ArrayList<>(jumlah.entrySet());
        urut.sort((a, b) -> {
            int banding = Long.compare(b.getValue(), a.getValue());
            return banding != 0 ? banding : a.getKey().compareToIgnoreCase(b.getKey());
        });
        Map<String, Long> hasil = new LinkedHashMap<>();
        for (Map.Entry<String, Long> e : urut) {
            hasil.put(e.getKey(), e.getValue());
        }
        return hasil;
    }

    /** Total pengeluaran untuk tiap id tugas (semua waktu). Pemasukan tidak dihitung sebagai biaya. */
    public Map<Long, Long> biayaPerTugas(List<Transaksi> daftar) {
        Map<Long, Long> biaya = new HashMap<>();
        for (Transaksi t : daftar) {
            if (t.isPengeluaran() && t.getTugasId() != null) {
                biaya.merge(t.getTugasId(), t.getJumlah(), Long::sum);
            }
        }
        return biaya;
    }

    /** Total biaya seluruh tugas yang belum selesai. */
    public long totalBiayaTugasAktif(List<Tugas> tugas, Map<Long, Long> biayaPerTugas) {
        long total = 0;
        for (Tugas t : tugas) {
            if (!t.isSelesai()) {
                total += biayaPerTugas.getOrDefault(t.getId(), 0L);
            }
        }
        return total;
    }
}
