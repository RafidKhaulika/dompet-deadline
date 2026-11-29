package repository;

import model.Jenis;
import model.Kategori;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data untuk tabel kategori. Semua query kategori ada di kelas ini.
 */
public class KategoriRepository {

    private final Database database;

    public KategoriRepository(Database database) {
        this.database = database;
    }

    /** Mengambil semua kategori, diurutkan menurut jenis lalu nama. */
    public List<Kategori> semua() {
        String sql = "SELECT id, nama, jenis FROM kategori ORDER BY jenis, nama COLLATE NOCASE";
        List<Kategori> daftar = new ArrayList<>();
        try (Connection c = database.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Kategori(rs.getLong("id"), rs.getString("nama"),
                        Jenis.valueOf(rs.getString("jenis"))));
            }
        } catch (SQLException e) {
            throw new DataException("Gagal membaca daftar kategori.", e);
        }
        return daftar;
    }

    /** Menambah kategori baru dan mengembalikan id-nya. */
    public long tambah(String nama, Jenis jenis) {
        String sql = "INSERT INTO kategori (nama, jenis) VALUES (?, ?)";
        try (Connection c = database.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nama);
            ps.setString(2, jenis.name());
            ps.executeUpdate();
            return Database.idTerakhir(c);
        } catch (SQLException e) {
            throw new DataException("Gagal menyimpan kategori.", e);
        }
    }

    /** Menghitung berapa transaksi yang memakai kategori ini. */
    public int jumlahTransaksi(long kategoriId) {
        String sql = "SELECT COUNT(*) FROM transaksi WHERE kategori_id = ?";
        try (Connection c = database.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, kategoriId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new DataException("Gagal memeriksa pemakaian kategori.", e);
        }
    }

    public void hapus(long id) {
        String sql = "DELETE FROM kategori WHERE id = ?";
        try (Connection c = database.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Gagal menghapus kategori.", e);
        }
    }
}
