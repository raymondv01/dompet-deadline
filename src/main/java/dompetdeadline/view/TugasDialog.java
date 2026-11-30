package dompetdeadline.view;

import dompetdeadline.model.Prioritas;
import dompetdeadline.model.Tugas;
import dompetdeadline.service.DompetService;
import dompetdeadline.service.ValidasiException;
import dompetdeadline.util.Tanggal;
import java.awt.Frame;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.Date;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JSpinner;
import javax.swing.JTextField;

/** Formulir tambah/ubah tugas. Setelah ditutup, {@link #getHasil()} berisi tugas atau null bila dibatalkan. */
final class TugasDialog extends FormDialog {
    private static final long serialVersionUID = 1L;

    private final transient DompetService service;
    private final transient Tugas lama;
    private transient Tugas hasil;

    private final JTextField tfJudul = new JTextField(26);
    private final JTextField tfMataKuliah = new JTextField(26);
    private final JSpinner spTenggat;
    private final JComboBox<Prioritas> cbPrioritas = new JComboBox<>(Prioritas.values());
    private final JCheckBox cbSelesai = new JCheckBox("Tugas ini sudah selesai");

    TugasDialog(Frame pemilik, DompetService service, Tugas lama) {
        super(pemilik, lama == null ? "Tambah Tugas" : "Ubah Tugas");
        this.service = service;
        this.lama = lama;

        LocalDateTime tenggatAwal = lama == null
                ? LocalDateTime.now().plusDays(1).withHour(23).withMinute(59).withSecond(0).withNano(0)
                : lama.getTenggat();
        spTenggat = spinnerTanggal(Tanggal.keDate(tenggatAwal), "dd-MM-yyyy HH:mm");

        tfJudul.putClientProperty("JTextField.placeholderText", "contoh: Laporan Praktikum Modul 3");
        tfMataKuliah.putClientProperty("JTextField.placeholderText", "contoh: Basis Data");
        cbPrioritas.setSelectedItem(lama == null ? Prioritas.SEDANG : lama.getPrioritas());
        cbSelesai.setMnemonic('E');

        tambahBaris("Judul tugas", 'J', tfJudul);
        tambahBaris("Mata kuliah", 'M', tfMataKuliah);
        tambahBaris("Tenggat", 'T', spTenggat);
        tambahBaris("Prioritas", 'P', cbPrioritas);
        if (lama != null) {
            tfJudul.setText(lama.getJudul());
            tfMataKuliah.setText(lama.getMataKuliah());
            cbSelesai.setSelected(lama.isSelesai());
            tambahBaris("Status", 'S', cbSelesai);
        }
        susun(tfJudul);
    }

    Tugas getHasil() {
        return hasil;
    }

    @Override
    protected void aksiSimpan() {
        bersihkanGalat();
        try {
            spTenggat.commitEdit();
        } catch (ParseException e) {
            galat("Tenggat belum lengkap atau salah. Tulis dengan format hari-bulan-tahun jam:menit, "
                    + "contoh: 26-11-2026 23:59, atau pakai tombol panah.", spTenggat);
            return;
        }
        Tugas t = new Tugas();
        t.setId(lama == null ? 0 : lama.getId());
        t.setJudul(tfJudul.getText());
        t.setMataKuliah(tfMataKuliah.getText());
        t.setTenggat(Tanggal.keLocalDateTime((Date) spTenggat.getValue()));
        t.setPrioritas((Prioritas) cbPrioritas.getSelectedItem());
        t.setSelesai(lama != null && cbSelesai.isSelected());
        try {
            service.validasiTugas(t);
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
            case "judul":
                return tfJudul;
            case "mataKuliah":
                return tfMataKuliah;
            case "tenggat":
                return spTenggat;
            default:
                return cbPrioritas;
        }
    }
}
