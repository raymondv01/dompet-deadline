package dompetdeadline.view;

import dompetdeadline.util.Rupiah;
import dompetdeadline.util.SkalaGrafik;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.ToolTipManager;

/**
 * Grafik batang yang digambar sendiri lewat {@code paintComponent}, tanpa pustaka grafik.
 *
 * <p>Agar terbaca jelas: sumbu Y memakai skala "bulat", label kategori dimiringkan bila tidak muat,
 * angka di atas batang beralih dari angka penuh ke bentuk singkat ("1,25 jt") lalu ke teks vertikal
 * sehingga tidak pernah bertumpuk, dan arahkan kursor ke batang untuk melihat jumlah lengkapnya.
 */
final class BarChartPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color[] PALET = {
        new Color(0x3F7FD0), new Color(0xE8833A), new Color(0x3FA56F), new Color(0xB05CC8),
        new Color(0xD9534F), new Color(0x1FA3B5), new Color(0xC9A227), new Color(0x7B8794)
    };
    private static final int MAKS_HURUF_LABEL = 22;
    private static final double SUDUT_MIRING = Math.toRadians(40);

    private String judul = "";
    private Map<String, Long> data = new LinkedHashMap<>();
    private final transient List<Rectangle> areaHover = new ArrayList<>();
    private final transient List<String> teksHover = new ArrayList<>();

    BarChartPanel() {
        setOpaque(true);
        setPreferredSize(new Dimension(640, 400));
        setMinimumSize(new Dimension(320, 240));
        ToolTipManager.sharedInstance().registerComponent(this);
    }

    void setData(String judul, Map<String, Long> data) {
        this.judul = judul;
        this.data = new LinkedHashMap<>(data);
        repaint();
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        for (int i = 0; i < areaHover.size(); i++) {
            if (areaHover.get(i).contains(e.getPoint())) {
                return teksHover.get(i);
            }
        }
        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            gambar(g2);
        } finally {
            g2.dispose();
        }
    }

    private void gambar(Graphics2D g2) {
        areaHover.clear();
        teksHover.clear();
        int lebar = getWidth();
        int tinggi = getHeight();

        Font dasar = getFont();
        Font fontJudul = dasar.deriveFont(Font.BOLD, dasar.getSize2D() + 2f);
        Font fontLabel = dasar.deriveFont(Math.max(10f, dasar.getSize2D() - 1f));
        FontMetrics fmJudul = g2.getFontMetrics(fontJudul);
        FontMetrics fm = g2.getFontMetrics(fontLabel);
        Color teks = Tema.warnaTeks();
        Color garisBantu = campur(teks, getBackground(), 0.86f);   // 14% warna teks: samar
        Color garisSumbu = campur(teks, getBackground(), 0.35f);   // 65% warna teks: tegas

        // judul
        g2.setFont(fontJudul);
        g2.setColor(teks);
        int yJudul = 14 + fmJudul.getAscent();
        g2.drawString(judul, Math.max(8, (lebar - fmJudul.stringWidth(judul)) / 2), yJudul);
        int batasAtasKonten = yJudul + fmJudul.getDescent() + 14;

        if (data.isEmpty()) {
            g2.setFont(fontLabel);
            g2.setColor(Tema.warnaRedup());
            String pesan = "Belum ada pengeluaran pada bulan ini.";
            g2.drawString(pesan, (lebar - fm.stringWidth(pesan)) / 2, tinggi / 2);
            return;
        }

        List<String> nama = new ArrayList<>(data.keySet());
        List<Long> nilai = new ArrayList<>(data.values());
        int n = nama.size();
        long maks = 0;
        long total = 0;
        for (long v : nilai) {
            maks = Math.max(maks, v);
            total += v;
        }
        SkalaGrafik skala = SkalaGrafik.untuk(maks);

        // lebar area label sumbu Y
        int lebarLabelY = 0;
        String[] labelY = new String[skala.jumlahLangkah() + 1];
        for (int i = 0; i < labelY.length; i++) {
            labelY[i] = Rupiah.ringkas(i * skala.getLangkah());
            lebarLabelY = Math.max(lebarLabelY, fm.stringWidth(labelY[i]));
        }
        int tinggiTeks = fm.getHeight();
        int kiri = 10 + tinggiTeks + 8 + lebarLabelY + 10;   // judul sumbu Y + label Y
        int kanan = 24;
        int lebarPlot = lebar - kiri - kanan;
        if (lebarPlot < 60) {
            gambarTerlaluKecil(g2, fm, lebar, tinggi);
            return;
        }
        int slot = lebarPlot / n;

        // label kategori: dipotong bila panjang, dimiringkan bila tidak muat
        List<String> labelX = new ArrayList<>();
        int lebarLabelMaks = 0;
        for (String s : nama) {
            String dipotong = potong(s, MAKS_HURUF_LABEL);
            labelX.add(dipotong);
            lebarLabelMaks = Math.max(lebarLabelMaks, fm.stringWidth(dipotong));
        }
        boolean miring = lebarLabelMaks > slot - 8;
        int zonaLabelX = miring ? (int) (lebarLabelMaks * Math.sin(SUDUT_MIRING)) + tinggiTeks : tinggiTeks + 6;
        int bawahSumbuX = tinggi - (10 + tinggiTeks + 8 + zonaLabelX + 6);   // judul sumbu X + label X

        // mode angka di atas batang: 0 = angka penuh, 1 = singkat, 2 = singkat dan vertikal
        int lebarPenuh = 0;
        int lebarSingkat = 0;
        for (long v : nilai) {
            lebarPenuh = Math.max(lebarPenuh, fm.stringWidth(Rupiah.angka(v)));
            lebarSingkat = Math.max(lebarSingkat, fm.stringWidth(Rupiah.ringkas(v)));
        }
        int modeNilai = lebarPenuh <= slot - 6 ? 0 : (lebarSingkat <= slot - 6 ? 1 : 2);
        int ruangNilai = modeNilai == 2 ? lebarSingkat + 6 : tinggiTeks + 4;
        int atas = batasAtasKonten + ruangNilai;
        int tinggiPlot = bawahSumbuX - atas;
        if (tinggiPlot < 60) {
            gambarTerlaluKecil(g2, fm, lebar, tinggi);
            return;
        }

        // garis bantu dan label sumbu Y
        g2.setFont(fontLabel);
        for (int i = 0; i < labelY.length; i++) {
            long v = i * skala.getLangkah();
            int y = bawahSumbuX - (int) Math.round(tinggiPlot * (double) v / skala.getBatas());
            g2.setColor(garisBantu);
            g2.drawLine(kiri, y, kiri + lebarPlot, y);
            g2.setColor(teks);
            g2.drawString(labelY[i], kiri - 8 - fm.stringWidth(labelY[i]), y + fm.getAscent() / 2 - 1);
        }

        // batang
        int lebarBatang = Math.max(6, (int) Math.min(slot * 0.62, 96));
        for (int k = 0; k < n; k++) {
            long v = nilai.get(k);
            int tinggiBatang = v > 0 ? Math.max(2, (int) Math.round(tinggiPlot * (double) v / skala.getBatas())) : 0;
            int x = kiri + k * slot + (slot - lebarBatang) / 2;
            int y = bawahSumbuX - tinggiBatang;
            g2.setColor(PALET[k % PALET.length]);
            g2.fillRect(x, y, lebarBatang, tinggiBatang);

            // angka di atas batang
            g2.setColor(teks);
            int pusat = x + lebarBatang / 2;
            if (modeNilai == 0) {
                String s = Rupiah.angka(v);
                g2.drawString(s, pusat - fm.stringWidth(s) / 2, y - 5);
            } else if (modeNilai == 1) {
                String s = Rupiah.ringkas(v);
                g2.drawString(s, pusat - fm.stringWidth(s) / 2, y - 5);
            } else {
                gambarTeksVertikal(g2, Rupiah.ringkas(v), pusat + fm.getAscent() / 2 - 1, y - 5);
            }

            // label kategori
            int pusatSlot = kiri + k * slot + slot / 2;
            if (miring) {
                AffineTransform lama = g2.getTransform();
                g2.translate(pusatSlot + 4, bawahSumbuX + 10);
                g2.rotate(-SUDUT_MIRING);
                g2.drawString(labelX.get(k), -fm.stringWidth(labelX.get(k)), fm.getAscent() / 2);
                g2.setTransform(lama);
            } else {
                g2.drawString(labelX.get(k), pusatSlot - fm.stringWidth(labelX.get(k)) / 2,
                        bawahSumbuX + 6 + fm.getAscent());
            }

            areaHover.add(new Rectangle(kiri + k * slot, Math.min(y, bawahSumbuX - 20), slot,
                    Math.max(tinggiBatang, 20)));
            double persen = Math.round(v * 1000.0 / total) / 10.0;
            teksHover.add(nama.get(k) + ": " + Rupiah.format(v) + " ("
                    + String.format(Locale.ROOT, "%.1f", persen).replace('.', ',') + "% dari total)");
        }

        // sumbu
        g2.setColor(garisSumbu);
        g2.setStroke(new BasicStroke(1.4f));
        g2.drawLine(kiri, atas, kiri, bawahSumbuX);
        g2.drawLine(kiri, bawahSumbuX, kiri + lebarPlot, bawahSumbuX);
        g2.setStroke(new BasicStroke(1f));

        // judul sumbu
        g2.setFont(fontLabel);
        g2.setColor(teks);
        String judulY = "Jumlah (Rp)";
        gambarTeksVertikal(g2, judulY, 10 + fm.getAscent(), atas + (tinggiPlot + fm.stringWidth(judulY)) / 2);
        String judulX = "Kategori pengeluaran";
        g2.drawString(judulX, kiri + (lebarPlot - fm.stringWidth(judulX)) / 2, tinggi - 10 - fm.getDescent());
    }

    private void gambarTeksVertikal(Graphics2D g2, String s, int x, int yAkhirBawah) {
        AffineTransform lama = g2.getTransform();
        g2.translate(x, yAkhirBawah);
        g2.rotate(-Math.PI / 2);
        g2.drawString(s, 0, 0);
        g2.setTransform(lama);
    }

    private void gambarTerlaluKecil(Graphics2D g2, FontMetrics fm, int lebar, int tinggi) {
        g2.setColor(Tema.warnaRedup());
        String pesan = "Ruang grafik terlalu sempit. Perbesar jendela.";
        g2.drawString(pesan, Math.max(8, (lebar - fm.stringWidth(pesan)) / 2), tinggi / 2);
    }

    private static String potong(String teks, int maks) {
        return teks.length() <= maks ? teks : teks.substring(0, maks - 1) + "\u2026";
    }

    /** Campuran dua warna; bagian 0 = hanya {@code a}, 1 = hanya {@code b}. */
    private static Color campur(Color a, Color b, float bagianB) {
        float sisa = 1f - bagianB;
        return new Color(
                Math.round(a.getRed() * sisa + b.getRed() * bagianB),
                Math.round(a.getGreen() * sisa + b.getGreen() * bagianB),
                Math.round(a.getBlue() * sisa + b.getBlue() * bagianB));
    }
}
