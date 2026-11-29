package dompetdeadline.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;

/** Kartu ringkasan pada dashboard: judul kecil di atas, isi (angka besar atau komponen bebas) di bawahnya. */
final class Kartu extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JLabel lbNilai = new JLabel(" ");
    private final JLabel lbKeterangan = new JLabel(" ");

    /** Kartu dengan angka besar dan satu baris keterangan. */
    Kartu(String judul) {
        super(new BorderLayout(0, 8));
        Font dasar = lbNilai.getFont();
        lbNilai.setFont(dasar.deriveFont(Font.BOLD, dasar.getSize2D() * 2.3f));
        lbKeterangan.setForeground(Tema.warnaRedup());

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        lbNilai.setAlignmentX(LEFT_ALIGNMENT);
        lbKeterangan.setAlignmentX(LEFT_ALIGNMENT);
        isi.add(lbNilai);
        isi.add(lbKeterangan);

        add(buatJudul(judul), BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
    }

    /** Kartu dengan isi bebas. */
    Kartu(String judul, JComponent isi) {
        super(new BorderLayout(0, 8));
        add(buatJudul(judul), BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
    }

    private JLabel buatJudul(String teks) {
        JLabel judul = new JLabel(teks);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD));
        return judul;
    }

    void setNilai(String teks, Color warna) {
        lbNilai.setText(teks);
        lbNilai.setForeground(warna != null ? warna : Tema.warnaTeks());
    }

    void setKeterangan(String teks) {
        lbKeterangan.setText(teks);
        lbKeterangan.setForeground(Tema.warnaRedup());
    }

    @Override
    public void updateUI() {
        super.updateUI();
        Color garis = UIManager.getColor("Component.borderColor");
        if (garis == null) {
            garis = UIManager.getColor("Separator.foreground");
        }
        if (garis == null) {
            garis = Color.LIGHT_GRAY;
        }
        setOpaque(true);
        Color latar = UIManager.getColor("TextField.background");
        if (latar != null) {
            setBackground(latar);
        }
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(garis),
                BorderFactory.createEmptyBorder(14, 18, 16, 18)));
    }
}
