package dompetdeadline.repository;

import dompetdeadline.model.JenisKategori;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Pengelola koneksi SQLite. Berkas database disimpan di folder pengguna
 * ({@code ~/.dompetdeadline/dompet.db}), bukan di folder kode.
 */
public final class Database {
    private static final String[] DDL = {
        "CREATE TABLE IF NOT EXISTS kategori ("
            + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + " nama TEXT NOT NULL COLLATE NOCASE,"
            + " jenis TEXT NOT NULL CHECK (jenis IN ('PEMASUKAN','PENGELUARAN')),"
            + " UNIQUE (nama, jenis))",

        "CREATE TABLE IF NOT EXISTS tugas ("
            + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + " judul TEXT NOT NULL,"
            + " mata_kuliah TEXT NOT NULL,"
            + " tenggat TEXT NOT NULL,"
            + " prioritas TEXT NOT NULL CHECK (prioritas IN ('TINGGI','SEDANG','RENDAH')),"
            + " selesai INTEGER NOT NULL DEFAULT 0)",

        "CREATE TABLE IF NOT EXISTS transaksi ("
            + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + " tanggal TEXT NOT NULL,"
            + " jumlah INTEGER NOT NULL CHECK (jumlah > 0),"
            + " kategori_id INTEGER NOT NULL REFERENCES kategori(id),"
            + " tugas_id INTEGER REFERENCES tugas(id) ON DELETE SET NULL,"
            + " catatan TEXT NOT NULL DEFAULT '')",

        "CREATE INDEX IF NOT EXISTS idx_transaksi_tanggal ON transaksi(tanggal)",
        "CREATE INDEX IF NOT EXISTS idx_transaksi_tugas ON transaksi(tugas_id)"
    };

    private static final String[][] KATEGORI_AWAL = {
        {"Uang Saku", "PEMASUKAN"},
        {"Beasiswa", "PEMASUKAN"},
        {"Kerja Sampingan", "PEMASUKAN"},
        {"Pemasukan Lain", "PEMASUKAN"},
        {"Makan & Minum", "PENGELUARAN"},
        {"Transportasi", "PENGELUARAN"},
        {"Cetak & Fotokopi", "PENGELUARAN"},
        {"Buku & Alat Tulis", "PENGELUARAN"},
        {"Pulsa & Internet", "PENGELUARAN"},
        {"Hiburan", "PENGELUARAN"},
        {"Pengeluaran Lain", "PENGELUARAN"}
    };

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Driver SQLite (sqlite-jdbc) tidak ditemukan di classpath.", e);
        }
    }

    private final Path berkas;
    private final String url;

    public Database(Path berkas) {
        this.berkas = berkas.toAbsolutePath();
        this.url = "jdbc:sqlite:" + this.berkas;
    }

    /**
     * Database standar milik pengguna. Lokasi dapat diganti dengan opsi JVM
     * {@code -Ddompetdeadline.db=/jalur/ke/berkas.db} (berguna untuk pengujian).
     */
    public static Database standar() {
        String khusus = System.getProperty("dompetdeadline.db");
        Path berkas = khusus != null && !khusus.trim().isEmpty()
                ? Paths.get(khusus)
                : Paths.get(System.getProperty("user.home"), ".dompetdeadline", "dompet.db");
        try {
            Path folder = berkas.toAbsolutePath().getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
        } catch (IOException e) {
            throw new DataException("Folder database tidak dapat dibuat: " + e.getMessage(), e);
        }
        return new Database(berkas);
    }

    public Path getBerkas() {
        return berkas;
    }

    /** Membuka koneksi baru. Pemanggil wajib menutupnya (try-with-resources). */
    public Connection buka() throws SQLException {
        Connection koneksi = DriverManager.getConnection(url);
        try (Statement st = koneksi.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return koneksi;
    }

    /** Membuat tabel bila belum ada dan mengisi kategori awal pada pemakaian pertama. */
    public void inisialisasi() {
        try (Connection koneksi = buka()) {
            try (Statement st = koneksi.createStatement()) {
                for (String sql : DDL) {
                    st.executeUpdate(sql);
                }
            }
            if (kategoriKosong(koneksi)) {
                isiKategoriAwal(koneksi);
            }
        } catch (SQLException e) {
            throw new DataException("Database gagal disiapkan di " + berkas + ": " + e.getMessage(), e);
        }
    }

    private boolean kategoriKosong(Connection koneksi) throws SQLException {
        try (Statement st = koneksi.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM kategori")) {
            return rs.next() && rs.getInt(1) == 0;
        }
    }

    private void isiKategoriAwal(Connection koneksi) throws SQLException {
        try (PreparedStatement ps = koneksi.prepareStatement("INSERT INTO kategori (nama, jenis) VALUES (?, ?)")) {
            for (String[] baris : KATEGORI_AWAL) {
                ps.setString(1, baris[0]);
                ps.setString(2, JenisKategori.valueOf(baris[1]).name());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** Id baris yang baru saja di-INSERT pada koneksi yang sama. */
    static long idTerakhir(Connection koneksi) throws SQLException {
        try (Statement st = koneksi.createStatement();
             ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
            rs.next();
            return rs.getLong(1);
        }
    }
}
