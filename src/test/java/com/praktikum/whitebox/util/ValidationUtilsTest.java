package com.praktikum.whitebox.util;

import com.praktikum.whitebox.model.Kategori;
import com.praktikum.whitebox.model.Produk;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("ValidationUtils Test")
public class ValidationUtilsTest {

    // --- Nested Class untuk Pengujian Kode Produk ---
    @Nested
    @DisplayName("Test isValidKodeProduk")
    class IsValidKodeProdukTest {
        @ParameterizedTest(name = "Kode: {0}")
        @NullAndEmptySource
        @ValueSource(strings = {" ", "  \t  "}) // Null, Empty, Whitespace
        void testKodeProduk_Invalid_NullEmptyWhitespace(String kode) {
            assertFalse(ValidationUtils.isValidKodeProduk(kode));
        }

        @ParameterizedTest(name = "Kode: {0}")
        @ValueSource(strings = {"AB", "A1", "PROD12345678"}) // Length < 3 atau > 10
        void testKodeProduk_Invalid_LengthBoundary(String kode) {
            assertFalse(ValidationUtils.isValidKodeProduk(kode));
        }

        @ParameterizedTest(name = "Kode: {0}")
        @ValueSource(strings = {"PRD-001", "PROD$", "TEST 1"}) // Karakter selain Alphanumeric
        void testKodeProduk_Invalid_Character(String kode) {
            assertFalse(ValidationUtils.isValidKodeProduk(kode));
        }

        @ParameterizedTest(name = "Kode: {0}")
        @ValueSource(strings = {"A12", "PROD123", "PPLTESTING"}) // Valid: Length 3 sampai 10, Alphanumeric
        void testKodeProduk_Valid(String kode) {
            assertTrue(ValidationUtils.isValidKodeProduk(kode));
        }
    }

    // --- Nested Class untuk Pengujian Nama ---
    @Nested
    @DisplayName("Test isValidNama")
    class IsValidNamaTest {
        @ParameterizedTest(name = "Nama: {0}")
        @NullAndEmptySource
        @ValueSource(strings = {" ", "  \t  "}) // Null, Empty, Whitespace
        void testNama_Invalid_NullEmptyWhitespace(String nama) {
            assertFalse(ValidationUtils.isValidNama(nama));
        }

        @Test
        @DisplayName("Nama Invalid - Panjang kurang dari 3")
        void testNama_Invalid_Short() {
            assertFalse(ValidationUtils.isValidNama("A"));
            assertFalse(ValidationUtils.isValidNama("AB"));
        }

        @Test
        @DisplayName("Nama Invalid - Panjang lebih dari 100")
        void testNama_Invalid_Long() {
            String longName = "a".repeat(101);
            assertFalse(ValidationUtils.isValidNama(longName));
        }

        @ParameterizedTest(name = "Nama: {0}")
        @ValueSource(strings = {"ABC", "Produk Makanan", "Nama dengan 100 karakter... [ini contoh 100 char]"})
        void testNama_Valid(String nama) {
            assertTrue(ValidationUtils.isValidNama(nama));
        }
    }

    // --- Pengujian Nilai Numerik Sederhana ---
    @ParameterizedTest
    @CsvSource({
            // harga, stok, stokMinimum, persentase, kuantitas
            "1.0, 0, 0, 0.0, 1",    // Valid (Boundary/Positif)
            "999.9, 10, 5, 50.0, 99",// Valid
            "0.001, 1, 1, 100.0, 100",// Valid (Boundary)
    })
    @DisplayName("Test isValidHarga, isValidStok, isValidStokMinimum, isValidPersentase, isValidKuantitas (Valid)")
    void testValidNumericalValues(double harga, int stok, int stokMinimum, double persentase, int kuantitas) {
        assertTrue(ValidationUtils.isValidHarga(harga));
        assertTrue(ValidationUtils.isValidStok(stok));
        assertTrue(ValidationUtils.isValidStokMinimum(stokMinimum));
        assertTrue(ValidationUtils.isValidPersentase(persentase));
        assertTrue(ValidationUtils.isValidKuantitas(kuantitas));
    }

    @ParameterizedTest
    @CsvSource({
            // harga, stok, stokMinimum, persentase, kuantitas
            "0.0, -1, -1, -0.001, 0", // Invalid (Boundary/Negatif/Nol)
            "-50.0, -10, -5, 100.1, -1", // Invalid (Ekstrem)
    })
    @DisplayName("Test isValidHarga, isValidStok, isValidStokMinimum, isValidPersentase, isValidKuantitas (Invalid)")
    void testInvalidNumericalValues(double harga, int stok, int stokMinimum, double persentase, int kuantitas) {
        assertFalse(ValidationUtils.isValidHarga(harga)); // Harga harus > 0
        assertFalse(ValidationUtils.isValidStok(stok)); // Stok harus >= 0
        assertFalse(ValidationUtils.isValidStokMinimum(stokMinimum)); // StokMinimum harus >= 0
        assertFalse(ValidationUtils.isValidPersentase(persentase)); // Persentase harus 0-100
        assertFalse(ValidationUtils.isValidKuantitas(kuantitas)); // Kuantitas harus > 0
    }

