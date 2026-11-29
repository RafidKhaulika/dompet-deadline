package view;

import model.Jenis;
import model.Kategori;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

/**
 * Form untuk melihat, menambah, dan menghapus kategori.
 * Tampil di dalam dialog lewat {@link #tampilkan}.
 */
public class FormKategori extends FormDasar {

    private static final long serialVersionUID = 1L;

    private final Layanan layanan;
    private final ModelKategori model = new ModelKategori();
    private final JTable tabel = new JTable(model);
    private final KolomTeks kolomNama = new KolomTeks("Nama kategori baru", 18);
    private final JComboBox<Jenis> pilihJenis = new JComboBox<>(Jenis.values());
    private final JButton tombolTambah = Tombol.utama("Tambah");
    private final JButton tombolHapus = Tombol.bahaya("Hapus kategori");
    private final JLabel pesan = new JLabel(" ");
    private long idTerakhirDitambah = 0;

    public FormKategori(Layanan layanan, Jenis jenisAwal) {
        super("Tambah");
        this.layanan = layanan;

        Tema.gayaTabel(tabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setAutoCreateRowSorter(true);
        tabel.getSelectionModel().addListSelectionListener(e -> tombolHapus.setEnabled(tabel.getSelectedRow() >= 0));
        tombolHapus.setEnabled(false);

        Tema.gayaCombo(pilihJenis);
        if (jenisAwal != null) {
            pilihJenis.setSelectedItem(jenisAwal);
        }
        pesan.setFont(Tema.font(Font.PLAIN, 12.5f));
        pesan.setVerticalAlignment(SwingConstants.TOP);
        pesan.setPreferredSize(new Dimension(500, 38));

        tombolTambah.addActionListener(e -> tambah());
        tombolHapus.addActionListener(e -> hapus());
        susunIsi();
    }

    /** Menampilkan dialog kelola kategori dan mengembalikan id kategori yang terakhir ditambahkan (0 kalau tidak ada). */
    public static long tampilkan(Window pemilik, Layanan layanan, Jenis jenisAwal) {
        FormKategori form = new FormKategori(layanan, jenisAwal);
        JendelaDialog.buka(pemilik, "Kelola kategori", form);
        return form.idTerakhirDitambah;
    }

    /** Form ini punya tata letak sendiri (tabel dan baris tambah), jadi tidak memakai baris form bawaan. */
    private void susunIsi() {
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        gulir.getViewport().setBackground(Tema.PERMUKAAN);
        gulir.setPreferredSize(new Dimension(500, 230));

        JPanel formTambah = new JPanel(new GridBagLayout());
        formTambah.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 0, 8);
        c.weightx = 1;
        formTambah.add(kolomNama, c);
        c.weightx = 0;
        formTambah.add(pilihJenis, c);
        c.insets = new Insets(0, 0, 0, 0);
        formTambah.add(tombolTambah, c);

        JLabel judulTambah = new JLabel("TAMBAH KATEGORI");
        judulTambah.setFont(Tema.font(Font.BOLD, 11f));
        judulTambah.setForeground(Tema.TINTA_REDUP);

        JButton tombolSelesai = Tombol.sekunder("Selesai");
        tombolSelesai.addActionListener(e -> tutup());
        JPanel barisTutup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        barisTutup.setOpaque(false);
        barisTutup.add(tombolHapus);
        barisTutup.add(tombolSelesai);

        JPanel bawah = new JPanel();
        bawah.setOpaque(false);
        bawah.setLayout(new BoxLayout(bawah, BoxLayout.Y_AXIS));
        for (javax.swing.JComponent k : new javax.swing.JComponent[]{judulTambah, formTambah, pesan, barisTutup}) {
            k.setAlignmentX(0f);
        }
        bawah.add(judulTambah);
        bawah.add(Box.createVerticalStrut(6));
        bawah.add(formTambah);
        bawah.add(Box.createVerticalStrut(6));
        bawah.add(pesan);
        bawah.add(barisTutup);

        setLayout(new BorderLayout(0, 16));
        setBackground(Tema.KERTAS);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 18, 26));
        add(gulir, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
        muat();
    }

    @Override
    protected void simpan() {
        tambah();
    }

    /** Tombol yang ditekan Enter pada dialog ini adalah Tambah. */
    @Override
    JButton tombolUtama() {
        return tombolTambah;
    }

    private void muat() {
        Kerja.jalankan(() -> layanan.kategori().semua(), model::ganti, this::tampilkanGalat);
    }

    private void tambah() {
        String nama = kolomNama.getText();
        Jenis jenis = (Jenis) pilihJenis.getSelectedItem();
        tombolTambah.setEnabled(false);
        Kerja.jalankan(() -> layanan.kategori().tambah(nama, jenis),
                id -> {
                    tombolTambah.setEnabled(true);
                    idTerakhirDitambah = id;
                    kolomNama.setText("");
                    kolomNama.requestFocusInWindow();
                    tampilkanPesan("Kategori \"" + nama.trim() + "\" ditambahkan.", false);
                    muat();
                },
                e -> {
                    tombolTambah.setEnabled(true);
                    kolomNama.tandaiSalah();
                    kolomNama.requestFocusInWindow();
                    tampilkanGalat(e);
                });
    }

    private void hapus() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            return;
        }
        Kategori kategori = model.ambil(tabel.convertRowIndexToModel(baris));
        int pilihan = JOptionPane.showOptionDialog(SwingUtilities.getWindowAncestor(this),
                "Hapus kategori \"" + kategori.getNama() + "\"?\nKategori yang masih dipakai transaksi tidak bisa dihapus.",
                "Hapus kategori", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null,
                new Object[]{"Hapus", "Batal"}, "Batal");
        if (pilihan != 0) {
            return;
        }
        Kerja.jalankan(() -> {
            layanan.kategori().hapus(kategori);
            return Boolean.TRUE;
        }, ok -> {
            tampilkanPesan("Kategori \"" + kategori.getNama() + "\" dihapus.", false);
            muat();
        }, this::tampilkanGalat);
    }

    private void tampilkanGalat(Exception e) {
        tampilkanPesan(Kerja.pesanDari(e), true);
    }

    private void tampilkanPesan(String teks, boolean galat) {
        pesan.setForeground(galat ? Tema.BATA : Tema.HIJAU);
        pesan.setText("<html><div style='width:480px'>" + Teks.htmlAman(teks) + "</div></html>");
    }

    private static class ModelKategori extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private List<Kategori> data = new ArrayList<>();

        void ganti(List<Kategori> baru) {
            data = new ArrayList<>(baru);
            fireTableDataChanged();
        }

        Kategori ambil(int baris) {
            return data.get(baris);
        }

        @Override
        public int getRowCount() {
            return data.size();
        }

        @Override
        public int getColumnCount() {
            return 2;
        }

        @Override
        public String getColumnName(int kolom) {
            return kolom == 0 ? "Nama" : "Jenis";
        }

        @Override
        public Object getValueAt(int baris, int kolom) {
            Kategori k = data.get(baris);
            return kolom == 0 ? k.getNama() : k.getJenis().getLabel();
        }
    }
}
