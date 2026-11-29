package view;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.UIManager;
import javax.swing.border.LineBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Warna, huruf, dan pengaturan tampilan seluruh aplikasi.
 *
 * Tampilannya sengaja dibuat seperti buku kas: latar warna kertas, tulisan
 * warna tinta, hijau tua untuk uang, dan jingga bata untuk tenggat yang
 * mendesak. Hanya ada satu warna aksen utama supaya perhatian pengguna
 * tertuju ke angka dan tenggat.
 */
public final class Tema {

    public static final Color KERTAS = new Color(0xF6F3EC);
    public static final Color KERTAS_GELAP = new Color(0xECE7DA);
    public static final Color PERMUKAAN = new Color(0xFFFDF9);
    public static final Color GARIS = new Color(0xE4DFD2);
    public static final Color GARIS_KUAT = new Color(0xCBC4B2);
    public static final Color TINTA = new Color(0x1F2A30);
    public static final Color TINTA_REDUP = new Color(0x6B7377);
    public static final Color HIJAU = new Color(0x1E6B55);
    public static final Color HIJAU_GELAP = new Color(0x165443);
    public static final Color HIJAU_SEDANG = new Color(0x74A898);
    public static final Color HIJAU_MUDA = new Color(0xE1EEE8);
    public static final Color BATA = new Color(0xC2412D);
    public static final Color BATA_MUDA = new Color(0xFAE9E4);
    public static final Color KUNING = new Color(0xB7791F);
    public static final Color BIRU_ABU = new Color(0x5C7A8A);
    public static final Color SIDEBAR = new Color(0x1F2A30);
    public static final Color SIDEBAR_AKTIF = new Color(0x2B3941);
    public static final Color SELEKSI = new Color(0xE6EEE9);

    private static final String[] KELUARGA_HURUF = {"Segoe UI", "Inter", "Helvetica Neue", "SansSerif"};
    private static final String[] KELUARGA_ANGKA = {"Segoe UI Light", "Inter Light", "Helvetica Neue Light", "SansSerif"};
    private static final Locale ID = Locale.forLanguageTag("id-ID");

    private static String keluargaDasar;
    private static String keluargaAngka;

    private Tema() {
    }

