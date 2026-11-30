package dompetdeadline.view;

import dompetdeadline.model.Prioritas;
import dompetdeadline.model.Tugas;
import dompetdeadline.util.Rupiah;
import dompetdeadline.util.Tanggal;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;

/** Tab Tugas: tabel tugas dengan total biaya, pencarian, filter status, dan tombol aksi. */
final class TugasPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient KonteksAplikasi ctx;
    private final TugasTableModel model = new TugasTableModel();
    private final JTable tabel = new JTable(model);
    private final TableRowSorter<TugasTableModel> sorter = new TableRowSorter<>(model);
    private final JTextField tfCari = new JTextField(18);
    private final JComboBox<String> cbStatus =
            new JComboBox<>(new String[] {"Semua tugas", "Belum selesai", "Selesai"});
    private final JButton btTambah = new JButton("Tambah Tugas");
    private final JButton btUbah = new JButton("Ubah");
    private final JButton btHapus = new JButton("Hapus");
    private final JButton btSelesai = new JButton("Tandai Selesai");
    private final JLabel lbRingkas = new JLabel(" ");

    TugasPanel(KonteksAplikasi ctx) {
        super(new BorderLayout(0, 10));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));

        tabel.setRowSorter(sorter);
        TabelUi.siapkan(tabel, 240, 170, 150, 80, 90, 120);
        TugasRenderer renderer = new TugasRenderer();
        tabel.setDefaultRenderer(String.class, renderer);
        tabel.setDefaultRenderer(LocalDateTime.class, renderer);
        tabel.setDefaultRenderer(Prioritas.class, renderer);
        tabel.setDefaultRenderer(Long.class, renderer);

        JLabel lbCari = new JLabel("Cari:");
        lbCari.setLabelFor(tfCari);
        lbCari.setDisplayedMnemonic('C');
        JLabel lbStatus = new JLabel("Tampilkan:");
        lbStatus.setLabelFor(cbStatus);
        lbStatus.setDisplayedMnemonic('P');
        tfCari.putClientProperty("JTextField.placeholderText", "judul, mata kuliah, status...");
        tfCari.setToolTipText("Ketik untuk menyaring baris tabel");

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.add(lbCari);
        kiri.add(tfCari);
        kiri.add(lbStatus);
        kiri.add(cbStatus);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.add(btTambah);
        kanan.add(btUbah);
        kanan.add(btSelesai);
        kanan.add(btHapus);
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(kiri, BorderLayout.WEST);
        atas.add(kanan, BorderLayout.EAST);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(lbRingkas, BorderLayout.SOUTH);

        btTambah.setMnemonic('T');
        btUbah.setMnemonic('U');
        btSelesai.setMnemonic('S');
        btHapus.setMnemonic('H');
        btTambah.addActionListener(e -> tambahBaru());
        btUbah.addActionListener(e -> ubah());
        btSelesai.addActionListener(e -> alihkanSelesai());
        btHapus.addActionListener(e -> hapus());
        cbStatus.addActionListener(e -> terapkanFilter());
        TabelUi.saatBerubah(tfCari, this::terapkanFilter);
        tabel.getSelectionModel().addListSelectionListener(e -> perbaruiTombol());
        // RowSorter tidak memicu event saat tidak ada urutan/filter, jadi pantau model tabel.
        // invokeLater: tunggu JTable selesai memperbarui sorter sebelum menghitung baris tampil.
        model.addTableModelListener(e -> SwingUtilities.invokeLater(this::perbaruiRingkasan));

        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabel.rowAtPoint(e.getPoint()) >= 0) {
                    ubah();
                }
            }
        });
        pasangTombolPintas("ubah", KeyEvent.VK_ENTER, this::ubah);
        pasangTombolPintas("hapus", KeyEvent.VK_DELETE, this::hapus);
        perbaruiTombol();
    }

    private void pasangTombolPintas(String nama, int kunci, Runnable aksi) {
        tabel.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(kunci, 0), nama);
        tabel.getActionMap().put(nama, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                aksi.run();
            }
        });
    }

    void muat() {
        Tugas dipilih = tugasTerpilih();
        long idDipilih = dipilih == null ? -1 : dipilih.getId();
        Async.jalankan(ctx.service()::daftarTugas, data -> {
            model.setData(data);
            pilihId(idDipilih);
        }, err -> Pesan.error(ctx.jendela(), err));
    }

    /** Dipanggil dari menu dan tombol: membuka formulir tugas baru. */
    void tambahBaru() {
        bukaForm(null);
    }

    private Tugas tugasTerpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : model.get(tabel.convertRowIndexToModel(baris));
    }

    private void pilihId(long id) {
        int baris = model.cariBaris(id);
        if (baris < 0) {
            return;
        }
        int tampilan = tabel.convertRowIndexToView(baris);
        if (tampilan >= 0) {
            tabel.getSelectionModel().setSelectionInterval(tampilan, tampilan);
            tabel.scrollRectToVisible(tabel.getCellRect(tampilan, 0, true));
        }
    }

    private void perbaruiTombol() {
        Tugas t = tugasTerpilih();
        boolean ada = t != null;
        btUbah.setEnabled(ada);
        btHapus.setEnabled(ada);
        btSelesai.setEnabled(ada);
        btSelesai.setText(ada && t.isSelesai() ? "Tandai Belum Selesai" : "Tandai Selesai");
    }

    private void terapkanFilter() {
        String kata = tfCari.getText().trim().toLowerCase();
        int status = cbStatus.getSelectedIndex();
        sorter.setRowFilter(new RowFilter<TugasTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends TugasTableModel, ? extends Integer> entri) {
                TugasTableModel m = entri.getModel();
                int baris = entri.getIdentifier();
                Tugas t = m.get(baris);
                if (status == 1 && t.isSelesai()) {
                    return false;
                }
                if (status == 2 && !t.isSelesai()) {
                    return false;
                }
                return kata.isEmpty() || m.teksCari(baris).contains(kata);
            }
        });
        perbaruiRingkasan();
    }

    private void perbaruiRingkasan() {
        long biaya = 0;
        for (int i = 0; i < tabel.getRowCount(); i++) {
            biaya += model.get(tabel.convertRowIndexToModel(i)).getTotalBiaya();
        }
        lbRingkas.setText("Menampilkan " + tabel.getRowCount() + " dari " + model.getRowCount()
                + " tugas   |   Total biaya tugas yang tampil " + Rupiah.format(biaya));
    }

    private void ubah() {
        Tugas t = tugasTerpilih();
        if (t != null) {
            bukaForm(t);
        }
    }

    private void bukaForm(Tugas lama) {
        TugasDialog dialog = new TugasDialog(ctx.jendela(), ctx.service(), lama);
        dialog.setVisible(true);
        Tugas hasil = dialog.getHasil();
        if (hasil == null) {
            return;
        }
        boolean baru = lama == null;
        Async.jalankan(() -> ctx.service().simpanTugas(hasil), tersimpan -> {
            ctx.tampilkanPesan("Tugas \"" + tersimpan.getJudul() + "\""
                    + (baru ? " berhasil ditambahkan." : " berhasil diperbarui."));
            ctx.refreshSemua();
        }, err -> Pesan.error(ctx.jendela(), err));
    }

    private void alihkanSelesai() {
        Tugas t = tugasTerpilih();
        if (t == null) {
            return;
        }
        boolean selesaiBaru = !t.isSelesai();
        Async.jalankanTanpaHasil(() -> ctx.service().tandaiSelesai(t.getId(), selesaiBaru), () -> {
            ctx.tampilkanPesan("Tugas \"" + t.getJudul() + "\" ditandai "
                    + (selesaiBaru ? "selesai." : "belum selesai."));
            ctx.refreshSemua();
        }, err -> Pesan.error(ctx.jendela(), err));
    }

    private void hapus() {
        Tugas t = tugasTerpilih();
        if (t == null) {
            return;
        }
        String pesan = "Hapus tugas \"" + t.getJudul() + "\"?";
        if (t.getTotalBiaya() > 0) {
            pesan += "\nTransaksi terkait (" + Rupiah.format(t.getTotalBiaya())
                    + ") tidak ikut terhapus, tetapi tidak lagi terhubung ke tugas ini.";
        }
        pesan += "\nTindakan ini tidak dapat dibatalkan.";
        if (!Pesan.konfirmasiHapus(ctx.jendela(), pesan)) {
            return;
        }
        Async.jalankanTanpaHasil(() -> ctx.service().hapusTugas(t.getId()), () -> {
            ctx.tampilkanPesan("Tugas \"" + t.getJudul() + "\" berhasil dihapus.");
            ctx.refreshSemua();
        }, err -> Pesan.error(ctx.jendela(), err));
    }

    /** Memformat sel tugas: tanggal, rupiah, status berwarna, dan teks redup untuk tugas selesai. */
    private final class TugasRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object nilai, boolean dipilih,
                                                        boolean fokus, int baris, int kolom) {
            String teks;
            if (nilai instanceof LocalDateTime) {
                teks = Tanggal.format((LocalDateTime) nilai);
            } else if (nilai instanceof Long) {
                teks = Rupiah.format((Long) nilai);
            } else {
                teks = nilai == null ? "" : nilai.toString();
            }
            super.getTableCellRendererComponent(tbl, teks, dipilih, fokus, baris, kolom);
            setHorizontalAlignment(nilai instanceof Long ? SwingConstants.RIGHT : SwingConstants.LEFT);
            if (!dipilih) {
                Tugas t = model.get(tbl.convertRowIndexToModel(baris));
                Color warna = tbl.getForeground();
                if (t.isSelesai()) {
                    warna = Tema.warnaRedup();
                } else if (kolom == 4 && TugasTableModel.TERLAMBAT.equals(nilai)) {
                    warna = Tema.warnaPengeluaran();
                } else if (kolom == 4 && TugasTableModel.MENDESAK.equals(nilai)) {
                    warna = Tema.warnaPeringatan();
                }
                setForeground(warna);
            }
            return this;
        }
    }
}
