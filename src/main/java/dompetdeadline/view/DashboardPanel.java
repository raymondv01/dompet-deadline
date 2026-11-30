package dompetdeadline.view;

import dompetdeadline.model.Tugas;
import dompetdeadline.service.RingkasanDashboard;
import dompetdeadline.service.TugasService;
import dompetdeadline.util.Rupiah;
import dompetdeadline.util.Tanggal;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/** Dashboard satu layar: sisa uang bulan ini, tiga tenggat terdekat, dan total biaya tugas aktif. */
final class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int PERIODE_SEGAR_MS = 60_000;

    private final transient KonteksAplikasi ctx;
    private final transient TugasService tugasService = new TugasService();
    private final JLabel lbJudul = new JLabel("Ringkasan");
    private final Kartu kartuSisa = new Kartu("Sisa Uang Bulan Ini");
    private final Kartu kartuBiaya = new Kartu("Total Biaya Tugas Aktif");
    private final JPanel daftarTenggat = new JPanel();
    private final Kartu kartuTenggat;

    DashboardPanel(KonteksAplikasi ctx) {
        super(new GridBagLayout());
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        daftarTenggat.setOpaque(false);
        daftarTenggat.setLayout(new BoxLayout(daftarTenggat, BoxLayout.Y_AXIS));
        kartuTenggat = new Kartu("3 Tenggat Terdekat", daftarTenggat);

        lbJudul.setFont(lbJudul.getFont().deriveFont(Font.BOLD, lbJudul.getFont().getSize2D() * 1.5f));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(0, 0, 14, 0);
        add(lbJudul, c);

        c = new GridBagConstraints();
        c.gridy = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(0, 0, 14, 7);
        c.gridx = 0;
        add(kartuSisa, c);
        c.gridx = 1;
        c.insets = new Insets(0, 7, 14, 0);
        add(kartuBiaya, c);

        c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTH;
        add(kartuTenggat, c);

        c = new GridBagConstraints();   // pengisi ruang agar kartu tetap rapat di atas saat jendela diperbesar
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        c.weighty = 1;
        JPanel pengisi = new JPanel();
        pengisi.setOpaque(false);
        add(pengisi, c);

        // Teks "dalam 5 jam" perlu disegarkan walau tidak ada perubahan data.
        Timer penyegar = new Timer(PERIODE_SEGAR_MS, e -> {
            if (isShowing()) {
                muat();
            }
        });
        penyegar.start();
    }

    void muat() {
        YearMonth bulan = YearMonth.now();
        Async.jalankan(() -> ctx.service().ringkasan(bulan), this::tampilkan,
                err -> Pesan.error(ctx.jendela(), err));
    }

    private void tampilkan(RingkasanDashboard r) {
        lbJudul.setText("Ringkasan " + Tanggal.format(r.getBulan()));

        long sisa = r.getSisaUang();
        kartuSisa.setNilai(Rupiah.format(sisa), sisa < 0 ? Tema.warnaPengeluaran() : Tema.warnaPemasukan());
        kartuSisa.setKeterangan("Pemasukan " + Rupiah.format(r.getTotalPemasukan())
                + "  -  Pengeluaran " + Rupiah.format(r.getTotalPengeluaran()));

        kartuBiaya.setNilai(Rupiah.format(r.getTotalBiayaTugasAktif()), null);
        kartuBiaya.setKeterangan("Pengeluaran yang terkait tugas yang belum selesai");

        isiTenggat(r.getTenggatTerdekat());
    }

    private void isiTenggat(List<Tugas> daftar) {
        daftarTenggat.removeAll();
        if (daftar.isEmpty()) {
            JLabel kosong = new JLabel("Tidak ada tenggat yang menunggu. Tambahkan tugas di tab Tugas.");
            kosong.setForeground(Tema.warnaRedup());
            kosong.setAlignmentX(LEFT_ALIGNMENT);
            daftarTenggat.add(kosong);
        }
        LocalDateTime sekarang = LocalDateTime.now();
        for (int i = 0; i < daftar.size(); i++) {
            if (i > 0) {
                JSeparator pemisah = new JSeparator();
                pemisah.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
                daftarTenggat.add(pemisah);
            }
            daftarTenggat.add(barisTenggat(daftar.get(i), sekarang));
        }
        daftarTenggat.revalidate();
        daftarTenggat.repaint();
    }

    private JComponent barisTenggat(Tugas t, LocalDateTime sekarang) {
        JLabel judul = new JLabel(t.getJudul());
        judul.setFont(judul.getFont().deriveFont(Font.BOLD));
        JLabel rincian = new JLabel(t.getMataKuliah() + "  -  Prioritas " + t.getPrioritas().getLabel());
        rincian.setForeground(Tema.warnaRedup());
        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));
        kiri.add(judul);
        kiri.add(rincian);

        Color warna = Tema.warnaTeks();
        if (tugasService.terlambat(t, sekarang)) {
            warna = Tema.warnaPengeluaran();
        } else if (tugasService.mendesak(t, sekarang)) {
            warna = Tema.warnaPeringatan();
        }
        JLabel tanggal = new JLabel(Tanggal.format(t.getTenggat()), SwingConstants.RIGHT);
        JLabel sisa = new JLabel(tugasService.deskripsiSisaWaktu(t.getTenggat(), sekarang), SwingConstants.RIGHT);
        sisa.setForeground(warna);
        sisa.setFont(sisa.getFont().deriveFont(Font.BOLD));
        JPanel kanan = new JPanel();
        kanan.setOpaque(false);
        kanan.setLayout(new BoxLayout(kanan, BoxLayout.Y_AXIS));
        tanggal.setAlignmentX(RIGHT_ALIGNMENT);
        sisa.setAlignmentX(RIGHT_ALIGNMENT);
        kanan.add(tanggal);
        kanan.add(sisa);

        JPanel baris = new JPanel(new BorderLayout(16, 0));
        baris.setOpaque(false);
        baris.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        baris.add(kiri, BorderLayout.CENTER);
        baris.add(kanan, BorderLayout.EAST);
        baris.setAlignmentX(LEFT_ALIGNMENT);
        return baris;
    }
}
