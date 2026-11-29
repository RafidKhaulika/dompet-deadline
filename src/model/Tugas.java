package model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Satu tugas kuliah beserta tenggatnya.
 */
public class Tugas {

    private final long id;
    private final String judul;
    private final String mataKuliah;
    private final LocalDateTime tenggat;
    private final Prioritas prioritas;
    private final boolean selesai;

    public Tugas(long id, String judul, String mataKuliah, LocalDateTime tenggat,
                 Prioritas prioritas, boolean selesai) {
        this.id = id;
        this.judul = judul;
        this.mataKuliah = mataKuliah;
        this.tenggat = tenggat;
        this.prioritas = prioritas;
        this.selesai = selesai;
    }

    public long getId() {
        return id;
    }

    public String getJudul() {
        return judul;
    }

    public String getMataKuliah() {
        return mataKuliah;
    }

    public LocalDateTime getTenggat() {
        return tenggat;
    }

    public Prioritas getPrioritas() {
        return prioritas;
    }

    public boolean isSelesai() {
        return selesai;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Tugas)) {
            return false;
        }
        return id == ((Tugas) o).id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return judul;
    }
}
