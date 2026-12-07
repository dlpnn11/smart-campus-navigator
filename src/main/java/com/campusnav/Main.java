package com.campusnav;

import com.campusnav.exception.DataTidakValidException;
import com.campusnav.exception.LokasiTidakDitemukanException;
import com.campusnav.model.Ruang;
import com.campusnav.service.CampusDataSeeder;
import com.campusnav.service.NavigatorService;
import com.campusnav.service.PrologBridge;
import com.campusnav.util.InputValidator;
import com.campusnav.util.RouteResult;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Entry point CLI aplikasi Smart Campus Navigator (Kelompok 8).
 * Menggabungkan manajemen data Java 17 dengan mesin penalaran rute SWI-Prolog.
 */
public class Main {

    private static final Path DEFAULT_KB_PATH = Path.of("prolog", "kb.pl");

    public static void main(String[] args) {
        PrologBridge bridge = new PrologBridge(DEFAULT_KB_PATH);
        NavigatorService service = new NavigatorService(bridge);
        CampusDataSeeder.muatDataAwal(service);
        service.sinkronkanProlog();

        try (Scanner scanner = new Scanner(System.in)) {
            InputValidator input = new InputValidator(scanner);
            cetakHeader(bridge);

            boolean berjalan = true;
            while (berjalan) {
                cetakMenuUtama();
                int pilihan = input.bacaAngka("Pilih menu [1-6]: ", 1, 6);
                switch (pilihan) {
                    case 1 -> menuKelolaRuang(service, input);
                    case 2 -> menuCariFilterRuang(service, input);
                    case 3 -> menuCariRute(service, input);
                    case 4 -> menuRekomendasiRuang(service, input);
                    case 5 -> menuRingkasanDanSinkron(service);
                    case 6 -> {
                        berjalan = false;
                        System.out.println("Terima kasih telah menggunakan Smart Campus Navigator.");
                    }
                    default -> System.out.println("Pilihan tidak dikenali.");
                }
            }
        }
    }

    private static void cetakHeader(PrologBridge bridge) {
        System.out.println("============================================================");
        System.out.println("        SMART CAMPUS NAVIGATOR - KELOMPOK 8 (JAVA + PROLOG) ");
        System.out.println("============================================================");
        if (bridge.isSwiplAvailable()) {
            System.out.println("[OK] SWI-Prolog terdeteksi. Mode integrasi otomatis aktif.");
        } else {
            System.out.println("[INFO] SWI-Prolog belum ditemukan di PATH.");
            System.out.println("       Menu cari rute akan menampilkan query Prolog siap pakai.");
        }
    }

    private static void cetakMenuUtama() {
        System.out.println("\n--- MENU UTAMA ---");
        System.out.println("1. Kelola Data Ruang (Tambah / Ubah / Hapus / Daftar)");
        System.out.println("2. Cari & Filter Ruang");
        System.out.println("3. Cari Rute Antar Lokasi (Penalaran SWI-Prolog)");
        System.out.println("4. Rekomendasi Ruang Berdasarkan Daftar Fasilitas");
        System.out.println("5. Lihat Semua Lokasi (Polimorfisme) & Sinkronkan Prolog");
        System.out.println("6. Keluar");
    }

    private static void menuKelolaRuang(NavigatorService service, InputValidator input) {
        System.out.println("\n--- KELOLA DATA RUANG (J1) ---");
        System.out.println("1. Lihat daftar ruang");
        System.out.println("2. Tambah ruang baru");
        System.out.println("3. Ubah data ruang");
        System.out.println("4. Hapus ruang");
        System.out.println("5. Kembali");
        int sub = input.bacaAngka("Pilih aksi [1-5]: ", 1, 5);

        try {
            switch (sub) {
                case 1 -> service.semuaRuang().forEach(r -> System.out.println(" - " + r.deskripsi()));
                case 2 -> {
                    System.out.print("Gedung tersedia: ");
                    service.semuaGedung().forEach(g -> System.out.print(g.getId() + " "));
                    System.out.println();
                    String id = input.bacaAtomId("ID Ruang (contoh r_d101): ");
                    String nama = input.bacaTeksTidakKosong("Nama Ruang: ");
                    String gedungId = input.bacaAtomId("ID Gedung (contoh gd_a): ");
                    int lantai = input.bacaAngka("Nomor Lantai: ", 1, 50);
                    Set<String> fasilitas = parseDaftarFasilitas(
                            input.bacaTeksOpsional("Fasilitas (pisahkan koma, mis. proyektor,ac): "));
                    boolean aksesibel = input.bacaYaTidak("Apakah aksesibel untuk kursi roda?");

                    service.tambahRuang(new Ruang(id, nama, gedungId, lantai, fasilitas, aksesibel));
                    service.sinkronkanProlog();
                    System.out.println("[BERHASIL] Ruang ditambahkan dan disinkronkan ke prolog/kb.pl.");
                }
                case 3 -> {
                    String id = input.bacaAtomId("ID Ruang yang akan diubah: ");
                    String nama = input.bacaTeksTidakKosong("Nama Ruang baru: ");
                    String gedungId = input.bacaAtomId("ID Gedung baru: ");
                    int lantai = input.bacaAngka("Nomor Lantai baru: ", 1, 50);
                    Set<String> fasilitas = parseDaftarFasilitas(
                            input.bacaTeksOpsional("Fasilitas baru (pisahkan koma): "));
                    boolean aksesibel = input.bacaYaTidak("Apakah aksesibel untuk kursi roda?");

                    service.ubahRuang(id, nama, gedungId, lantai, fasilitas, aksesibel);
                    service.sinkronkanProlog();
                    System.out.println("[BERHASIL] Data ruang diperbarui dan disinkronkan ke prolog/kb.pl.");
                }
                case 4 -> {
                    String id = input.bacaAtomId("ID Ruang yang akan dihapus: ");
                    Ruang dihapus = service.hapusRuang(id);
                    service.sinkronkanProlog();
                    System.out.println("[BERHASIL] Ruang '" + dihapus.getNama() + "' dihapus.");
                }
                case 5 -> {
                    // Kembali ke menu utama
                }
                default -> System.out.println("Aksi tidak valid.");
            }
        } catch (DataTidakValidException | LokasiTidakDitemukanException e) {
            System.out.println("[DITOLAK] " + e.getMessage());
        }
    }

