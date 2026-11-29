package dompetdeadline.service;

import dompetdeadline.model.JenisKategori;
import dompetdeadline.model.Kategori;
import dompetdeadline.model.Transaksi;
import dompetdeadline.model.Tugas;
import dompetdeadline.repository.DataException;
import dompetdeadline.repository.KategoriRepository;
import dompetdeadline.repository.TransaksiRepository;
import dompetdeadline.repository.TugasRepository;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.charset.CharacterCodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Pintu masuk lapisan logika untuk kelas tampilan. Memvalidasi input, memanggil repository, dan
 * memakai kelas logika murni (KeuanganService, TugasService, CsvService). Kelas view tidak pernah
 * berhubungan langsung dengan SQL.
 */
public class DompetService {
    private static final int PANJANG_MAKS_JUDUL = 120;
    private static final int PANJANG_MAKS_CATATAN = 200;
    private static final int PANJANG_MAKS_KATEGORI = 40;
    private static final int TAHUN_MIN = 2000;
    private static final int TAHUN_MAKS = 2100;

    private final KategoriRepository kategoriRepo;
    private final TugasRepository tugasRepo;
    private final TransaksiRepository transaksiRepo;
    private final KeuanganService keuangan = new KeuanganService();
    private final TugasService tugasService = new TugasService();
    private final CsvService csv = new CsvService();

    public DompetService(KategoriRepository kategoriRepo, TugasRepository tugasRepo,
                         TransaksiRepository transaksiRepo) {
        this.kategoriRepo = kategoriRepo;
        this.tugasRepo = tugasRepo;
        this.transaksiRepo = transaksiRepo;
    }

    // -------------------------------------------------------------- kategori

    public List<Kategori> daftarKategori() {
        return kategoriRepo.semua();
    }

    public Kategori tambahKategori(String nama, JenisKategori jenis) {
        String bersih = nama == null ? "" : nama.trim().replaceAll("\\s+", " ");
        if (bersih.isEmpty()) {
            throw new ValidasiException("Nama kategori wajib diisi. Contoh: Kos atau Langganan.");
        }
        if (bersih.length() > PANJANG_MAKS_KATEGORI) {
            throw new ValidasiException("Nama kategori terlalu panjang. Maksimal " + PANJANG_MAKS_KATEGORI + " huruf.");
        }
        if (jenis == null) {
            throw new ValidasiException("Pilih jenis kategori: Pemasukan atau Pengeluaran.");
        }
        if (cariKategori(kategoriRepo.semua(), bersih, jenis) != null) {
            throw new ValidasiException("Kategori \"" + bersih + "\" sudah ada pada jenis " + jenis.getLabel()
                    + ". Pilih kategori tersebut dari daftar.");
        }
        return kategoriRepo.tambah(bersih, jenis);
    }

    private Kategori cariKategori(List<Kategori> daftar, String nama, JenisKategori jenis) {
        for (Kategori k : daftar) {
            if (k.getJenis() == jenis && k.getNama().equalsIgnoreCase(nama)) {
                return k;
            }
        }
        return null;
    }

    // ------------------------------------------------------------- transaksi

    public List<Transaksi> daftarTransaksi() {
        return transaksiRepo.semua();
    }

