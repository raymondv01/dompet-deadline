package dompetdeadline.view;

import java.awt.Component;
import java.util.function.Function;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.text.JTextComponent;

/** Pengaturan dan pembantu yang dipakai bersama oleh tabel transaksi dan tabel tugas. */
final class TabelUi {
    private TabelUi() {
    }

    static void siapkan(JTable tabel, int... lebarKolom) {
        tabel.setRowHeight(Math.max(tabel.getRowHeight(), 28));
        tabel.setFillsViewportHeight(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        tabel.getTableHeader().setReorderingAllowed(false);
        tabel.setShowHorizontalLines(true);
        tabel.setShowVerticalLines(false);
        for (int i = 0; i < lebarKolom.length && i < tabel.getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebarKolom[i]);
        }
    }

    /** Menjalankan {@code aksi} setiap kali isi kolom teks berubah. */
    static void saatBerubah(JTextComponent komponen, Runnable aksi) {
        komponen.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                aksi.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                aksi.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                aksi.run();
            }
        });
    }

    /** Renderer sederhana: memformat nilai dengan fungsi dan mengatur rata teks. */
    static class FormatRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private final transient Function<Object, String> pemformat;

        FormatRenderer(int rata, Function<Object, String> pemformat) {
            this.pemformat = pemformat;
            setHorizontalAlignment(rata);
        }

        @Override
        protected void setValue(Object nilai) {
            setText(nilai == null ? "" : pemformat.apply(nilai));
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean dipilih,
                                                        boolean fokus, int baris, int kolom) {
            return super.getTableCellRendererComponent(tabel, nilai, dipilih, fokus, baris, kolom);
        }
    }
}
