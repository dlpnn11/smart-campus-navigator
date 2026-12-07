package com.campusnav.exception;

/**
 * Exception terkontrol yang dilempar ketika lokasi atau ruang yang dicari
 * tidak terdaftar di repository sistem.
 */
public class LokasiTidakDitemukanException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Membuat instance exception dengan pesan ID atau lokasi yang tidak ditemukan.
     *
     * @param pesan penjelasan lokasi yang tidak ditemukan
     */
    public LokasiTidakDitemukanException(String pesan) {
        super(pesan);
    }
}
