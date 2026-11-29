package dompetdeadline.view;

import dompetdeadline.model.JenisKategori;
import dompetdeadline.model.Kategori;
import dompetdeadline.model.Prioritas;
import dompetdeadline.model.Transaksi;
import dompetdeadline.model.Tugas;
import dompetdeadline.service.DompetService;
import dompetdeadline.service.PilihanForm;
import dompetdeadline.service.ValidasiException;
import dompetdeadline.util.Rupiah;
import dompetdeadline.util.Tanggal;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.JTextField;

/** Formulir tambah/ubah transaksi. Setelah ditutup, {@link #getHasil()} berisi transaksi atau null bila dibatalkan. */
final class TransaksiDialog extends FormDialog {
    private static final long serialVersionUID = 1L;
    private static final Tugas TANPA_TUGAS =
            new Tugas(0, "(Tidak terkait tugas)", "", null, Prioritas.SEDANG, false);

    private final transient DompetService service;
    private final transient Transaksi lama;
    private final transient List<Kategori> semuaKategori;
    private transient Transaksi hasil;

    private final JRadioButton rbPengeluaran = new JRadioButton("Pengeluaran", true);
    private final JRadioButton rbPemasukan = new JRadioButton("Pemasukan");
    private final JSpinner spTanggal;
    private final JComboBox<Kategori> cbKategori = new JComboBox<>();
    private final JButton btKategoriBaru = new JButton("Kategori Baru...");
    private final JTextField tfJumlah = new JTextField(16);
    private final JComboBox<Tugas> cbTugas = new JComboBox<>();
    private final JTextField tfCatatan = new JTextField(24);

