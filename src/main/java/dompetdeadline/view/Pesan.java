package dompetdeadline.view;

import dompetdeadline.repository.DataException;
import dompetdeadline.service.ValidasiException;
import java.awt.Component;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

/** Dialog pesan yang seragam: kesalahan, informasi, dan konfirmasi dengan tombol berkata kerja. */
final class Pesan {
    private Pesan() {
    }

    /** Mengganti teks tombol bawaan JOptionPane/JFileChooser ke bahasa Indonesia. Panggil sekali saat start. */
    static void siapkanTeksDialog() {
        UIManager.put("OptionPane.okButtonText", "Oke");
        UIManager.put("OptionPane.cancelButtonText", "Batal");
        UIManager.put("OptionPane.yesButtonText", "Ya");
        UIManager.put("OptionPane.noButtonText", "Tidak");
        UIManager.put("OptionPane.inputDialogTitle", "Isi Data");
        UIManager.put("OptionPane.messageDialogTitle", "Dompet Deadline");
        UIManager.put("FileChooser.saveButtonText", "Simpan");
        UIManager.put("FileChooser.openButtonText", "Buka");
        UIManager.put("FileChooser.cancelButtonText", "Batal");
        UIManager.put("FileChooser.fileNameLabelText", "Nama berkas:");
        UIManager.put("FileChooser.filesOfTypeLabelText", "Tipe berkas:");
        UIManager.put("FileChooser.lookInLabelText", "Lihat di:");
        UIManager.put("FileChooser.saveInLabelText", "Simpan di:");
    }

    static void error(Component induk, Throwable galat) {
        String teks;
        if (galat instanceof ValidasiException) {
            teks = galat.getMessage();
        } else if (galat instanceof DataException) {
            teks = "Data tidak dapat diproses.\n" + galat.getMessage();
        } else {
            teks = "Terjadi kesalahan tak terduga: " + galat.getMessage();
        }
        JOptionPane.showMessageDialog(induk, bungkus(teks, 70), "Terjadi Masalah", JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component induk, String pesan, String judul) {
        JOptionPane.showMessageDialog(induk, bungkus(pesan, 70), judul, JOptionPane.INFORMATION_MESSAGE);
    }

    /** Konfirmasi dengan dua tombol berlabel kata kerja. Tombol bawaan (yang aktif saat Enter) adalah yang aman. */
    static boolean konfirmasi(Component induk, String pesan, String judul, String labelYa, String labelBatal) {
        int pilihan = JOptionPane.showOptionDialog(induk, bungkus(pesan, 70), judul,
                JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null,
                new Object[] {labelYa, labelBatal}, labelBatal);
        return pilihan == 0;
    }

    static boolean konfirmasiHapus(Component induk, String pesan) {
        return konfirmasi(induk, pesan, "Konfirmasi Hapus", "Hapus", "Batal");
    }

    /** Membungkus teks panjang per baris agar dialog tidak melebar. */
    static String bungkus(String teks, int lebar) {
        StringBuilder hasil = new StringBuilder();
        for (String paragraf : teks.split("\n", -1)) {
            int panjangBaris = 0;
            for (String kata : paragraf.split(" ")) {
                if (panjangBaris > 0 && panjangBaris + kata.length() + 1 > lebar) {
                    hasil.append('\n');
                    panjangBaris = 0;
                } else if (panjangBaris > 0) {
                    hasil.append(' ');
                    panjangBaris++;
                }
                hasil.append(kata);
                panjangBaris += kata.length();
            }
            hasil.append('\n');
        }
        return hasil.toString().trim();
    }
}
