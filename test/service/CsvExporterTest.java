package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static service.BantuTes.CETAK;
import static service.BantuTes.UANG_SAKU;

import java.time.LocalDate;
import java.util.Arrays;

import model.Transaksi;

import org.junit.jupiter.api.Test;

class CsvExporterTest {

    @Test
    void barisJudulDanDataDitulisBerurutan() {
        Transaksi t = new Transaksi(1, LocalDate.of(2026, 11, 3), 45000, CETAK, 7L, "Laporan PBO", "cetak");
        String csv = CsvExporter.buat(Arrays.asList(t));
        String[] baris = csv.split("\r\n");
        assertEquals("tanggal,kategori,jenis,jumlah,tugas terkait,catatan", baris[0]);
        assertEquals("2026-11-03,Cetak dan Fotokopi,Pengeluaran,45000,Laporan PBO,cetak", baris[1]);
    }

    @Test
    void tugasKosongMenghasilkanSelKosong() {
        Transaksi t = new Transaksi(1, LocalDate.of(2026, 11, 1), 1500000, UANG_SAKU, null, null, "");
        String csv = CsvExporter.buat(Arrays.asList(t));
        assertEquals("2026-11-01,Uang Saku,Pemasukan,1500000,,", csv.split("\r\n")[1]);
    }

    @Test
    void teksDenganKomaDanKutipDibungkusKutip() {
        assertEquals("\"beli kertas, tinta\"", CsvExporter.sel("beli kertas, tinta"));
        assertEquals("\"dia bilang \"\"oke\"\"\"", CsvExporter.sel("dia bilang \"oke\""));
        assertEquals("biasa", CsvExporter.sel("biasa"));
    }

    @Test
    void teksYangDiawaliTandaRumusDinetralkan() {
        assertEquals("'=SUM(A1)", CsvExporter.sel("=SUM(A1)"));
        assertEquals("'-5 kali", CsvExporter.sel("-5 kali"));
    }
}
