package com.campusnav.exception;

/**
 * Exception terkontrol yang dilempar ketika input atau data domain melanggar
 * aturan bisnis (misalnya ID ganda, nama kosong, atau format atom tidak valid).
 */
public class DataTidakValidException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Membuat instance exception dengan pesan kesalahan yang jelas.
     *
     * @param pesan penjelasan penyebab kesalahan validasi data
     */
    public DataTidakValidException(String pesan) {
        super(pesan);
    }
}
