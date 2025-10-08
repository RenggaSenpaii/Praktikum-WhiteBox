package com.praktikum.whitebox.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Test Class Produk - White Box Testing")
public class ProdukTest {
    private Produk produk;

    @BeforeEach
    void setUp() {
        produk = new Produk("PROD001",
                "Laptop Gaming",
                "Elektronik",
                15000000,
                10,
                5);
        // Pastikan isAktif di set true secara default atau diuji.
        // Asumsi konstruktor 6 parameter mengeset aktif=true
    }

    // ======================================================================
    // TAMBAHAN UNTUK 100% COVERAGE
    // ======================================================================

    @Test
    @DisplayName("Test Konstruktor Default Produk()") // COV: 0% -> 100%
    void testKonstruktorDefault() {
        Produk p = new Produk();
        assertNull(p.getKode());
        assertEquals(0, p.getStok());
        assertEquals(0.0, p.getHarga());
    }

    @Test
    @DisplayName("Test Setters (setKode, setNama, setKategori, setHarga)") // COV: 0% -> 100%
    void testSetters() {
        Produk p = new Produk();

        // 1. setKode
        p.setKode("NEWKODE");
        assertEquals("NEWKODE", p.getKode());

        // 2. setNama
        p.setNama("Nama Baru");
        assertEquals("Nama Baru", p.getNama());

        // 3. setKategori
        p.setKategori("Kategori Baru");
        assertEquals("Kategori Baru", p.getKategori());

        // 4. setHarga
        p.setHarga(99.99);
        assertEquals(99.99, p.getHarga());

        // 5. setAktif
        p.setAktif(false);
        assertFalse(p.isAktif());
        p.setAktif(true);
        assertTrue(p.isAktif());
    }

    @Test
    @DisplayName("Test toString()") // COV: 0% -> 100%
    void testToString() {
        String expected = "Produk{kode='PROD001', nama='Laptop Gaming', kategori='Elektronik', harga=1.5E7, stok=10, stokMinimum=5, aktif=true}";
        assertEquals(expected, produk.toString());
    }

    // ======================================================================
    // EQUALS & HASHCODE (COV: 82% Instructions, 50% Branches)
    // Mencakup semua branch IF di equals()
    // ======================================================================

    @Test
    @DisplayName("Test equals - Case 1: this == o (True)")
    void testEquals_SameObject() {
        assertTrue(produk.equals(produk)); // Mencakup if (this == o) return true;
    }

    @Test
    @DisplayName("Test equals - Case 2: o == null (False)")
    void testEquals_NullObject() {
        assertFalse(produk.equals(null)); // Mencakup if (o == null) return false;
    }

    @Test
    @DisplayName("Test equals - Case 3: getClass() != o.getClass() (False)")
    void testEquals_DifferentClass() {
        assertFalse(produk.equals(new Object())); // Mencakup if (getClass() != o.getClass()) return false;
    }

    @Test
    @DisplayName("Test equals - Case 4: Kode sama (True)")
    void testEquals_SameKode() {
        Produk p2 = new Produk(
                "PROD001", // Kode sama
                "Nama Beda",
                "Kat Beda",
                1.0,
                1,
                1
        );
        assertEquals(produk, p2); // Mencakup return Objects.equals(kode, produk.kode); -> True
        assertEquals(produk.hashCode(), p2.hashCode());
    }

    @Test
    @DisplayName("Test equals - Case 5: Kode berbeda (False)")
    void testEquals_DifferentKode() {
        Produk p3 = new Produk(
                "PROD002", // Kode berbeda
                "Mouse",
                "Elektronik",
                100000,
                10,
                5
        );
        assertNotEquals(produk, p3); // Mencakup return Objects.equals(kode, produk.kode); -> False
    }

    // ======================================================================
    // TEST YANG SUDAH ADA (Dibiarkan seperti semula)
    // ======================================================================

