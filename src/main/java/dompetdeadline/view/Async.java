package dompetdeadline.view;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.SwingWorker;

/**
 * Menjalankan akses database di thread latar (SwingWorker) supaya jendela tidak membeku,
 * lalu memanggil callback hasilnya di Event Dispatch Thread.
 */
final class Async {
    private Async() {
    }

    /** Menjalankan {@code kerja}; hasilnya diteruskan ke {@code sukses}, kegagalan ke {@code gagal}. */
    static <T> void jalankan(Callable<T> kerja, Consumer<T> sukses, Consumer<Throwable> gagal) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return kerja.call();
            }

            @Override
            protected void done() {
                T hasil;
                try {
                    hasil = get();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                } catch (ExecutionException e) {
                    gagal.accept(e.getCause() != null ? e.getCause() : e);
                    return;
                }
                sukses.accept(hasil);
            }
        }.execute();
    }

    /** Versi untuk pekerjaan yang tidak menghasilkan nilai. */
    static void jalankanTanpaHasil(Runnable kerja, Runnable sukses, Consumer<Throwable> gagal) {
        jalankan(() -> {
            kerja.run();
            return Boolean.TRUE;
        }, ok -> sukses.run(), gagal);
    }
}
