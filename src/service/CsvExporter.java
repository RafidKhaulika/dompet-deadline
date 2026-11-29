package service;

import model.Transaksi;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Mengubah daftar transaksi menjadi teks CSV dan menulisnya ke berkas.
 * Berkas memakai UTF-8 dengan BOM supaya terbaca benar di Excel.
 */
public final class CsvExporter {

    public static final String HEADER = "tanggal,kategori,jenis,jumlah,tugas terkait,catatan";
    private static final String BARIS_BARU = "\r\n";
    private static final String AWAL_BERBAHAYA = "=+-@";

    private CsvExporter() {
    }

    /** Membuat isi CSV lengkap dengan baris judul kolom. */
    public static String buat(List<Transaksi> daftar) {
        StringBuilder csv = new StringBuilder(HEADER).append(BARIS_BARU);
        for (Transaksi t : daftar) {
            csv.append(t.getTanggal()).append(',')
               .append(sel(t.getKategori().getNama())).append(',')
               .append(t.getJenis().getLabel()).append(',')
               .append(t.getJumlah()).append(',')
               .append(sel(t.getTugasJudul())).append(',')
               .append(sel(t.getCatatan()))
               .append(BARIS_BARU);
        }
        return csv.toString();
    }

    public static void tulis(Path berkas, List<Transaksi> daftar) throws IOException {
        String isi = "\uFEFF" + buat(daftar);
        Files.write(berkas, isi.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Menyiapkan satu sel teks. Sel yang berisi koma, tanda kutip, atau baris
     * baru dibungkus tanda kutip. Teks yang diawali = + - @ diberi awalan
     * apostrof agar tidak dibaca sebagai rumus oleh Excel.
     */
    static String sel(String teks) {
        if (teks == null || teks.isEmpty()) {
            return "";
        }
        String isi = teks;
        if (AWAL_BERBAHAYA.indexOf(isi.charAt(0)) >= 0) {
            isi = "'" + isi;
        }
        boolean perluKutip = isi.indexOf(',') >= 0 || isi.indexOf('"') >= 0
                || isi.indexOf('\n') >= 0 || isi.indexOf('\r') >= 0;
        if (perluKutip) {
            return "\"" + isi.replace("\"", "\"\"") + "\"";
        }
        return isi;
    }
}
