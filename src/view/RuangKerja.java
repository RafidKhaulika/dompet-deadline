package view;

import model.Transaksi;
import model.Tugas;
import service.DataContoh;
import service.PenentuTugas;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Isi jendela utama: sidebar navigasi, halaman-halaman, dan bilah status.
 * Kelas ini juga memegang data terbaru dan timer yang memuat ulang data
 * sekaligus memeriksa tenggat. Dibuat sebagai panel agar tidak bergantung pada jendela.
 */
public class RuangKerja extends JPanel implements Konteks {

    private static final long serialVersionUID = 1L;
    private static final int INTERVAL_PERIKSA_MS = 60_000;
    private static final String[][] NAVIGASI = {
        {"dashboard", "Ringkasan", "Ctrl+1"},
        {"transaksi", "Transaksi", "Ctrl+2"},
        {"tugas", "Tugas", "Ctrl+3"},
        {"grafik", "Grafik", "Ctrl+4"},
    };

    private final Layanan layanan;
    private final Notifikasi notifikasi;
    private final CardLayout tataKartu = new CardLayout();
    private final JPanel isi = new JPanel(tataKartu);
    private final Map<String, Halaman> halaman = new LinkedHashMap<>();
    private final Map<String, ItemNavigasi> itemNavigasi = new LinkedHashMap<>();
    private final BilahStatus bilahStatus = new BilahStatus();
    private final Timer pengatur;
    private DataAplikasi dataTerakhir;

    public RuangKerja(Layanan layanan, Notifikasi notifikasi) {
        super(new BorderLayout());
        this.layanan = layanan;
        this.notifikasi = notifikasi;

        daftarkan("dashboard", new HalamanDashboard(this));
        daftarkan("transaksi", new HalamanTransaksi(this));
        daftarkan("tugas", new HalamanTugas(this));
        daftarkan("grafik", new HalamanGrafik());
        isi.setBackground(Tema.KERTAS);

        add(buatSidebar(), BorderLayout.WEST);
        add(isi, BorderLayout.CENTER);
        add(bilahStatus, BorderLayout.SOUTH);
        tampilkanHalaman("dashboard");

        pengatur = new Timer(INTERVAL_PERIKSA_MS, e -> muatUlang());
    }

    private void daftarkan(String nama, Halaman halamanBaru) {
        halaman.put(nama, halamanBaru);
        isi.add((JComponent) halamanBaru, nama);
    }

    /** Memuat data pertama kali lalu memulai pemeriksaan berkala. */
    public void mulai() {
        muatUlang();
        pengatur.start();
    }

    public void berhenti() {
        pengatur.stop();
    }

    // ---- Konteks ----

    @Override
    public Layanan layanan() {
        return layanan;
    }

    @Override
    public Window jendela() {
        return SwingUtilities.getWindowAncestor(this);
    }

    @Override
    public void muatUlang() {
        Kerja.jalankan(layanan::muat, this::terapkan,
                e -> beriTahu("Data gagal dimuat. " + Kerja.pesanDari(e)));
    }

    @Override
    public void beriTahu(String pesan) {
        bilahStatus.tampil(pesan);
    }

    @Override
    public void bukaDialogTransaksi(Transaksi lama) {
        if (dataTerakhir == null) {
            beriTahu("Data belum selesai dimuat, coba lagi sebentar.");
            return;
        }
        FormTransaksi.tampilkan(jendela(), layanan, dataTerakhir.getKategori(), dataTerakhir.getTugas(), lama, () -> {
            beriTahu(lama == null ? "Transaksi dicatat." : "Transaksi diperbarui.");
            muatUlang();
        });
    }

    @Override
    public void bukaDialogTugas(Tugas lama) {
        FormTugas.tampilkan(jendela(), layanan, lama, () -> {
            beriTahu(lama == null ? "Tugas ditambahkan." : "Tugas diperbarui.");
            muatUlang();
        });
    }

    @Override
    public void tampilkanHalaman(String nama) {
        tataKartu.show(isi, nama);
        ItemNavigasi item = itemNavigasi.get(nama);
        if (item != null) {
            item.setSelected(true);
        }
    }

    // ---- Aksi yang dipanggil dari menu ----

    public void bukaKelolaKategori() {
        FormKategori.tampilkan(jendela(), layanan, null);
        muatUlang();
    }

    public void ekspor() {
        EksporCsv.jalankan(this);
    }

    public void isiDataContoh() {
        int pilihan = JOptionPane.showOptionDialog(jendela(),
                "Data contoh berisi beberapa tugas dan transaksi untuk mencoba aplikasi.\n"
                        + "Data ini ditambahkan ke data yang sudah ada.",
                "Isi data contoh", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null,
                new Object[]{"Isi data contoh", "Batal"}, "Batal");
        if (pilihan != 0) {
            return;
        }
        Kerja.jalankan(() -> {
            new DataContoh(layanan.kategori(), layanan.tugas(), layanan.transaksi()).isi(LocalDateTime.now());
            return Boolean.TRUE;
        }, ok -> {
            beriTahu("Data contoh ditambahkan.");
            muatUlang();
        }, e -> JOptionPane.showMessageDialog(jendela(), Kerja.pesanDari(e),
                "Data contoh gagal ditambahkan", JOptionPane.ERROR_MESSAGE));
    }

