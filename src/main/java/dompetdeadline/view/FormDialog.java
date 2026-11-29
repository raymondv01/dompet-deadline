package dompetdeadline.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Calendar;
import java.util.Date;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.KeyStroke;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;

/**
 * Kerangka dialog formulir: baris "label + isian", pesan kesalahan di dalam dialog, tombol Simpan
 * (aktif saat Enter) dan Batal (aktif saat Esc). Subclass mengisi baris lalu memanggil {@link #susun}.
 */
abstract class FormDialog extends JDialog {
    private static final long serialVersionUID = 1L;
    private static final int LEBAR_GALAT = 380;

    private final JPanel form = new JPanel(new GridBagLayout());
    private final JLabel lbGalat = new JLabel(" ");
    private int barisBerikut = 0;
    protected final JButton btSimpan = new JButton("Simpan");
    protected final JButton btBatal = new JButton("Batal");

    FormDialog(Frame pemilik, String judul) {
        super(pemilik, judul, true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        btSimpan.addActionListener(e -> aksiSimpan());
        btBatal.addActionListener(e -> dispose());
    }

    /** Dipanggil saat Simpan ditekan (atau Enter). Validasi dan penutupan dialog dilakukan di sini. */
    protected abstract void aksiSimpan();

    /** Menambah satu baris formulir. {@code mnemonic} adalah huruf pintas (Alt+huruf) untuk label. */
    protected final void tambahBaris(String teksLabel, char mnemonic, JComponent isi) {
        JLabel label = new JLabel(teksLabel);
        label.setLabelFor(isi);
        label.setDisplayedMnemonic(mnemonic);

        GridBagConstraints kiri = new GridBagConstraints();
        kiri.gridx = 0;
        kiri.gridy = barisBerikut;
        kiri.anchor = GridBagConstraints.WEST;
        kiri.insets = new Insets(5, 0, 5, 14);
        form.add(label, kiri);

        GridBagConstraints kanan = new GridBagConstraints();
        kanan.gridx = 1;
        kanan.gridy = barisBerikut;
        kanan.weightx = 1;
        kanan.fill = GridBagConstraints.HORIZONTAL;
        kanan.insets = new Insets(5, 0, 5, 0);
        form.add(isi, kanan);
        barisBerikut++;
    }

    /** Menyusun isi dialog. Panggil di akhir constructor subclass setelah semua baris ditambahkan. */
    protected final void susun(JComponent fokusAwal) {
        lbGalat.setVerticalAlignment(SwingConstants.TOP);
        FontMetrics fm = lbGalat.getFontMetrics(lbGalat.getFont());
        lbGalat.setPreferredSize(new Dimension(LEBAR_GALAT, fm.getHeight() * 3 + 4));

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.add(btSimpan);
        tombol.add(btBatal);
        btSimpan.setMnemonic('S');
        btBatal.setMnemonic('B');

        JPanel bawah = new JPanel(new BorderLayout(0, 6));
        bawah.add(lbGalat, BorderLayout.NORTH);
        bawah.add(tombol, BorderLayout.SOUTH);

        JPanel isi = new JPanel(new BorderLayout(0, 8));
        isi.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));
        isi.add(form, BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        setContentPane(isi);

        getRootPane().setDefaultButton(btSimpan);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        setResizable(false);
        pack();
        setLocationRelativeTo(getOwner());
        if (fokusAwal != null) {
            addWindowListener(new WindowAdapter() {
                @Override
                public void windowOpened(WindowEvent e) {
                    fokusAwal.requestFocusInWindow();
                }
            });
        }
    }

    /** Menampilkan pesan kesalahan merah di dalam dialog dan memindahkan fokus ke isian yang salah. */
    protected final void galat(String pesan, JComponent fokus) {
        lbGalat.setText("<html><body style='width:" + (LEBAR_GALAT - 10) + "px'>"
                + escapeHtml(pesan) + "</body></html>");
        lbGalat.setForeground(Tema.warnaPengeluaran());
        if (fokus != null) {
            fokus.requestFocusInWindow();
        }
    }

    protected final void bersihkanGalat() {
        lbGalat.setText(" ");
    }

    private static String escapeHtml(String teks) {
        return teks.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Spinner tanggal/waktu dengan format tertentu, misalnya "dd-MM-yyyy" atau "dd-MM-yyyy HH:mm". */
    protected static JSpinner spinnerTanggal(Date awal, String pola) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel(awal, null, null, Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, pola);
        editor.getFormat().setLenient(false);   // 32-13-2026 harus ditolak, bukan diam-diam digeser
        editor.getTextField().setColumns(pola.length() + 2);
        spinner.setEditor(editor);
        return spinner;
    }
}
