package dompetdeadline.repository;

import dompetdeadline.model.Prioritas;
import dompetdeadline.model.Tugas;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class JdbcTugasRepository implements TugasRepository {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final Database database;

    public JdbcTugasRepository(Database database) {
        this.database = database;
    }

    @Override
    public List<Tugas> semua() {
        String sql = "SELECT id, judul, mata_kuliah, tenggat, prioritas, selesai FROM tugas ORDER BY selesai, tenggat";
        List<Tugas> hasil = new ArrayList<>();
        try (Connection c = database.buka();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                hasil.add(new Tugas(
                        rs.getLong("id"),
                        rs.getString("judul"),
                        rs.getString("mata_kuliah"),
                        LocalDateTime.parse(rs.getString("tenggat"), FORMAT),
                        Prioritas.valueOf(rs.getString("prioritas")),
                        rs.getInt("selesai") == 1));
            }
        } catch (SQLException e) {
            throw new DataException("Gagal membaca tugas: " + e.getMessage(), e);
        }
        return hasil;
    }

    @Override
    public Tugas simpan(Tugas tugas) {
        boolean baru = tugas.getId() == 0;
        String sql = baru
                ? "INSERT INTO tugas (judul, mata_kuliah, tenggat, prioritas, selesai) VALUES (?, ?, ?, ?, ?)"
                : "UPDATE tugas SET judul = ?, mata_kuliah = ?, tenggat = ?, prioritas = ?, selesai = ? WHERE id = ?";
        try (Connection c = database.buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tugas.getJudul());
            ps.setString(2, tugas.getMataKuliah());
            ps.setString(3, tugas.getTenggat().format(FORMAT));
            ps.setString(4, tugas.getPrioritas().name());
            ps.setInt(5, tugas.isSelesai() ? 1 : 0);
            if (!baru) {
                ps.setLong(6, tugas.getId());
            }
            int baris = ps.executeUpdate();
            if (baru) {
                tugas.setId(Database.idTerakhir(c));
            } else if (baris == 0) {
                throw new DataException("Tugas tidak ditemukan. Mungkin sudah dihapus.");
            }
            return tugas;
        } catch (SQLException e) {
            throw new DataException("Gagal menyimpan tugas: " + e.getMessage(), e);
        }
    }

    @Override
    public void setSelesai(long id, boolean selesai) {
        try (Connection c = database.buka();
             PreparedStatement ps = c.prepareStatement("UPDATE tugas SET selesai = ? WHERE id = ?")) {
            ps.setInt(1, selesai ? 1 : 0);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Gagal mengubah status tugas: " + e.getMessage(), e);
        }
    }

    @Override
    public void hapus(long id) {
        // Transaksi terkait tidak ikut terhapus: tugas_id-nya menjadi NULL (ON DELETE SET NULL).
        try (Connection c = database.buka();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tugas WHERE id = ?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Gagal menghapus tugas: " + e.getMessage(), e);
        }
    }
}
