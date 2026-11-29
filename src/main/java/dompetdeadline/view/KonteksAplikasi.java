package dompetdeadline.view;

import dompetdeadline.service.DompetService;
import javax.swing.JFrame;

/** Hal-hal yang dibutuhkan panel dari jendela utama, tanpa harus mengenal MainFrame secara langsung. */
public interface KonteksAplikasi {
    DompetService service();

    JFrame jendela();

    /** Memuat ulang data semua panel (dipanggil setelah data berubah). */
    void refreshSemua();

    /** Menampilkan umpan balik singkat di bilah status. */
    void tampilkanPesan(String pesan);
}
