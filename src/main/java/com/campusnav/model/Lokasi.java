package com.campusnav.model;

import com.campusnav.exception.DataTidakValidException;
import java.util.regex.Pattern;

/**
 * Abstract superclass untuk seluruh entitas lokasi di kampus.
 * Menerapkan enkapsulasi ID dan nama serta memaksa subclass menyediakan
 * implementasi poliformik {@link #deskripsi()}.
 */
public abstract class Lokasi {

    private static final Pattern ATOM_ID_PATTERN = Pattern.compile("^[a-z][a-z0-9_]*$");

    private final String id;
    private String nama;

    /**
     * Menginisialisasi objek lokasi dengan validasi ID dan nama.
     *
     * @param id   identitas unik bertipe atom Prolog-safe (huruf kecil, angka, underscore)
     * @param nama nama lokasi yang mudah dibaca pengguna
     */
    protected Lokasi(String id, String nama) {
        this.id = validasiAtomId(id, "ID lokasi");
        setNama(nama);
    }

    /**
     * Memvalidasi bahwa string ID memenuhi konvensi atom Prolog-safe
     * ({@code ^[a-z][a-z0-9_]*$}) untuk mencegah duplikasi ambigu dan Prolog injection.
     *
     * @param nilai     nilai ID yang akan divalidasi
     * @param namaField label field untuk pesan error yang informatif
     * @return ID yang sudah dirapikan (trimmed)
     */
    public static String validasiAtomId(String nilai, String namaField) {
        if (nilai == null || nilai.trim().isEmpty()) {
            throw new DataTidakValidException(namaField + " tidak boleh kosong.");
        }
        String bersih = nilai.trim();
        if (!ATOM_ID_PATTERN.matcher(bersih).matches()) {
            throw new DataTidakValidException(
                    namaField + " '" + bersih + "' tidak valid. Gunakan huruf kecil awal, "
                            + "diikuti huruf kecil/angka/underscore (contoh: r_lab1, lobby_a).");
        }
        return bersih;
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    /**
     * Memperbarui nama lokasi setelah memastikan tidak kosong.
     *
     * @param nama nama baru lokasi
     */
    public final void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new DataTidakValidException("Nama lokasi tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    /**
     * Mengembalikan deskripsi terformat sesuai jenis lokasi masing-masing subclass.
     *
     * @return ringkasan deskripsi lokasi
     */
    public abstract String deskripsi();
}
