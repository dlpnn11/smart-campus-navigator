package com.campusnav.model;

import com.campusnav.exception.DataTidakValidException;

/**
 * Merepresentasikan satu segmen jalur antar dua titik lokasi beserta waktu tempuhnya.
 *
 * @param asal   ID lokasi awal
 * @param tujuan ID lokasi tujuan
 * @param menit  estimasi waktu tempuh berjalan dalam satuan menit (&gt; 0)
 */
public record Koneksi(String asal, String tujuan, int menit) {

    public Koneksi {
        asal = Lokasi.validasiAtomId(asal, "ID asal koneksi");
        tujuan = Lokasi.validasiAtomId(tujuan, "ID tujuan koneksi");
        if (asal.equals(tujuan)) {
            throw new DataTidakValidException("Koneksi asal dan tujuan tidak boleh sama: " + asal);
        }
        if (menit <= 0) {
            throw new DataTidakValidException("Waktu tempuh koneksi harus lebih dari 0 menit.");
        }
    }
}
