package service;

/**
 * Dilempar ketika isian pengguna tidak lolos validasi.
 * Pesannya menjelaskan cara memperbaikinya, dan {@link #getBidang()} memberi
 * tahu isian mana yang bermasalah supaya tampilan bisa memindahkan fokus ke sana.
 */
public class InputTidakValidException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    private final String bidang;

    public InputTidakValidException(String bidang, String pesan) {
        super(pesan);
        this.bidang = bidang;
    }

    /** Nama isian yang bermasalah, misalnya "tanggal" atau "jumlah". */
    public String getBidang() {
        return bidang;
    }
}
