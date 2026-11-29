package dompetdeadline.view;

import dompetdeadline.model.Transaksi;
import dompetdeadline.util.Rupiah;
import dompetdeadline.util.Tanggal;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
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
import javax.swing.table.TableRowSorter;

/** Tab Transaksi: tabel yang dapat diurutkan, pencarian, filter jenis, dan tombol tambah/ubah/hapus. */
final class TransaksiPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient KonteksAplikasi ctx;
    private final TransaksiTableModel model = new TransaksiTableModel();
    private final JTable tabel = new JTable(model);
    private final TableRowSorter<TransaksiTableModel> sorter = new TableRowSorter<>(model);
    private final JTextField tfCari = new JTextField(18);
    private final JComboBox<String> cbJenis =
            new JComboBox<>(new String[] {"Semua jenis", "Pemasukan", "Pengeluaran"});
    private final JButton btTambah = new JButton("Tambah Transaksi");
    private final JButton btUbah = new JButton("Ubah");
    private final JButton btHapus = new JButton("Hapus");
    private final JLabel lbRingkas = new JLabel(" ");

    TransaksiPanel(KonteksAplikasi ctx) {
        super(new BorderLayout(0, 10));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));

        tabel.setRowSorter(sorter);
        TabelUi.siapkan(tabel, 100, 160, 100, 120, 200, 260);
        tabel.getColumnModel().getColumn(0).setCellRenderer(
                new TabelUi.FormatRenderer(SwingConstants.LEFT, nilai -> Tanggal.format((LocalDate) nilai)));
        tabel.getColumnModel().getColumn(TransaksiTableModel.KOLOM_JUMLAH).setCellRenderer(new JumlahRenderer());

        JLabel lbCari = new JLabel("Cari:");
        lbCari.setLabelFor(tfCari);
        lbCari.setDisplayedMnemonic('C');
        JLabel lbJenis = new JLabel("Tampilkan:");
        lbJenis.setLabelFor(cbJenis);
        lbJenis.setDisplayedMnemonic('P');
        tfCari.putClientProperty("JTextField.placeholderText", "kategori, catatan, tugas, jumlah...");
        tfCari.setToolTipText("Ketik untuk menyaring baris tabel");

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kiri.add(lbCari);
        kiri.add(tfCari);
        kiri.add(lbJenis);
        kiri.add(cbJenis);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.add(btTambah);
        kanan.add(btUbah);
        kanan.add(btHapus);
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(kiri, BorderLayout.WEST);
        atas.add(kanan, BorderLayout.EAST);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(lbRingkas, BorderLayout.SOUTH);

        btTambah.setMnemonic('T');
        btUbah.setMnemonic('U');
        btHapus.setMnemonic('H');
        btTambah.addActionListener(e -> bukaForm(null));
        btUbah.addActionListener(e -> ubah());
        btHapus.addActionListener(e -> hapus());
        cbJenis.addActionListener(e -> terapkanFilter());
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

    /** Memuat ulang data dari database, mempertahankan baris yang sedang dipilih bila masih ada. */
    void muat() {
        Transaksi dipilih = transaksiTerpilih();
        long idDipilih = dipilih == null ? -1 : dipilih.getId();
        Async.jalankan(ctx.service()::daftarTransaksi, data -> {
            model.setData(data);
            pilihId(idDipilih);
        }, err -> Pesan.error(ctx.jendela(), err));
    }

    /** Dipanggil dari menu: membuka formulir transaksi baru. */
    void tambahBaru() {
        bukaForm(null);
    }

    private Transaksi transaksiTerpilih() {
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
        boolean ada = tabel.getSelectedRow() >= 0;
        btUbah.setEnabled(ada);
        btHapus.setEnabled(ada);
    }

    private void terapkanFilter() {
        String kata = tfCari.getText().trim().toLowerCase();
        int jenis = cbJenis.getSelectedIndex();
        sorter.setRowFilter(new RowFilter<TransaksiTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends TransaksiTableModel, ? extends Integer> entri) {
                TransaksiTableModel m = entri.getModel();
                int baris = entri.getIdentifier();
                Transaksi t = m.get(baris);
                if (jenis == 1 && !t.isPemasukan()) {
                    return false;
                }
                if (jenis == 2 && !t.isPengeluaran()) {
                    return false;
                }
                return kata.isEmpty() || m.teksCari(baris).contains(kata);
            }
        });
        perbaruiRingkasan();
    }

    private void perbaruiRingkasan() {
        long masuk = 0;
        long keluar = 0;
        for (int i = 0; i < tabel.getRowCount(); i++) {
            Transaksi t = model.get(tabel.convertRowIndexToModel(i));
            if (t.isPemasukan()) {
                masuk += t.getJumlah();
            } else {
                keluar += t.getJumlah();
            }
        }
        lbRingkas.setText("Menampilkan " + tabel.getRowCount() + " dari " + model.getRowCount()
                + " transaksi   |   Pemasukan " + Rupiah.format(masuk)
                + "   |   Pengeluaran " + Rupiah.format(keluar));
    }

    private void ubah() {
        Transaksi t = transaksiTerpilih();
        if (t != null) {
            bukaForm(t);
        }
    }

    private void bukaForm(Transaksi lama) {
        Async.jalankan(ctx.service()::pilihanForm, pilihan -> {
            TransaksiDialog dialog = new TransaksiDialog(ctx.jendela(), ctx.service(), pilihan, lama);
            dialog.setVisible(true);
            Transaksi hasil = dialog.getHasil();
            if (hasil != null) {
                simpan(hasil, lama == null);
            }
        }, err -> Pesan.error(ctx.jendela(), err));
    }

    private void simpan(Transaksi hasil, boolean baru) {
        Async.jalankan(() -> ctx.service().simpanTransaksi(hasil), tersimpan -> {
            ctx.tampilkanPesan("Transaksi " + tersimpan.getKategori().getNama() + " "
                    + Rupiah.format(tersimpan.getJumlah()) + (baru ? " berhasil ditambahkan." : " berhasil diperbarui."));
            ctx.refreshSemua();
        }, err -> Pesan.error(ctx.jendela(), err));
    }

    private void hapus() {
        Transaksi t = transaksiTerpilih();
        if (t == null) {
            return;
        }
        String pesan = "Hapus transaksi " + t.getKategori().getNama() + " sebesar " + Rupiah.format(t.getJumlah())
                + " pada " + Tanggal.format(t.getTanggal()) + "?\nTindakan ini tidak dapat dibatalkan.";
        if (!Pesan.konfirmasiHapus(ctx.jendela(), pesan)) {
            return;
        }
        Async.jalankanTanpaHasil(() -> ctx.service().hapusTransaksi(t.getId()), () -> {
            ctx.tampilkanPesan("Transaksi " + t.getKategori().getNama() + " "
                    + Rupiah.format(t.getJumlah()) + " berhasil dihapus.");
            ctx.refreshSemua();
        }, err -> Pesan.error(ctx.jendela(), err));
    }

    /** Jumlah berwarna: hijau bertanda + untuk pemasukan, merah bertanda - untuk pengeluaran. */
    private final class JumlahRenderer extends TabelUi.FormatRenderer {
        private static final long serialVersionUID = 1L;

        JumlahRenderer() {
            super(SwingConstants.RIGHT, nilai -> Rupiah.format((Long) nilai));
        }

        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object nilai, boolean dipilih,
                                                        boolean fokus, int baris, int kolom) {
            Component c = super.getTableCellRendererComponent(tbl, nilai, dipilih, fokus, baris, kolom);
            Transaksi t = model.get(tbl.convertRowIndexToModel(baris));
            setText((t.isPemasukan() ? "+" : "-") + Rupiah.format(t.getJumlah()));
            if (!dipilih) {
                setForeground(t.isPemasukan() ? Tema.warnaPemasukan() : Tema.warnaPengeluaran());
            }
            return c;
        }
    }
}
