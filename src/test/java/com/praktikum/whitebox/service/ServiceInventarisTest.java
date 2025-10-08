package com.praktikum.whitebox.service;

import com.praktikum.whitebox.model.Produk;
import com.praktikum.whitebox.repository.RepositoryProduk;
import com.praktikum.whitebox.util.ValidationUtils; // **IMPOR DITAMBAHKAN**
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic; // **IMPOR DITAMBAHKAN**
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Test Service Inventaris dengan Mocking")
public class ServiceInventarisTest {

    @Mock
    private RepositoryProduk mockRepositoryProduk;

    private ServiceInventaris serviceInventaris;
    private Produk produkAktif;
    private Produk produkStokKosong;
    private Produk produkTidakAktif;

    @BeforeEach
    void setUp() {
        serviceInventaris = new ServiceInventaris(mockRepositoryProduk);

        // Produk aktif (stok 10)
        produkAktif = new Produk("PROD001", "Laptop Gaming", "Elektronik", 15000000, 10, 5);
        produkAktif.setAktif(true);

        // Produk stok kosong (stok 0)
        produkStokKosong = new Produk("PROD002", "Mouse", "Elektronik", 500000, 0, 2);
        produkStokKosong.setAktif(true);

        // Produk tidak aktif
        produkTidakAktif = new Produk("PROD003", "Keyboard", "Elektronik", 300000, 3, 1);
        produkTidakAktif.setAktif(false);
    }

    // ======================================================================
    // TAMBAH PRODUK (90% Instruction, 75% Branch)
    // ======================================================================

