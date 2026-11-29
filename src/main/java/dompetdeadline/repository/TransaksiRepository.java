package dompetdeadline.repository;

import dompetdeadline.model.Transaksi;
import java.util.List;

public interface TransaksiRepository {
    /** Semua transaksi, terbaru lebih dulu. */
    List<Transaksi> semua();

    /** Menyimpan transaksi baru (id 0) atau memperbarui transaksi lama. */
    Transaksi simpan(Transaksi transaksi);

    /** Menyimpan banyak transaksi baru dalam satu transaksi database (semua berhasil atau tidak sama sekali). */
    void simpanBanyak(List<Transaksi> daftar);

    void hapus(long id);
}