    @Test
    @DisplayName("Test status stok - stok aman")
    void testStokAman() {
        produk.setStok(10);
        produk.setStokMinimum(5);
        assertTrue(produk.isStokAman());
        assertFalse(produk.isStokMenipis());
        assertFalse(produk.isStokHabis());
    }

    @Test
    @DisplayName("Test status stok - stok menipis")
    void testStokMenipis() {
        produk.setStok(5);
        produk.setStokMinimum(5);
        assertFalse(produk.isStokAman());
        assertTrue(produk.isStokMenipis());
        assertFalse(produk.isStokHabis());
    }

    @Test
    @DisplayName("Test status stok - stok habis")
    void testStokHabis() {
        produk.setStok(0);
        produk.setStokMinimum(5);
        assertFalse(produk.isStokAman());
        assertFalse(produk.isStokMenipis());
        assertTrue(produk.isStokHabis());
    }

    @ParameterizedTest
    @DisplayName("Test kurangi stok dengan berbagai nilai")
    @CsvSource({
            "5, 5", // kurangi 5 dari 10, sisa 5
            "3, 7", // kurangi 3 dari 10, sisa 7
            "10, 0" // kurangi semua stok
    })
    void testKurangiStokValid(int jumlah, int expectedStok) {
        produk.kurangiStok(jumlah);
        assertEquals(expectedStok, produk.getStok());
    }

    @Test
    @DisplayName("Test kurangi stok - jumlah negatif")
    void testKurangiStokNegatif() {
        Exception exception =
                assertThrows(IllegalArgumentException.class, () -> {
                    produk.kurangiStok(-5);
                });
        assertEquals("Jumlah harus positif", exception.getMessage());
    }

    @Test
    @DisplayName("Test kurangi stok - stok tidak mencukupi")
    void testKurangiStokTidakMencukupi() {
        Exception exception =
                assertThrows(IllegalArgumentException.class, () -> {
                    produk.kurangiStok(15);
                });
        assertEquals("Stok tidak mencukupi", exception.getMessage());
    }

    @Test
    @DisplayName("Test tambah stok valid")
    void testTambahStokValid() {
        produk.tambahStok(5);
        assertEquals(15, produk.getStok());
    }

    @Test
    @DisplayName("Test tambah stok - jumlah negatif")
    void testTambahStokNegatif() {
        Exception exception =
                assertThrows(IllegalArgumentException.class, () -> {
                    produk.tambahStok(-5);
                });
        assertEquals("Jumlah harus positif", exception.getMessage());
    }

    @ParameterizedTest
    @DisplayName("Test hitung total harga")
    @CsvSource({
            "1, 15000000",
            "2, 30000000",
            "5, 75000000"
    })
    void testHitungTotalHarga(int jumlah, double expectedTotal) {
        double total = produk.hitungTotalHarga(jumlah);
        assertEquals(expectedTotal, total, 0.001);
    }

    @Test
    @DisplayName("Test hitung total harga - jumlah negatif")
    void testHitungTotalHargaNegatif() {
        Exception exception =
                assertThrows(IllegalArgumentException.class, () -> {
                    produk.hitungTotalHarga(-1);
                });
        assertEquals("Jumlah harus positif", exception.getMessage());
    }

    @Test
    @DisplayName("Test equals dan hashCode")
    void testEqualsAndHashCode() {
        Produk produk1 = new Produk("PROD001", "Laptop", "Elektronik",
                1000000, 5, 2);
        Produk produk2 = new Produk("PROD001", "Laptop Baru",
                "Elektronik", 1200000, 3, 1);
        Produk produk3 = new Produk("PROD002", "Mouse", "Elektronik",
                50000, 10, 5);
        assertEquals(produk1, produk2); // kode sama
        assertNotEquals(produk1, produk3); // kode berbeda
        assertEquals(produk1.hashCode(), produk2.hashCode());
    }
}