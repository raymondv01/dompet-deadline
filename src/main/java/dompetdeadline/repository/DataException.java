package dompetdeadline.repository;

/** Kegagalan akses data (membungkus SQLException agar tidak perlu throws di mana-mana). */
public class DataException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DataException(String pesan, Throwable penyebab) {
        super(pesan, penyebab);
    }

    public DataException(String pesan) {
        super(pesan);
    }
}
