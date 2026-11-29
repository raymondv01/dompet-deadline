package dompetdeadline.service;

import dompetdeadline.model.JenisKategori;
import dompetdeadline.model.Transaksi;
import dompetdeadline.util.Rupiah;
import dompetdeadline.util.Tanggal;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Membaca dan menulis CSV (RFC 4180: pemisah koma, kutip ganda, UTF-8). */
public class CsvService {
    public static final String[] KOLOM = {"tanggal", "kategori", "jenis", "jumlah", "tugas_terkait", "catatan"};
    private static final String PEMISAH_BARIS = "\r\n";
    private static final char BOM = '\uFEFF';

    /** Hasil membaca CSV: baris yang valid dan pesan untuk baris yang dilewati. */
    public static class HasilBaca {
        private final List<BarisCsv> baris = new ArrayList<>();
        private final List<String> galat = new ArrayList<>();

        public List<BarisCsv> getBaris() {
            return baris;
        }

        public List<String> getGalat() {
            return galat;
        }
    }

    // ---------------------------------------------------------------- ekspor

    public void ekspor(List<Transaksi> daftar, Writer keluaran) throws IOException {
        keluaran.write(BOM);  // agar Excel mengenali UTF-8
        keluaran.write(String.join(",", KOLOM));
        keluaran.write(PEMISAH_BARIS);
        for (Transaksi t : daftar) {
            String[] sel = {
                t.getTanggal().toString(),
                t.getKategori().getNama(),
                t.getJenis().getLabel(),
                Long.toString(t.getJumlah()),
                t.getTugasJudul() == null ? "" : t.getTugasJudul(),
                t.getCatatan()
            };
            StringBuilder baris = new StringBuilder();
            for (int i = 0; i < sel.length; i++) {
                if (i > 0) {
                    baris.append(',');
                }
                baris.append(escape(sel[i]));
            }
            keluaran.write(baris.append(PEMISAH_BARIS).toString());
        }
        keluaran.flush();
    }

    static String escape(String nilai) {
        if (nilai == null) {
            return "";
        }
        boolean perluKutip = nilai.indexOf(',') >= 0 || nilai.indexOf('"') >= 0
                || nilai.indexOf('\n') >= 0 || nilai.indexOf('\r') >= 0
                || !nilai.equals(nilai.trim());
        return perluKutip ? "\"" + nilai.replace("\"", "\"\"") + "\"" : nilai;
    }

    // ----------------------------------------------------------------- impor

    public HasilBaca baca(Reader masukan) throws IOException {
        List<List<String>> semua = parse(masukan);
        if (semua.isEmpty()) {
            throw new ValidasiException("Berkas CSV kosong. Baris pertama harus berisi nama kolom: "
                    + String.join(", ", KOLOM) + ".");
        }
        Map<String, Integer> indeks = petakanKolom(semua.get(0));
        HasilBaca hasil = new HasilBaca();
        for (int i = 1; i < semua.size(); i++) {
            try {
                hasil.baris.add(ubah(semua.get(i), indeks));
            } catch (IllegalArgumentException e) {
                hasil.galat.add("Data ke-" + i + " dilewati: " + e.getMessage());
            }
        }
        return hasil;
    }

    private Map<String, Integer> petakanKolom(List<String> header) {
        Map<String, Integer> indeks = new HashMap<>();
        for (int i = 0; i < header.size(); i++) {
            String nama = header.get(i).replace("\uFEFF", "").trim().toLowerCase().replace(' ', '_');
            indeks.putIfAbsent(nama, i);
        }
        for (String wajib : new String[] {"tanggal", "kategori", "jenis", "jumlah"}) {
            if (!indeks.containsKey(wajib)) {
                throw new ValidasiException("Kolom \"" + wajib + "\" tidak ditemukan pada baris pertama. "
                        + "Kolom yang dibutuhkan: " + String.join(", ", KOLOM) + ".");
            }
        }
        return indeks;
    }

    private BarisCsv ubah(List<String> sel, Map<String, Integer> indeks) {
        LocalDate tanggal = Tanggal.parse(ambil(sel, indeks, "tanggal"));
        String kategori = ambil(sel, indeks, "kategori").trim();
        if (kategori.isEmpty()) {
            throw new IllegalArgumentException("kolom kategori kosong.");
        }
        JenisKategori jenis = JenisKategori.dariTeks(ambil(sel, indeks, "jenis"));
        long jumlah = Rupiah.parse(ambil(sel, indeks, "jumlah"));
        String tugas = ambil(sel, indeks, "tugas_terkait").trim();
        String catatan = ambil(sel, indeks, "catatan");
        return new BarisCsv(tanggal, kategori, jenis, jumlah, tugas.isEmpty() ? null : tugas, catatan);
    }

    private String ambil(List<String> sel, Map<String, Integer> indeks, String kolom) {
        Integer posisi = indeks.get(kolom);
        if (posisi == null || posisi >= sel.size()) {
            return "";
        }
        return sel.get(posisi);
    }

    /** Pembaca CSV sederhana yang menangani kutip ganda, koma dalam kutip, dan baris baru dalam kutip. */
    static List<List<String>> parse(Reader masukan) throws IOException {
        StringBuilder isi = new StringBuilder();
        char[] buffer = new char[4096];
        int n;
        while ((n = masukan.read(buffer)) != -1) {
            isi.append(buffer, 0, n);
        }
        String teks = isi.toString();
        if (!teks.isEmpty() && teks.charAt(0) == BOM) {
            teks = teks.substring(1);
        }
        if (!teks.endsWith("\n")) {
            teks = teks + "\n";
        }

        List<List<String>> baris = new ArrayList<>();
        List<String> kolom = new ArrayList<>();
        StringBuilder sel = new StringBuilder();
        boolean dalamKutip = false;
        boolean adaIsi = false;
        for (int i = 0; i < teks.length(); i++) {
            char ch = teks.charAt(i);
            if (dalamKutip) {
                if (ch == '"') {
                    if (i + 1 < teks.length() && teks.charAt(i + 1) == '"') {
                        sel.append('"');
                        i++;
                    } else {
                        dalamKutip = false;
                    }
                } else {
                    sel.append(ch);
                }
            } else if (ch == '"') {
                dalamKutip = true;
                adaIsi = true;
            } else if (ch == ',') {
                kolom.add(sel.toString());
                sel.setLength(0);
                adaIsi = true;
            } else if (ch == '\n') {
                if (adaIsi || sel.length() > 0) {
                    kolom.add(sel.toString());
                    baris.add(kolom);
                }
                kolom = new ArrayList<>();
                sel.setLength(0);
                adaIsi = false;
            } else if (ch != '\r') {
                sel.append(ch);
                adaIsi = true;
            }
        }
        return baris;
    }
}
