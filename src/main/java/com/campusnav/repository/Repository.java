package com.campusnav.repository;

import com.campusnav.exception.DataTidakValidException;
import com.campusnav.exception.LokasiTidakDitemukanException;
import com.campusnav.model.Lokasi;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Penyimpanan generik berbasis ID untuk entitas turunan {@link Lokasi}.
 * Menjaga keunikan ID dan mempertahankan urutan penyisipan data.
 *
 * @param <T> tipe lokasi yang dikelola repository
 */
public class Repository<T extends Lokasi> {

    private final Map<String, T> data = new LinkedHashMap<>();

    /**
     * Menambahkan entitas baru sambil menolak null atau ID duplikat.
     *
     * @param item objek lokasi yang akan disimpan
     */
    public void tambah(T item) {
        if (item == null) {
            throw new DataTidakValidException("Data lokasi tidak boleh null.");
        }
        if (data.containsKey(item.getId())) {
            throw new DataTidakValidException("ID lokasi sudah terdaftar (duplikat): " + item.getId());
        }
        data.put(item.getId(), item);
    }

    /**
     * Memperbarui entitas yang sudah terdaftar berdasarkan ID-nya.
     *
     * @param item objek lokasi dengan data terbaru
     */
    public void perbarui(T item) {
        if (item == null) {
            throw new DataTidakValidException("Data lokasi tidak boleh null.");
        }
        if (!data.containsKey(item.getId())) {
            throw new LokasiTidakDitemukanException("ID lokasi tidak ditemukan untuk diperbarui: " + item.getId());
        }
        data.put(item.getId(), item);
    }

    public Optional<T> cariById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(data.get(id.trim()));
    }

    /**
     * Mengambil entitas berdasarkan ID atau melempar exception jika tidak ditemukan.
     *
     * @param id ID lokasi yang dicari
     * @return entitas yang cocok
     */
    public T ambilById(String id) {
        return cariById(id)
                .orElseThrow(() -> new LokasiTidakDitemukanException("ID lokasi tidak terdaftar: " + id));
    }

    public boolean ada(String id) {
        return id != null && data.containsKey(id.trim());
    }

    public List<T> semua() {
        return new ArrayList<>(data.values());
    }

    /**
     * Menghapus entitas berdasarkan ID.
     *
     * @param id ID lokasi yang akan dihapus
     * @return entitas yang dihapus
     */
    public T hapus(String id) {
        if (id == null || !data.containsKey(id.trim())) {
            throw new LokasiTidakDitemukanException("ID lokasi tidak ditemukan untuk dihapus: " + id);
        }
        return data.remove(id.trim());
    }
}
