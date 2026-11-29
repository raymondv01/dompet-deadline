package dompetdeadline.view;

import dompetdeadline.model.JenisKategori;
import dompetdeadline.model.Transaksi;
import dompetdeadline.util.Rupiah;
import dompetdeadline.util.Tanggal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Model tabel transaksi. Kelas kolom dibuat setepat mungkin agar pengurutan memakai nilai aslinya. */
class TransaksiTableModel extends AbstractTableModel {
    private static final long serialVersionUID = 1L;
    private static final String[] KOLOM = {"Tanggal", "Kategori", "Jenis", "Jumlah", "Tugas Terkait", "Catatan"};

    static final int KOLOM_JUMLAH = 3;

    private transient List<Transaksi> data = new ArrayList<>();

    void setData(List<Transaksi> baru) {
        data = new ArrayList<>(baru);
        fireTableDataChanged();
    }

    Transaksi get(int baris) {
        return data.get(baris);
    }

    int cariBaris(long id) {
        for (int i = 0; i < data.size(); i++) {
            if (data.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }

    /** Teks gabungan (huruf kecil) yang dipakai kotak pencarian, sama dengan yang tampak di tabel. */
    String teksCari(int baris) {
        Transaksi t = data.get(baris);
        return (Tanggal.format(t.getTanggal()) + " " + t.getKategori().getNama() + " " + t.getJenis().getLabel()
                + " " + Rupiah.format(t.getJumlah()) + " " + t.getJumlah() + " "
                + (t.getTugasJudul() == null ? "" : t.getTugasJudul()) + " " + t.getCatatan()).toLowerCase();
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return KOLOM.length;
    }

    @Override
    public String getColumnName(int kolom) {
        return KOLOM[kolom];
    }

    @Override
    public Class<?> getColumnClass(int kolom) {
        switch (kolom) {
            case 0:
                return LocalDate.class;
            case 2:
                return JenisKategori.class;
            case KOLOM_JUMLAH:
                return Long.class;
            default:
                return String.class;
        }
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        Transaksi t = data.get(baris);
        switch (kolom) {
            case 0:
                return t.getTanggal();
            case 1:
                return t.getKategori().getNama();
            case 2:
                return t.getJenis();
            case KOLOM_JUMLAH:
                return t.getJumlah();
            case 4:
                return t.getTugasJudul() == null ? "-" : t.getTugasJudul();
            default:
                return t.getCatatan();
        }
    }
}
