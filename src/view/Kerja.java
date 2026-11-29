package view;

import repository.DataException;
import service.InputTidakValidException;

import javax.swing.SwingWorker;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Menjalankan pekerjaan yang menyentuh database di thread latar memakai
 * SwingWorker, supaya jendela tidak membeku. Hasilnya diserahkan kembali
 * di thread tampilan (EDT), jadi aman untuk mengubah komponen Swing.
 */
public final class Kerja {

    private Kerja() {
    }

    public static <T> void jalankan(Callable<T> pekerjaan, Consumer<T> berhasil, Consumer<Exception> gagal) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return pekerjaan.call();
            }

            @Override
            protected void done() {
                try {
                    berhasil.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    gagal.accept(e);
                } catch (ExecutionException e) {
                    Throwable sebab = e.getCause();
                    gagal.accept(sebab instanceof Exception ? (Exception) sebab : new RuntimeException(sebab));
                }
            }
        }.execute();
    }

    /** Pesan yang aman dan jelas untuk ditampilkan ke pengguna. */
    public static String pesanDari(Exception e) {
        if (e instanceof InputTidakValidException || e instanceof DataException) {
            return e.getMessage();
        }
        return "Terjadi kesalahan yang tidak terduga: " + e.getMessage();
    }
}
