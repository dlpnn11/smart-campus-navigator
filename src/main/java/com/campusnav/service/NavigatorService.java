package com.campusnav.service;

import com.campusnav.exception.DataTidakValidException;
import com.campusnav.exception.LokasiTidakDitemukanException;
import com.campusnav.model.Gedung;
import com.campusnav.model.Koneksi;
import com.campusnav.model.Lokasi;
import com.campusnav.model.Ruang;
import com.campusnav.model.TitikNavigasi;
import com.campusnav.repository.Repository;
import com.campusnav.util.RouteResult;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Layanan utama Smart Campus Navigator yang mengelola fitur J1-J4:
 * manajemen ruang, pencarian &amp; filter berbasis Stream API, validasi rute,
 * rekomendasi multi-fasilitas, dan sinkronisasi knowledge base Prolog.
 */
public class NavigatorService {

    private final Repository<Gedung> gedungRepo = new Repository<>();
    private final Repository<TitikNavigasi> titikRepo = new Repository<>();
    private final Repository<Ruang> ruangRepo = new Repository<>();
    private final List<Koneksi> daftarKoneksi = new ArrayList<>();
    private final PrologBridge prologBridge;

    public NavigatorService(PrologBridge prologBridge) {
        this.prologBridge = prologBridge;
    }

    public PrologBridge getPrologBridge() {
        return prologBridge;
    }

    public void tambahGedung(Gedung gedung) {
        pastikanIdUnikGlobal(gedung.getId());
        gedungRepo.tambah(gedung);
    }

    public void tambahTitikNavigasi(TitikNavigasi titik) {
        pastikanIdUnikGlobal(titik.getId());
        titikRepo.tambah(titik);
    }

    public void tambahKoneksi(Koneksi koneksi) {
        if (!adaTitikAtauRuang(koneksi.asal())) {
            throw new LokasiTidakDitemukanException("Titik asal koneksi tidak terdaftar: " + koneksi.asal());
        }
        if (!adaTitikAtauRuang(koneksi.tujuan())) {
            throw new LokasiTidakDitemukanException("Titik tujuan koneksi tidak terdaftar: " + koneksi.tujuan());
        }
        daftarKoneksi.add(koneksi);
    }

    private void pastikanIdUnikGlobal(String id) {
        if (gedungRepo.ada(id) || titikRepo.ada(id) || ruangRepo.ada(id)) {
            throw new DataTidakValidException("ID '" + id + "' sudah digunakan oleh entitas lain.");
        }
    }

    private boolean adaTitikAtauRuang(String id) {
        return titikRepo.ada(id) || ruangRepo.ada(id);
    }

    // ------------------------------------------------------------------------
    // J1: Kelola Data Ruang (Tambah, Ubah, Hapus)
    // ------------------------------------------------------------------------

    /**
     * Menambahkan ruang baru sambil menegakkan aturan bisnis keunikan ID
     * dan kesesuaian gedung serta batas lantai.
     */
    public void tambahRuang(Ruang ruang) {
        if (ruang == null) {
            throw new DataTidakValidException("Objek ruang tidak boleh null.");
        }
        pastikanIdUnikGlobal(ruang.getId());
        validasiGedungDanLantai(ruang.getGedungId(), ruang.getLantai());
        ruangRepo.tambah(ruang);
    }

    /**
     * Memperbarui data ruang yang sudah terdaftar.
     */
    public void ubahRuang(
            String id,
            String namaBaru,
            String gedungIdBaru,
            int lantaiBaru,
            Collection<String> fasilitasBaru,
            boolean aksesibelBaru) {
        Ruang ruang = ruangRepo.ambilById(id);
        validasiGedungDanLantai(gedungIdBaru, lantaiBaru);
        ruang.setNama(namaBaru);
        ruang.setGedungId(gedungIdBaru);
        ruang.setLantai(lantaiBaru);
        ruang.setFasilitas(fasilitasBaru);
        ruang.setAksesibel(aksesibelBaru);
        ruangRepo.perbarui(ruang);
    }

    /**
     * Menghapus ruang sekaligus membersihkan segmen koneksi terkait jika ada.
     */
    public Ruang hapusRuang(String id) {
        Ruang terhapus = ruangRepo.hapus(id);
        daftarKoneksi.removeIf(k -> k.asal().equals(id) || k.tujuan().equals(id));
        return terhapus;
    }

    private void validasiGedungDanLantai(String gedungId, int lantai) {
        Gedung gedung = gedungRepo.cariById(gedungId)
                .orElseThrow(() -> new LokasiTidakDitemukanException("ID gedung tidak terdaftar: " + gedungId));
        if (lantai > gedung.getJumlahLantai()) {
            throw new DataTidakValidException(String.format(
                    "Lantai %d melebihi kapasitas %s (%d lantai).",
                    lantai, gedung.getNama(), gedung.getJumlahLantai()));
        }
    }

    // ------------------------------------------------------------------------
    // J2: Cari & Filter Ruang (Stream API #1)
    // ------------------------------------------------------------------------

