package model;

/**
 * Tingkat prioritas sebuah tugas. Bobot dipakai untuk mengurutkan.
 */
public enum Prioritas {
    TINGGI("Tinggi", 3),
    SEDANG("Sedang", 2),
    RENDAH("Rendah", 1);

    private final String label;
    private final int bobot;

    Prioritas(String label, int bobot) {
        this.label = label;
        this.bobot = bobot;
    }

    public String getLabel() {
        return label;
    }

    /** Semakin besar bobot, semakin penting tugasnya. */
    public int getBobot() {
        return bobot;
    }

    @Override
    public String toString() {
        return label;
    }
}
