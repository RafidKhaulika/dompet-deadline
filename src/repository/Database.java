package repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Mengatur koneksi SQLite dan membuat tabel saat aplikasi pertama dijalankan.
 *
 * Berkas database disimpan di folder pengguna (~/.dompet-deadline), bukan di
 * folder kode, sehingga data pribadi tidak ikut terunggah ke GitHub.
 * Setiap operasi membuka koneksi baru lalu menutupnya. Cara ini sederhana
 * dan aman dipakai dari beberapa SwingWorker.
 */
public class Database {

    /** Nama properti sistem untuk mengganti lokasi database (berguna saat uji coba). */
    public static final String PROPERTI_LOKASI = "dompet.db";

    private static final String SQL_KATEGORI =
            "CREATE TABLE IF NOT EXISTS kategori ("
            + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + " nama TEXT NOT NULL,"
            + " jenis TEXT NOT NULL CHECK (jenis IN ('PEMASUKAN','PENGELUARAN')),"
            + " UNIQUE (nama, jenis))";

    private static final String SQL_TUGAS =
            "CREATE TABLE IF NOT EXISTS tugas ("
            + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + " judul TEXT NOT NULL,"
            + " mata_kuliah TEXT NOT NULL,"
            + " tenggat TEXT NOT NULL,"
            + " prioritas TEXT NOT NULL CHECK (prioritas IN ('TINGGI','SEDANG','RENDAH')),"
            + " selesai INTEGER NOT NULL DEFAULT 0)";

    private static final String SQL_TRANSAKSI =
            "CREATE TABLE IF NOT EXISTS transaksi ("
            + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
            + " tanggal TEXT NOT NULL,"
            + " jumlah INTEGER NOT NULL CHECK (jumlah > 0),"
            + " kategori_id INTEGER NOT NULL REFERENCES kategori(id),"
            + " tugas_id INTEGER REFERENCES tugas(id) ON DELETE SET NULL,"
            + " catatan TEXT NOT NULL DEFAULT '')";

    private static final String[] KATEGORI_PEMASUKAN = {"Uang Saku", "Beasiswa", "Kerja Paruh Waktu"};
    private static final String[] KATEGORI_PENGELUARAN = {
        "Makan", "Transport", "Cetak dan Fotokopi", "Alat Tulis", "Kuota Internet", "Lainnya"
    };

    private static boolean driverSudahDimuat = false;

    private final Path berkas;
    private final String url;

    public Database(Path berkas) {
        this.berkas = berkas.toAbsolutePath();
        this.url = "jdbc:sqlite:" + this.berkas;
    }

    /**
     * Membuat Database dengan lokasi bawaan di folder pengguna.
     * Lokasi bisa diganti lewat properti sistem {@value #PROPERTI_LOKASI}.
     */
    public static Database bawaan() {
        String lokasi = System.getProperty(PROPERTI_LOKASI);
        if (lokasi != null && !lokasi.trim().isEmpty()) {
            return new Database(Paths.get(lokasi));
        }
        return new Database(Paths.get(System.getProperty("user.home"), ".dompet-deadline", "dompet.db"));
    }

    public Path getBerkas() {
        return berkas;
    }

    /**
     * Membuka koneksi baru ke database. Penutupan koneksi menjadi tanggung
     * jawab pemanggil (pakai try-with-resources).
     */
    public Connection buka() {
        muatDriver();
        try {
            Connection koneksi = DriverManager.getConnection(url);
            try (Statement s = koneksi.createStatement()) {
                s.execute("PRAGMA foreign_keys = ON");
                s.execute("PRAGMA busy_timeout = 5000");
            }
            return koneksi;
        } catch (SQLException e) {
            throw new DataException("Tidak bisa membuka database di " + berkas + ".", e);
        }
    }

    /**
     * Membuat folder dan tabel kalau belum ada, lalu mengisi kategori awal
     * pada pemakaian pertama.
     */
    public void siapkan() {
        try {
            Path folder = berkas.getParent();
            if (folder != null) {
                Files.createDirectories(folder);
            }
        } catch (IOException e) {
            throw new DataException("Tidak bisa membuat folder data di " + berkas.getParent() + ".", e);
        }

        try (Connection koneksi = buka(); Statement s = koneksi.createStatement()) {
            s.executeUpdate(SQL_KATEGORI);
            s.executeUpdate(SQL_TUGAS);
            s.executeUpdate(SQL_TRANSAKSI);
            s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_transaksi_tanggal ON transaksi(tanggal)");
            s.executeUpdate("CREATE INDEX IF NOT EXISTS idx_transaksi_tugas ON transaksi(tugas_id)");
            isiKategoriAwal(koneksi);
        } catch (SQLException e) {
            throw new DataException("Gagal menyiapkan tabel database.", e);
        }
    }

    private void isiKategoriAwal(Connection koneksi) throws SQLException {
        try (Statement s = koneksi.createStatement();
             ResultSet hasil = s.executeQuery("SELECT COUNT(*) FROM kategori")) {
            if (hasil.next() && hasil.getLong(1) > 0) {
                return;
            }
        }
        String sql = "INSERT INTO kategori (nama, jenis) VALUES (?, ?)";
        try (PreparedStatement ps = koneksi.prepareStatement(sql)) {
            for (String nama : KATEGORI_PEMASUKAN) {
                ps.setString(1, nama);
                ps.setString(2, "PEMASUKAN");
                ps.executeUpdate();
            }
            for (String nama : KATEGORI_PENGELUARAN) {
                ps.setString(1, nama);
                ps.setString(2, "PENGELUARAN");
                ps.executeUpdate();
            }
        }
    }

    /** Mengambil id baris yang baru saja ditambahkan pada koneksi yang sama. */
    static long idTerakhir(Connection koneksi) throws SQLException {
        try (Statement s = koneksi.createStatement();
             ResultSet hasil = s.executeQuery("SELECT last_insert_rowid()")) {
            hasil.next();
            return hasil.getLong(1);
        }
    }

    private static synchronized void muatDriver() {
        if (driverSudahDimuat) {
            return;
        }
        try {
            Class.forName("org.sqlite.JDBC");
            driverSudahDimuat = true;
        } catch (ClassNotFoundException e) {
            throw new DataException("Driver SQLite tidak ditemukan. Pastikan sqlite-jdbc ada di classpath "
                    + "(lihat bagian 'Cara Menjalankan' di README).", e);
        }
    }
}
