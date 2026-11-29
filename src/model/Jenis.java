package model;

/**
 * Jenis sebuah kategori transaksi: uang masuk atau uang keluar.
 */
public enum Jenis {
    PEMASUKAN("Pemasukan"),
    PENGELUARAN("Pengeluaran");

    private final String label;

    Jenis(String label) {
        this.label = label;
    }

    /** Teks yang ditampilkan ke pengguna. */
    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
