package repository;

import model.Prioritas;
import model.Tugas;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Akses data untuk tabel tugas. Tenggat disimpan sebagai teks ISO
 * (contoh 2026-11-06T23:59) agar urut sesuai waktu.
 */
public class TugasRepository {

    private final Database database;

    public TugasRepository(Database database) {
        this.database = database;
    }

    /** Mengambil semua tugas, yang belum selesai lebih dulu lalu menurut tenggat. */
    public List<Tugas> semua() {
        String sql = "SELECT id, judul, mata_kuliah, tenggat, prioritas, selesai "
                + "FROM tugas ORDER BY selesai, tenggat";
        List<Tugas> daftar = new ArrayList<>();
        try (Connection c = database.buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                daftar.add(new Tugas(
                        rs.getLong("id"),
                        rs.getString("judul"),
                        rs.getString("mata_kuliah"),
                        LocalDateTime.parse(rs.getString("tenggat")),
                        Prioritas.valueOf(rs.getString("prioritas")),
                        rs.getInt("selesai") == 1));
            }
        } catch (SQLException | DateTimeParseException e) {
            throw new DataException("Gagal membaca daftar tugas.", e);
        }
        return daftar;
    }

    /** Menambah tugas baru dan mengembalikan id-nya. */
    public long tambah(Tugas tugas) {
        String sql = "INSERT INTO tugas (judul, mata_kuliah, tenggat, prioritas, selesai) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = database.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, tugas);
            ps.executeUpdate();
            return Database.idTerakhir(c);
        } catch (SQLException e) {
            throw new DataException("Gagal menyimpan tugas.", e);
        }
    }

    public void ubah(Tugas tugas) {
        String sql = "UPDATE tugas SET judul = ?, mata_kuliah = ?, tenggat = ?, prioritas = ?, selesai = ? WHERE id = ?";
        try (Connection c = database.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            isiParameter(ps, tugas);
            ps.setLong(6, tugas.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Gagal mengubah tugas.", e);
        }
    }

    public void ubahSelesai(long id, boolean selesai) {
        String sql = "UPDATE tugas SET selesai = ? WHERE id = ?";
        try (Connection c = database.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, selesai ? 1 : 0);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Gagal mengubah status tugas.", e);
        }
    }

    /**
     * Menghapus tugas. Transaksi yang terkait tidak ikut terhapus, hanya
     * dilepas dari tugas ini (ON DELETE SET NULL pada skema).
     */
    public void hapus(long id) {
        String sql = "DELETE FROM tugas WHERE id = ?";
        try (Connection c = database.buka(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataException("Gagal menghapus tugas.", e);
        }
    }

    private void isiParameter(PreparedStatement ps, Tugas tugas) throws SQLException {
        ps.setString(1, tugas.getJudul());
        ps.setString(2, tugas.getMataKuliah());
        ps.setString(3, tugas.getTenggat().truncatedTo(ChronoUnit.MINUTES).toString());
        ps.setString(4, tugas.getPrioritas().name());
        ps.setInt(5, tugas.isSelesai() ? 1 : 0);
    }
}
