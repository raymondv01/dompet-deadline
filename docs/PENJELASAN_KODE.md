# Penjelasan Kode (untuk persiapan penilaian)

Tugas mewajibkan kamu bisa menjelaskan setiap bagian kode saat ditanya asisten. Dokumen ini adalah peta singkat dan
daftar pertanyaan yang paling mungkin muncul. Bacalah sambil membuka berkas yang disebut, dan coba jalankan sendiri.

## 1. Peta arsitektur

```
view  ──►  service  ──►  repository  ──►  SQLite
(Swing)    (logika)      (SQL + JDBC)
   │          │               │
   └──────────┴───────────────┴──►  model (data murni)
```

Aturan: panah hanya boleh ke kanan. `view` tidak pernah menulis SQL, `service` tidak pernah mengimpor Swing atau `java.sql`.

| Paket | Tugasnya | Berkas kunci |
|---|---|---|
| `model` | Menyimpan data, tanpa logika | `Transaksi`, `Tugas`, `Kategori` |
| `repository` | Satu-satunya tempat SQL | `Database`, `JdbcTransaksiRepository` |
| `service` | Aturan aplikasi, validasi | `DompetService`, `KeuanganService`, `TugasService` |
| `util` | Pembantu murni | `Rupiah`, `Tanggal`, `SkalaGrafik` |
| `view` | Semua kelas Swing | `MainFrame`, `*Panel`, `*Dialog`, `BarChartPanel` |

## 2. Jejak satu aksi: "Simpan transaksi"

1. `TransaksiDialog.aksiSimpan()`: membaca isian, `Rupiah.parse` mengubah teks jadi `long`, lalu
   `DompetService.validasiTransaksi` memeriksa aturan. Jika salah, pesan tampil di dalam dialog dan fokus pindah ke isian itu.
2. `TransaksiPanel.simpan()`: memanggil `Async.jalankan(...)`, yang menjalankan `DompetService.simpanTransaksi` di thread latar (`SwingWorker`).
3. `JdbcTransaksiRepository.simpan()`: membuka koneksi, menyiapkan `PreparedStatement` `INSERT`, mengisi parameter dengan `setString/setLong`, lalu mengambil id baru.
4. Kembali di Event Dispatch Thread: bilah status menampilkan umpan balik dan `MainFrame.refreshSemua()` memuat ulang semua panel.

## 3. Pertanyaan yang mungkin ditanyakan, dan jawabannya

**Mengapa uang memakai `long`, bukan `double`?**
`double` menyimpan pecahan biner sehingga `0.1 + 0.2` tidak tepat 0.3. Rupiah tidak punya pecahan, jadi bilangan bulat
`long` selalu tepat. Di SQLite kolomnya `INTEGER`. Lihat `Transaksi.jumlah` dan `Rupiah`.

**Mengapa `PreparedStatement`?**
Input pengguna dikirim sebagai *parameter* (`?`), bukan disambung ke teks SQL, sehingga tidak bisa mengubah perintah SQL
(SQL injection). `Statement` biasa hanya dipakai pada query tanpa input pengguna (membuat tabel, `SELECT` semua data,
`last_insert_rowid()`).

**Mengapa `SwingWorker` / kelas `Async`?**
Semua kode Swing berjalan di satu thread (EDT). Jika query database dijalankan di sana, jendela membeku selama query berjalan.
`SwingWorker.doInBackground` menjalankan pekerjaan berat di thread lain, dan `done()` kembali ke EDT untuk memperbarui tampilan.

**Mengapa repository berupa `interface`?**
Agar `service` bergantung pada abstraksi, bukan pada SQLite. Akibatnya logika diuji dengan repository di memori
(`src/test/.../testing`), tanpa database dan tanpa GUI. Ini penerapan abstraksi dan polimorfisme (prinsip PBO).

**Bagaimana hubungan transaksi dan tugas bekerja?**
Kolom `transaksi.tugas_id` boleh `NULL` dan merupakan *foreign key* dengan `ON DELETE SET NULL`. `PRAGMA foreign_keys = ON`
harus dijalankan **tiap koneksi** (lihat `Database.buka()`), karena SQLite mematikannya secara bawaan.
`KeuanganService.biayaPerTugas` menjumlahkan pengeluaran per `tugas_id`, dan `DompetService.daftarTugas` mengisinya ke `Tugas.totalBiaya`.

**Mengapa total biaya hanya menghitung pengeluaran?**
Biaya sebuah tugas adalah uang yang keluar untuknya. Pemasukan yang kebetulan terhubung tidak mengurangi biaya.
Karena itu pada formulir, "Tugas terkait" hanya aktif untuk pengeluaran.

