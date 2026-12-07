package com.campusnav.model;

import java.util.Set;

/**
 * Kontrak bagi entitas kampus yang memiliki daftar fasilitas.
 * Dipisahkan dari hierarki {@link Lokasi} agar kemampuan memiliki fasilitas
 * bersifat modular dan dapat diterapkan ke tipe lokasi lain di masa depan.
 */
public interface Fasilitasable {

    /**
     * Mengecek apakah lokasi memiliki fasilitas tertentu (case-insensitive).
     *
     * @param fasilitas nama fasilitas yang dicek
     * @return {@code true} jika fasilitas tersedia
     */
    boolean memilikiFasilitas(String fasilitas);

    /**
     * Mengembalikan himpunan fasilitas yang dimiliki secara read-only.
     *
     * @return set nama fasilitas
     */
    Set<String> getFasilitas();
}
