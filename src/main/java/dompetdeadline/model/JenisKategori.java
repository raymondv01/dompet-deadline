package dompetdeadline.model;

/** Jenis sebuah kategori (dan transaksi yang memakainya). */
public enum JenisKategori {
    PEMASUKAN("Pemasukan"),
    PENGELUARAN("Pengeluaran");

    private final String label;

    JenisKategori(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }

    /** Mengubah teks (label atau nama enum, tidak peka huruf besar/kecil) menjadi jenis. */
    public static JenisKategori dariTeks(String teks) {
        String kunci = teks == null ? "" : teks.trim();
        for (JenisKategori jenis : values()) {
            if (jenis.label.equalsIgnoreCase(kunci) || jenis.name().equalsIgnoreCase(kunci)) {
                return jenis;
            }
        }
        throw new IllegalArgumentException(
                "Jenis \"" + kunci + "\" tidak dikenal. Gunakan Pemasukan atau Pengeluaran.");
    }
}
