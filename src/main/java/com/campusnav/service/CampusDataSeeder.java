package com.campusnav.service;

import com.campusnav.model.Gedung;
import com.campusnav.model.Koneksi;
import com.campusnav.model.Ruang;
import com.campusnav.model.TitikNavigasi;
import java.util.List;

/**
 * Pengisi data awal kampus yang diselaraskan persis dengan skenario dan fakta
 * pada rancangan Kelompok 8 (Pertemuan 12) dan {@code prolog/kb.pl}.
 */
public final class CampusDataSeeder {

    private CampusDataSeeder() {
    }

    /**
     * Memuat data default gedung, titik navigasi, ruang, dan koneksi jalur.
     *
     * @param service instance {@link NavigatorService} tujuan
     */
    public static void muatDataAwal(NavigatorService service) {
        // 1. Gedung
        service.tambahGedung(new Gedung("gd_a", "Gedung A", 3));
        service.tambahGedung(new Gedung("gd_b", "Gedung B", 3));
        service.tambahGedung(new Gedung("gd_c", "Gedung C", 4));

        // 2. Titik navigasi (lobi & koridor)
        service.tambahTitikNavigasi(new TitikNavigasi("lobby_a", "Lobi Gedung A", "lobi", true));
        service.tambahTitikNavigasi(new TitikNavigasi("lobby_b", "Lobi Gedung B", "lobi", true));
        service.tambahTitikNavigasi(new TitikNavigasi("lobby_c", "Lobi Gedung C", "lobi", true));
        service.tambahTitikNavigasi(
                new TitikNavigasi("koridor_ab", "Koridor Penghubung A-B-C (Ramp)", "koridor", true));
        service.tambahTitikNavigasi(
                new TitikNavigasi("koridor_ac", "Koridor Pintas A-C (Tangga)", "koridor", false));

        // 3. Ruang
        service.tambahRuang(new Ruang(
                "r_a101", "Ruang A101", "gd_a", 1,
                List.of("proyektor", "ac", "papan_tulis"), true));
        service.tambahRuang(new Ruang(
                "r_b201", "Ruang B201", "gd_b", 2,
                List.of("proyektor", "ac", "wifi"), true));
        service.tambahRuang(new Ruang(
                "r_c301", "Ruang C301", "gd_c", 3,
                List.of("proyektor", "ac", "sound_system"), true));
        service.tambahRuang(new Ruang(
                "r_lab1", "Lab Komputasi 1", "gd_b", 1,
                List.of("komputer", "ac", "wifi"), true));
        service.tambahRuang(new Ruang(
                "r_lab2", "Lab Jaringan 2", "gd_c", 2,
                List.of("komputer", "proyektor", "wifi"), false));

        // 4. Koneksi jalur (menit tempuh)
        service.tambahKoneksi(new Koneksi("lobby_a", "r_a101", 2));
        service.tambahKoneksi(new Koneksi("lobby_a", "koridor_ab", 4));
        service.tambahKoneksi(new Koneksi("koridor_ab", "lobby_b", 3));
        service.tambahKoneksi(new Koneksi("lobby_b", "r_lab1", 2));
        service.tambahKoneksi(new Koneksi("lobby_b", "r_b201", 3));
        service.tambahKoneksi(new Koneksi("koridor_ab", "lobby_c", 6));
        service.tambahKoneksi(new Koneksi("lobby_c", "r_c301", 4));
        service.tambahKoneksi(new Koneksi("lobby_a", "koridor_ac", 5));
        service.tambahKoneksi(new Koneksi("koridor_ac", "lobby_c", 4));
        service.tambahKoneksi(new Koneksi("lobby_c", "r_lab2", 3));
    }
}
