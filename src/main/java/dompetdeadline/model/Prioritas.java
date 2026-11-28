package dompetdeadline.model;

/** Tingkat prioritas tugas. Urutan deklarasi dipakai saat mengurutkan (tinggi lebih dulu). */
public enum Prioritas {
    TINGGI("Tinggi"),
    SEDANG("Sedang"),
    RENDAH("Rendah");

    private final String label;

    Prioritas(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
