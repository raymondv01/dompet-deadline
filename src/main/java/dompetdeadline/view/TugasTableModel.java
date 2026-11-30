package dompetdeadline.view;

import dompetdeadline.model.Prioritas;
import dompetdeadline.model.Tugas;
import dompetdeadline.service.TugasService;
import dompetdeadline.util.Rupiah;
import dompetdeadline.util.Tanggal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Model tabel tugas, termasuk kolom status dan total biaya. */
class TugasTableModel extends AbstractTableModel {
    private static final long serialVersionUID = 1L;
    private static final String[] KOLOM = {"Judul", "Mata Kuliah", "Tenggat", "Prioritas", "Status", "Total Biaya"};

    static final String SELESAI = "Selesai";
    static final String TERLAMBAT = "Terlambat";
    static final String MENDESAK = "Mendesak";
    static final String BERJALAN = "Berjalan";

    private final transient TugasService tugasService = new TugasService();
    private transient List<Tugas> data = new ArrayList<>();

    void setData(List<Tugas> baru) {
        data = new ArrayList<>(baru);
        fireTableDataChanged();
    }

    Tugas get(int baris) {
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

    String status(Tugas t) {
        LocalDateTime sekarang = LocalDateTime.now();
        if (t.isSelesai()) {
            return SELESAI;
        }
        if (tugasService.terlambat(t, sekarang)) {
            return TERLAMBAT;
        }
        return tugasService.mendesak(t, sekarang) ? MENDESAK : BERJALAN;
    }

    String teksCari(int baris) {
        Tugas t = data.get(baris);
        return (t.getJudul() + " " + t.getMataKuliah() + " " + Tanggal.format(t.getTenggat()) + " "
                + t.getPrioritas().getLabel() + " " + status(t) + " " + Rupiah.format(t.getTotalBiaya())).toLowerCase();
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
            case 2:
                return LocalDateTime.class;
            case 3:
                return Prioritas.class;
            case 5:
                return Long.class;
            default:
                return String.class;
        }
    }

    @Override
    public Object getValueAt(int baris, int kolom) {
        Tugas t = data.get(baris);
        switch (kolom) {
            case 0:
                return t.getJudul();
            case 1:
                return t.getMataKuliah();
            case 2:
                return t.getTenggat();
            case 3:
                return t.getPrioritas();
            case 4:
                return status(t);
            default:
                return t.getTotalBiaya();
        }
    }
}
