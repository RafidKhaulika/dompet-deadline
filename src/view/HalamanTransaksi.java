package view;

import model.Jenis;
import model.Transaksi;
import service.Rupiah;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.SortOrder;
import javax.swing.RowSorter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Halaman daftar transaksi: tabel yang bisa diurutkan dan dicari, dengan
 * tombol untuk menambah, mengubah, dan menghapus.
 */
public class HalamanTransaksi extends JPanel implements Halaman {

    private static final long serialVersionUID = 1L;
    private static final String[] PILIHAN_JENIS = {"Semua jenis", "Pemasukan", "Pengeluaran"};

    private final Konteks konteks;
    private final ModelTransaksi model = new ModelTransaksi();
    private final JTable tabel = new JTable(model);
    private final TableRowSorter<ModelTransaksi> pengurut = new TableRowSorter<>(model);
    private final KolomTeks kolomCari = new KolomTeks("Cari kategori, catatan, atau tugas", 24);
    private final JComboBox<String> pilihJenis = new JComboBox<>(PILIHAN_JENIS);
    private final JButton tombolTambah = Tombol.utama("Tambah transaksi");
    private final JButton tombolUbah = Tombol.sekunder("Ubah");
    private final JButton tombolHapus = Tombol.bahaya("Hapus");
    private final JLabel ringkasan = new JLabel(" ");

    public HalamanTransaksi(Konteks konteks) {
        super(new BorderLayout(0, 14));
        this.konteks = konteks;
        setBackground(Tema.KERTAS);
        setBorder(BorderFactory.createEmptyBorder(26, 30, 22, 30));

        siapkanTabel();
        add(buatKepala(), BorderLayout.NORTH);
        add(buatIsiTabel(), BorderLayout.CENTER);

        ringkasan.setFont(Tema.font(Font.PLAIN, 12.5f));
        ringkasan.setForeground(Tema.TINTA_REDUP);
        add(ringkasan, BorderLayout.SOUTH);

        tombolTambah.addActionListener(e -> konteks.bukaDialogTransaksi(null));
        tombolUbah.addActionListener(e -> ubahTerpilih());
        tombolHapus.addActionListener(e -> hapusTerpilih());
        tombolUbah.setEnabled(false);
        tombolHapus.setEnabled(false);
    }

