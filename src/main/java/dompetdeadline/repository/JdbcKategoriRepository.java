package dompetdeadline.repository;

import dompetdeadline.model.JenisKategori;
import dompetdeadline.model.Kategori;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class JdbcKategoriRepository implements KategoriRepository {
    private final Database database;

    public JdbcKategoriRepository(Database database) {
        this.database = database;
    }

    @Override
    public List<Kategori> semua() {
        String sql = "SELECT id, nama, jenis FROM kategori ORDER BY jenis, nama COLLATE NOCASE";
        List<Kategori> hasil = new ArrayList<>();
        try (Connection c = database.buka();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                hasil.add(new Kategori(rs.getLong("id"), rs.getString("nama"),
                        JenisKategori.valueOf(rs.getString("jenis"))));
            }
        } catch (SQLException e) {
            throw new DataException("Gagal membaca kategori: " + e.getMessage(), e);
        }
        return hasil;
    }

    @Override
    public Kategori tambah(String nama, JenisKategori jenis) {
        String sql = "INSERT INTO kategori (nama, jenis) VALUES (?, ?)";
        try (Connection c = database.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, jenis.name());
            ps.executeUpdate();
            return new Kategori(Database.idTerakhir(c), nama, jenis);
        } catch (SQLException e) {
            throw new DataException("Gagal menambah kategori: " + e.getMessage(), e);
        }
    }
}
