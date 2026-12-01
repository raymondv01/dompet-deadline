# Panduan GitHub: dari folder ini sampai siap dikumpulkan

Dokumen ini untuk kamu pribadi (boleh dihapus sebelum dikumpulkan). Isinya langkah membuat repositori, rencana commit
yang rapi, cara merilis JAR, dan daftar periksa akhir.

## 1. Sebelum mulai (5 menit)

1. Buka `LICENSE`, ganti `NAMA LENGKAP KAMU` dengan namamu.
2. Buka `README.md`, ganti `USERNAME` (3 tempat: lencana CI, perintah `git clone`) dengan username GitHub-mu.
3. Pasang JDK 11+ dan Maven, lalu pastikan ini berhasil di komputermu:

```bash
mvn package
java -jar target/dompet-deadline-1.0.0.jar
```

Jika ada galat build, jangan dikumpulkan dulu. Perbaiki dan pastikan `mvn package` hijau.

## 2. Buat repositori di GitHub

- Klik **New repository**, nama: `dompet-deadline`, visibilitas **Public**.
- **Jangan** centang "Add a README", ".gitignore", atau "license". Ketiganya sudah ada di folder ini.

## 3. Hubungkan dan commit bertahap

```bash
cd dompet-deadline
git init -b main
git remote add origin https://github.com/USERNAME/dompet-deadline.git
```

Syarat tugas: **minimal 10 commit yang tersebar selama pengerjaan** dengan pesan bermakna.
Di bawah ini rencana 18 commit, urut dari fondasi ke tampilan. Setiap commit berdiri sendiri (kode tetap bisa dikompilasi).

> **Lakukan bertahap selama beberapa hari**, misalnya 2 sampai 3 commit per sesi sambil membaca dan menjalankan kode
> bagian itu. Jangan commit semuanya sekaligus dan jangan memalsukan tanggal commit (`--date`): asisten bisa melihat
> sebaran waktu di riwayat commit, dan kamu wajib bisa menjelaskan tiap bagian.