**Bagaimana tabel bisa diurutkan dengan benar?**
`getColumnClass` pada model tabel mengembalikan kelas asli kolom (`LocalDate`, `Long`, enum). `TableRowSorter` memakai
urutan alami kelas yang `Comparable`, jadi jumlah terurut sebagai angka dan tanggal sebagai tanggal, bukan sebagai teks.
Tampilan format rupiah dibuat oleh *renderer*, terpisah dari nilai yang diurutkan.

**Bagaimana pencarian dan filter bekerja?**
`RowFilter` pada `TableRowSorter` memutuskan baris mana yang tampil. Baris disaring tanpa mengubah data model,
sehingga indeks baris perlu dikonversi dengan `convertRowIndexToModel`.

**Bagaimana grafik batang digambar?**
`BarChartPanel.paintComponent` menghitung area plot dari ukuran panel saat itu (jadi ikut berubah saat jendela diperbesar),
menggambar garis bantu, batang, dan label dengan `Graphics2D`. `SkalaGrafik` memilih batas atas dan jarak garis yang "bulat"
(1, 2, 5 x 10^n). Agar angka tidak bertumpuk: label kategori dimiringkan bila tidak muat, dan angka di atas batang
beralih dari angka penuh ke bentuk singkat ke teks vertikal sesuai lebar tiap kolom.

**Bagaimana pengingat memastikan notifikasi tidak berulang?**
`PengingatService` menyimpan himpunan kunci `id|tenggat` untuk tugas yang sudah diingatkan; `pilihBaru` hanya mengembalikan
tugas yang kuncinya belum ada. Jika tenggat diubah, kuncinya berubah sehingga boleh diingatkan lagi.
`PengingatTugas` memakai `javax.swing.Timer` (tiap 60 detik) dan `SystemTray`; bila `SystemTray.isSupported()` bernilai
false, dipakai `JOptionPane` sebagai cadangan.

**Apa batas "mendesak"?**
`TugasService.mendesak`: belum selesai dan tenggat berada antara sekarang dan 24 jam ke depan. Tugas yang tenggatnya sudah
lewat berstatus *terlambat* (merah di tabel dan dashboard) dan tidak memicu notifikasi.

**Mengapa validasi ada di `DompetService`, bukan di dialog?**
Aturan hanya ditulis satu kali dan dipakai di mana saja (dialog, impor CSV). Dialog tetap memanggilnya agar bisa menampilkan
pesan di dalam formulir. Dialog sendiri hanya memeriksa hal yang khas tampilan, yaitu format teks jumlah dan tanggal.

**Mengapa spinner tanggal dibuat `setLenient(false)`?**
Secara bawaan `SimpleDateFormat` menerima "32-13-2026" lalu menggesernya ke tanggal lain tanpa memberi tahu. Dengan `lenient=false`
tanggal tidak valid ditolak dan pengguna mendapat pesan.

**Apa yang terjadi jika tugas dihapus padahal punya transaksi?**
Aplikasi meminta konfirmasi dan menyebut bahwa transaksi tidak ikut terhapus. Karena `ON DELETE SET NULL`, transaksinya
tetap ada dan hanya tidak lagi terhubung ke tugas.

**Bagaimana tema terang/gelap tersimpan?**
`Tema.terapkan(gelap, true)` mengganti FlatLaf dan menyimpan pilihan di `java.util.prefs.Preferences`. Saat start,
`Tema.terapkanTersimpan()` membacanya. Warna semantik (hijau, merah, jingga) dipanggil lewat `Tema.warna...()` pada saat
menggambar, sehingga ikut berganti.

## 4. Peta rubrik ke berkas

| Komponen rubrik | Lihat |
|---|---|
| Fitur wajib berjalan | `view/*Panel`, `view/*Dialog`, `service/DompetService` |
| Penyimpanan data dan arsitektur berlapis | `repository/*`, `service/*`, pemisahan paket |
| Dashboard, grafik, pengingat | `DashboardPanel`, `BarChartPanel`, `PengingatTugas`, `PengingatService` |
| UX dan tampilan | `FormDialog`, `Pesan`, `Tema`, label/mnemonik di dialog, pesan galat |
| Kualitas repositori | `README.md`, `.github/workflows`, riwayat commit, rilis JAR |
| Unit test dan kebersihan kode | `src/test/java` (52 test), tidak ada SQL di `view` |

## 5. Latihan sebelum penilaian

- Ubah `PengingatTugas.PERIODE_MS` menjadi 5 detik, buat tugas dengan tenggat 2 jam lagi, dan amati notifikasi.
  Ubah tenggatnya dan lihat notifikasi muncul lagi.
- Tambahkan satu kolom ke tabel transaksi (misalnya hari dalam seminggu) dan temukan semua tempat yang perlu diubah.
- Tulis satu unit test baru pada `KeuanganService` (misalnya sisa uang untuk bulan tanpa transaksi).
- Jelaskan, tanpa melihat kode, apa yang terjadi saat menekan **Simpan** pada formulir transaksi (bagian 2).
