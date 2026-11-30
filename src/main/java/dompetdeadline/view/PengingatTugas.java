package dompetdeadline.view;

import dompetdeadline.model.Tugas;
import dompetdeadline.service.PengingatService;
import dompetdeadline.service.TugasService;
import dompetdeadline.util.Tanggal;
import java.awt.AWTException;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.time.LocalDateTime;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.Timer;

/**
 * Pengingat tenggat. Sebuah {@link Timer} memeriksa tugas tiap menit; tugas belum selesai yang
 * tenggatnya dalam 24 jam memunculkan notifikasi lewat {@link SystemTray}, atau dialog bila
 * SystemTray tidak didukung. {@link PengingatService} memastikan tugas yang sama hanya diingatkan sekali.
 */
final class PengingatTugas {
    private static final int PERIODE_MS = 60_000;
    private static final int TUNDA_AWAL_MS = 3_000;
    private static final int MAKS_BARIS = 4;

    private final KonteksAplikasi ctx;
    private final PengingatService pengingat = new PengingatService();
    private final TugasService tugasService = new TugasService();
    private Timer timer;
    private TrayIcon ikonTray;
    private boolean dialogSedangTampil;

    PengingatTugas(KonteksAplikasi ctx) {
        this.ctx = ctx;
    }

    void mulai() {
        siapkanTray();
        timer = new Timer(PERIODE_MS, e -> periksa());
        timer.setInitialDelay(TUNDA_AWAL_MS);
        timer.start();
    }

    void berhenti() {
        if (timer != null) {
            timer.stop();
        }
        if (ikonTray != null && SystemTray.isSupported()) {
            SystemTray.getSystemTray().remove(ikonTray);
            ikonTray = null;
        }
    }

    private void siapkanTray() {
        if (!SystemTray.isSupported()) {
            return;
        }
        try {
            ikonTray = new TrayIcon(AppIcon.buat(64), "Dompet Deadline");
            ikonTray.setImageAutoSize(true);
            ikonTray.addActionListener(e -> {
                ctx.jendela().setVisible(true);
                ctx.jendela().toFront();
            });
            SystemTray.getSystemTray().add(ikonTray);
        } catch (AWTException | RuntimeException e) {
            ikonTray = null;   // pakai dialog sebagai cadangan
        }
    }

    /** Dipanggil timer: memuat tugas di thread latar, lalu memilih yang perlu diingatkan di EDT. */
    void periksa() {
        LocalDateTime sekarang = LocalDateTime.now();
        Async.jalankan(ctx.service()::daftarTugas, daftar -> {
            List<Tugas> baru = pengingat.pilihBaru(daftar, sekarang);
            if (!baru.isEmpty()) {
                beritahu(baru, sekarang);
            }
        }, err -> {
            // pemeriksaan gagal tidak perlu mengganggu pengguna; akan dicoba lagi menit berikutnya
        });
    }

    private void beritahu(List<Tugas> daftar, LocalDateTime sekarang) {
        String judul = daftar.size() == 1
                ? "Tenggat tugas kurang dari 24 jam"
                : daftar.size() + " tugas jatuh tempo dalam 24 jam";
        StringBuilder isi = new StringBuilder();
        for (int i = 0; i < daftar.size() && i < MAKS_BARIS; i++) {
            Tugas t = daftar.get(i);
            if (i > 0) {
                isi.append('\n');
            }
            isi.append(t.getJudul()).append(" (").append(t.getMataKuliah()).append(")\n")
                    .append("Tenggat ").append(Tanggal.format(t.getTenggat())).append(", ")
                    .append(tugasService.deskripsiSisaWaktu(t.getTenggat(), sekarang));
        }
        if (daftar.size() > MAKS_BARIS) {
            isi.append("\ndan ").append(daftar.size() - MAKS_BARIS).append(" tugas lainnya");
        }

        if (ikonTray != null) {
            ikonTray.displayMessage(judul, isi.toString(), TrayIcon.MessageType.WARNING);
        } else {
            tampilkanDialog(judul, isi.toString());
        }
    }

    private void tampilkanDialog(String judul, String isi) {
        if (dialogSedangTampil) {
            return;
        }
        dialogSedangTampil = true;
        try {
            JOptionPane.showMessageDialog(ctx.jendela(), isi, judul, JOptionPane.WARNING_MESSAGE);
        } finally {
            dialogSedangTampil = false;
        }
    }
}