| # | Pesan commit | Perintah `git add` |
|---|---|---|
| 1 | `chore: inisialisasi proyek Maven, .gitignore, dan lisensi` | `git add pom.xml .gitignore LICENSE` |
| 2 | `feat(model): tambah kelas data Transaksi, Tugas, dan Kategori` | `git add src/main/java/dompetdeadline/model` |
| 3 | `feat(util): format rupiah, tanggal Indonesia, dan skala grafik beserta test` | `git add src/main/java/dompetdeadline/util src/test/java/dompetdeadline/util` |
| 4 | `feat(repository): koneksi SQLite, skema database, dan antarmuka repository` | `git add src/main/java/dompetdeadline/repository/Database.java src/main/java/dompetdeadline/repository/DataException.java src/main/java/dompetdeadline/repository/KategoriRepository.java src/main/java/dompetdeadline/repository/TugasRepository.java src/main/java/dompetdeadline/repository/TransaksiRepository.java` |
| 5 | `feat(repository): implementasi JDBC dengan PreparedStatement dan uji integrasi` | `git add src/main/java/dompetdeadline/repository/Jdbc*.java src/test/java/dompetdeadline/repository` |
| 6 | `feat(service): hitung sisa uang, pengeluaran per kategori, dan biaya per tugas` | `git add src/main/java/dompetdeadline/service/KeuanganService.java src/main/java/dompetdeadline/service/ValidasiException.java src/test/java/dompetdeadline/service/KeuanganServiceTest.java src/test/java/dompetdeadline/testing/DataUji.java` |
| 7 | `feat(service): penentuan tugas mendesak dan pengingat tanpa duplikat` | `git add src/main/java/dompetdeadline/service/TugasService.java src/main/java/dompetdeadline/service/PengingatService.java src/test/java/dompetdeadline/service/TugasServiceTest.java src/test/java/dompetdeadline/service/PengingatServiceTest.java` |
| 8 | `feat(service): ekspor dan impor CSV` | `git add src/main/java/dompetdeadline/service/CsvService.java src/main/java/dompetdeadline/service/BarisCsv.java src/main/java/dompetdeadline/service/HasilImpor.java src/test/java/dompetdeadline/service/CsvServiceTest.java` |
| 9 | `feat(service): DompetService dengan validasi input` | `git add src/main/java/dompetdeadline/service src/test/java/dompetdeadline/service src/test/java/dompetdeadline/testing` |
| 10 | `feat(view): infrastruktur tampilan (async, pesan, tema, ikon, kerangka dialog)` | `git add src/main/java/dompetdeadline/view/KonteksAplikasi.java src/main/java/dompetdeadline/view/Async.java src/main/java/dompetdeadline/view/Pesan.java src/main/java/dompetdeadline/view/Tema.java src/main/java/dompetdeadline/view/AppIcon.java src/main/java/dompetdeadline/view/TabelUi.java src/main/java/dompetdeadline/view/Kartu.java src/main/java/dompetdeadline/view/FormDialog.java` |
| 11 | `feat(view): tab Transaksi dengan formulir, validasi, pencarian, dan filter` | `git add src/main/java/dompetdeadline/view/TransaksiTableModel.java src/main/java/dompetdeadline/view/TransaksiDialog.java src/main/java/dompetdeadline/view/TransaksiPanel.java` |
| 12 | `feat(view): tab Tugas dengan total biaya per tugas` | `git add src/main/java/dompetdeadline/view/TugasTableModel.java src/main/java/dompetdeadline/view/TugasDialog.java src/main/java/dompetdeadline/view/TugasPanel.java` |
| 13 | `feat(view): dashboard satu layar` | `git add src/main/java/dompetdeadline/view/DashboardPanel.java` |
| 14 | `feat(view): grafik batang buatan sendiri dengan paintComponent` | `git add src/main/java/dompetdeadline/view/BarChartPanel.java src/main/java/dompetdeadline/view/GrafikPanel.java` |
| 15 | `feat(view): pengingat tenggat dengan Timer dan SystemTray` | `git add src/main/java/dompetdeadline/view/PengingatTugas.java` |
| 16 | `feat: jendela utama, menu, ekspor/impor CSV, dan titik masuk aplikasi` | `git add src/main/java/dompetdeadline/view/MainFrame.java src/main/java/dompetdeadline/Main.java` |
| 17 | `ci: GitHub Actions untuk build, test, dan rilis JAR otomatis` | `git add .github` |
| 18 | `docs: README, contoh CSV, dan tangkapan layar` | `git add README.md docs` |

Pola tiap commit:

```bash
git add <berkas dari tabel>
git commit -m "<pesan dari tabel>"
```

Setelah beberapa commit pertama, dorong ke GitHub (dan ulangi tiap sesi):

```bash
git push -u origin main
```

Periksa riwayat kapan saja dengan `git log --oneline`. Perintah `git status` di akhir harus bersih (tidak ada berkas tersisa).

## 4. Tangkapan layar dan GIF demo

Jalankan aplikasinya, masukkan data contoh (boleh pakai `docs/contoh-impor.csv` lewat menu Berkas, Impor), lalu simpan:

| Berkas | Isi |
|---|---|
| `docs/screenshots/dashboard.png` | Tab Dashboard |
| `docs/screenshots/transaksi.png` | Tab Transaksi |
| `docs/screenshots/tugas.png` | Tab Tugas (kolom Total Biaya terlihat) |
| `docs/screenshots/grafik.png` | Tab Grafik |
| `docs/demo.gif` | Alur singkat 20 sampai 40 detik |

