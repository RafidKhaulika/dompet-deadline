package view;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Jendela utama: membungkus {@link RuangKerja}, menyediakan menu,
 * ikon baki sistem, dan penutupan aplikasi.
 */
public class JendelaUtama extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String VERSI = "1.0.0";

    private final RuangKerja ruang;
    private final Notifikasi notifikasi;

    public JendelaUtama(Layanan layanan) {
        super("Dompet Deadline");
        notifikasi = new Notifikasi(this);
        ruang = new RuangKerja(layanan, notifikasi);

        setIconImage(IkonAplikasi.buat(64));
        setContentPane(ruang);
        setJMenuBar(buatMenu());
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                keluar();
            }
        });
        setSize(1200, 780);
        setMinimumSize(new Dimension(1000, 660));
        setLocationRelativeTo(null);
    }

    /** Menampilkan jendela, memasang ikon baki, lalu mulai memuat data dan memeriksa tenggat. */
    public void tampil() {
        setVisible(true);
        notifikasi.pasang();
        ruang.mulai();
    }

    private void keluar() {
        ruang.berhenti();
        notifikasi.lepas();
        dispose();
        System.exit(0);
    }

    private JMenuBar buatMenu() {
        int mask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        JMenuBar bar = new JMenuBar();

        JMenu berkas = new JMenu("Berkas");
        berkas.setMnemonic(KeyEvent.VK_B);
        berkas.add(item("Ekspor transaksi ke CSV...", KeyEvent.VK_E, mask, ruang::ekspor));
        berkas.addSeparator();
        berkas.add(item("Keluar", KeyEvent.VK_Q, mask, this::keluar));

        JMenu data = new JMenu("Data");
        data.setMnemonic(KeyEvent.VK_D);
        data.add(item("Catat transaksi...", KeyEvent.VK_N, mask, () -> ruang.bukaDialogTransaksi(null)));
        data.add(item("Tambah tugas...", KeyEvent.VK_T, mask, () -> ruang.bukaDialogTugas(null)));
        data.addSeparator();
        data.add(item("Kelola kategori...", 0, 0, ruang::bukaKelolaKategori));

        JMenu tampilan = new JMenu("Tampilan");
        tampilan.setMnemonic(KeyEvent.VK_T);
        tampilan.add(item("Ringkasan", KeyEvent.VK_1, mask, () -> ruang.tampilkanHalaman("dashboard")));
        tampilan.add(item("Transaksi", KeyEvent.VK_2, mask, () -> ruang.tampilkanHalaman("transaksi")));
        tampilan.add(item("Tugas", KeyEvent.VK_3, mask, () -> ruang.tampilkanHalaman("tugas")));
        tampilan.add(item("Grafik", KeyEvent.VK_4, mask, () -> ruang.tampilkanHalaman("grafik")));

        JMenu bantuan = new JMenu("Bantuan");
        bantuan.setMnemonic(KeyEvent.VK_N);
        bantuan.add(item("Isi data contoh...", 0, 0, ruang::isiDataContoh));
        bantuan.add(item("Tentang Dompet Deadline", 0, 0, this::tampilkanTentang));

        bar.add(berkas);
        bar.add(data);
        bar.add(tampilan);
        bar.add(bantuan);
        return bar;
    }

    private JMenuItem item(String teks, int tombol, int mask, Runnable aksi) {
        JMenuItem item = new JMenuItem(teks);
        if (tombol != 0) {
            item.setAccelerator(KeyStroke.getKeyStroke(tombol, mask));
        }
        item.addActionListener(e -> aksi.run());
        return item;
    }

    private void tampilkanTentang() {
        JOptionPane.showMessageDialog(this,
                "Dompet Deadline " + VERSI + "\n\n"
                        + "Aplikasi untuk mengatur uang dan tenggat tugas kuliah dalam satu tempat.\n"
                        + "Dibuat untuk Tugas Besar Praktikum Pemrograman Berorientasi Objek.",
                "Tentang Dompet Deadline", JOptionPane.INFORMATION_MESSAGE);
    }
}
