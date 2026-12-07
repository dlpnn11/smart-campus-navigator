package com.campusnav.util;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Merepresentasikan satu alternatif rute hasil penalaran SWI-Prolog.
 *
 * @param jalur      daftar berurutan ID lokasi dari asal hingga tujuan
 * @param totalMenit total estimasi waktu tempuh dalam menit
 */
public record RouteResult(List<String> jalur, int totalMenit) {

    public RouteResult {
        jalur = List.copyOf(jalur);
    }

    /**
     * Memformat rute menjadi string yang mudah dibaca manusia menggunakan pemeta ID ke nama.
     *
     * @param resolver fungsi pemeta ID lokasi ke nama tampilan
     * @return teks rute lengkap beserta durasi menit
     */
    public String formatReadable(Function<String, String> resolver) {
        String rantai = jalur.stream()
                .map(id -> {
                    String nama = resolver.apply(id);
                    return nama.equals(id) ? id : nama + " (" + id + ")";
                })
                .collect(Collectors.joining(" -> "));
        return rantai + " [" + totalMenit + " menit]";
    }
}
