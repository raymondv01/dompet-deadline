# Dompet Deadline

![CI](https://github.com/raymondv01/dompet-deadline/actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-11%2B-orange)
![Lisensi](https://img.shields.io/badge/lisensi-MIT-blue)

Aplikasi desktop (Java Swing + SQLite) yang mengatur **keuangan** dan **tenggat tugas kuliah** dalam satu tempat.

## Masalah yang diselesaikan

Mahasiswa sering kehabisan dua hal sekaligus di akhir bulan: uang dan waktu. Biasanya catatan uang ada di satu
aplikasi, daftar tugas di aplikasi lain, dan tidak pernah terlihat **berapa biaya sebenarnya sebuah tugas**
(cetak laporan, jilid, paket data untuk riset, ongkos ke kampus).

Dompet Deadline menghubungkan keduanya. Saat mencatat pengeluaran, kamu bisa memilih tugas terkait, sehingga
tabel tugas langsung menampilkan total biaya tiap tugas, dan dashboard menunjukkan sisa uang bulan ini,
tiga tenggat terdekat, serta total biaya tugas yang masih aktif.

## Tangkapan layar

| Dashboard | Transaksi |
|---|---|
| ![Dashboard](docs/screenshots/dashboard.png) | ![Transaksi](docs/screenshots/transaksi.png) |

| Tugas dengan total biaya | Grafik pengeluaran per kategori |
|---|---|
| ![Tugas](docs/screenshots/tugas.png) | ![Grafik](docs/screenshots/grafik.png) |

![Demo](docs/demo.gif)

## Fitur

**Wajib**

- **Transaksi**: tambah, ubah, hapus pemasukan dan pengeluaran. Setiap transaksi punya tanggal, jumlah, kategori,
  catatan, dan tugas terkait (opsional). Kategori dapat ditambah sendiri. Tabel dapat diurutkan dengan klik judul kolom.
- **Tugas**: tambah, ubah, hapus, dan tandai selesai. Setiap tugas punya judul, mata kuliah, tenggat (tanggal dan jam),
  dan prioritas. Tabel menampilkan **total biaya** yang sudah dikeluarkan untuk tiap tugas dan status
  (Berjalan, Mendesak, Terlambat, Selesai).
- **Dashboard satu layar**: sisa uang bulan berjalan, tiga tenggat terdekat yang belum selesai, dan total biaya tugas aktif.
- **Grafik batang** pengeluaran per kategori pada bulan yang dipilih. Digambar sendiri lewat `paintComponent`
  tanpa pustaka grafik. Label sumbu dimiringkan bila sempit dan angka beralih ke bentuk singkat (`1,25 jt`) sehingga
  tidak pernah bertumpuk. Arahkan kursor ke batang untuk melihat jumlah lengkap dan persentasenya.
- **Pengingat tenggat**: `javax.swing.Timer` memeriksa tiap menit. Tugas belum selesai dengan tenggat dalam 24 jam memicu
  notifikasi `SystemTray`, atau dialog bila `SystemTray` tidak didukung. Tugas yang sama tidak diingatkan berulang.
- **Ekspor CSV** seluruh transaksi lewat dialog pilih lokasi simpan.
- **Penyimpanan permanen** di SQLite lewat JDBC, di folder pengguna (bukan folder kode).

**Bonus**

- Impor CSV (format sama dengan hasil ekspor; kategori baru dibuat otomatis).
- Tema terang dan gelap dengan FlatLaf; pilihan tersimpan.
- Pencarian dan filter pada tabel transaksi dan tugas.
- Build dengan Maven, ditambah GitHub Actions untuk CI dan rilis JAR otomatis.

## Cara menjalankan

Kebutuhan: **JDK/JRE 11 atau lebih baru**.

**Cara 1: dari halaman Releases (paling mudah)**

1. Unduh `dompet-deadline-1.0.0.jar` dari halaman [Releases](../../releases).
2. Jalankan:

```bash
java -jar dompet-deadline-1.0.0.jar
```

**Cara 2: dari kode sumber**

```bash
git clone https://github.com/raymondv01/dompet-deadline.git
cd dompet-deadline
mvn package                                   # kompilasi, jalankan test, buat JAR
java -jar target/dompet-deadline-1.0.0.jar
```

**Menjalankan unit test saja**

```bash
mvn test
```

### Lokasi data

Database disimpan di folder pengguna, sehingga data tetap ada setelah aplikasi ditutup dan tidak ikut ter-commit:

| Sistem | Lokasi |
|---|---|
| Windows | `C:\Users\<nama>\.dompetdeadline\dompet.db` |
| macOS / Linux | `~/.dompetdeadline/dompet.db` |

Lokasi juga bisa dilihat lewat menu **Bantuan, Lokasi Database**. Untuk mencoba dengan database lain
(misalnya saat demo): `java -Ddompetdeadline.db=/tmp/demo.db -jar dompet-deadline-1.0.0.jar`.

## Cara memakai

1. Buka tab **Tugas**, klik **Tambah Tugas**, isi judul, mata kuliah, tenggat, dan prioritas.
2. Buka tab **Transaksi**, klik **Tambah Transaksi**. Untuk pengeluaran, pilih **Tugas terkait** bila uang itu untuk sebuah tugas.
3. Lihat total biaya tiap tugas di tab **Tugas**, ringkasan di **Dashboard**, dan sebaran pengeluaran di **Grafik**.

**Pintasan keyboard**

| Pintasan | Fungsi |
|---|---|
| `Ctrl+T` / `Ctrl+Shift+T` | Tambah transaksi / tambah tugas |
| `Ctrl+E` / `Ctrl+I` | Ekspor / impor CSV |
| `Ctrl+1` sampai `Ctrl+4` | Pindah tab |
| `F5` | Muat ulang data |
| `Enter` / `Delete` pada tabel | Ubah / hapus baris terpilih |
| `Enter` / `Esc` pada formulir | Simpan / batal |

## Format CSV

Berkas UTF-8 dengan pemisah koma dan baris pertama sebagai nama kolom:

```csv
tanggal,kategori,jenis,jumlah,tugas_terkait,catatan
2026-11-04,Cetak & Fotokopi,Pengeluaran,45000,Laporan Praktikum Modul 3,"Cetak laporan, 60 halaman"
```

- `tanggal`: `yyyy-MM-dd` (impor juga menerima `dd/MM/yyyy` dan `dd-MM-yyyy`).
- `jenis`: `Pemasukan` atau `Pengeluaran`.
- `jumlah`: bilangan bulat dalam rupiah (`25000` atau `25.000`).
- `tugas_terkait`: judul tugas yang sudah ada (boleh kosong).
- Contoh berkas untuk dicoba: [`docs/contoh-impor.csv`](docs/contoh-impor.csv).

Membuka CSV di Excel berbahasa Indonesia: pakai **Data, From Text/CSV** dan pilih pemisah koma (Excel lokal Indonesia
secara bawaan memakai titik koma).

## Struktur proyek

```
src/main/java/dompetdeadline/
├── Main.java                  Titik masuk aplikasi
├── model/                     Kelas data: Transaksi, Tugas, Kategori, JenisKategori, Prioritas
├── repository/                Akses data. SATU-SATUNYA tempat SQL berada
│   ├── Database.java          Koneksi SQLite, pembuatan skema, kategori awal
│   ├── *Repository.java       Antarmuka (Kategori, Tugas, Transaksi)
│   └── Jdbc*Repository.java   Implementasi JDBC dengan PreparedStatement
├── service/                   Logika aplikasi, tanpa Swing dan tanpa SQL
│   ├── KeuanganService        Sisa uang, pengeluaran per kategori, biaya per tugas
│   ├── TugasService           Tugas mendesak/terlambat, tenggat terdekat
│   ├── PengingatService       Mencegah notifikasi berulang
│   ├── CsvService             Baca dan tulis CSV
│   └── DompetService          Validasi + koordinasi, satu-satunya pintu masuk dari view
├── util/                      Rupiah, Tanggal, SkalaGrafik
└── view/                      Seluruh kelas Swing
    ├── MainFrame              Jendela utama, menu, bilah status
    ├── DashboardPanel, TransaksiPanel, TugasPanel, GrafikPanel
    ├── BarChartPanel          Grafik batang buatan sendiri (paintComponent)
    ├── TransaksiDialog, TugasDialog (dasar: FormDialog)
    └── PengingatTugas         Timer + SystemTray

src/test/java/dompetdeadline/  Unit test JUnit 5 (logika, CSV, dan repository SQLite)
```

Alur satu aksi, misalnya menyimpan transaksi:
`TransaksiDialog` memvalidasi isian, lalu `TransaksiPanel` memanggil `DompetService.simpanTransaksi` lewat `SwingWorker`
(jendela tidak membeku), lalu `JdbcTransaksiRepository` menjalankan `INSERT` dengan `PreparedStatement`.

### Keputusan teknis

- **Uang disimpan sebagai `long` rupiah** (kolom `INTEGER`), tidak pernah `double`, sehingga tidak ada galat pembulatan.
- **SQL hanya ada di paket `repository`**, dan semua query memakai `PreparedStatement`.
- **Berlapis**: `view` hanya bicara dengan `DompetService`; `service` hanya bicara dengan antarmuka repository.
  Karena itu logika bisa diuji tanpa database dan tanpa GUI.
- **Tidak ada `setLayout(null)`**: semua tata letak memakai layout manager (`BorderLayout`, `GridBagLayout`, `FlowLayout`, `BoxLayout`).
- **Hubungan transaksi ke tugas**: `transaksi.tugas_id` boleh kosong dengan `ON DELETE SET NULL`. Menghapus tugas
  tidak menghapus catatan pengeluarannya; transaksi hanya terlepas dari tugas.
- **Total biaya tugas** hanya menghitung *pengeluaran*, sehingga pemasukan tidak mengacaukan biaya.
- **Kunci pengingat memuat tenggat**: jika tenggat tugas diubah, tugas itu boleh diingatkan lagi.

### Skema database

```
kategori  (id, nama, jenis)
tugas     (id, judul, mata_kuliah, tenggat, prioritas, selesai)
transaksi (id, tanggal, jumlah, kategori_id, tugas_id NULL, catatan)
```

## Prinsip UX yang diterapkan

- Setiap isian punya label jelas (dengan huruf pintas `Alt`) dan tombol memakai kata kerja: Simpan, Hapus, Tambah, Batal.
- Umpan balik di bilah status setelah aksi penting; konfirmasi sebelum menghapus (tombol aman, Batal, adalah bawaan).
- Validasi menampilkan pesan yang menjelaskan cara memperbaiki, langsung di dalam formulir, dan fokus pindah ke isian yang salah.
- Urutan Tab mengikuti letak isian; `Enter` menekan tombol utama dan `Esc` membatalkan.
- Tata letak mengikuti ukuran jendela; warna teks diatur agar kontras cukup di tema terang maupun gelap.

## Membuat paket aplikasi dengan jpackage (opsional)

```bash
mvn package
mkdir -p dist-input && cp target/dompet-deadline-1.0.0.jar dist-input/
jpackage --type app-image --name DompetDeadline \
         --input dist-input --main-jar dompet-deadline-1.0.0.jar \
         --main-class dompetdeadline.Main --dest dist
```

Hasilnya ada di folder `dist/`. Untuk pemasang `.exe`/`.msi` di Windows, `jpackage` membutuhkan WiX Toolset.

## Lisensi

[MIT](LICENSE)
