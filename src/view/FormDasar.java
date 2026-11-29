package view;

import service.InputTidakValidException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.HashMap;
import java.util.Map;

/**
 * Kerangka form isian: label di atas tiap kolom, pesan kesalahan di bawah form,
 * serta tombol Simpan dan Batal. Tab berpindah menurut urutan baris.
 * Form ini berupa panel biasa yang dibungkus oleh {@link JendelaDialog}.
 */
public abstract class FormDasar extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int LEBAR_PESAN = 360;

    private final String teksSimpan;
    private final JButton tombolSimpan;
    private final JButton tombolBatal = Tombol.sekunder("Batal");
    private final JLabel labelKesalahan = new JLabel(" ");
    private final JPanel isiForm = new JPanel(new GridBagLayout());
    private final Map<String, JComponent> bidang = new HashMap<>();
    private Runnable penutup = () -> { };
    private int baris = 0;

    protected FormDasar(String teksSimpan) {
        super(new BorderLayout(0, 6));
        this.teksSimpan = teksSimpan;
        this.tombolSimpan = Tombol.utama(teksSimpan);
        isiForm.setOpaque(false);
    }

    /** Dikerjakan subclass: membaca isian, memvalidasi, lalu menyimpan. */
    protected abstract void simpan();

    /** Menambah satu baris berisi label dan komponen isian. {@code namaBidang} dipakai untuk memindahkan fokus saat salah. */
    protected final void tambahBaris(String label, JComponent isi, String namaBidang) {
        JLabel teksLabel = new JLabel(label);
        teksLabel.setFont(Tema.font(Font.BOLD, 12f));
        teksLabel.setForeground(Tema.TINTA_REDUP);
        teksLabel.setLabelFor(isi);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        c.gridy = baris++;
        c.insets = new Insets(0, 0, 5, 0);
        isiForm.add(teksLabel, c);

        c.gridy = baris++;
        c.insets = new Insets(0, 0, 14, 0);
        isiForm.add(isi, c);

        if (namaBidang != null) {
            bidang.put(namaBidang, isi);
        }
    }

    /** Mendaftarkan komponen yang berada di dalam baris majemuk agar bisa difokuskan saat salah. */
    protected final void daftarkanBidang(String namaBidang, JComponent komponen) {
        bidang.put(namaBidang, komponen);
    }

    /** Menyusun semua bagian form. Panggil di akhir constructor subclass. */
    protected final void susun() {
        labelKesalahan.setForeground(Tema.BATA);
        labelKesalahan.setFont(Tema.font(Font.PLAIN, 12.5f));
        labelKesalahan.setVerticalAlignment(SwingConstants.TOP);
        labelKesalahan.setPreferredSize(new Dimension(LEBAR_PESAN, 50));

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.setOpaque(false);
        tombol.add(tombolBatal);
        tombol.add(tombolSimpan);

        JPanel bawah = new JPanel(new BorderLayout(0, 8));
        bawah.setOpaque(false);
        bawah.add(labelKesalahan, BorderLayout.NORTH);
        bawah.add(tombol, BorderLayout.SOUTH);

        setBackground(Tema.KERTAS);
        setBorder(BorderFactory.createEmptyBorder(22, 26, 18, 26));
        add(isiForm, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);

        tombolSimpan.addActionListener(e -> {
            bersihkanKesalahan();
            simpan();
        });
        tombolBatal.addActionListener(e -> tutup());
    }

    JButton tombolUtama() {
        return tombolSimpan;
    }

    final void setPenutup(Runnable penutup) {
        this.penutup = penutup;
    }

    /** Dipanggil setelah dialog tampil. Subclass boleh menggantinya untuk menaruh fokus awal. */
    void setelahTampil() {
    }

    /** Menutup dialog yang membungkus form ini. */
    protected final void tutup() {
        penutup.run();
    }

    /** Mengunci tombol selama data disimpan agar tidak terkirim dua kali. */
    protected final void kunci(boolean terkunci) {
        tombolSimpan.setEnabled(!terkunci);
        tombolBatal.setEnabled(!terkunci);
        tombolSimpan.setText(terkunci ? "Menyimpan..." : teksSimpan);
    }

    protected final void bersihkanKesalahan() {
        labelKesalahan.setText(" ");
    }

    /**
     * Menampilkan alasan gagal di bawah form. Kalau penyebabnya isian yang
     * salah, kolomnya diberi bingkai merah dan langsung difokuskan.
     */
    protected final void tampilkanKesalahan(Exception e) {
        kunci(false);
        labelKesalahan.setText("<html><div style='width:" + (LEBAR_PESAN - 10) + "px'>"
                + Teks.htmlAman(Kerja.pesanDari(e)) + "</div></html>");
        if (e instanceof InputTidakValidException) {
            JComponent salah = bidang.get(((InputTidakValidException) e).getBidang());
            if (salah != null) {
                if (salah instanceof KolomTeks) {
                    ((KolomTeks) salah).tandaiSalah();
                }
                salah.requestFocusInWindow();
            }
        }
    }
}