Alat perekam GIF: **ScreenToGif** (Windows), **Kap** (macOS), **Peek** (Linux). Alur demo yang disarankan:
tambah tugas, tambah pengeluaran yang terhubung ke tugas itu, lihat total biaya di tab Tugas, lihat Dashboard dan Grafik,
lalu ganti ke tema gelap. Tangkapan layar sebaiknya diambil dari aplikasi yang berjalan di komputermu sendiri
(tampilan FlatLaf asli), jangan dari sumber lain. Jaga ukuran GIF di bawah sekitar 10 MB.

Jika `README.md` masih menampilkan gambar rusak, berarti berkas di atas belum ada atau namanya berbeda.

## 5. Rilis JAR

**Cara otomatis (disarankan)**: `.github/workflows/release.yml` membangun JAR dan mengunggahnya ke Releases saat ada tag versi.

```bash
git tag v1.0.0
git push origin v1.0.0
```

Tunggu 1 sampai 2 menit, lalu buka tab **Actions** (harus hijau) dan tab **Releases** (JAR muncul di bagian Assets).

**Cara manual**: jalankan `mvn package`, buka **Releases, Draft a new release**, buat tag `v1.0.0`, lalu seret
`target/dompet-deadline-1.0.0.jar` ke bagian "Attach binaries".

Setelah rilis jadi, unduh JAR dari halaman Releases ke folder lain dan pastikan `java -jar dompet-deadline-1.0.0.jar`
benar-benar berjalan. Itulah yang akan dicoba asisten.

## 6. Daftar periksa akhir

- [ ] Repositori **publik** dengan nama yang jelas (`dompet-deadline`).
- [ ] README: deskripsi masalah, tangkapan layar/GIF (gambar tampil, tidak rusak), daftar fitur, cara menjalankan, struktur proyek.
- [ ] Minimal **10 commit** dengan pesan bermakna, tersebar di beberapa hari.
- [ ] Minimal **3 unit test JUnit** pada kelas logika (di proyek ini ada 52 test). `mvn test` hijau.
- [ ] **JAR bisa dijalankan** tersedia di halaman Releases.
- [ ] Berkas `LICENSE` (nama sudah diganti) dan `.gitignore` ada. Pastikan tidak ada `*.db` di repositori: `git ls-files | grep -i "\.db"` harus kosong.
- [ ] Tab Actions hijau (CI berhasil).

## 7. Bahan yang dikumpulkan

1. Tautan repositori GitHub.
2. Tautan halaman Releases yang berisi JAR (`https://github.com/USERNAME/dompet-deadline/releases`).
3. Satu paragraf tentang fitur bonus. Contoh (sesuaikan dengan yang benar-benar kamu coba dan pahami):

> Fitur bonus yang saya kerjakan: (1) impor CSV dengan format yang sama dengan hasil ekspor, termasuk pembuatan kategori
> baru otomatis dan laporan baris yang dilewati; (2) tema terang dan gelap memakai FlatLaf dengan pilihan tersimpan lewat
> `java.util.prefs.Preferences`; (3) pencarian dan filter pada tabel transaksi dan tugas memakai `RowFilter`;
> (4) build dengan Maven (JAR dibuat lewat maven-shade-plugin) serta GitHub Actions untuk CI dan rilis otomatis.
> Fitur anggaran bulanan tidak saya kerjakan.

Jika kamu mencoba `jpackage` sesuai README, tambahkan sebagai poin ke-5. Jika belum, jangan dicantumkan.

## 8. Catatan penting

- Tugas ini menyebut asisten lab membagikan kode awal koneksi database dan contoh satu repository. Proyek ini memakai
  kode sendiri (`Database.java` dan `Jdbc*Repository.java`). Jika asistenmu mewajibkan memakai kode awalnya,
  sesuaikan isi paket `repository` dengannya; lapisan `service` dan `view` tidak perlu diubah karena hanya
  bergantung pada antarmuka repository.
- Baca [`PENJELASAN_KODE.md`](PENJELASAN_KODE.md) sebelum penilaian. Saat penilaian kamu wajib bisa menjelaskan setiap bagian kode.
