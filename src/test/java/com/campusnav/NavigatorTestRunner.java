package com.campusnav;

import com.campusnav.exception.DataTidakValidException;
import com.campusnav.exception.LokasiTidakDitemukanException;
import com.campusnav.model.Ruang;
import com.campusnav.service.CampusDataSeeder;
import com.campusnav.service.NavigatorService;
import com.campusnav.service.PrologBridge;
import com.campusnav.util.RouteResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Runner pengujian otomatis untuk seluruh modul Java Smart Campus Navigator
 * serta integrasinya dengan SWI-Prolog (minimal 5 uji Java terpenuhi: 11 skenario).
 */
public final class NavigatorTestRunner {

    private static int lulus = 0;
    private static int gagal = 0;

    private NavigatorTestRunner() {
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== Memulai Pengujian Java (Smart Campus Navigator) ===");

        jalankan("01_tambah_ruang_sukses", NavigatorTestRunner::testTambahRuangSukses);
        jalankan("02_tolak_id_duplikat", NavigatorTestRunner::testTolakIdDuplikat);
        jalankan("03_tolak_nama_kosong_dan_injeksi_atom", NavigatorTestRunner::testTolakNamaKosongDanIdInvalid);
        jalankan("04_ubah_dan_hapus_ruang", NavigatorTestRunner::testUbahDanHapusRuang);
        jalankan("05_cari_filter_ruang_skenario_stage3", NavigatorTestRunner::testCariFilterRuangStage3Scenario);
        jalankan("06_cari_ruang_tidak_ditemukan", NavigatorTestRunner::testCariRuangTidakDitemukan);
        jalankan("07_rekomendasi_multi_fasilitas_urut_gedung_lantai", NavigatorTestRunner::testRekomendasiMultiFasilitas);
        jalankan("08_validasi_rute_menolak_id_tidak_terdaftar", NavigatorTestRunner::testValidasiRuteMenolakIdTidakTerdaftar);
        jalankan("09_polimorfisme_daftar_lokasi", NavigatorTestRunner::testPolimorfismeDaftarLokasi);
        jalankan("10_integrasi_prolog_rute_dan_aksesibilitas", NavigatorTestRunner::testIntegrasiPrologRuteDanAksesibilitas);
        jalankan("11_ekspor_sinkronisasi_kb_prolog", NavigatorTestRunner::testEksporSinkronisasiKbProlog);

        System.out.printf("%nRingkasan Java Test: %d LULUS, %d GAGAL%n", lulus, gagal);
        if (gagal > 0) {
            System.exit(1);
        }
    }

    private static NavigatorService buatServiceBaru() {
        PrologBridge bridge = new PrologBridge(Path.of("prolog", "kb.pl"));
        NavigatorService service = new NavigatorService(bridge);
        CampusDataSeeder.muatDataAwal(service);
        return service;
    }

    private static void jalankan(String nama, TestCase tc) {
        try {
            tc.run();
            lulus++;
            System.out.println("[PASS] " + nama);
        } catch (Throwable t) {
            gagal++;
            System.out.println("[FAIL] " + nama + " -> " + t.getMessage());
        }
    }

    private static void assertTrue(boolean kondisi, String pesan) {
        if (!kondisi) {
            throw new AssertionError(pesan);
        }
    }

