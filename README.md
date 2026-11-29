# Dompet Deadline

Aplikasi desktop untuk mengatur **uang** dan **tenggat tugas kuliah** dalam satu tempat, dibuat dengan Java Swing, JDBC, dan SQLite.

## Masalah yang diselesaikan

Mahasiswa sering kehabisan dua hal sekaligus di akhir bulan: uang dan waktu. Uang dicatat di satu tempat, tenggat tugas di tempat lain, dan tidak ada yang menghubungkan keduanya.

Dompet Deadline menghubungkan keduanya. Saat mencatat pengeluaran, kamu bisa memilih **tugas terkait**, misalnya biaya cetak laporan, sehingga terlihat berapa biaya sebenarnya dari setiap tugas.

## Tampilan

| Ringkasan | Transaksi |
|---|---|
| ![Ringkasan](docs/dashboard.png) | ![Transaksi](docs/transaksi.png) |

| Tugas | Grafik pengeluaran |
|---|---|
| ![Tugas](docs/tugas.png) | ![Grafik](docs/grafik.png) |



## Fitur

**Transaksi**
- Tambah, ubah, dan hapus pemasukan dan pengeluaran
- Setiap transaksi punya tanggal, jumlah, kategori, catatan, dan tugas terkait (boleh kosong)
- Kategori bisa ditambah sendiri, masing-masing berjenis pemasukan atau pengeluaran
- Tabel yang bisa diurutkan dengan klik judul kolom

**Tugas**
- Tambah, ubah, hapus, dan tandai selesai
- Judul, mata kuliah, tenggat (tanggal dan jam), serta prioritas tinggi, sedang, atau rendah
- Tabel menampilkan total biaya yang sudah dikeluarkan untuk tiap tugas
- Status otomatis: Aktif, Segera (tenggat dalam 24 jam), Terlambat, dan Selesai

**Ringkasan satu layar**
- Sisa uang bulan berjalan (pemasukan dikurangi pengeluaran)
- Jatah aman per hari sampai akhir bulan
- Tiga tenggat terdekat yang belum selesai
- Total biaya dari tugas yang masih aktif

**Grafik batang**
- Pengeluaran per kategori pada bulan yang dipilih
- Digambar sendiri lewat `paintComponent`, tanpa pustaka grafik
- Batang mendatar agar nama kategori panjang tetap terbaca dan angka tidak bertumpuk
- Arahkan kursor ke batang untuk melihat jumlah dan persentasenya

**Pengingat tenggat**
- Timer memeriksa tugas setiap menit
- Tugas yang belum selesai dan tenggatnya dalam 24 jam memicu notifikasi lewat `SystemTray`
- Kalau `SystemTray` tidak didukung, pengingat tampil sebagai dialog
- Notifikasi untuk tugas yang sama hanya muncul sekali

**Ekspor CSV**
- Mengekspor seluruh transaksi lewat dialog pilih lokasi simpan
- Kolom: tanggal, kategori, jenis, jumlah, tugas terkait, catatan
- UTF-8 dengan BOM agar terbaca benar di Excel, dan sel yang diawali `=`, `+`, `-`, atau `@` dinetralkan dari injeksi rumus

**Penyimpanan data**
- Semua data tersimpan di SQLite dan tetap ada setelah aplikasi ditutup
- Berkas database ada di folder pengguna (`~/.dompet-deadline/dompet.db`), bukan di folder kode

**Bonus yang dikerjakan**
- Pencarian dan filter pada tabel transaksi (kata kunci dan jenis) serta tabel tugas (kata kunci dan status)

## Cara menjalankan

### Opsi 1: pakai JAR dari Releases

1. Pasang **JDK atau JRE 11 atau lebih baru**.
2. Unduh `DompetDeadline.jar` dari halaman **Releases** repositori ini.
3. Jalankan:
   ```bash
   java -jar DompetDeadline.jar
   ```

Untuk mencoba tanpa mengetik data, buka menu **Bantuan > Isi data contoh**.

### Opsi 2: dari kode sumber

Prasyarat: **JDK 11 atau lebih baru**. Proyek ini tidak memakai Maven atau Gradle, cukup skrip `build.bat` (Windows) atau `build.sh` (Linux dan macOS).

1. Unduh driver SQLite ke folder `lib` (perintahnya ada di [lib/README.md](lib/README.md)).
2. Bangun dan jalankan:
   ```bat
   build.bat bangun
   java -jar dist\DompetDeadline.jar
   ```
   Atau langsung jalankan tanpa membuat JAR:
   ```bat
   build.bat jalan
   ```

Di Linux atau macOS, ganti `build.bat` dengan `./build.sh`.

