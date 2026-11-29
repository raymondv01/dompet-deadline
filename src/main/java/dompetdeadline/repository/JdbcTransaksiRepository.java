package dompetdeadline.repository;

import dompetdeadline.model.JenisKategori;
import dompetdeadline.model.Kategori;
import dompetdeadline.model.Transaksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JdbcTransaksiRepository implements TransaksiRepository {
    private static final String SQL_SEMUA =
            "SELECT t.id, t.tanggal, t.jumlah, t.catatan, "
            + "       k.id AS kategori_id, k.nama AS kategori_nama, k.jenis AS kategori_jenis, "
            + "       g.id AS tugas_id, g.judul AS tugas_judul "
            + "FROM transaksi t "
            + "JOIN kategori k ON k.id = t.kategori_id "
            + "LEFT JOIN tugas g ON g.id = t.tugas_id "
            + "ORDER BY t.tanggal DESC, t.id DESC";

    private static final String SQL_INSERT =
            "INSERT INTO transaksi (tanggal, jumlah, kategori_id, tugas_id, catatan) VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE transaksi SET tanggal = ?, jumlah = ?, kategori_id = ?, tugas_id = ?, catatan = ? WHERE id = ?";

    private final Database database;

    public JdbcTransaksiRepository(Database database) {
        this.database = database;
    }

    @Override
    public List<Transaksi> semua() {
        List<Transaksi> hasil = new ArrayList<>();
        try (Connection c = database.buka();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SQL_SEMUA)) {
            while (rs.next()) {
                Transaksi t = new Transaksi();
                t.setId(rs.getLong("id"));
                t.setTanggal(LocalDate.parse(rs.getString("tanggal")));
                t.setJumlah(rs.getLong("jumlah"));
                t.setCatatan(rs.getString("catatan"));
                t.setKategori(new Kategori(rs.getLong("kategori_id"), rs.getString("kategori_nama"),
                        JenisKategori.valueOf(rs.getString("kategori_jenis"))));
                long tugasId = rs.getLong("tugas_id");
                if (!rs.wasNull()) {
                    t.setTugasId(tugasId);
                    t.setTugasJudul(rs.getString("tugas_judul"));
                }
                hasil.add(t);
            }
        } catch (SQLException e) {
            throw new DataException("Gagal membaca transaksi: " + e.getMessage(), e);
        }
        return hasil;
    }

    @Override
    public Transaksi simpan(Transaksi transaksi) {
        boolean baru = transaksi.getId() == 0;
        try (Connection c = database.buka();
             PreparedStatement ps = c.prepareStatement(baru ? SQL_INSERT : SQL_UPDATE)) {
            isiParameter(ps, transaksi);
            if (!baru) {
                ps.setLong(6, transaksi.getId());
            }
            int baris = ps.executeUpdate();
            if (baru) {
                transaksi.setId(Database.idTerakhir(c));
            } else if (baris == 0) {
                throw new DataException("Transaksi tidak ditemukan. Mungkin sudah dihapus.");
            }
            return transaksi;
        } catch (SQLException e) {
            throw new DataException("Gagal menyimpan transaksi: " + e.getMessage(), e);
        }
    }

    @Override
    public void simpanBanyak(List<Transaksi> daftar) {
        try (Connection c = database.buka()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(SQL_INSERT)) {
                for (Transaksi t : daftar) {
                    isiParameter(ps, t);
                    ps.addBatch();
                }
                ps.executeBatch();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataException("Gagal menyimpan transaksi: " + e.getMessage(), e);
        }
    }

    @Override
    public void hapus(long id) {
        try (Connection c = database.buka();
             PreparedStatement ps = c.prepareStatement("DELETE FROM transaksi WHERE id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Gagal menghapus transaksi: " + e.getMessage(), e);
        }
    }

    private void isiParameter(PreparedStatement ps, Transaksi t) throws SQLException {
        ps.setString(1, t.getTanggal().toString());
        ps.setLong(2, t.getJumlah());
        ps.setLong(3, t.getKategori().getId());
        if (t.getTugasId() == null) {
            ps.setNull(4, Types.INTEGER);
        } else {
            ps.setLong(4, t.getTugasId());
        }
        ps.setString(5, t.getCatatan());
    }
}