    @Test
    @DisplayName("Tambah produk berhasil - semua kondisi valid")
    void testTambahProdukBerhasil() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidProduk(any(Produk.class))).thenReturn(true);
            when(mockRepositoryProduk.cariByKode(produkAktif.getKode())).thenReturn(Optional.empty());
            when(mockRepositoryProduk.simpan(produkAktif)).thenReturn(true);

            assertTrue(serviceInventaris.tambahProduk(produkAktif));

            verify(mockRepositoryProduk).cariByKode(produkAktif.getKode());
            verify(mockRepositoryProduk).simpan(produkAktif);
        }
    }

    @Test
    @DisplayName("Tambah produk gagal - produk sudah ada")
    void testTambahProdukGagalSudahAda() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidProduk(any(Produk.class))).thenReturn(true);
            when(mockRepositoryProduk.cariByKode(produkAktif.getKode())).thenReturn(Optional.of(produkAktif));

            assertFalse(serviceInventaris.tambahProduk(produkAktif));

            verify(mockRepositoryProduk).cariByKode(produkAktif.getKode());
            verify(mockRepositoryProduk, never()).simpan(any(Produk.class));
        }
    }

    // NEW: Case gagal karena validasi awal (untuk 100% Branch Coverage)
    @Test
    @DisplayName("Tambah produk gagal - validasi produk tidak lolos")
    void testTambahProdukGagalValidasi() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidProduk(any(Produk.class))).thenReturn(false);

            assertFalse(serviceInventaris.tambahProduk(produkAktif));

            verify(mockRepositoryProduk, never()).cariByKode(anyString());
        }
    }

    // ======================================================================
    // HAPUS PRODUK (0% Coverage)
    // ======================================================================

    @Test
    @DisplayName("Hapus produk gagal - validasi kode tidak lolos")
    void testHapusProdukGagalValidasiKode() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(false);
            assertFalse(serviceInventaris.hapusProduk(" "));
            verify(mockRepositoryProduk, never()).cariByKode(anyString());
        }
    }

    @Test
    @DisplayName("Hapus produk gagal - produk tidak ditemukan")
    void testHapusProdukGagalTidakDitemukan() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(true);
            when(mockRepositoryProduk.cariByKode("K999")).thenReturn(Optional.empty());
            assertFalse(serviceInventaris.hapusProduk("K999"));
        }
    }

    @Test
    @DisplayName("Hapus produk gagal - stok masih ada")
    void testHapusProdukGagalStokMasihAda() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(true);
            when(mockRepositoryProduk.cariByKode(produkAktif.getKode())).thenReturn(Optional.of(produkAktif)); // Stok > 0
            assertFalse(serviceInventaris.hapusProduk(produkAktif.getKode()));
            verify(mockRepositoryProduk, never()).hapus(anyString());
        }
    }

    @Test
    @DisplayName("Hapus produk berhasil - stok kosong")
    void testHapusProdukBerhasil() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(true);
            when(mockRepositoryProduk.cariByKode(produkStokKosong.getKode())).thenReturn(Optional.of(produkStokKosong));
            when(mockRepositoryProduk.hapus(produkStokKosong.getKode())).thenReturn(true);
            assertTrue(serviceInventaris.hapusProduk(produkStokKosong.getKode()));
            verify(mockRepositoryProduk).hapus(produkStokKosong.getKode());
        }
    }

    // ======================================================================
    // CARI PRODUK BY KODE (0% Coverage)
    // ======================================================================

    @Test
    @DisplayName("Cari produk by kode gagal - validasi kode tidak lolos")
    void testCariProdukByKodeGagalValidasi() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(false);
            assertEquals(Optional.empty(), serviceInventaris.cariProdukByKode(" "));
        }
    }

    @Test
    @DisplayName("Cari produk by kode berhasil ditemukan")
    void testCariProdukByKodeDitemukan() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(true);
            when(mockRepositoryProduk.cariByKode(produkAktif.getKode())).thenReturn(Optional.of(produkAktif));
            assertTrue(serviceInventaris.cariProdukByKode(produkAktif.getKode()).isPresent());
        }
    }

    // ======================================================================
    // CARI PRODUK BY NAMA & KATEGORI (0% Coverage)
    // ======================================================================

    @Test
    @DisplayName("Cari produk by nama - panggil repository")
    void testCariProdukByNama() {
        List<Produk> expected = Collections.singletonList(produkAktif);
        when(mockRepositoryProduk.cariByNama("Laptop Gaming")).thenReturn(expected);
        assertEquals(expected, serviceInventaris.cariProdukByNama("Laptop Gaming"));
        verify(mockRepositoryProduk).cariByNama("Laptop Gaming");
    }

    @Test
    @DisplayName("Cari produk by kategori - panggil repository")
    void testCariProdukByKategori() {
        List<Produk> expected = Collections.singletonList(produkAktif);
        when(mockRepositoryProduk.cariByKategori("Elektronik")).thenReturn(expected);
        assertEquals(expected, serviceInventaris.cariProdukByKategori("Elektronik"));
        verify(mockRepositoryProduk).cariByKategori("Elektronik");
    }


    // ======================================================================
    // UPDATE STOK (0% Coverage)
    // ======================================================================

    @Test
    @DisplayName("Update stok gagal - validasi kode tidak lolos")
    void testUpdateStokGagalValidasiKode() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(false);
            assertFalse(serviceInventaris.updateStok(" ", 5));
        }
    }

    @Test
    @DisplayName("Update stok gagal - stok baru negatif")
    void testUpdateStokGagalStokNegatif() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(true);
            assertFalse(serviceInventaris.updateStok(produkAktif.getKode(), -1));
        }
    }

    @Test
    @DisplayName("Update stok gagal - produk tidak ditemukan")
    void testUpdateStokGagalTidakDitemukan() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(true);
            when(mockRepositoryProduk.cariByKode("K999")).thenReturn(Optional.empty());
            assertFalse(serviceInventaris.updateStok("K999", 5));
        }
    }

    @Test
    @DisplayName("Update stok berhasil")
    void testUpdateStokBerhasil() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(true);
            when(mockRepositoryProduk.cariByKode(produkAktif.getKode())).thenReturn(Optional.of(produkAktif));
            when(mockRepositoryProduk.updateStok(produkAktif.getKode(), 20)).thenReturn(true);
            assertTrue(serviceInventaris.updateStok(produkAktif.getKode(), 20));
        }
    }

    // ======================================================================
    // KELUAR STOK (90% Instruction, 60% Branch)
    // ======================================================================

    @Test
    @DisplayName("Keluar stok gagal - validasi kode tidak lolos")
    void testKeluarStokGagalValidasiKode() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(false);
            assertFalse(serviceInventaris.keluarStok(" ", 5));
        }
    }

    @Test
    @DisplayName("Keluar stok gagal - jumlah <= 0")
    void testKeluarStokGagalJumlahNol() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(true);
            assertFalse(serviceInventaris.keluarStok(produkAktif.getKode(), 0));
        }
    }

    @Test
    @DisplayName("Keluar stok gagal - produk tidak aktif")
    void testKeluarStokGagalProdukTidakAktif() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(true);
            when(mockRepositoryProduk.cariByKode(produkTidakAktif.getKode())).thenReturn(Optional.of(produkTidakAktif)); // Tidak Aktif
            assertFalse(serviceInventaris.keluarStok(produkTidakAktif.getKode(), 1));
        }
    }

    @Test
    @DisplayName("Keluar stok berhasil - stok mencukupi")
    void testKeluarStokBerhasil() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(true);
            when(mockRepositoryProduk.cariByKode(produkAktif.getKode())).thenReturn(Optional.of(produkAktif)); // Stok 10
            when(mockRepositoryProduk.updateStok(produkAktif.getKode(), 5)).thenReturn(true); // 10 - 5 = 5
            assertTrue(serviceInventaris.keluarStok(produkAktif.getKode(), 5));
            verify(mockRepositoryProduk).updateStok(produkAktif.getKode(), 5);
        }
    }

    // ======================================================================
    // MASUK STOK (0% Coverage)
    // ======================================================================

    @Test
    @DisplayName("Masuk stok gagal - validasi kode tidak lolos")
    void testMasukStokGagalValidasiKode() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(false);
            assertFalse(serviceInventaris.masukStok(" ", 5));
        }
    }

    @Test
    @DisplayName("Masuk stok gagal - jumlah <= 0")
    void testMasukStokGagalJumlahNol() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(true);
            assertFalse(serviceInventaris.masukStok(produkAktif.getKode(), 0));
        }
    }

    @Test
    @DisplayName("Masuk stok gagal - produk tidak ditemukan")
    void testMasukStokGagalTidakDitemukan() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(true);
            when(mockRepositoryProduk.cariByKode("K999")).thenReturn(Optional.empty());
            assertFalse(serviceInventaris.masukStok("K999", 5));
        }
    }

    @Test
    @DisplayName("Masuk stok gagal - produk tidak aktif")
    void testMasukStokGagalProdukTidakAktif() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(true);
            when(mockRepositoryProduk.cariByKode(produkTidakAktif.getKode())).thenReturn(Optional.of(produkTidakAktif)); // Tidak Aktif
            assertFalse(serviceInventaris.masukStok(produkTidakAktif.getKode(), 5));
        }
    }

    @Test
    @DisplayName("Masuk stok berhasil")
    void testMasukStokBerhasil() {
        try (MockedStatic<ValidationUtils> mockedValidation = mockStatic(ValidationUtils.class)) {
            mockedValidation.when(() -> ValidationUtils.isValidKodeProduk(anyString())).thenReturn(true);
            when(mockRepositoryProduk.cariByKode(produkAktif.getKode())).thenReturn(Optional.of(produkAktif)); // Stok 10
            when(mockRepositoryProduk.updateStok(produkAktif.getKode(), 15)).thenReturn(true); // 10 + 5 = 15
            assertTrue(serviceInventaris.masukStok(produkAktif.getKode(), 5));
        }
    }


    // ======================================================================
    // GET PRODUK STOK HABIS (0% Coverage)
    // ======================================================================

    @Test
    @DisplayName("Get produk stok habis")
    void testGetProdukStokHabis() {
        List<Produk> produkHabis = Collections.singletonList(produkStokKosong);
        when(mockRepositoryProduk.cariProdukStokHabis()).thenReturn(produkHabis);

        List<Produk> hasil = serviceInventaris.getProdukStokHabis();

        assertEquals(1, hasil.size());
        assertEquals(produkStokKosong.getKode(), hasil.get(0).getKode());
        verify(mockRepositoryProduk).cariProdukStokHabis();
    }

    // ======================================================================
    // HITUNG TOTAL STOK (0% Coverage)
    // ======================================================================

    @Test
    @DisplayName("Hitung total stok - hanya menghitung produk aktif")
    void testHitungTotalStok() {
        // Arrange
        Produk p1 = new Produk("P1", "A", "E", 100, 2, 1); p1.setAktif(true);
        Produk p2 = new Produk("P2", "B", "E", 50, 5, 2); p2.setAktif(true);
        Produk p3 = new Produk("P3", "C", "E", 30, 3, 1); p3.setAktif(false);

        List<Produk> semuaProduk = Arrays.asList(p1, p2, p3);
        when(mockRepositoryProduk.cariSemua()).thenReturn(semuaProduk);

        // Act
        int totalStok = serviceInventaris.hitungTotalStok();

        // Assert
        int expected = 2 + 5; // hanya produk aktif
        assertEquals(expected, totalStok);
        verify(mockRepositoryProduk).cariSemua();
    }

    // ======================================================================
    // TEST LAIN YANG SUDAH ADA
    // ======================================================================

    @Test
    @DisplayName("Hitung total nilai inventaris")
    void testHitungTotalNilaiInventaris() {
        // Arrange
        Produk produk1 = new Produk("PROD001", "Laptop", "Elektronik", 10000000, 2, 1); produk1.setAktif(true);
        Produk produk2 = new Produk("PROD002", "Mouse", "Elektronik", 500000, 5, 2); produk2.setAktif(true);
        Produk produkNonAktif = new Produk("PROD003", "Keyboard", "Elektronik", 300000, 3, 1); produkNonAktif.setAktif(false);

        List<Produk> semuaProduk = Arrays.asList(produk1, produk2, produkNonAktif);
        when(mockRepositoryProduk.cariSemua()).thenReturn(semuaProduk);
        // Act
        double totalNilai = serviceInventaris.hitungTotalNilaiInventaris();
        // Assert
        double expected = (10000000 * 2) + (500000 * 5); // hanya produk aktif
        assertEquals(expected, totalNilai, 0.001);
        verify(mockRepositoryProduk).cariSemua();
    }

    @Test
    @DisplayName("Get produk stok menipis")
    void testGetProdukStokMenipis() {
        Produk produkStokMenipis = new Produk("PROD002", "Mouse", "Elektronik", 500000, 3, 5); produkStokMenipis.setAktif(true);
        List<Produk> produkMenipis = Collections.singletonList(produkStokMenipis);
        when(mockRepositoryProduk.cariProdukStokMenipis()).thenReturn(produkMenipis);

        List<Produk> hasil = serviceInventaris.getProdukStokMenipis();

        assertEquals(1, hasil.size());
        assertEquals("PROD002", hasil.get(0).getKode());
        verify(mockRepositoryProduk).cariProdukStokMenipis();
    }
}