    // ---- Penyegaran data dan pengingat ----

    private void terapkan(DataAplikasi data) {
        this.dataTerakhir = data;
        LocalDateTime sekarang = LocalDateTime.now();
        for (Halaman h : halaman.values()) {
            h.tampilkan(data, sekarang);
        }
        for (Tugas t : layanan.pengingat().periksa(data.getTugas(), sekarang)) {
            notifikasi.tampilkan("Tenggat tugas mendekat", t.getJudul() + " (" + t.getMataKuliah() + ") - "
                    + PenentuTugas.keteranganSisaWaktu(t, sekarang) + ", tenggat " + Teks.tenggat(t.getTenggat()));
        }
    }

    // ---- Sidebar ----

    private JComponent buatSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Tema.SIDEBAR);
        sidebar.setLayout(new javax.swing.BoxLayout(sidebar, javax.swing.BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(224, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(26, 0, 20, 0));

        JLabel merek = new JLabel("<html><span style='color:#F6F3EC'>Dompet</span><br>"
                + "<span style='color:#E3B55B'>Deadline</span></html>");
        merek.setFont(Tema.font(Font.BOLD, 21f));
        merek.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));
        merek.setAlignmentX(0f);
        JLabel semboyan = new JLabel("uang dan tenggat kuliah");
        semboyan.setFont(Tema.font(Font.PLAIN, 12f));
        semboyan.setForeground(new Color(0x8D999F));
        semboyan.setBorder(BorderFactory.createEmptyBorder(6, 24, 0, 24));
        semboyan.setAlignmentX(0f);
        sidebar.add(merek);
        sidebar.add(semboyan);
        sidebar.add(javax.swing.Box.createVerticalStrut(34));

        ButtonGroup kelompok = new ButtonGroup();
        for (String[] menu : NAVIGASI) {
            ItemNavigasi item = new ItemNavigasi(menu[1], menu[2]);
            item.setAlignmentX(0f);
            final String nama = menu[0];
            item.addActionListener(e -> tampilkanHalaman(nama));
            kelompok.add(item);
            itemNavigasi.put(nama, item);
            sidebar.add(item);
        }

        sidebar.add(javax.swing.Box.createVerticalGlue());
        JLabel catatan = new JLabel("<html><div style='width:170px'>Data tersimpan di komputer ini, di folder pengguna.</div></html>");
        catatan.setFont(Tema.font(Font.PLAIN, 11.5f));
        catatan.setForeground(new Color(0x7F8B91));
        catatan.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));
        catatan.setAlignmentX(0f);
        sidebar.add(catatan);
        return sidebar;
    }

    /** Item menu samping: teks di kiri, pintasan keyboard di kanan, garis kuning di sisi item aktif. */
    private static class ItemNavigasi extends JToggleButton {
        private static final long serialVersionUID = 1L;
        private final String pintasan;

        ItemNavigasi(String teks, String pintasan) {
            super(teks);
            this.pintasan = pintasan;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
            setOpaque(false);
            setHorizontalAlignment(LEFT);
            setPreferredSize(new Dimension(224, 44));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            boolean aktif = isSelected();

            if (aktif) {
                g2.setColor(Tema.SIDEBAR_AKTIF);
                g2.fillRect(0, 0, w, h);
                g2.setColor(new Color(0xE3B55B));
                g2.fillRect(0, 6, 4, h - 12);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(0x26333A));
                g2.fillRect(0, 0, w, h);
            }
            if (hasFocus() && !aktif) {
                g2.setColor(new Color(0xE3B55B));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRect(6, 3, w - 13, h - 7);
            }

            g2.setFont(Tema.font(aktif ? Font.BOLD : Font.PLAIN, 14f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(aktif ? Tema.KERTAS : new Color(0xB9C3C8));
            g2.drawString(getText(), 24, (h - fm.getHeight()) / 2 + fm.getAscent());

            g2.setFont(Tema.font(Font.PLAIN, 11f));
            fm = g2.getFontMetrics();
            g2.setColor(new Color(0x76838A));
            g2.drawString(pintasan, w - 20 - fm.stringWidth(pintasan), (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** Bilah di dasar jendela untuk umpan balik singkat, hilang sendiri setelah beberapa detik. */
    private static class BilahStatus extends JPanel {
        private static final long serialVersionUID = 1L;
        private static final int LAMA_TAMPIL_MS = 6000;
        private final JLabel label = new JLabel(" ");
        private final Timer penghapus;

        BilahStatus() {
            super(new BorderLayout());
            setBackground(Tema.KERTAS);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.GARIS),
                    BorderFactory.createEmptyBorder(7, 30, 7, 30)));
            label.setFont(Tema.font(Font.PLAIN, 12.5f));
            label.setForeground(Tema.HIJAU);
            add(label, BorderLayout.CENTER);
            penghapus = new Timer(LAMA_TAMPIL_MS, e -> label.setText(" "));
            penghapus.setRepeats(false);
        }

        void tampil(String pesan) {
            label.setText(pesan);
            penghapus.restart();
        }
    }
}