    /** Memasang tampilan ke seluruh aplikasi. Panggil sekali sebelum membuat jendela. */
    public static void pasang() {
        try {
            MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            System.err.println("Tampilan khusus tidak bisa dipasang, memakai tampilan bawaan: " + e.getMessage());
        }

        FontUIResource huruf = new FontUIResource(font(Font.PLAIN, 13f));
        List<Object> kunci = Collections.list(UIManager.getDefaults().keys());
        for (Object k : kunci) {
            if (k instanceof String && ((String) k).endsWith(".font")) {
                UIManager.put(k, huruf);
            }
        }

        UIManager.put("ButtonUI", TombolUI.class.getName());
        UIManager.put("ScrollBarUI", ScrollTipisUI.class.getName());

        UIManager.put("Panel.background", KERTAS);
        UIManager.put("Label.foreground", TINTA);
        UIManager.put("OptionPane.background", KERTAS);
        UIManager.put("OptionPane.messageForeground", TINTA);
        UIManager.put("OptionPane.border", BorderFactory.createEmptyBorder(16, 16, 10, 16));
        UIManager.put("CheckBox.background", KERTAS);
        UIManager.put("CheckBox.foreground", TINTA);
        UIManager.put("RadioButton.background", KERTAS);
        UIManager.put("RadioButton.foreground", TINTA);
        UIManager.put("ScrollPane.background", KERTAS);
        UIManager.put("Viewport.background", KERTAS);
        UIManager.put("ToolTip.background", TINTA);
        UIManager.put("ToolTip.foreground", KERTAS);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(5, 9, 5, 9));
        UIManager.put("MenuBar.background", KERTAS);
        UIManager.put("MenuBar.border", BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS));
        UIManager.put("Menu.background", KERTAS);
        UIManager.put("Menu.foreground", TINTA);
        UIManager.put("Menu.selectionBackground", SELEKSI);
        UIManager.put("Menu.selectionForeground", TINTA);
        UIManager.put("MenuItem.background", PERMUKAAN);
        UIManager.put("MenuItem.foreground", TINTA);
        UIManager.put("MenuItem.selectionBackground", SELEKSI);
        UIManager.put("MenuItem.selectionForeground", TINTA);
        UIManager.put("MenuItem.acceleratorForeground", TINTA_REDUP);
        UIManager.put("MenuItem.acceleratorSelectionForeground", TINTA_REDUP);
        UIManager.put("PopupMenu.background", PERMUKAAN);
        UIManager.put("PopupMenu.border", new LineBorder(GARIS_KUAT));
        UIManager.put("Separator.foreground", GARIS);
        UIManager.put("TextField.selectionBackground", new Color(0xC9E1D6));
        UIManager.put("TextField.selectionForeground", TINTA);
    }

    /** Huruf antarmuka. Memakai Segoe UI di Windows, dan huruf sans-serif lain di sistem lain. */
    public static Font font(int gaya, float ukuran) {
        if (keluargaDasar == null) {
            keluargaDasar = pilihKeluarga(KELUARGA_HURUF);
        }
        return new Font(keluargaDasar, gaya, Math.round(ukuran)).deriveFont(gaya, ukuran);
    }

    /** Huruf tipis untuk angka besar. */
    public static Font fontAngka(float ukuran) {
        if (keluargaAngka == null) {
            keluargaAngka = pilihKeluarga(KELUARGA_ANGKA);
        }
        return new Font(keluargaAngka, Font.PLAIN, Math.round(ukuran)).deriveFont(Font.PLAIN, ukuran);
    }

    private static String pilihKeluarga(String[] kandidat) {
        Set<String> tersedia = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String nama : kandidat) {
            if (tersedia.contains(nama)) {
                return nama;
            }
        }
        return Font.SANS_SERIF;
    }

    /** Warna yang menandai prioritas tugas. */
    public static Color warnaPrioritas(model.Prioritas prioritas) {
        switch (prioritas) {
            case TINGGI:
                return BATA;
            case SEDANG:
                return KUNING;
            default:
                return BIRU_ABU;
        }
    }

    /** Memberi tabel tampilan yang tenang: hanya garis tipis antar baris, tanpa garis kolom. */
    public static void gayaTabel(JTable tabel) {
        tabel.setRowHeight(38);
        tabel.setShowGrid(false);
        tabel.setShowHorizontalLines(true);
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(GARIS);
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setFillsViewportHeight(true);
        tabel.setBackground(PERMUKAAN);
        tabel.setForeground(TINTA);
        tabel.setSelectionBackground(SELEKSI);
        tabel.setSelectionForeground(TINTA);
        tabel.setFont(font(Font.PLAIN, 13f));

        SelTabel dasar = new SelTabel();
        tabel.setDefaultRenderer(Object.class, dasar);
        tabel.setDefaultRenderer(Number.class, dasar);
        tabel.setDefaultRenderer(Long.class, dasar);

        JTableHeader kepala = tabel.getTableHeader();
        kepala.setReorderingAllowed(false);
        kepala.setDefaultRenderer(new KepalaTabel());
        kepala.setPreferredSize(new Dimension(0, 36));
        kepala.setBackground(KERTAS);
    }

    /** Memberi kotak pilihan (combo box) tampilan datar yang seragam dengan kolom teks. */
    public static void gayaCombo(JComboBox<?> combo) {
        combo.setUI(new ComboFlatUI());
        combo.setBackground(PERMUKAAN);
        combo.setForeground(TINTA);
        combo.setRenderer(new SelCombo());
        combo.setMaximumRowCount(8);
    }

    /** Sel tabel dasar dengan jarak tepi yang lega dan rata kanan untuk angka. */
    public static class SelTabel extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean terpilih,
                                                       boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(tabel, nilai, terpilih, false, baris, kolom);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setHorizontalAlignment(Number.class.isAssignableFrom(tabel.getColumnClass(kolom)) ? RIGHT : LEFT);
            if (!terpilih) {
                setBackground(PERMUKAAN);
            }
            setForeground(TINTA);
            return this;
        }
    }

    private static class KepalaTabel extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean terpilih,
                                                       boolean fokus, int baris, int kolom) {
            String teks = nilai == null ? "" : nilai.toString().toUpperCase(Locale.ROOT);
            RowSorter<?> sorter = tabel.getRowSorter();
            if (sorter != null && !sorter.getSortKeys().isEmpty()) {
                RowSorter.SortKey kunci = sorter.getSortKeys().get(0);
                if (kunci.getColumn() == tabel.convertColumnIndexToModel(kolom)
                        && kunci.getSortOrder() != SortOrder.UNSORTED) {
                    teks += kunci.getSortOrder() == SortOrder.ASCENDING ? "  \u25B2" : "  \u25BC";
                }
            }
            setText(teks);
            setFont(font(Font.BOLD, 10.5f));
            setForeground(TINTA_REDUP);
            setBackground(KERTAS);
            setOpaque(true);
            setHorizontalAlignment(Number.class.isAssignableFrom(tabel.getColumnClass(kolom)) ? RIGHT : LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, GARIS_KUAT),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)));
            return this;
        }
    }

    /** Baris pada daftar pilihan combo box. Bisa diturunkan untuk menampilkan teks sendiri. */
    public static class SelCombo extends javax.swing.DefaultListCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(javax.swing.JList<?> daftar, Object nilai, int indeks,
                                                      boolean terpilih, boolean fokus) {
            super.getListCellRendererComponent(daftar, nilai, indeks, terpilih, false);
            setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
            setBackground(terpilih ? SELEKSI : PERMUKAAN);
            setForeground(TINTA);
            return this;
        }
    }
}
