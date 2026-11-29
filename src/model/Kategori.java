package model;

import java.util.Objects;

/**
 * Kategori untuk mengelompokkan transaksi, misalnya "Makan" atau "Uang Saku".
 */
public class Kategori {

    private final long id;
    private final String nama;
    private final Jenis jenis;

    public Kategori(long id, String nama, Jenis jenis) {
        this.id = id;
        this.nama = nama;
        this.jenis = jenis;
    }

    public long getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public Jenis getJenis() {
        return jenis;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Kategori)) {
            return false;
        }
        return id == ((Kategori) o).id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nama;
    }
}
