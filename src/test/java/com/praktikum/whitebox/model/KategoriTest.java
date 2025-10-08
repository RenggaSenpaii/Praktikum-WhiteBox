package com.praktikum.whitebox.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Objects; // <<--- Perbaikan: Import Objects

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Unit Test Kelas Kategori")
public class KategoriTest {

    // Data Kategori untuk pengujian
    private final String KODE = "ELK";
    private final String NAMA = "Elektronik";
    private final String DESKRIPSI = "Barang-barang elektronik dan gadget";

    // ======================================================================
    // 1. Konstruktor dan Getters
    // ======================================================================

    @Test
    @DisplayName("Test Konstruktor dengan parameter dan Getters")
    void testKonstruktorDenganParameterDanGetters() {
        Kategori kategori = new Kategori(KODE, NAMA, DESKRIPSI);
        assertEquals(KODE, kategori.getKode(), "Kode harus sesuai dengan input");
        assertEquals(NAMA, kategori.getNama(), "Nama harus sesuai dengan input");
        assertEquals(DESKRIPSI, kategori.getDeskripsi(), "Deskripsi harus sesuai dengan input");
        assertTrue(kategori.isAktif(), "Properti 'aktif' harus TRUE secara default");
    }

    @Test
    @DisplayName("Test Konstruktor default")
    void testKonstruktorDefault() {
        Kategori kategori = new Kategori();
        assertNull(kategori.getKode(), "Kode harus null dari konstruktor default");
        assertNull(kategori.getNama(), "Nama harus null dari konstruktor default");
        assertFalse(kategori.isAktif(), "Properti 'aktif' harus FALSE/default boolean");
    }

    // ======================================================================
    // 2. Setters
    // ======================================================================

    @Test
    @DisplayName("Test Setters")
    void testSetters() {
        Kategori kategori = new Kategori();
        String newKode = "HMT";
        String newNama = "Hobi & Mainan";
        String newDeskripsi = "Barang koleksi dan hobi";

        kategori.setKode(newKode);
        kategori.setNama(newNama);
        kategori.setDeskripsi(newDeskripsi);
        kategori.setAktif(false);

        assertEquals(newKode, kategori.getKode());
        assertEquals(newNama, kategori.getNama());
        assertEquals(newDeskripsi, kategori.getDeskripsi());
        assertFalse(kategori.isAktif(), "setAktif(false) harus diuji");

        kategori.setAktif(true);
        assertTrue(kategori.isAktif(), "setAktif(true) harus diuji");
    }

    // ======================================================================
    // 3. equals(Object o) (Perbaikan penyederhanaan assertion)
    // ======================================================================

    @Test
    @DisplayName("Equals - TRUE: Objek sama persis (this == o)")
    void testEquals_SameObject() {
        Kategori katA = new Kategori(KODE, NAMA, DESKRIPSI);
        // assertSame(katA, katA); <-- bisa juga menggunakan ini
        assertEquals(katA, katA, "Harusnya true jika objek sama"); // Diperbaiki dari assertTrue(katA.equals(katA))
    }

    @Test
    @DisplayName("Equals - FALSE: Objek null (o == null)")
    void testEquals_NullObject() {
        Kategori katA = new Kategori(KODE, NAMA, DESKRIPSI);
        // assertNotEquals(katA, null); <-- bisa juga menggunakan ini
        assertFalse(katA.equals(null), "Harusnya false jika objek null"); // Tetap assertFalse karena lebih eksplisit
    }

    @Test
    @DisplayName("Equals - FALSE: Kelas berbeda (getClass() != o.getClass())")
    void testEquals_DifferentClass() {
        Kategori katA = new Kategori(KODE, NAMA, DESKRIPSI);
        // assertNotEquals(katA, new Object()); <-- bisa juga menggunakan ini
        assertFalse(katA.equals(new Object()), "Harusnya false jika kelas berbeda"); // Tetap assertFalse
    }

    @Test
    @DisplayName("Equals - TRUE: Kode sama (kategori.kode sama)")
    void testEquals_SameKode() {
        Kategori katA = new Kategori(KODE, NAMA, DESKRIPSI);
        Kategori katB = new Kategori(KODE, "Elektronik Lama", "Deskripsi berbeda");
        assertEquals(katA, katB, "Harusnya true jika kode sama"); // Diperbaiki dari assertTrue(katA.equals(katB))
    }

    @Test
    @DisplayName("Equals - FALSE: Kode berbeda (kategori.kode berbeda)")
    void testEquals_DifferentKode() {
        Kategori katA = new Kategori(KODE, NAMA, DESKRIPSI);
        Kategori katC = new Kategori("NONELK", NAMA, DESKRIPSI);
        assertNotEquals(katA, katC, "Harusnya false jika kode berbeda"); // Diperbaiki dari assertFalse(katA.equals(katC))
    }

    @Test
    @DisplayName("Equals - Kasus khusus: Kedua kode null")
    void testEquals_BothKodeNull() {
        Kategori katA = new Kategori(); // kode null
        Kategori katB = new Kategori(); // kode null
        assertEquals(katA, katB, "Harusnya true jika kedua kode null"); // Diperbaiki dari assertTrue(katA.equals(katB))
    }

    @Test
    @DisplayName("Equals - Kasus khusus: Satu kode null, satu tidak")
    void testEquals_OneKodeNull() {
        Kategori katA = new Kategori(); // kode null
        Kategori katB = new Kategori(KODE, NAMA, DESKRIPSI); // kode tidak null
        assertNotEquals(katA, katB, "Harusnya false jika salah satu kode null dan yang lain tidak"); // Diperbaiki dari assertFalse(katA.equals(katB))
    }

    // ======================================================================
    // 4. hashCode()
    // ======================================================================

    @Test
    @DisplayName("Test hashCode konsisten dengan equals")
    void testHashCode() {
        Kategori katA = new Kategori(KODE, NAMA, DESKRIPSI);
        Kategori katB = new Kategori(KODE, "Nama Beda", "Deskripsi Beda");

        assertEquals(katA.hashCode(), katB.hashCode(), "HashCode harus sama jika kode (basis equals) sama");

        Kategori katC = new Kategori("NONELK", NAMA, DESKRIPSI);
        assertNotEquals(katA.hashCode(), katC.hashCode(), "HashCode harus berbeda jika kode berbeda");

        Kategori katD = new Kategori(); // kode null
        // Pastikan Objects.hash(null) dipanggil di hashCode()
        assertEquals(Objects.hash(null), katD.hashCode(), "HashCode harus dihitung dengan benar saat kode null");
    }

    // ======================================================================
    // 5. toString()
    // ======================================================================

    @Test
    @DisplayName("Test toString format")
    void testToString() {
        Kategori kategori = new Kategori(KODE, NAMA, DESKRIPSI);
        String expected = "Kategori{kode='" + KODE + "', nama='" + NAMA + "', deskripsi='" + DESKRIPSI + "', aktif=true}";

        assertEquals(expected, kategori.toString(), "Format toString harus sesuai");
    }
}