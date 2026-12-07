package com.campusnav.model;

import com.campusnav.exception.DataTidakValidException;

/**
 * Merepresentasikan bangunan gedung di kampus beserta jumlah lantainya.
 */
public class Gedung extends Lokasi {

    private int jumlahLantai;

    /**
     * Membuat data gedung baru.
     *
     * @param id           ID gedung (contoh: {@code gd_a})
     * @param nama         nama gedung (contoh: {@code Gedung A})
     * @param jumlahLantai jumlah total lantai (minimal 1)
     */
    public Gedung(String id, String nama, int jumlahLantai) {
        super(id, nama);
        setJumlahLantai(jumlahLantai);
    }

    public int getJumlahLantai() {
        return jumlahLantai;
    }

    public final void setJumlahLantai(int jumlahLantai) {
        if (jumlahLantai < 1) {
            throw new DataTidakValidException("Jumlah lantai gedung harus minimal 1.");
        }
        this.jumlahLantai = jumlahLantai;
    }

    @Override
    public String deskripsi() {
        return String.format("[Gedung] %s | %s | %d Lantai", getId(), getNama(), jumlahLantai);
    }
}