    // --- Pengujian Validasi Produk Lengkap ---
    @Nested
    @DisplayName("Test isValidProduk")
    class IsValidProdukTest {
        @Test
        @DisplayName("Produk Valid")
        void testProduk_Valid() {
            Produk produk = new Produk("PROD001", "Laptop", "Elektronik", 10000000, 10, 5);
            assertTrue(ValidationUtils.isValidProduk(produk));
        }

        @Test
        @DisplayName("Produk Invalid - Objek null")
        void testProduk_Invalid_Null() {
            assertFalse(ValidationUtils.isValidProduk(null));
        }

        @Test
        @DisplayName("Produk Invalid - Salah satu properti tidak valid")
        void testProduk_Invalid_Property() {
            // Kode tidak valid
            Produk produk = new Produk("A", "Laptop", "Elektronik", 10000000, 10, 5);
            assertFalse(ValidationUtils.isValidProduk(produk));

            // Harga tidak valid
            produk = new Produk("PROD001", "Laptop", "Elektronik", 0, 10, 5);
            assertFalse(ValidationUtils.isValidProduk(produk));

            // Stok negatif (walaupun sudah dicek di isValidStok, ini menguji branch ganda)
            produk = new Produk("PROD001", "Laptop", "Elektronik", 1000, -1, 5);
            assertFalse(ValidationUtils.isValidProduk(produk));
        }

        // Menguji Branch Stok dan Stok Minimum Negatif yang diperiksa ganda di isValidProduk
        @Test
        @DisplayName("Produk Invalid - Stok Negatif (Branch Ganda)")
        void testProduk_Invalid_StokNegatif_BranchGanda() {
            // Gunakan Mock agar properti lain valid, hanya stok yang diubah
            Produk produk = mock(Produk.class);
            when(produk.getKode()).thenReturn("PRD01");
            when(produk.getNama()).thenReturn("Produk A");
            when(produk.getKategori()).thenReturn("Kat A");
            when(produk.getHarga()).thenReturn(100.0);
            when(produk.getStok()).thenReturn(-5); // INVALID
            when(produk.getStokMinimum()).thenReturn(1);

            // Branch produk.getStok() >= 0 akan gagal (FALSE)
            assertFalse(ValidationUtils.isValidProduk(produk));
        }

        @Test
        @DisplayName("Produk Invalid - Stok Minimum Negatif (Branch Ganda)")
        void testProduk_Invalid_StokMinNegatif_BranchGanda() {
            // Gunakan Mock agar properti lain valid, hanya stok minimum yang diubah
            Produk produk = mock(Produk.class);
            when(produk.getKode()).thenReturn("PRD01");
            when(produk.getNama()).thenReturn("Produk A");
            when(produk.getKategori()).thenReturn("Kat A");
            when(produk.getHarga()).thenReturn(100.0);
            when(produk.getStok()).thenReturn(10);
            when(produk.getStokMinimum()).thenReturn(-5); // INVALID

            // Branch produk.getStokMinimum() >= 0 akan gagal (FALSE)
            assertFalse(ValidationUtils.isValidProduk(produk));
        }
    }

    // --- Pengujian Validasi Kategori ---
    @Nested
    @DisplayName("Test isValidKategori")
    class IsValidKategoriTest {
        @Test
        @DisplayName("Kategori Valid - Tanpa Deskripsi")
        void testKategori_Valid_NoDeskripsi() {
            Kategori kategori = new Kategori("KAT01", "Makanan", null);
            assertTrue(ValidationUtils.isValidKategori(kategori));
        }

        @Test
        @DisplayName("Kategori Valid - Dengan Deskripsi Maksimal")
        void testKategori_Valid_MaxDeskripsi() {
            String deskripsiMaks = "D".repeat(500);
            Kategori kategori = new Kategori("KAT01", "Makanan", deskripsiMaks);
            assertTrue(ValidationUtils.isValidKategori(kategori));
        }

        @Test
        @DisplayName("Kategori Invalid - Objek null")
        void testKategori_Invalid_Null() {
            assertFalse(ValidationUtils.isValidKategori(null));
        }

        @Test
        @DisplayName("Kategori Invalid - Kode tidak valid")
        void testKategori_Invalid_Kode() {
            Kategori kategori = new Kategori("A", "Makanan", "Deskripsi");
            assertFalse(ValidationUtils.isValidKategori(kategori));
        }

        @Test
        @DisplayName("Kategori Invalid - Nama tidak valid")
        void testKategori_Invalid_Nama() {
            Kategori kategori = new Kategori("KAT01", "A", "Deskripsi");
            assertFalse(ValidationUtils.isValidKategori(kategori));
        }

        @Test
        @DisplayName("Kategori Invalid - Deskripsi terlalu panjang")
        void testKategori_Invalid_LongDeskripsi() {
            String deskripsiPanjang = "D".repeat(501);
            Kategori kategori = new Kategori("KAT01", "Makanan", deskripsiPanjang);
            // Branch kategori.getDeskripsi().length() <= 500 akan gagal (FALSE)
            assertFalse(ValidationUtils.isValidKategori(kategori));
        }
    }
}