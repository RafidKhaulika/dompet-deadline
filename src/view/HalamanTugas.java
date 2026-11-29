package view;

import model.Prioritas;
import model.Tugas;
import service.PenentuTugas;
import service.Rupiah;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.Icon;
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
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Halaman daftar tugas. Selain tenggat dan prioritas, tabel menampilkan
 * total biaya yang sudah dikeluarkan untuk tiap tugas.
 */
public class HalamanTugas extends JPanel implements Halaman {

    private static final long serialVersionUID = 1L;
    private static final String[] PILIHAN_STATUS = {"Semua tugas", "Belum selesai", "Sudah selesai"};
    private static final String[] URUTAN_STATUS = {"Terlambat", "Segera", "Aktif", "Selesai"};

    private final Konteks konteks;
    private final ModelTugas model = new ModelTugas();
    private final JTable tabel = new JTable(model);
    private final TableRowSorter<ModelTugas> pengurut = new TableRowSorter<>(model);
    private final KolomTeks kolomCari = new KolomTeks("Cari judul atau mata kuliah", 24);
    private final JComboBox<String> pilihStatus = new JComboBox<>(PILIHAN_STATUS);
    private final JButton tombolTambah = Tombol.utama("Tambah tugas");
    private final JButton tombolUbah = Tombol.sekunder("Ubah");
    private final JButton tombolSelesai = Tombol.sekunder("Tandai selesai");
    private final JButton tombolHapus = Tombol.bahaya("Hapus");
    private final JLabel ringkasan = new JLabel(" ");
    private DataAplikasi data;

    public HalamanTugas(Konteks konteks) {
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

        tombolTambah.addActionListener(e -> konteks.bukaDialogTugas(null));
        tombolUbah.addActionListener(e -> ubahTerpilih());
        tombolSelesai.addActionListener(e -> balikSelesai());
        tombolHapus.addActionListener(e -> hapusTerpilih());
        aturTombol();
    }

