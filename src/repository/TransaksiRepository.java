package repository;

import model.Jenis;
import model.Kategori;
import model.Transaksi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data untuk tabel transaksi. Jumlah disimpan sebagai INTEGER (rupiah)
 * dan tanggal sebagai teks ISO (yyyy-MM-dd).
 */
public class TransaksiRepository {

    private final Database database;

    public TransaksiRepository(Database database) {
        this.database = database;
    }

    /** Mengambil semua transaksi lengkap dengan kategori dan judul tugas, yang terbaru di atas. */
    public List<Transaksi> semua() {
        String sql = "SELECT t.id, t.tanggal, t.jumlah, t.catatan, "
                + "k.id AS kid, k.nama AS knama, k.jenis AS kjenis, "
                + "g.id AS gid, g.judul AS gjudul "
                + "FROM transaksi t "
                + "JOIN kategori k ON k.id = t.kategori_id "
                + "LEFT JOIN tugas g ON g.id = t.tugas_id "
                + "ORDER BY t.tanggal DESC, t.id DESC";
        List<Transaksi> daftar = new ArrayList<>();
        try (Connection c = database.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Kategori kategori = new Kategori(rs.getLong("kid"), rs.getString("knama"),
                        Jenis.valueOf(rs.getString("kjenis")));
                long tugasIdMentah = rs.getLong("gid");
                Long tugasId = rs.wasNull() ? null : Long.valueOf(tugasIdMentah);
                daftar.add(new Transaksi(
                        rs.getLong("id"),
                        LocalDate.parse(rs.getString("tanggal")),
                        rs.getLong("jumlah"),
                        kategori,
                        tugasId,
                        rs.getString("gjudul"),
                        rs.getString("catatan")));
            }
        } catch (SQLException | DateTimeParseException e) {
            throw new DataException("Gagal membaca daftar transaksi.", e);
        }
        return daftar;
    }

    /** Menambah transaksi baru dan mengembalikan id-nya. */
    public long tambah(Transaksi transaksi) {
        String sql = "INSERT INTO transaksi (tanggal, jumlah, kategori_id, tugas_id, catatan) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = database.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, transaksi);
            ps.executeUpdate();
            return Database.idTerakhir(c);
        } catch (SQLException e) {
            throw new DataException("Gagal menyimpan transaksi.", e);
        }
    }

    public void ubah(Transaksi transaksi) {
        String sql = "UPDATE transaksi SET tanggal = ?, jumlah = ?, kategori_id = ?, tugas_id = ?, catatan = ? WHERE id = ?";
        try (Connection c = database.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, transaksi);
            ps.setLong(6, transaksi.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Gagal mengubah transaksi.", e);
        }
    }

    public void hapus(long id) {
        String sql = "DELETE FROM transaksi WHERE id = ?";
        try (Connection c = database.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Gagal menghapus transaksi.", e);
        }
    }

    private void isiParameter(PreparedStatement ps, Transaksi t) throws SQLException {
        ps.setString(1, t.getTanggal().toString());
        ps.setLong(2, t.getJumlah());
        ps.setLong(3, t.getKategori().getId());
        if (t.getTugasId() == null) {
            ps.setNull(4, Types.INTEGER);
        } else {
            ps.setLong(4, t.getTugasId());
        }
        ps.setString(5, t.getCatatan());
    }
}
