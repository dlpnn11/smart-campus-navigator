package com.campusnav.model;

import com.campusnav.exception.DataTidakValidException;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Merepresentasikan ruang spesifik di dalam suatu gedung lengkap dengan
 * informasi lantai, fasilitas, dan aksesibilitas kursi roda.
 */
public class Ruang extends Lokasi implements Fasilitasable {

    private String gedungId;
    private int lantai;
    private final Set<String> fasilitas = new LinkedHashSet<>();
    private boolean aksesibel;

    /**
     * Membuat objek ruang baru.
     *
     * @param id        ID ruang unik (contoh: {@code r_lab1})
     * @param nama      nama ruang (contoh: {@code Lab Komputasi 1})
     * @param gedungId  ID gedung tempat ruang berada
     * @param lantai    nomor lantai (minimal 1)
     * @param fasilitas koleksi nama fasilitas (dinormalisasi ke huruf kecil atom)
     * @param aksesibel {@code true} jika dapat diakses pengguna kursi roda
     */
    public Ruang(
            String id,
            String nama,
            String gedungId,
            int lantai,
            Collection<String> fasilitas,
            boolean aksesibel) {
        super(id, nama);
        setGedungId(gedungId);
        setLantai(lantai);
        setFasilitas(fasilitas);
        this.aksesibel = aksesibel;
    }

    public String getGedungId() {
        return gedungId;
    }

    public final void setGedungId(String gedungId) {
        this.gedungId = Lokasi.validasiAtomId(gedungId, "ID gedung");
    }

    public int getLantai() {
        return lantai;
    }

    public final void setLantai(int lantai) {
        if (lantai < 1) {
            throw new DataTidakValidException("Nomor lantai harus minimal 1.");
        }
        this.lantai = lantai;
    }

    public boolean isAksesibel() {
        return aksesibel;
    }

    public void setAksesibel(boolean aksesibel) {
        this.aksesibel = aksesibel;
    }

    /**
     * Mengganti seluruh daftar fasilitas ruang dengan validasi format atom.
     *
     * @param daftarFasilitas koleksi fasilitas baru (boleh kosong, tidak boleh null)
     */
    public final void setFasilitas(Collection<String> daftarFasilitas) {
        if (daftarFasilitas == null) {
            throw new DataTidakValidException("Daftar fasilitas tidak boleh null.");
        }
        this.fasilitas.clear();
        for (String f : daftarFasilitas) {
            tambahFasilitas(f);
        }
    }

    /**
     * Menambahkan satu fasilitas dengan normalisasi spasi menjadi underscore.
     *
     * @param namaFasilitas nama fasilitas yang ditambahkan
     */
    public final void tambahFasilitas(String namaFasilitas) {
        if (namaFasilitas == null || namaFasilitas.trim().isEmpty()) {
            throw new DataTidakValidException("Nama fasilitas tidak boleh kosong.");
        }
        String normal = namaFasilitas.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        Lokasi.validasiAtomId(normal, "Nama fasilitas");
        this.fasilitas.add(normal);
    }

    @Override
    public boolean memilikiFasilitas(String target) {
        if (target == null || target.trim().isEmpty()) {
            return false;
        }
        String normal = target.trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        return fasilitas.contains(normal);
    }

    @Override
    public Set<String> getFasilitas() {
        return Collections.unmodifiableSet(fasilitas);
    }

    @Override
    public String deskripsi() {
        String status = aksesibel ? "Aksesibel" : "Tidak Aksesibel";
        String daftar = fasilitas.isEmpty() ? "-" : String.join(", ", fasilitas);
        return String.format(
                "%s | %s | Gedung %s | Lantai %d | %s | Fasilitas: [%s]",
                getId(), getNama(), gedungId, lantai, status, daftar);
    }
}
