package view;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Pemformatan tanggal dan teks untuk ditampilkan, memakai bahasa Indonesia.
 */
public final class Teks {

    private static final Locale ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter TANGGAL = DateTimeFormatter.ofPattern("dd MMM yyyy", ID);
    private static final DateTimeFormatter TANGGAL_PANJANG = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", ID);
    private static final DateTimeFormatter TENGGAT = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy, HH:mm", ID);
    private static final DateTimeFormatter TENGGAT_RINGKAS = DateTimeFormatter.ofPattern("EEE, dd MMM · HH:mm", ID);

    private Teks() {
    }

    /** Contoh: 03 Nov 2026. */
    public static String tanggal(LocalDate tanggal) {
        return TANGGAL.format(tanggal);
    }

    /** Contoh: Selasa, 3 November 2026. */
    public static String tanggalPanjang(LocalDate tanggal) {
        return TANGGAL_PANJANG.format(tanggal);
    }

    /** Contoh: Jum, 06 Nov 2026, 23:59. */
    public static String tenggat(LocalDateTime waktu) {
        return TENGGAT.format(waktu);
    }

    /** Contoh: Jum, 06 Nov · 23:59. */
    public static String tenggatRingkas(LocalDateTime waktu) {
        return TENGGAT_RINGKAS.format(waktu);
    }

    /** Contoh: November 2026. */
    public static String bulan(YearMonth bulan) {
        return bulan.getMonth().getDisplayName(TextStyle.FULL, ID) + " " + bulan.getYear();
    }

    /** Mengamankan teks agar boleh dimasukkan ke dalam label HTML. */
    public static String htmlAman(String teks) {
        return teks.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