## Menjalankan unit test

Unit test memakai JUnit 5. Unduh `junit-platform-console-standalone` ke folder `lib` (lihat [lib/README.md](lib/README.md)), lalu:

```bat
build.bat test
```

Ada **37 tes** pada kelas logika di paket `service`: perhitungan sisa uang dan jatah harian, pengelompokan pengeluaran per kategori, biaya per tugas, penentuan tugas mendesak, pengingat yang tidak berulang, pemformatan dan pembacaan rupiah, validasi tanggal dan jam, ekspor CSV, serta aturan penyimpanan transaksi (memakai repository palsu di memori).

## Struktur proyek

```text
dompet-deadline/
├── src/
│   ├── Main.java                  Titik masuk aplikasi
│   ├── model/                     Kelas data: Transaksi, Tugas, Kategori, Jenis, Prioritas
│   ├── repository/                Akses data dan koneksi SQLite (satu-satunya tempat SQL)
│   ├── service/                   Logika: perhitungan, validasi, pengingat, ekspor CSV
│   └── view/                      Seluruh kelas Swing
├── test/service/                  Unit test JUnit 5
├── lib/                           Pustaka yang diunduh sendiri (tidak diunggah)
├── docs/                          Tangkapan layar dan GIF demo
├── build.bat / build.sh           Skrip build tanpa Maven atau Gradle
├── LICENSE
└── README.md
```

## Arsitektur

Kode disusun berlapis. Lapisan atas boleh memakai lapisan di bawahnya, tidak sebaliknya.

```text
view         tampilan Swing, tidak ada SQL dan tidak ada aturan bisnis
  │
service      aturan dan perhitungan (murni, mudah diuji)
  │
repository   satu-satunya tempat SQL, memakai PreparedStatement
  │
model        kelas data biasa
```

Beberapa keputusan desain:

- **Uang disimpan sebagai `long` (rupiah utuh)**, tidak pernah `double`, sehingga tidak ada galat pembulatan.
- **Akses database lewat `SwingWorker`** (`view/Kerja.java`), jadi jendela tidak membeku. Hasilnya diserahkan kembali di thread tampilan.
- **Semua query yang membawa input pengguna memakai `PreparedStatement`.** `Statement` biasa hanya dipakai untuk membuat tabel dan pengaturan koneksi, yang tidak membawa input pengguna.
- **Tidak ada `setLayout(null)`.** Tata letak memakai `BorderLayout`, `GridBagLayout`, `BoxLayout`, dan `FlowLayout`, sehingga tampilan tetap rapi saat jendela diperbesar.
- **Dialog berupa panel (form) yang dibungkus tipis oleh dialog.** Dengan begitu form tidak bergantung pada jendela.
- **Menghapus tugas tidak menghapus transaksinya.** Transaksi hanya dilepas dari tugas (`ON DELETE SET NULL`), dan pengguna diberi tahu berapa transaksi yang terpengaruh sebelum menghapus.
- **Pengingat mengingat tugas mana yang sudah diingatkan.** Begitu tugas tidak mendesak lagi (misalnya selesai), ia dilupakan, sehingga bisa diingatkan lagi kalau dibuka kembali.

## Skema database

```sql
kategori  (id, nama, jenis)                              -- jenis: PEMASUKAN atau PENGELUARAN
tugas     (id, judul, mata_kuliah, tenggat, prioritas, selesai)
transaksi (id, tanggal, jumlah, kategori_id, tugas_id, catatan)
```

`transaksi.tugas_id` boleh kosong dan merujuk ke `tugas.id`. Hubungan inilah yang membuat biaya per tugas bisa dihitung.

## Pintasan keyboard

| Pintasan | Aksi |
|---|---|
| Ctrl + 1, 2, 3, 4 | Pindah ke Ringkasan, Transaksi, Tugas, Grafik |
| Ctrl + N | Catat transaksi |
| Ctrl + T | Tambah tugas |
| Ctrl + E | Ekspor CSV |
| Enter pada form | Simpan |
| Esc pada form | Batal |
| Delete pada tabel | Hapus baris terpilih |

## Batasan

- Impor CSV belum ada.
- Pengingat hanya berjalan selama aplikasi terbuka. Menutup jendela menghentikan aplikasi.
- Tampilan memakai satu tema terang.

## Pustaka pihak ketiga

- [sqlite-jdbc](https://github.com/xerial/sqlite-jdbc) (Apache License 2.0), driver JDBC untuk SQLite
- [JUnit 5](https://junit.org/junit5/) (Eclipse Public License 2.0), hanya untuk unit test

## Lisensi

[MIT](LICENSE)