    private static void assertEquals(Object expected, Object actual, String pesan) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError(pesan + " | Expected: " + expected + ", Actual: " + actual);
        }
    }

    private static void testTambahRuangSukses() {
        NavigatorService service = buatServiceBaru();
        service.tambahRuang(new Ruang("r_a202", "Ruang Seminar A202", "gd_a", 2, List.of("proyektor", "ac"), true));
        List<Ruang> hasil = service.cariRuang("Seminar", "", null);
        assertEquals(1, hasil.size(), "Ruang baru harus ditemukan.");
        assertEquals("r_a202", hasil.get(0).getId(), "ID ruang harus cocok.");
    }

    private static void testTolakIdDuplikat() {
        NavigatorService service = buatServiceBaru();
        boolean ditolak = false;
        try {
            service.tambahRuang(new Ruang("r_lab1", "Lab Duplikat", "gd_b", 1, List.of("komputer"), true));
        } catch (DataTidakValidException e) {
            ditolak = true;
        }
        assertTrue(ditolak, "ID ganda harus ditolak dengan DataTidakValidException.");
    }

    private static void testTolakNamaKosongDanIdInvalid() {
        NavigatorService service = buatServiceBaru();
        boolean namaKosongDitolak = false;
        try {
            service.tambahRuang(new Ruang("r_baru1", "   ", "gd_a", 1, List.of("ac"), true));
        } catch (DataTidakValidException e) {
            namaKosongDitolak = true;
        }
        assertTrue(namaKosongDitolak, "Nama ruang kosong harus ditolak.");

        boolean injeksiDitolak = false;
        try {
            service.tambahRuang(new Ruang("r_a101), halt.", "Ruang Jahat", "gd_a", 1, List.of("ac"), true));
        } catch (DataTidakValidException e) {
            injeksiDitolak = true;
        }
        assertTrue(injeksiDitolak, "ID berbahaya (Prolog injection) harus ditolak.");
    }

    private static void testUbahDanHapusRuang() {
        NavigatorService service = buatServiceBaru();
        service.ubahRuang("r_a101", "Ruang A101 Renovasi", "gd_a", 2, List.of("proyektor", "wifi"), true);
        List<Ruang> updated = service.cariRuang("Renovasi", "wifi", true);
        assertEquals(1, updated.size(), "Perubahan nama dan fasilitas harus tersimpan.");

        Ruang terhapus = service.hapusRuang("r_a101");
        assertEquals("r_a101", terhapus.getId(), "Ruang terhapus harus dikembalikan.");

        boolean errorSaatHapusUlang = false;
        try {
            service.hapusRuang("r_a101");
        } catch (LokasiTidakDitemukanException e) {
            errorSaatHapusUlang = true;
        }
        assertTrue(errorSaatHapusUlang, "Menghapus ID yang sudah tidak ada harus melempar LokasiTidakDitemukanException.");
    }

    private static void testCariFilterRuangStage3Scenario() {
        NavigatorService service = buatServiceBaru();
        List<Ruang> hasil = service.cariRuang("Lab", "komputer", true);
        assertEquals(1, hasil.size(), "Hanya r_lab1 yang memenuhi keyword Lab + komputer + aksesibel.");
        assertEquals("r_lab1", hasil.get(0).getId(), "Harus menghasilkan r_lab1.");
    }

    private static void testCariRuangTidakDitemukan() {
        NavigatorService service = buatServiceBaru();
        List<Ruang> hasil = service.cariRuang("AuditoriumKhayalan", "", true);
        assertTrue(hasil.isEmpty(), "Pencarian kata kunci tidak ada harus menghasilkan list kosong.");
    }

    private static void testRekomendasiMultiFasilitas() {
        NavigatorService service = buatServiceBaru();
        List<Ruang> hasil = service.rekomendasiRuang(Set.of("proyektor", "ac"), true);
        assertEquals(3, hasil.size(), "Tiga ruang aksesibel memiliki proyektor dan ac.");
        assertEquals("r_a101", hasil.get(0).getId(), "Urutan ke-1 harus gd_a lantai 1 (r_a101).");
        assertEquals("r_b201", hasil.get(1).getId(), "Urutan ke-2 harus gd_b lantai 2 (r_b201).");
        assertEquals("r_c301", hasil.get(2).getId(), "Urutan ke-3 harus gd_c lantai 3 (r_c301).");
    }

    private static void testValidasiRuteMenolakIdTidakTerdaftar() {
        NavigatorService service = buatServiceBaru();
        boolean ditolak = false;
        try {
            service.cariRute("lobby_a", "r_x999", true);
        } catch (LokasiTidakDitemukanException e) {
            ditolak = true;
        }
        assertTrue(ditolak, "ID tujuan tidak terdaftar harus melempar LokasiTidakDitemukanException.");
    }

    private static void testPolimorfismeDaftarLokasi() {
        NavigatorService service = buatServiceBaru();
        List<String> deskripsi = service.ambilSemuaDeskripsiLokasi();
        assertTrue(deskripsi.stream().anyMatch(s -> s.startsWith("[Gedung]")), "Harus memuat deskripsi Gedung.");
        assertTrue(deskripsi.stream().anyMatch(s -> s.startsWith("[Titik:")), "Harus memuat deskripsi TitikNavigasi.");
        assertTrue(deskripsi.stream().anyMatch(s -> s.startsWith("r_lab1 | Lab Komputasi 1")), "Harus memuat deskripsi Ruang.");
    }

    private static void testIntegrasiPrologRuteDanAksesibilitas() {
        NavigatorService service = buatServiceBaru();
        if (!service.getPrologBridge().isSwiplAvailable()) {
            System.out.println("       [SKIP-PARTIAL] swipl tidak terpasang; hanya validasi titik yang dicek.");
            service.validasiTitikRute("lobby_a", "r_c301");
            return;
        }

        // Mode semua rute: harus menemukan jalur 13 menit (koridor_ac) dan 14 menit (koridor_ab)
        Optional<List<RouteResult>> semua = service.cariRute("lobby_a", "r_c301", false);
        assertTrue(semua.isPresent() && semua.get().size() >= 2, "Harus ada minimal 2 alternatif rute ke r_c301.");
        assertEquals(13, semua.get().get(0).totalMenit(), "Rute tercepat non-aksesibel adalah 13 menit.");

        // Mode aksesibel: jalur via koridor_ac (13 menit) harus gugur, tersisa 14 menit saja
        Optional<List<RouteResult>> aksesibel = service.cariRute("lobby_a", "r_c301", true);
        assertTrue(aksesibel.isPresent() && aksesibel.get().size() == 1, "Hanya 1 rute aksesibel ke r_c301.");
        assertEquals(14, aksesibel.get().get(0).totalMenit(), "Durasi rute aksesibel ke r_c301 adalah 14 menit.");

        // Skenario Stage 5 LKM M12: lobby_a -> r_lab1 = 9 menit
        Optional<List<RouteResult>> keLab1 = service.cariRute("lobby_a", "r_lab1", true);
        assertTrue(keLab1.isPresent() && keLab1.get().size() == 1, "Harus ada 1 rute aksesibel ke r_lab1.");
        assertEquals(9, keLab1.get().get(0).totalMenit(), "Durasi rute aksesibel ke r_lab1 adalah 9 menit.");

        // Tujuan tidak aksesibel (r_lab2) dalam mode aksesibel mengembalikan list kosong tanpa error
        Optional<List<RouteResult>> keLab2 = service.cariRute("lobby_a", "r_lab2", true);
        assertTrue(keLab2.isPresent() && keLab2.get().isEmpty(), "r_lab2 tidak aksesibel harus menghasilkan rute kosong.");
    }

    private static void testEksporSinkronisasiKbProlog() throws Exception {
        Path tempKb = Files.createTempFile("campus_nav_test_", ".pl");
        try {
            PrologBridge bridge = new PrologBridge(tempKb);
            NavigatorService service = new NavigatorService(bridge);
            CampusDataSeeder.muatDataAwal(service);
            service.tambahRuang(new Ruang("r_d404", "Ruang Uji D404", "gd_c", 4, List.of("proyektor", "wifi"), true));
            service.sinkronkanProlog();

            String konten = Files.readString(tempKb);
            assertTrue(konten.contains("ruang(r_d404, 'Ruang Uji D404', gd_c, 4)."), "Fakta ruang baru harus terekspor.");
            assertTrue(konten.contains("aksesibel(r_d404)."), "Fakta aksesibel ruang baru harus terekspor.");
        } finally {
            Files.deleteIfExists(tempKb);
        }
    }

    @FunctionalInterface
    private interface TestCase {
        void run() throws Exception;
    }
}
