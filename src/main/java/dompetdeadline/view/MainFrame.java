package dompetdeadline.view;

import dompetdeadline.service.DompetService;
import dompetdeadline.service.HasilImpor;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JFileChooser;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Jendela utama: menu, tab (Dashboard, Transaksi, Tugas, Grafik), dan bilah status untuk umpan balik. */
public final class MainFrame extends JFrame implements KonteksAplikasi {
    private static final long serialVersionUID = 1L;
    private static final int DURASI_PESAN_MS = 7_000;

    private final transient DompetService service;
    private final transient Path berkasDatabase;
    private final DashboardPanel dashboard;
    private final TransaksiPanel transaksi;
    private final TugasPanel tugas;
    private final GrafikPanel grafik;
    private final JTabbedPane tab = new JTabbedPane();
    private final JLabel lbStatus = new JLabel("Siap.");
    private final Timer penghapusPesan;
    private final transient PengingatTugas pengingat;

    /** Menerapkan tema tersimpan dan teks dialog berbahasa Indonesia. Panggil sebelum membuat jendela. */
    public static void siapkanTampilan() {
        Tema.terapkanTersimpan();
        Pesan.siapkanTeksDialog();
    }

    public MainFrame(DompetService service, Path berkasDatabase) {
        super("Dompet Deadline");
        this.service = service;
        this.berkasDatabase = berkasDatabase;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setIconImages(Arrays.asList(AppIcon.buat(16), AppIcon.buat(32), AppIcon.buat(64), AppIcon.buat(128)));
        setMinimumSize(new Dimension(920, 600));
        setSize(1100, 720);
        setLocationRelativeTo(null);

        dashboard = new DashboardPanel(this);
        transaksi = new TransaksiPanel(this);
        tugas = new TugasPanel(this);
        grafik = new GrafikPanel(this);
        tab.addTab("Dashboard", dashboard);
        tab.addTab("Transaksi", transaksi);
        tab.addTab("Tugas", tugas);
        tab.addTab("Grafik", grafik);
        tab.addChangeListener(e -> muatTabAktif());
        pasangPintasTab();

        lbStatus.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        penghapusPesan = new Timer(DURASI_PESAN_MS, e -> lbStatus.setText("Siap."));
        penghapusPesan.setRepeats(false);

        setLayout(new BorderLayout());
        add(tab, BorderLayout.CENTER);
        add(lbStatus, BorderLayout.SOUTH);
        setJMenuBar(buatMenu());

        pengingat = new PengingatTugas(this);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                pengingat.berhenti();
            }
        });

        refreshSemua();
        pengingat.mulai();
    }

    // ------------------------------------------------------- KonteksAplikasi

    @Override
    public DompetService service() {
        return service;
    }

    @Override
    public JFrame jendela() {
        return this;
    }

    @Override
    public void refreshSemua() {
        dashboard.muat();
        transaksi.muat();
        tugas.muat();
        grafik.muat();
    }

    @Override
    public void tampilkanPesan(String pesan) {
        lbStatus.setText(pesan);
        penghapusPesan.restart();
    }

    /** Ctrl+1 sampai Ctrl+4 berpindah tab (Dashboard, Transaksi, Tugas, Grafik). */
    private void pasangPintasTab() {
        int pintas = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        int[] tombol = {KeyEvent.VK_1, KeyEvent.VK_2, KeyEvent.VK_3, KeyEvent.VK_4};
        for (int i = 0; i < tombol.length; i++) {
            final int indeks = i;
            String nama = "tab" + i;
            getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(tombol[i], pintas), nama);
            getRootPane().getActionMap().put(nama, new AbstractAction() {
                private static final long serialVersionUID = 1L;

                @Override
                public void actionPerformed(ActionEvent e) {
                    tab.setSelectedIndex(indeks);
                }
            });
        }
    }

    private void muatTabAktif() {
        switch (tab.getSelectedIndex()) {
            case 0:
                dashboard.muat();
                break;
            case 1:
                transaksi.muat();
                break;
            case 2:
                tugas.muat();
                break;
            default:
                grafik.muat();
                break;
        }
    }

    // ------------------------------------------------------------------ menu

    private JMenuBar buatMenu() {
        int pintas = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        JMenuBar bar = new JMenuBar();

        JMenu file = new JMenu("Berkas");
        file.setMnemonic('B');
        file.add(item("Ekspor Transaksi ke CSV...", 'E', KeyStroke.getKeyStroke(KeyEvent.VK_E, pintas), this::ekspor));
        file.add(item("Impor Transaksi dari CSV...", 'I', KeyStroke.getKeyStroke(KeyEvent.VK_I, pintas), this::impor));
        file.addSeparator();
        file.add(item("Keluar", 'K', KeyStroke.getKeyStroke(KeyEvent.VK_Q, pintas),
                () -> dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING))));

        JMenu data = new JMenu("Data");
        data.setMnemonic('D');
        data.add(item("Tambah Transaksi...", 'T', KeyStroke.getKeyStroke(KeyEvent.VK_T, pintas), () -> {
            tab.setSelectedComponent(transaksi);
            transaksi.tambahBaru();
        }));
        data.add(item("Tambah Tugas...", 'G',
                KeyStroke.getKeyStroke(KeyEvent.VK_T, pintas | java.awt.event.InputEvent.SHIFT_DOWN_MASK), () -> {
            tab.setSelectedComponent(tugas);
            tugas.tambahBaru();
        }));
        data.addSeparator();
        data.add(item("Muat Ulang Data", 'M', KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), this::refreshSemua));

        JMenu tampilan = new JMenu("Tampilan");
        tampilan.setMnemonic('L');
        JRadioButtonMenuItem terang = new JRadioButtonMenuItem("Tema Terang", !Tema.isGelap());
        JRadioButtonMenuItem gelap = new JRadioButtonMenuItem("Tema Gelap", Tema.isGelap());
        terang.addActionListener(e -> ubahTema(false));
        gelap.addActionListener(e -> ubahTema(true));
        ButtonGroup grup = new ButtonGroup();
        grup.add(terang);
        grup.add(gelap);
        tampilan.add(terang);
        tampilan.add(gelap);

        JMenu bantuan = new JMenu("Bantuan");
        bantuan.setMnemonic('A');
        bantuan.add(item("Lokasi Database", 'L', null, () -> Pesan.info(this,
                "Data Anda tersimpan di:\n" + berkasDatabase
                        + "\n\nBerkas ini berada di folder pengguna dan tetap ada setelah aplikasi ditutup.",
                "Lokasi Database")));
        bantuan.add(item("Tentang Dompet Deadline", 'T', null, () -> Pesan.info(this,
                "Dompet Deadline 1.0.0\nAplikasi keuangan dan tenggat tugas untuk mahasiswa.\n\n"
                        + "Dibuat dengan Java Swing, JDBC, dan SQLite.",
                "Tentang Dompet Deadline")));

        bar.add(file);
        bar.add(data);
        bar.add(tampilan);
        bar.add(bantuan);
        return bar;
    }

    private JMenuItem item(String teks, char mnemonic, KeyStroke pintas, Runnable aksi) {
        JMenuItem item = new JMenuItem(teks);
        item.setMnemonic(mnemonic);
        if (pintas != null) {
            item.setAccelerator(pintas);
        }
        item.addActionListener(e -> aksi.run());
        return item;
    }

    private void ubahTema(boolean gelap) {
        Tema.terapkan(gelap, true);
        refreshSemua();
        tampilkanPesan(gelap ? "Tema gelap diterapkan." : "Tema terang diterapkan.");
    }

    // ------------------------------------------------------------- ekspor CSV

    private void ekspor() {
        JFileChooser pemilih = new JFileChooser();
        pemilih.setDialogTitle("Simpan Transaksi sebagai CSV");
        pemilih.setFileFilter(new FileNameExtensionFilter("Berkas CSV (*.csv)", "csv"));
        pemilih.setSelectedFile(new File("transaksi-" + LocalDate.now() + ".csv"));
        if (pemilih.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File dipilih = pemilih.getSelectedFile();
        File berkas = dipilih.getName().toLowerCase().endsWith(".csv")
                ? dipilih : new File(dipilih.getParentFile(), dipilih.getName() + ".csv");
        if (berkas.exists() && !Pesan.konfirmasi(this,
                "Berkas \"" + berkas.getName() + "\" sudah ada. Timpa dengan data baru?",
                "Berkas Sudah Ada", "Timpa", "Batal")) {
            return;
        }
        Async.jalankan(() -> service.eksporCsv(berkas.toPath()), jumlah -> {
            tampilkanPesan(jumlah + " transaksi diekspor ke " + berkas.getName() + ".");
            Pesan.info(this, jumlah + " transaksi berhasil diekspor ke:\n" + berkas.getAbsolutePath(),
                    "Ekspor Selesai");
        }, err -> Pesan.error(this, err));
    }

    // ------------------------------------------------------------- impor CSV

    private void impor() {
        JFileChooser pemilih = new JFileChooser();
        pemilih.setDialogTitle("Pilih Berkas CSV Transaksi");
        pemilih.setFileFilter(new FileNameExtensionFilter("Berkas CSV (*.csv)", "csv"));
        if (pemilih.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path berkas = pemilih.getSelectedFile().toPath();
        Async.jalankan(() -> service.imporCsv(berkas), hasil -> {
            refreshSemua();
            tampilkanPesan(hasil.getBerhasil() + " transaksi diimpor.");
            Pesan.info(this, ringkasanImpor(hasil), "Impor Selesai");
        }, err -> Pesan.error(this, err));
    }

    private String ringkasanImpor(HasilImpor hasil) {
        StringBuilder teks = new StringBuilder();
        teks.append(hasil.getBerhasil()).append(" transaksi berhasil diimpor.");
        if (hasil.getTugasTidakDitemukan() > 0) {
            teks.append("\n").append(hasil.getTugasTidakDitemukan())
                    .append(" transaksi diimpor tanpa tugas terkait karena judul tugasnya tidak ditemukan.");
        }
        List<String> galat = hasil.getGalat();
        if (!galat.isEmpty()) {
            teks.append("\n\n").append(galat.size()).append(" baris dilewati:");
            for (int i = 0; i < galat.size() && i < 8; i++) {
                teks.append("\n- ").append(galat.get(i));
            }
            if (galat.size() > 8) {
                teks.append("\n- dan ").append(galat.size() - 8).append(" lainnya");
            }
        }
        return teks.toString();
    }
}