    /** Memeriksa isian transaksi tanpa menyentuh database. Melempar ValidasiException bila tidak valid. */
    public void validasiTransaksi(Transaksi t) {
        if (t.getTanggal() == null) {
            throw new ValidasiException("Tanggal wajib diisi.", "tanggal");
        }
        if (t.getTanggal().getYear() < TAHUN_MIN || t.getTanggal().getYear() > TAHUN_MAKS) {
            throw new ValidasiException("Tahun pada tanggal harus antara " + TAHUN_MIN + " dan " + TAHUN_MAKS
                    + ". Periksa kembali tahun yang Anda tulis.", "tanggal");
        }
        if (t.getKategori() == null) {
            throw new ValidasiException(
                    "Pilih kategori terlebih dahulu. Jika belum ada, tekan tombol Kategori Baru.", "kategori");
        }
        if (t.getJumlah() <= 0) {
            throw new ValidasiException("Jumlah harus lebih besar dari 0.", "jumlah");
        }
        String catatan = t.getCatatan() == null ? "" : t.getCatatan().trim();
        if (catatan.length() > PANJANG_MAKS_CATATAN) {
            throw new ValidasiException(
                    "Catatan terlalu panjang. Maksimal " + PANJANG_MAKS_CATATAN + " huruf.", "catatan");
        }
    }

    public Transaksi simpanTransaksi(Transaksi t) {
        validasiTransaksi(t);
        t.setCatatan(t.getCatatan().trim());
        return transaksiRepo.simpan(t);
    }

    public void hapusTransaksi(long id) {
        transaksiRepo.hapus(id);
    }

    // ----------------------------------------------------------------- tugas

    /** Semua tugas, masing-masing dengan total biaya (pengeluaran terkait) sudah terisi. */
    public List<Tugas> daftarTugas() {
        List<Tugas> tugas = tugasRepo.semua();
        Map<Long, Long> biaya = keuangan.biayaPerTugas(transaksiRepo.semua());
        for (Tugas t : tugas) {
            t.setTotalBiaya(biaya.getOrDefault(t.getId(), 0L));
        }
        return tugas;
    }

    /** Memeriksa isian tugas tanpa menyentuh database. Melempar ValidasiException bila tidak valid. */
    public void validasiTugas(Tugas t) {
        String judul = t.getJudul() == null ? "" : t.getJudul().trim();
        String mataKuliah = t.getMataKuliah() == null ? "" : t.getMataKuliah().trim();
        if (judul.isEmpty()) {
            throw new ValidasiException("Judul tugas wajib diisi. Contoh: Laporan Praktikum Modul 3.", "judul");
        }
        if (judul.length() > PANJANG_MAKS_JUDUL) {
            throw new ValidasiException(
                    "Judul tugas terlalu panjang. Maksimal " + PANJANG_MAKS_JUDUL + " huruf.", "judul");
        }
        if (mataKuliah.isEmpty()) {
            throw new ValidasiException(
                    "Mata kuliah wajib diisi. Contoh: Pemrograman Berorientasi Objek.", "mataKuliah");
        }
        if (mataKuliah.length() > PANJANG_MAKS_JUDUL) {
            throw new ValidasiException(
                    "Nama mata kuliah terlalu panjang. Maksimal " + PANJANG_MAKS_JUDUL + " huruf.", "mataKuliah");
        }
        if (t.getTenggat() == null) {
            throw new ValidasiException("Tenggat wajib diisi.", "tenggat");
        }
        if (t.getTenggat().getYear() < TAHUN_MIN || t.getTenggat().getYear() > TAHUN_MAKS) {
            throw new ValidasiException("Tahun pada tenggat harus antara " + TAHUN_MIN + " dan " + TAHUN_MAKS
                    + ". Periksa kembali tahun yang Anda tulis.", "tenggat");
        }
        if (t.getPrioritas() == null) {
            throw new ValidasiException("Pilih prioritas: Tinggi, Sedang, atau Rendah.", "prioritas");
        }
    }

    public Tugas simpanTugas(Tugas t) {
        validasiTugas(t);
        t.setJudul(t.getJudul().trim());
        t.setMataKuliah(t.getMataKuliah().trim());
        return tugasRepo.simpan(t);
    }

    public void tandaiSelesai(long id, boolean selesai) {
        tugasRepo.setSelesai(id, selesai);
    }

    public void hapusTugas(long id) {
        tugasRepo.hapus(id);
    }

    public PilihanForm pilihanForm() {
        return new PilihanForm(kategoriRepo.semua(), daftarTugas());
    }

