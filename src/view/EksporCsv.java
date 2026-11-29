package view;

import model.Transaksi;
import service.CsvExporter;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Alur ekspor seluruh transaksi ke berkas CSV: pilih lokasi simpan,
 * konfirmasi kalau berkas sudah ada, lalu tulis di thread latar.
 */
public final class EksporCsv {

    private EksporCsv() {
    }

    public static void jalankan(Konteks konteks) {
        JFileChooser pemilih = new JFileChooser();
        pemilih.setDialogTitle("Ekspor transaksi ke CSV");
        pemilih.setFileFilter(new FileNameExtensionFilter("Berkas CSV (*.csv)", "csv"));
        pemilih.setSelectedFile(new File("transaksi-dompet-deadline-" + LocalDate.now() + ".csv"));
        pemilih.setApproveButtonText("Simpan");
        if (pemilih.showSaveDialog(konteks.jendela()) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File berkas = pemilih.getSelectedFile();
        if (!berkas.getName().toLowerCase().endsWith(".csv")) {
            berkas = new File(berkas.getParentFile(), berkas.getName() + ".csv");
        }
        if (berkas.exists()) {
            int pilihan = JOptionPane.showOptionDialog(konteks.jendela(),
                    "Berkas \"" + berkas.getName() + "\" sudah ada. Timpa dengan hasil ekspor yang baru?",
                    "Berkas sudah ada", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null,
                    new Object[]{"Timpa", "Batal"}, "Batal");
            if (pilihan != 0) {
                return;
            }
        }

        final File tujuan = berkas;
        Kerja.jalankan(() -> {
            List<Transaksi> daftar = konteks.layanan().transaksi().semua();
            CsvExporter.tulis(tujuan.toPath(), daftar);
            return daftar.size();
        }, jumlah -> {
            konteks.beriTahu(jumlah + " transaksi diekspor ke " + tujuan.getName() + ".");
            JOptionPane.showMessageDialog(konteks.jendela(),
                    jumlah + " transaksi berhasil diekspor ke:\n" + tujuan.getAbsolutePath(),
                    "Ekspor selesai", JOptionPane.INFORMATION_MESSAGE);
        }, e -> JOptionPane.showMessageDialog(konteks.jendela(),
                "Berkas tidak bisa ditulis. Pastikan folder tujuan boleh diisi dan berkasnya tidak sedang dibuka.\n"
                        + Kerja.pesanDari(e),
                "Ekspor gagal", JOptionPane.ERROR_MESSAGE));
    }
}
