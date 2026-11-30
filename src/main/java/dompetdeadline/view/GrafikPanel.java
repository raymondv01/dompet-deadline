package dompetdeadline.view;

import dompetdeadline.util.Rupiah;
import dompetdeadline.util.Tanggal;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.YearMonth;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/** Tab Grafik: pilih bulan dan tahun, lalu lihat pengeluaran per kategori dalam grafik batang. */
final class GrafikPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient KonteksAplikasi ctx;
    private final JComboBox<String> cbBulan = new JComboBox<>(Tanggal.semuaNamaBulan());
    private final JSpinner spTahun;
    private final BarChartPanel grafik = new BarChartPanel();
    private final JLabel lbTotal = new JLabel(" ");
    private int urutanPermintaan;

    GrafikPanel(KonteksAplikasi ctx) {
        super(new BorderLayout(0, 10));
        this.ctx = ctx;
        setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));

        YearMonth sekarang = YearMonth.now();
        cbBulan.setSelectedIndex(sekarang.getMonthValue() - 1);
        spTahun = new JSpinner(new SpinnerNumberModel(sekarang.getYear(), 2000, 2100, 1));
        spTahun.setEditor(new JSpinner.NumberEditor(spTahun, "#"));

        JLabel lbBulan = new JLabel("Bulan:");
        lbBulan.setLabelFor(cbBulan);
        lbBulan.setDisplayedMnemonic('N');
        JLabel lbTahun = new JLabel("Tahun:");
        lbTahun.setLabelFor(spTahun);
        lbTahun.setDisplayedMnemonic('T');

        JPanel pilihan = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pilihan.add(lbBulan);
        pilihan.add(cbBulan);
        pilihan.add(lbTahun);
        pilihan.add(spTahun);
        pilihan.add(lbTotal);
        lbTotal.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));

        add(pilihan, BorderLayout.NORTH);
        add(grafik, BorderLayout.CENTER);

        cbBulan.addActionListener(e -> muat());
        spTahun.addChangeListener(e -> muat());
    }

    private YearMonth bulanTerpilih() {
        return YearMonth.of((Integer) spTahun.getValue(), cbBulan.getSelectedIndex() + 1);
    }

    void muat() {
        YearMonth bulan = bulanTerpilih();
        int saya = ++urutanPermintaan;
        Async.jalankan(() -> ctx.service().pengeluaranPerKategori(bulan), data -> {
            if (saya == urutanPermintaan) {   // abaikan hasil lama bila pengguna sudah memilih bulan lain
                tampilkan(bulan, data);
            }
        }, err -> Pesan.error(ctx.jendela(), err));
    }

    private void tampilkan(YearMonth bulan, Map<String, Long> data) {
        long total = 0;
        for (long v : data.values()) {
            total += v;
        }
        grafik.setData("Pengeluaran per Kategori - " + Tanggal.format(bulan), data);
        lbTotal.setText("Total pengeluaran " + Tanggal.format(bulan) + ": " + Rupiah.format(total));
    }
}