    // ------------------------------------------------- dashboard dan grafik

    public RingkasanDashboard ringkasan(YearMonth bulan) {
        List<Transaksi> transaksi = transaksiRepo.semua();
        List<Tugas> tugas = tugasRepo.semua();
        Map<Long, Long> biaya = keuangan.biayaPerTugas(transaksi);
        return new RingkasanDashboard(
                bulan,
                keuangan.totalPemasukan(transaksi, bulan),
                keuangan.totalPengeluaran(transaksi, bulan),
                tugasService.tenggatTerdekat(tugas, 3),
                keuangan.totalBiayaTugasAktif(tugas, biaya));
    }

    public Map<String, Long> pengeluaranPerKategori(YearMonth bulan) {
        return keuangan.pengeluaranPerKategori(transaksiRepo.semua(), bulan);
    }

    // -------------------------------------------------------------------- CSV

    /** Menulis seluruh transaksi (terlama lebih dulu) ke berkas CSV. Mengembalikan jumlah baris data. */
    public int eksporCsv(Path berkas) {
        List<Transaksi> daftar = new ArrayList<>(transaksiRepo.semua());
        daftar.sort(Comparator.comparing(Transaksi::getTanggal).thenComparingLong(Transaksi::getId));
        try (Writer penulis = Files.newBufferedWriter(berkas, StandardCharsets.UTF_8)) {
            csv.ekspor(daftar, penulis);
        } catch (IOException e) {
            throw new DataException("Berkas tidak dapat ditulis: " + e.getMessage()
                    + ". Pilih lokasi lain yang dapat ditulis.", e);
        }
        return daftar.size();
    }

    /** Membaca transaksi dari CSV. Kategori yang belum ada dibuat otomatis. */
    public HasilImpor imporCsv(Path berkas) {
        CsvService.HasilBaca hasil;
        try (Reader pembaca = Files.newBufferedReader(berkas, StandardCharsets.UTF_8)) {
            hasil = csv.baca(pembaca);
        } catch (CharacterCodingException e) {
            throw new ValidasiException("Berkas bukan teks UTF-8. Di Excel, simpan ulang dengan pilihan "
                    + "\"CSV UTF-8 (Comma delimited)\".");
        } catch (IOException e) {
            throw new DataException("Berkas tidak dapat dibaca: " + e.getMessage(), e);
        }

        List<Kategori> kategori = new ArrayList<>(kategoriRepo.semua());
        List<Tugas> tugas = tugasRepo.semua();
        List<Transaksi> baru = new ArrayList<>();
        int tugasTidakDitemukan = 0;
        for (BarisCsv baris : hasil.getBaris()) {
            Kategori k = cariKategori(kategori, baris.getNamaKategori(), baris.getJenis());
            if (k == null) {
                k = kategoriRepo.tambah(baris.getNamaKategori(), baris.getJenis());
                kategori.add(k);
            }
            Transaksi t = new Transaksi();
            t.setTanggal(baris.getTanggal());
            t.setJumlah(baris.getJumlah());
            t.setKategori(k);
            t.setCatatan(baris.getCatatan());
            if (baris.getJudulTugas() != null) {
                Tugas cocok = cariTugas(tugas, baris.getJudulTugas());
                if (cocok == null) {
                    tugasTidakDitemukan++;
                } else {
                    t.setTugasId(cocok.getId());
                }
            }
            baru.add(t);
        }
        if (!baru.isEmpty()) {
            transaksiRepo.simpanBanyak(baru);
        }
        return new HasilImpor(baru.size(), hasil.getGalat(), tugasTidakDitemukan);
    }

    private Tugas cariTugas(List<Tugas> daftar, String judul) {
        for (Tugas t : daftar) {
            if (t.getJudul().equalsIgnoreCase(judul.trim())) {
                return t;
            }
        }
        return null;
    }
}