    private JComponent buatKepala() {
        JLabel judul = new JLabel("Transaksi");
        judul.setFont(Tema.font(Font.BOLD, 24f));
        judul.setForeground(Tema.TINTA);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(tombolHapus);
        tombol.add(tombolUbah);
        tombol.add(tombolTambah);

        JPanel baris = new JPanel(new BorderLayout());
        baris.setOpaque(false);
        baris.add(judul, BorderLayout.WEST);
        baris.add(tombol, BorderLayout.EAST);

        Tema.gayaCombo(pilihJenis);
        kolomCari.setPreferredSize(new java.awt.Dimension(300, 38));
        JPanel alat = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        alat.setOpaque(false);
        alat.add(kolomCari);
        alat.add(pilihJenis);
        alat.setAlignmentX(0f);
        baris.setAlignmentX(0f);

        JPanel kepala = new JPanel();
        kepala.setOpaque(false);
        kepala.setLayout(new BoxLayout(kepala, BoxLayout.Y_AXIS));
        kepala.add(baris);
        kepala.add(Box.createVerticalStrut(14));
        kepala.add(alat);

        kolomCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                terapkanFilter();
            }
        });
        pilihJenis.addActionListener(e -> terapkanFilter());
        return kepala;
    }

    private JComponent buatIsiTabel() {
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        gulir.getViewport().setBackground(Tema.PERMUKAAN);
        Kartu kartu = new Kartu(new BorderLayout());
        kartu.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
        kartu.add(gulir, BorderLayout.CENTER);
        return kartu;
    }

    private void siapkanTabel() {
        Tema.gayaTabel(tabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setRowSorter(pengurut);
        pengurut.setSortKeys(Collections.singletonList(new RowSorter.SortKey(0, SortOrder.DESCENDING)));

        tabel.getColumnModel().getColumn(0).setCellRenderer(new RendererTanggal());
        tabel.getColumnModel().getColumn(2).setCellRenderer(new RendererJenis());
        tabel.getColumnModel().getColumn(3).setCellRenderer(new RendererJumlah());
        tabel.getColumnModel().getColumn(4).setCellRenderer(new RendererTugas());
        int[] lebar = {112, 150, 108, 130, 190, 210};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

        tabel.getSelectionModel().addListSelectionListener(e -> {
            boolean ada = tabel.getSelectedRow() >= 0;
            tombolUbah.setEnabled(ada);
            tombolHapus.setEnabled(ada);
        });
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabel.rowAtPoint(e.getPoint()) >= 0) {
                    ubahTerpilih();
                }
            }
        });
        tabel.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "hapus");
        tabel.getActionMap().put("hapus", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                hapusTerpilih();
            }
        });
        tabel.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "ubah");
        tabel.getActionMap().put("ubah", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                ubahTerpilih();
            }
        });
    }

    @Override
    public void tampilkan(DataAplikasi data, LocalDateTime sekarang) {
        long idTerpilih = idTerpilih();
        model.ganti(data.getTransaksi());
        pulihkanPilihan(idTerpilih);
        perbaruiRingkasan();
    }

    private Transaksi terpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : model.ambil(tabel.convertRowIndexToModel(baris));
    }

    private long idTerpilih() {
        Transaksi t = terpilih();
        return t == null ? -1 : t.getId();
    }

    private void pulihkanPilihan(long id) {
        if (id < 0) {
            return;
        }
        for (int i = 0; i < tabel.getRowCount(); i++) {
            if (model.ambil(tabel.convertRowIndexToModel(i)).getId() == id) {
                tabel.setRowSelectionInterval(i, i);
                return;
            }
        }
    }

    private void terapkanFilter() {
        final String kata = kolomCari.getText().trim().toLowerCase(Locale.ROOT);
        final int jenis = pilihJenis.getSelectedIndex();
        pengurut.setRowFilter(new RowFilter<ModelTransaksi, Integer>() {
            @Override
            public boolean include(Entry<? extends ModelTransaksi, ? extends Integer> entri) {
                Transaksi t = entri.getModel().ambil(entri.getIdentifier());
                if (jenis == 1 && t.isPengeluaran()) {
                    return false;
                }
                if (jenis == 2 && !t.isPengeluaran()) {
                    return false;
                }
                return kata.isEmpty() || teksCari(t).contains(kata);
            }
        });
        perbaruiRingkasan();
    }

    private static String teksCari(Transaksi t) {
        String tugas = t.getTugasJudul() == null ? "" : t.getTugasJudul();
        return (t.getKategori().getNama() + " " + t.getCatatan() + " " + tugas + " " + Teks.tanggal(t.getTanggal()))
                .toLowerCase(Locale.ROOT);
    }

    private void perbaruiRingkasan() {
        int total = model.getRowCount();
        int tampil = tabel.getRowCount();
        if (total == 0) {
            ringkasan.setText("Belum ada transaksi. Klik \"Tambah transaksi\" untuk mulai mencatat.");
            return;
        }
        long masuk = 0;
        long keluar = 0;
        for (int i = 0; i < tampil; i++) {
            Transaksi t = model.ambil(tabel.convertRowIndexToModel(i));
            if (t.isPengeluaran()) {
                keluar += t.getJumlah();
            } else {
                masuk += t.getJumlah();
            }
        }
        ringkasan.setText("Menampilkan " + tampil + " dari " + total + " transaksi   |   Pemasukan "
                + Rupiah.format(masuk) + "   |   Pengeluaran " + Rupiah.format(keluar));
    }

    private void ubahTerpilih() {
        Transaksi t = terpilih();
        if (t != null) {
            konteks.bukaDialogTransaksi(t);
        }
    }

    private void hapusTerpilih() {
        final Transaksi t = terpilih();
        if (t == null) {
            return;
        }
        String uraian = t.getKategori().getNama() + ", " + Rupiah.format(t.getJumlah())
                + ", " + Teks.tanggal(t.getTanggal());
        int pilihan = JOptionPane.showOptionDialog(konteks.jendela(),
                "Hapus transaksi ini?\n" + uraian + "\nTindakan ini tidak bisa dibatalkan.",
                "Hapus transaksi", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null,
                new Object[]{"Hapus", "Batal"}, "Batal");
        if (pilihan != 0) {
            return;
        }
        Kerja.jalankan(() -> {
            konteks.layanan().transaksi().hapus(t.getId());
            return Boolean.TRUE;
        }, ok -> {
            konteks.beriTahu("Transaksi dihapus.");
            konteks.muatUlang();
        }, e -> JOptionPane.showMessageDialog(konteks.jendela(), Kerja.pesanDari(e),
                "Transaksi gagal dihapus", JOptionPane.ERROR_MESSAGE));
    }

    private static class ModelTransaksi extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private static final String[] KOLOM = {"Tanggal", "Kategori", "Jenis", "Jumlah", "Tugas terkait", "Catatan"};
        private List<Transaksi> data = new ArrayList<>();

        void ganti(List<Transaksi> baru) {
            data = new ArrayList<>(baru);
            fireTableDataChanged();
        }

        Transaksi ambil(int baris) {
            return data.get(baris);
        }

        @Override
        public int getRowCount() {
            return data.size();
        }

        @Override
        public int getColumnCount() {
            return KOLOM.length;
        }

        @Override
        public String getColumnName(int kolom) {
            return KOLOM[kolom];
        }

        @Override
        public Class<?> getColumnClass(int kolom) {
            switch (kolom) {
                case 0:
                    return LocalDate.class;
                case 2:
                    return Jenis.class;
                case 3:
                    return Long.class;
                default:
                    return String.class;
            }
        }

        @Override
        public Object getValueAt(int baris, int kolom) {
            Transaksi t = data.get(baris);
            switch (kolom) {
                case 0:
                    return t.getTanggal();
                case 1:
                    return t.getKategori().getNama();
                case 2:
                    return t.getJenis();
                case 3:
                    return t.getJumlah();
                case 4:
                    return t.getTugasJudul() == null ? "" : t.getTugasJudul();
                default:
                    return t.getCatatan();
            }
        }
    }

    private static class RendererTanggal extends Tema.SelTabel {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean pilih, boolean fokus, int b, int k) {
            super.getTableCellRendererComponent(t, nilai, pilih, fokus, b, k);
            setText(Teks.tanggal((LocalDate) nilai));
            return this;
        }
    }

    private static class RendererJenis extends Tema.SelTabel {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean pilih, boolean fokus, int b, int k) {
            super.getTableCellRendererComponent(t, nilai, pilih, fokus, b, k);
            setForeground(nilai == Jenis.PEMASUKAN ? Tema.HIJAU : Tema.TINTA_REDUP);
            return this;
        }
    }

    private class RendererJumlah extends Tema.SelTabel {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean pilih, boolean fokus, int b, int k) {
            super.getTableCellRendererComponent(t, nilai, pilih, fokus, b, k);
            Transaksi transaksi = model.ambil(t.convertRowIndexToModel(b));
            if (transaksi.isPengeluaran()) {
                setText(Rupiah.format(transaksi.getJumlah()));
                setForeground(Tema.TINTA);
            } else {
                setText("+" + Rupiah.format(transaksi.getJumlah()));
                setForeground(Tema.HIJAU);
                setFont(Tema.font(Font.BOLD, 13f));
            }
            return this;
        }
    }

    private static class RendererTugas extends Tema.SelTabel {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean pilih, boolean fokus, int b, int k) {
            super.getTableCellRendererComponent(t, nilai, pilih, fokus, b, k);
            if (nilai == null || nilai.toString().isEmpty()) {
                setText("-");
                setForeground(Tema.GARIS_KUAT);
            }
            return this;
        }
    }
}