    private JComponent buatKepala() {
        JLabel judul = new JLabel("Tugas");
        judul.setFont(Tema.font(Font.BOLD, 24f));
        judul.setForeground(Tema.TINTA);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(tombolHapus);
        tombol.add(tombolSelesai);
        tombol.add(tombolUbah);
        tombol.add(tombolTambah);

        JPanel baris = new JPanel(new BorderLayout());
        baris.setOpaque(false);
        baris.add(judul, BorderLayout.WEST);
        baris.add(tombol, BorderLayout.EAST);

        Tema.gayaCombo(pilihStatus);
        kolomCari.setPreferredSize(new Dimension(300, 38));
        JPanel alat = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        alat.setOpaque(false);
        alat.add(kolomCari);
        alat.add(pilihStatus);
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
        pilihStatus.addActionListener(e -> terapkanFilter());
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
        pengurut.setSortKeys(Arrays.asList(new RowSorter.SortKey(4, SortOrder.ASCENDING),
                new RowSorter.SortKey(2, SortOrder.ASCENDING)));
        pengurut.setComparator(4, new Comparator<String>() {
            @Override
            public int compare(String a, String b) {
                return Integer.compare(urutanStatus(a), urutanStatus(b));
            }
        });

        tabel.getColumnModel().getColumn(0).setCellRenderer(new RendererJudul());
        tabel.getColumnModel().getColumn(2).setCellRenderer(new RendererTenggat());
        tabel.getColumnModel().getColumn(3).setCellRenderer(new RendererPrioritas());
        tabel.getColumnModel().getColumn(4).setCellRenderer(new RendererStatus());
        tabel.getColumnModel().getColumn(5).setCellRenderer(new RendererBiaya());
        int[] lebar = {240, 150, 170, 100, 100, 140};
        for (int i = 0; i < lebar.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }

        tabel.getSelectionModel().addListSelectionListener(e -> aturTombol());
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

    private static int urutanStatus(String status) {
        for (int i = 0; i < URUTAN_STATUS.length; i++) {
            if (URUTAN_STATUS[i].equals(status)) {
                return i;
            }
        }
        return URUTAN_STATUS.length;
    }

    @Override
    public void tampilkan(DataAplikasi dataBaru, LocalDateTime sekarang) {
        this.data = dataBaru;
        long idTerpilih = idTerpilih();
        model.ganti(dataBaru.getTugas(), dataBaru.getBiayaPerTugas(), sekarang);
        pulihkanPilihan(idTerpilih);
        aturTombol();
        perbaruiRingkasan();
    }

    private Tugas terpilih() {
        int baris = tabel.getSelectedRow();
        return baris < 0 ? null : model.ambil(tabel.convertRowIndexToModel(baris));
    }

    private long idTerpilih() {
        Tugas t = terpilih();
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

    private void aturTombol() {
        Tugas t = terpilih();
        tombolUbah.setEnabled(t != null);
        tombolHapus.setEnabled(t != null);
        tombolSelesai.setEnabled(t != null);
        tombolSelesai.setText(t != null && t.isSelesai() ? "Buka kembali" : "Tandai selesai");
    }

    private void terapkanFilter() {
        final String kata = kolomCari.getText().trim().toLowerCase(Locale.ROOT);
        final int status = pilihStatus.getSelectedIndex();
        pengurut.setRowFilter(new RowFilter<ModelTugas, Integer>() {
            @Override
            public boolean include(Entry<? extends ModelTugas, ? extends Integer> entri) {
                Tugas t = entri.getModel().ambil(entri.getIdentifier());
                if (status == 1 && t.isSelesai()) {
                    return false;
                }
                if (status == 2 && !t.isSelesai()) {
                    return false;
                }
                return kata.isEmpty()
                        || (t.getJudul() + " " + t.getMataKuliah()).toLowerCase(Locale.ROOT).contains(kata);
            }
        });
        perbaruiRingkasan();
    }

    private void perbaruiRingkasan() {
        int total = model.getRowCount();
        if (total == 0) {
            ringkasan.setText("Belum ada tugas. Klik \"Tambah tugas\" untuk mencatat tenggat pertamamu.");
            return;
        }
        int aktif = 0;
        for (int i = 0; i < total; i++) {
            if (!model.ambil(i).isSelesai()) {
                aktif++;
            }
        }
        ringkasan.setText("Menampilkan " + tabel.getRowCount() + " dari " + total + " tugas   |   "
                + aktif + " belum selesai");
    }

    private void ubahTerpilih() {
        Tugas t = terpilih();
        if (t != null) {
            konteks.bukaDialogTugas(t);
        }
    }

    private void balikSelesai() {
        final Tugas t = terpilih();
        if (t == null) {
            return;
        }
        final boolean selesaiBaru = !t.isSelesai();
        Kerja.jalankan(() -> {
            konteks.layanan().tugas().ubahSelesai(t.getId(), selesaiBaru);
            return Boolean.TRUE;
        }, ok -> {
            konteks.beriTahu(selesaiBaru ? "Tugas \"" + t.getJudul() + "\" ditandai selesai."
                    : "Tugas \"" + t.getJudul() + "\" dibuka kembali.");
            konteks.muatUlang();
        }, e -> JOptionPane.showMessageDialog(konteks.jendela(), Kerja.pesanDari(e),
                "Status tugas gagal diubah", JOptionPane.ERROR_MESSAGE));
    }

    private void hapusTerpilih() {
        final Tugas t = terpilih();
        if (t == null) {
            return;
        }
        int terkait = 0;
        if (data != null) {
            for (model.Transaksi trx : data.getTransaksi()) {
                if (trx.getTugasId() != null && trx.getTugasId() == t.getId()) {
                    terkait++;
                }
            }
        }
        String catatan = terkait == 0 ? ""
                : "\n" + terkait + " transaksi yang terkait tidak ikut terhapus, hanya dilepas dari tugas ini.";
        int pilihan = JOptionPane.showOptionDialog(konteks.jendela(),
                "Hapus tugas \"" + t.getJudul() + "\"?" + catatan + "\nTindakan ini tidak bisa dibatalkan.",
                "Hapus tugas", JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null,
                new Object[]{"Hapus", "Batal"}, "Batal");
        if (pilihan != 0) {
            return;
        }
        Kerja.jalankan(() -> {
            konteks.layanan().tugas().hapus(t.getId());
            return Boolean.TRUE;
        }, ok -> {
            konteks.beriTahu("Tugas dihapus.");
            konteks.muatUlang();
        }, e -> JOptionPane.showMessageDialog(konteks.jendela(), Kerja.pesanDari(e),
                "Tugas gagal dihapus", JOptionPane.ERROR_MESSAGE));
    }

    private static class ModelTugas extends AbstractTableModel {
        private static final long serialVersionUID = 1L;
        private static final String[] KOLOM = {"Judul", "Mata kuliah", "Tenggat", "Prioritas", "Status", "Biaya terkait"};
        private List<Tugas> data = new ArrayList<>();
        private Map<Long, Long> biaya = new HashMap<>();
        private LocalDateTime sekarang = LocalDateTime.now();

        void ganti(List<Tugas> baru, Map<Long, Long> biayaBaru, LocalDateTime waktu) {
            data = new ArrayList<>(baru);
            biaya = biayaBaru;
            sekarang = waktu;
            fireTableDataChanged();
        }

        Tugas ambil(int baris) {
            return data.get(baris);
        }

        LocalDateTime sekarang() {
            return sekarang;
        }

        String status(Tugas t) {
            if (t.isSelesai()) {
                return "Selesai";
            }
            if (PenentuTugas.terlambat(t, sekarang)) {
                return "Terlambat";
            }
            return PenentuTugas.mendesak(t, sekarang) ? "Segera" : "Aktif";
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
                case 2:
                    return LocalDateTime.class;
                case 3:
                    return Prioritas.class;
                case 5:
                    return Long.class;
                default:
                    return String.class;
            }
        }

        @Override
        public Object getValueAt(int baris, int kolom) {
            Tugas t = data.get(baris);
            switch (kolom) {
                case 0:
                    return t.getJudul();
                case 1:
                    return t.getMataKuliah();
                case 2:
                    return t.getTenggat();
                case 3:
                    return t.getPrioritas();
                case 4:
                    return status(t);
                default:
                    return biaya.getOrDefault(t.getId(), 0L);
            }
        }
    }

    /** Titik kecil berwarna sesuai prioritas. */
    private static class IkonTitik implements Icon {
        private final java.awt.Color warna;

        IkonTitik(java.awt.Color warna) {
            this.warna = warna;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(warna);
            g2.fillOval(x, y, 9, 9);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 9;
        }

        @Override
        public int getIconHeight() {
            return 9;
        }
    }

    private Tugas tugasPadaBaris(JTable t, int baris) {
        return model.ambil(t.convertRowIndexToModel(baris));
    }

    private class RendererJudul extends Tema.SelTabel {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean pilih, boolean fokus, int b, int k) {
            super.getTableCellRendererComponent(t, nilai, pilih, fokus, b, k);
            Tugas tugas = tugasPadaBaris(t, b);
            setForeground(tugas.isSelesai() ? Tema.TINTA_REDUP : Tema.TINTA);
            setFont(Tema.font(tugas.isSelesai() ? Font.PLAIN : Font.BOLD, 13f));
            return this;
        }
    }

