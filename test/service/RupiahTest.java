package service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RupiahTest {

    @Test
    void formatMemberiTitikPemisahRibuan() {
        assertEquals("Rp 0", Rupiah.format(0));
        assertEquals("Rp 950", Rupiah.format(950));
        assertEquals("Rp 25.000", Rupiah.format(25000));
        assertEquals("Rp 1.250.000", Rupiah.format(1250000));
        assertEquals("-Rp 40.000", Rupiah.format(-40000));
    }

    @Test
    void ringkasMemakaiRibuDanJuta() {
        assertEquals("950", Rupiah.ringkas(950));
        assertEquals("125rb", Rupiah.ringkas(125000));
        assertEquals("1,5rb", Rupiah.ringkas(1500));
        assertEquals("2jt", Rupiah.ringkas(2000000));
        assertEquals("1,2jt", Rupiah.ringkas(1234567));
    }

    @Test
    void parseMenerimaBerbagaiPenulisan() {
        assertEquals(25000, Rupiah.parse("25000"));
        assertEquals(25000, Rupiah.parse("25.000"));
        assertEquals(25000, Rupiah.parse("Rp 25.000"));
        assertEquals(1250000, Rupiah.parse("  rp1.250.000 "));
    }

    @Test
    void parseMenolakanIsianYangSalah() {
        assertThrows(InputTidakValidException.class, () -> Rupiah.parse(""));
        assertThrows(InputTidakValidException.class, () -> Rupiah.parse("abc"));
        assertThrows(InputTidakValidException.class, () -> Rupiah.parse("25,5"));
        assertThrows(InputTidakValidException.class, () -> Rupiah.parse("0"));
        assertThrows(InputTidakValidException.class, () -> Rupiah.parse("-5000"));
    }

    @Test
    void pesanKesalahanMenyebutIsianYangBermasalah() {
        InputTidakValidException e = assertThrows(InputTidakValidException.class, () -> Rupiah.parse("abc"));
        assertEquals("jumlah", e.getBidang());
    }
}
