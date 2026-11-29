package service;

import model.Tugas;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Menentukan tugas mana yang perlu diingatkan sekarang. Setiap tugas hanya
 * diingatkan sekali selama masih berstatus mendesak, supaya notifikasi yang
 * sama tidak muncul berulang-ulang setiap kali timer berdetak.
 */
public class PengingatTenggat {

    private final Set<Long> sudahDiingatkan = new HashSet<>();

    /**
     * Memeriksa daftar tugas dan mengembalikan yang baru perlu diingatkan.
     * Tugas yang sudah tidak mendesak (misalnya sudah selesai) dilupakan,
     * sehingga kalau nanti mendesak lagi, ia boleh diingatkan kembali.
     */
    public List<Tugas> periksa(List<Tugas> semua, LocalDateTime sekarang) {
        List<Tugas> mendesak = PenentuTugas.daftarMendesak(semua, sekarang);

        Set<Long> idMendesak = new HashSet<>();
        for (Tugas t : mendesak) {
            idMendesak.add(t.getId());
        }
        sudahDiingatkan.retainAll(idMendesak);

        List<Tugas> baru = new ArrayList<>();
        for (Tugas t : mendesak) {
            if (sudahDiingatkan.add(t.getId())) {
                baru.add(t);
            }
        }
        return baru;
    }
}