    TransaksiDialog(Frame pemilik, DompetService service, PilihanForm pilihan, Transaksi lama) {
        super(pemilik, lama == null ? "Tambah Transaksi" : "Ubah Transaksi");
        this.service = service;
        this.lama = lama;
        this.semuaKategori = new ArrayList<>(pilihan.getKategori());

        Date tanggalAwal = Tanggal.keDate(lama == null ? LocalDate.now() : lama.getTanggal());
        spTanggal = spinnerTanggal(tanggalAwal, "dd-MM-yyyy");

        DefaultComboBoxModel<Tugas> modelTugas = new DefaultComboBoxModel<>();
        modelTugas.addElement(TANPA_TUGAS);
        for (Tugas t : pilihan.getTugas()) {
            modelTugas.addElement(t);
        }
        cbTugas.setModel(modelTugas);
        cbTugas.setPrototypeDisplayValue(
                new Tugas(0, "Laporan Praktikum Modul 3 - Basis Data", "", null, Prioritas.SEDANG, false));
        cbTugas.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> daftar, Object nilai, int indeks,
                                                          boolean dipilih, boolean fokus) {
                super.getListCellRendererComponent(daftar, nilai, indeks, dipilih, fokus);
                if (nilai instanceof Tugas && nilai != TANPA_TUGAS) {
                    Tugas t = (Tugas) nilai;
                    String teks = t.getJudul();
                    if (!t.getMataKuliah().isEmpty()) {
                        teks += " - " + t.getMataKuliah();
                    }
                    if (t.isSelesai()) {
                        teks += " (selesai)";
                    }
                    setText(teks);
                }
                return this;
            }
        });

        ButtonGroup grup = new ButtonGroup();
        grup.add(rbPengeluaran);
        grup.add(rbPemasukan);
        rbPengeluaran.setMnemonic('P');
        rbPemasukan.setMnemonic('M');
        rbPengeluaran.addActionListener(e -> saatJenisBerubah());
        rbPemasukan.addActionListener(e -> saatJenisBerubah());
        btKategoriBaru.setMnemonic('N');
        btKategoriBaru.addActionListener(e -> tambahKategoriBaru());
        tfJumlah.putClientProperty("JTextField.placeholderText", "contoh: 25000");
        tfCatatan.putClientProperty("JTextField.placeholderText", "opsional");

        JPanel barisJenis = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        barisJenis.setOpaque(false);
        barisJenis.add(rbPengeluaran);
        barisJenis.add(rbPemasukan);

        JPanel barisKategori = new JPanel(new BorderLayout(8, 0));
        barisKategori.setOpaque(false);
        barisKategori.add(cbKategori, BorderLayout.CENTER);
        barisKategori.add(btKategoriBaru, BorderLayout.EAST);

        tambahBaris("Jenis", 'J', barisJenis);
        tambahBaris("Tanggal", 'T', spTanggal);
        tambahBaris("Kategori", 'K', barisKategori);
        tambahBaris("Jumlah (Rp)", 'U', tfJumlah);
        tambahBaris("Tugas terkait", 'G', cbTugas);
        tambahBaris("Catatan", 'C', tfCatatan);

        if (lama != null) {
            isiDariTransaksiLama();
        } else {
            isiKategori(JenisKategori.PENGELUARAN, null);
            saatJenisBerubah();
        }
        susun(tfJumlah);
    }

    Transaksi getHasil() {
        return hasil;
    }

    private void isiDariTransaksiLama() {
        JenisKategori jenis = lama.getJenis();
        (jenis == JenisKategori.PEMASUKAN ? rbPemasukan : rbPengeluaran).setSelected(true);
        isiKategori(jenis, lama.getKategori());
        tfJumlah.setText(Rupiah.angka(lama.getJumlah()));
        tfCatatan.setText(lama.getCatatan());
        cbTugas.setSelectedItem(TANPA_TUGAS);
        if (lama.getTugasId() != null) {
            for (int i = 0; i < cbTugas.getItemCount(); i++) {
                if (cbTugas.getItemAt(i).getId() == lama.getTugasId()) {
                    cbTugas.setSelectedIndex(i);
                }
            }
        }
        saatJenisBerubah();
    }

    private JenisKategori jenisTerpilih() {
        return rbPemasukan.isSelected() ? JenisKategori.PEMASUKAN : JenisKategori.PENGELUARAN;
    }

    private void saatJenisBerubah() {
        isiKategori(jenisTerpilih(), null);
        // Tugas terkait hanya berlaku untuk pengeluaran (biaya tugas).
        boolean pengeluaran = jenisTerpilih() == JenisKategori.PENGELUARAN;
        cbTugas.setEnabled(pengeluaran);
        if (!pengeluaran) {
            cbTugas.setSelectedItem(TANPA_TUGAS);
        }
        bersihkanGalat();
    }

    private void isiKategori(JenisKategori jenis, Kategori pilih) {
        DefaultComboBoxModel<Kategori> model = new DefaultComboBoxModel<>();
        Kategori dipilih = null;
        for (Kategori k : semuaKategori) {
            if (k.getJenis() == jenis) {
                model.addElement(k);
                if (pilih != null && k.getId() == pilih.getId()) {
                    dipilih = k;
                }
            }
        }
        cbKategori.setModel(model);
        if (dipilih != null) {
            cbKategori.setSelectedItem(dipilih);
        }
    }

    private void tambahKategoriBaru() {
        JenisKategori jenis = jenisTerpilih();
        String nama = JOptionPane.showInputDialog(this,
                "Nama kategori " + jenis.getLabel().toLowerCase() + " yang baru:",
                "Kategori Baru", JOptionPane.QUESTION_MESSAGE);
        if (nama == null) {
            return;
        }
        Async.jalankan(() -> service.tambahKategori(nama, jenis), baru -> {
            semuaKategori.add(baru);
            isiKategori(jenis, baru);
            bersihkanGalat();
        }, err -> Pesan.error(this, err));
    }

    @Override
    protected void aksiSimpan() {
        bersihkanGalat();
        try {
            spTanggal.commitEdit();
        } catch (ParseException e) {
            galat("Tanggal belum lengkap atau salah. Tulis dengan format hari-bulan-tahun, "
                    + "contoh: 26-11-2026, atau pakai tombol panah.", spTanggal);
            return;
        }
        long jumlah;
        try {
            jumlah = Rupiah.parse(tfJumlah.getText());
        } catch (IllegalArgumentException e) {
            galat(e.getMessage(), tfJumlah);
            return;
        }

        Transaksi t = new Transaksi();
        t.setId(lama == null ? 0 : lama.getId());
        t.setTanggal(Tanggal.keLocalDate((Date) spTanggal.getValue()));
        t.setKategori((Kategori) cbKategori.getSelectedItem());
        t.setJumlah(jumlah);
        t.setCatatan(tfCatatan.getText());
        Tugas tugas = (Tugas) cbTugas.getSelectedItem();
        if (jenisTerpilih() == JenisKategori.PENGELUARAN && tugas != null && tugas != TANPA_TUGAS) {
            t.setTugasId(tugas.getId());
            t.setTugasJudul(tugas.getJudul());
        }
        try {
            service.validasiTransaksi(t);
        } catch (ValidasiException e) {
            galat(e.getMessage(), fokusUntuk(e.getBidang()));
            return;
        }
        hasil = t;
        dispose();
    }

    private JComponent fokusUntuk(String bidang) {
        if (bidang == null) {
            return null;
        }
        switch (bidang) {
            case "tanggal":
                return spTanggal;
            case "kategori":
                return cbKategori;
            case "jumlah":
                return tfJumlah;
            case "catatan":
                return tfCatatan;
            default:
                return null;
        }
    }
}
