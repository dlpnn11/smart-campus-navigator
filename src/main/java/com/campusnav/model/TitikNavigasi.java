package com.campusnav.model;

/**
 * Merepresentasikan titik penghubung navigasi non-ruang seperti lobi atau koridor
 * beserta status aksesibilitas kursi rodanya.
 */
public class TitikNavigasi extends Lokasi {

    private final String jenis;
    private boolean aksesibel;

    /**
     * Membuat titik navigasi baru.
     *
     * @param id        ID titik (contoh: {@code lobby_a}, {@code koridor_ab})
     * @param nama      nama deskriptif titik navigasi
     * @param jenis     kategori titik (atom, misalnya {@code lobi} atau {@code koridor})
     * @param aksesibel apakah titik dapat dilewati pengguna kursi roda
     */
    public TitikNavigasi(String id, String nama, String jenis, boolean aksesibel) {
        super(id, nama);
        this.jenis = Lokasi.validasiAtomId(jenis, "Jenis titik navigasi");
        this.aksesibel = aksesibel;
    }

    public String getJenis() {
        return jenis;
    }

    public boolean isAksesibel() {
        return aksesibel;
    }

    public void setAksesibel(boolean aksesibel) {
        this.aksesibel = aksesibel;
    }

    @Override
    public String deskripsi() {
        String status = aksesibel ? "Aksesibel" : "Tidak Aksesibel (Tangga)";
        return String.format("[Titik:%s] %s | %s | %s", jenis, getId(), getNama(), status);
    }
}
