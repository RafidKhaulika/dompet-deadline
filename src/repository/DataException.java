package repository;

/**
 * Dilempar ketika akses ke database gagal. Pesannya sudah berbahasa
 * Indonesia sehingga aman ditampilkan langsung ke pengguna.
 */
public class DataException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DataException(String pesan, Throwable sebab) {
        super(pesan, sebab);
    }

    public DataException(String pesan) {
        super(pesan);
    }
}