    /**
     * Mencari dan memfilter ruang berdasarkan kata kunci nama/ID, fasilitas,
     * dan status aksesibilitas, lalu mengurutkannya berdasarkan nama ruang.
     */
    public List<Ruang> cariRuang(String keyword, String fasilitas, Boolean hanyaAksesibel) {
        String keyLower = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        String fasNormal = fasilitas == null ? "" : fasilitas.trim();

        return ruangRepo.semua().stream()
                .filter(r -> keyLower.isEmpty()
                        || r.getNama().toLowerCase(Locale.ROOT).contains(keyLower)
                        || r.getId().toLowerCase(Locale.ROOT).contains(keyLower))
                .filter(r -> fasNormal.isEmpty() || r.memilikiFasilitas(fasNormal))
                .filter(r -> hanyaAksesibel == null || !hanyaAksesibel || r.isAksesibel())
                .sorted(Comparator.comparing(Ruang::getNama, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    // ------------------------------------------------------------------------
    // J3: Validasi Permintaan Rute & Delegasi ke SWI-Prolog
    // ------------------------------------------------------------------------

    /**
     * Memvalidasi bahwa titik asal dan tujuan terdaftar (baik sebagai ruang maupun
     * titik navigasi seperti lobi/koridor) sebelum diteruskan ke Prolog.
     */
    public void validasiTitikRute(String asal, String tujuan) {
        String safeAsal = Lokasi.validasiAtomId(asal, "ID asal");
        String safeTujuan = Lokasi.validasiAtomId(tujuan, "ID tujuan");

        if (!adaTitikAtauRuang(safeAsal)) {
            throw new LokasiTidakDitemukanException("ID lokasi asal tidak terdaftar: " + safeAsal);
        }
        if (!adaTitikAtauRuang(safeTujuan)) {
            throw new LokasiTidakDitemukanException("ID lokasi tujuan tidak terdaftar: " + safeTujuan);
        }
    }

    /**
     * Memvalidasi titik rute lalu memanggil Prolog untuk menemukan seluruh rute
     * yang memenuhi kriteria aksesibilitas.
     */
    public Optional<List<RouteResult>> cariRute(String asal, String tujuan, boolean hanyaAksesibel) {
        validasiTitikRute(asal, tujuan);
        return prologBridge.cariRute(asal, tujuan, hanyaAksesibel);
    }

    // ------------------------------------------------------------------------
    // J4: Rekomendasi Ruang Multi-Fasilitas (Stream API #2)
    // ------------------------------------------------------------------------

    /**
     * Merekomendasikan ruang yang memiliki SELURUH fasilitas yang diminta,
     * diurutkan berdasarkan ID gedung lalu nomor lantai dan nama ruang.
     */
    public List<Ruang> rekomendasiRuang(Set<String> fasilitasDiminta, boolean hanyaAksesibel) {
        if (fasilitasDiminta == null || fasilitasDiminta.isEmpty()) {
            throw new DataTidakValidException("Minimal satu fasilitas harus diminta untuk rekomendasi.");
        }
        List<String> bersih = fasilitasDiminta.stream()
                .filter(f -> f != null && !f.trim().isEmpty())
                .map(String::trim)
                .toList();
        if (bersih.isEmpty()) {
            throw new DataTidakValidException("Daftar fasilitas yang diminta tidak boleh kosong.");
        }

        return ruangRepo.semua().stream()
                .filter(r -> !hanyaAksesibel || r.isAksesibel())
                .filter(r -> bersih.stream().allMatch(r::memilikiFasilitas))
                .sorted(Comparator.comparing(Ruang::getGedungId)
                        .thenComparingInt(Ruang::getLantai)
                        .thenComparing(Ruang::getNama, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    // ------------------------------------------------------------------------
    // Polimorfisme & Sinkronisasi Fakta
    // ------------------------------------------------------------------------

    /**
     * Mengumpulkan seluruh gedung, titik navigasi, dan ruang dalam satu daftar
     * polimorfik {@code List<Lokasi>} lalu memetakannya ke deskripsi masing-masing.
     */
    public List<String> ambilSemuaDeskripsiLokasi() {
        List<Lokasi> semuaLokasi = new ArrayList<>();
        semuaLokasi.addAll(gedungRepo.semua());
        semuaLokasi.addAll(titikRepo.semua());
        semuaLokasi.addAll(ruangRepo.semua());

        return semuaLokasi.stream()
                .map(Lokasi::deskripsi)
                .toList();
    }

    public List<Gedung> semuaGedung() {
        return gedungRepo.semua();
    }

    public List<TitikNavigasi> semuaTitikNavigasi() {
        return titikRepo.semua();
    }

    public List<Ruang> semuaRuang() {
        return ruangRepo.semua();
    }

    public List<Koneksi> semuaKoneksi() {
        return List.copyOf(daftarKoneksi);
    }

    /**
     * Mengembalikan nama lokasi untuk tampilan rute yang ramah pembaca.
     */
    public String resolveNamaLokasi(String id) {
        return ruangRepo.cariById(id)
                .map(Lokasi::getNama)
                .or(() -> titikRepo.cariById(id).map(Lokasi::getNama))
                .or(() -> gedungRepo.cariById(id).map(Lokasi::getNama))
                .orElse(id);
    }

    /**
     * Menyelaraskan file {@code kb.pl} dengan kondisi data terkini di memori Java.
     */
    public void sinkronkanProlog() {
        prologBridge.eksporFakta(
                gedungRepo.semua(),
                titikRepo.semua(),
                ruangRepo.semua(),
                daftarKoneksi);
    }
}