    private static void menuCariFilterRuang(NavigatorService service, InputValidator input) {
        System.out.println("\n--- CARI & FILTER RUANG (J2) ---");
        String keyword = input.bacaTeksOpsional("Kata kunci nama/ID (kosongkan jika semua): ");
        String fasilitas = input.bacaTeksOpsional("Filter fasilitas (kosongkan jika semua): ");
        boolean aksesibel = input.bacaYaTidak("Hanya ruang aksesibel kursi roda?");

        List<Ruang> hasil = service.cariRuang(keyword, fasilitas, aksesibel);
        if (hasil.isEmpty()) {
            System.out.println("Ruang tidak ditemukan.");
            return;
        }
        System.out.println("Ditemukan " + hasil.size() + " ruang:");
        hasil.forEach(r -> System.out.println(" - " + r.deskripsi()));
    }

    private static void menuCariRute(NavigatorService service, InputValidator input) {
        System.out.println("\n--- CARI RUTE KAMPUS VIA SWI-PROLOG (J3) ---");
        System.out.println("Titik navigasi tersedia: " + service.semuaTitikNavigasi().stream()
                .map(t -> t.getId() + " (" + t.getNama() + ")")
                .collect(Collectors.joining(", ")));
        System.out.println("Ruang tersedia: " + service.semuaRuang().stream()
                .map(Ruang::getId)
                .collect(Collectors.joining(", ")));

        try {
            String asal = input.bacaAtomId("ID Lokasi Asal: ");
            String tujuan = input.bacaAtomId("ID Lokasi Tujuan: ");
            boolean hanyaAksesibel = input.bacaYaTidak("Hanya gunakan jalur aksesibel kursi roda?");

            Optional<List<RouteResult>> hasilOpt = service.cariRute(asal, tujuan, hanyaAksesibel);
            if (hasilOpt.isEmpty()) {
                System.out.println("[INFO] SWI-Prolog tidak tersedia di mesin ini.");
                System.out.println("Jalankan query berikut di SWI-Prolog (consult 'prolog/kb.pl'):");
                System.out.println("  ?- " + service.getPrologBridge().buatManualQuery(asal, tujuan, hanyaAksesibel));
                return;
            }

            List<RouteResult> ruteList = hasilOpt.get();
            if (ruteList.isEmpty()) {
                System.out.println("Jalur tidak ditemukan.");
                return;
            }
            System.out.println("Ditemukan " + ruteList.size() + " alternatif rute:");
            for (int i = 0; i < ruteList.size(); i++) {
                System.out.printf(" %d. %s%n", i + 1, ruteList.get(i).formatReadable(service::resolveNamaLokasi));
            }
        } catch (DataTidakValidException | LokasiTidakDitemukanException | IllegalStateException e) {
            System.out.println("[GAGAL] " + e.getMessage());
        }
    }

    private static void menuRekomendasiRuang(NavigatorService service, InputValidator input) {
        System.out.println("\n--- REKOMENDASI RUANG MULTI-FASILITAS (J4) ---");
        String raw = input.bacaTeksTidakKosong("Masukkan fasilitas dibutuhkan (pisahkan koma, mis. proyektor,ac): ");
        Set<String> diminta = parseDaftarFasilitas(raw);
        boolean hanyaAksesibel = input.bacaYaTidak("Hanya ruang aksesibel kursi roda?");

        try {
            List<Ruang> hasil = service.rekomendasiRuang(diminta, hanyaAksesibel);
            if (hasil.isEmpty()) {
                System.out.println("Tidak ada ruang yang memenuhi seluruh fasilitas tersebut.");
                return;
            }
            System.out.println("Rekomendasi ruang (urut gedung & lantai):");
            hasil.forEach(r -> System.out.println(" - " + r.deskripsi()));
        } catch (DataTidakValidException e) {
            System.out.println("[DITOLAK] " + e.getMessage());
        }
    }

    private static void menuRingkasanDanSinkron(NavigatorService service) {
        System.out.println("\n--- RINGKASAN SEMUA LOKASI (POLIMORFISME) ---");
        service.ambilSemuaDeskripsiLokasi().forEach(d -> System.out.println(" * " + d));
        service.sinkronkanProlog();
        System.out.println("\n[OK] Fakta pada " + service.getPrologBridge().getKbPath() + " telah disinkronkan.");
    }

    private static Set<String> parseDaftarFasilitas(String teks) {
        if (teks == null || teks.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(teks.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