    private class RendererTenggat extends Tema.SelTabel {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean pilih, boolean fokus, int b, int k) {
            super.getTableCellRendererComponent(t, nilai, pilih, fokus, b, k);
            Tugas tugas = tugasPadaBaris(t, b);
            setText(Teks.tenggatRingkas(tugas.getTenggat()));
            if (tugas.isSelesai()) {
                setForeground(Tema.TINTA_REDUP);
            } else if (PenentuTugas.terlambat(tugas, model.sekarang())) {
                setForeground(Tema.BATA);
            } else if (PenentuTugas.mendesak(tugas, model.sekarang())) {
                setForeground(Tema.KUNING);
            }
            return this;
        }
    }

    private static class RendererPrioritas extends Tema.SelTabel {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean pilih, boolean fokus, int b, int k) {
            super.getTableCellRendererComponent(t, nilai, pilih, fokus, b, k);
            Prioritas p = (Prioritas) nilai;
            setIcon(new IkonTitik(Tema.warnaPrioritas(p)));
            setIconTextGap(8);
            return this;
        }
    }

    private static class RendererStatus extends Tema.SelTabel {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean pilih, boolean fokus, int b, int k) {
            super.getTableCellRendererComponent(t, nilai, pilih, fokus, b, k);
            String status = String.valueOf(nilai);
            switch (status) {
                case "Terlambat":
                    setForeground(Tema.BATA);
                    setFont(Tema.font(Font.BOLD, 13f));
                    break;
                case "Segera":
                    setForeground(Tema.KUNING);
                    setFont(Tema.font(Font.BOLD, 13f));
                    break;
                case "Selesai":
                    setForeground(Tema.HIJAU);
                    break;
                default:
                    setForeground(Tema.TINTA_REDUP);
                    break;
            }
            return this;
        }
    }

    private static class RendererBiaya extends Tema.SelTabel {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object nilai, boolean pilih, boolean fokus, int b, int k) {
            super.getTableCellRendererComponent(t, nilai, pilih, fokus, b, k);
            long jumlah = (Long) nilai;
            if (jumlah == 0) {
                setText("-");
                setForeground(Tema.GARIS_KUAT);
            } else {
                setText(Rupiah.format(jumlah));
            }
            return this;
        }
    }
}
