package dompetdeadline.service;

/**
 * Input pengguna tidak valid. Pesannya ditulis agar bisa langsung ditampilkan ke pengguna;
 * {@link #getBidang()} menunjukkan isian mana yang salah (boleh null).
 */
public class ValidasiException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final String bidang;

    public ValidasiException(String pesan) {
        this(pesan, null);
    }

    public ValidasiException(String pesan, String bidang) {
        super(pesan);
        this.bidang = bidang;
    }

    public String getBidang() {
        return bidang;
    }
}
