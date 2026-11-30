package dompetdeadline;

import dompetdeadline.repository.Database;
import dompetdeadline.repository.JdbcKategoriRepository;
import dompetdeadline.repository.JdbcTransaksiRepository;
import dompetdeadline.repository.JdbcTugasRepository;
import dompetdeadline.service.DompetService;
import dompetdeadline.view.MainFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Titik masuk aplikasi Dompet Deadline. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::mulai);
    }

    private static void mulai() {
        MainFrame.siapkanTampilan();

        Database database;
        try {
            database = Database.standar();
            database.inisialisasi();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null,
                    "Database tidak dapat dibuka.\n\n" + e.getMessage()
                            + "\n\nPastikan folder pengguna Anda dapat ditulis, lalu jalankan ulang aplikasi.",
                    "Dompet Deadline", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
            return;
        }

        DompetService service = new DompetService(
                new JdbcKategoriRepository(database),
                new JdbcTugasRepository(database),
                new JdbcTransaksiRepository(database));
        new MainFrame(service, database.getBerkas()).setVisible(true);
    }
}
