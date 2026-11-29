package view;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.KeyStroke;
import java.awt.Window;
import java.awt.event.KeyEvent;

/**
 * Pembungkus tipis yang menampilkan sebuah form (panel) di dalam dialog modal.
 * Form tidak perlu tahu cara kerja dialog, cukup memanggil {@code tutup()} kalau selesai.
 */
public final class JendelaDialog {

    private JendelaDialog() {
    }

    /**
     * Menampilkan form di dalam dialog modal. Method ini baru kembali setelah dialog ditutup.
     * Enter menekan tombol utama form, dan Esc menutup dialog.
     */
    public static void buka(Window pemilik, String judul, FormDasar form) {
        JDialog dialog = new JDialog(pemilik, judul, JDialog.ModalityType.APPLICATION_MODAL);
        form.setPenutup(dialog::dispose);
        dialog.setContentPane(form);
        JButton utama = form.tombolUtama();
        dialog.getRootPane().setDefaultButton(utama);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);
        dialog.pack();
        dialog.setLocationRelativeTo(pemilik);
        form.setelahTampil();
        dialog.setVisible(true);
    }
}
