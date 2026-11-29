import repository.DataException;
import repository.Database;
import view.JendelaUtama;
import view.Layanan;
import view.Tema;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Titik masuk aplikasi Dompet Deadline.
 */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Tema.pasang();
            Database database = Database.bawaan();
            try {
                database.siapkan();
            } catch (DataException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(),
                        "Dompet Deadline tidak bisa dimulai", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
                return;
            }
            new JendelaUtama(Layanan.dari(database)).tampil();
        });
    }
}
