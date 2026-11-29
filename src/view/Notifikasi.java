package view;

import javax.swing.JOptionPane;
import java.awt.AWTException;
import java.awt.Frame;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.Window;

/**
 * Menampilkan pengingat tenggat lewat SystemTray. Kalau sistem tidak
 * mendukung SystemTray, pengingat ditampilkan sebagai dialog.
 */
public class Notifikasi {

    private final Window induk;
    private TrayIcon ikon;

    public Notifikasi(Window induk) {
        this.induk = induk;
    }

    /** Memasang ikon di baki sistem kalau didukung. Aman dipanggil di sistem tanpa baki. */
    public void pasang() {
        if (!SystemTray.isSupported()) {
            return;
        }
        try {
            ikon = new TrayIcon(IkonAplikasi.buat(32), "Dompet Deadline");
            ikon.setImageAutoSize(true);
            ikon.addActionListener(e -> munculkanJendela());
            SystemTray.getSystemTray().add(ikon);
        } catch (AWTException e) {
            ikon = null;
            System.err.println("Ikon baki sistem tidak bisa dipasang, pengingat memakai dialog: " + e.getMessage());
        }
    }

    /** True kalau pengingat tampil lewat baki sistem, false kalau memakai dialog. */
    public boolean memakaiBaki() {
        return ikon != null;
    }

    public void tampilkan(String judul, String pesan) {
        if (ikon != null) {
            ikon.displayMessage(judul, pesan, TrayIcon.MessageType.WARNING);
        } else {
            JOptionPane.showMessageDialog(induk, pesan, judul, JOptionPane.WARNING_MESSAGE);
        }
    }

    public void lepas() {
        if (ikon != null) {
            SystemTray.getSystemTray().remove(ikon);
            ikon = null;
        }
    }

    private void munculkanJendela() {
        if (induk instanceof Frame) {
            ((Frame) induk).setExtendedState(Frame.NORMAL);
        }
        if (induk != null) {
            induk.setVisible(true);
            induk.toFront();
        }
    }
}
