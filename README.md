# Smart Campus Navigator

**Pencarian Ruang Kampus & Rekomendasi Rute Aksesibel Kursi Roda Berbasis Java 17 dan SWI-Prolog**

> Proyek Tugas Besar Mata Kuliah **Pemrograman Lanjut** — S1 Teknik Informatika, Universitas Negeri Malang (Offering A — Gasal 2026/2027).

---

## Anggota Kelompok 8

| Nama | NIM |
|---|---|
| Dalvin Widya Purnama | 250535625510 |
| Archie Daffa Athallah Putra Pambudi | 250535630189 |
| Chiesa Reggy Shaffa Donya | 250535625181 |
| Fadhlan Nashrullah Shiddiq | 250535625447 |

---

## Deskripsi Proyek & Pembagian Peran (Java vs SWI-Prolog)

**Smart Campus Navigator** menyelesaikan persoalan pencarian ruang kuliah/laboratorium serta penelusuran rute jalan kaki di dalam kampus yang mempertimbangkan jalur ramah kursi roda (*wheelchair-accessible*) melalui dua paradigma pemrograman pada satu domain data yang konsisten:

| Modul | Peran Utama | Implementasi Konkret |
|---|---|---|
| **Java 17 (OOP & Data)** | Pengelolaan aplikasi, antarmuka CLI, validasi input/exception, pemrosesan koleksi & Stream API, serta sinkronisasi fakta ke Prolog | `Lokasi` (abstract), `Gedung`, `TitikNavigasi`, `Ruang`, `Fasilitasable` (interface), `Koneksi` (record), `Repository<T extends Lokasi>`, `NavigatorService`, `PrologBridge` |
| **SWI-Prolog (Logic Programming)** | Mesin penalaran berbasis fakta, aturan multi-kondisi, penelusuran graf rekursif dengan proteksi siklus (`Visited`), dan pencarian multi-solusi via *backtracking* | Fakta `gedung/2`, `titik_navigasi/3`, `ruang/4`, `fasilitas/2`, `aksesibel/1`, `terhubung/3` + rule `ruang_ramah/1`, `bisa_dicapai/2`, `rute/4`, `rute_aksesibel/4` |

### Fitur Utama

1. **J1 — Kelola Data Ruang:** Admin dapat menambah, mengubah, melihat, dan menghapus ruang. Menolak ID duplikat, ID non-atom, nama kosong, gedung tidak terdaftar, serta nomor lantai melebihi kapasitas gedung. Setiap perubahan otomatis menyinkronkan `prolog/kb.pl`.
2. **J2 — Cari & Filter Ruang:** Pencarian ruang berdasarkan kata kunci nama/ID, fasilitas, dan status aksesibilitas kursi roda menggunakan **Java Stream API**, terurut berdasarkan nama ruang.
3. **J3 — Validasi & Cari Rute via SWI-Prolog:** Validasi ID titik navigasi (`lobby_a`, `koridor_ab`, dll.) dan ID ruang sebelum meneruskan query ke SWI-Prolog. Mendukung mode **semua rute** maupun **khusus aksesibel kursi roda** (otomatis menggugurkan rute yang melewati tangga `koridor_ac`).
4. **J4 — Rekomendasi Ruang Multi-Fasilitas:** Merekomendasikan ruang yang memenuhi **seluruh** fasilitas yang diminta menggunakan Stream API, diurutkan berdasarkan ID gedung lalu nomor lantai.

### Perbaikan Arsitektur dari Rancangan Awal (M12 -> M13)

- **Penambahan `TitikNavigasi extends Lokasi`:** Titik non-ruang seperti `lobby_a`, `lobby_b`, `lobby_c`, `koridor_ab`, dan `koridor_ac` kini dimodelkan di Java agar validasi rute J3 mengenali lobi/koridor sebagai titik valid dan polimorfisme `List<Lokasi>` mencakup seluruh node peta.
- **Perbaikan rule `rute_aksesibel/4`:** Pengecekan `aksesibel/1` diterapkan pada **seluruh node perantara sepanjang jalur**, bukan hanya titik awal dan akhir, sehingga rute via `koridor_ac` (tangga) otomatis gugur.
- **Jalur dua arah (`jalan/3`) & proteksi siklus (`Visited`):** Penelusuran graf bekerja bolak-balik dan aman dari *infinite loop*.
- **Keamanan `PrologBridge`:** Validasi atom ketat (`^[a-z][a-z0-9_]*$`) dan eksekusi `swipl` via `ProcessBuilder` argumen terpisah (tanpa shell) dengan batas timeout 5 detik.

---

## Arsitektur & Diagram UML

```text
                       <<abstract>>
                         Lokasi
                    - id: String
                    - nama: String
                    + deskripsi(): String
                       ^       ^       ^
          +------------+       |       +------------+
          |                    |                    |
        Gedung           TitikNavigasi            Ruang ........implements.......> <<interface>>
   - jumlahLantai       - jenis              - gedungId                           Fasilitasable
                        - aksesibel          - lantai                         + memilikiFasilitas(String)
                                             - fasilitas: Set<String>         + getFasilitas(): Set<String>
                                             - aksesibel

   Repository<T extends Lokasi>  o----  Lokasi
   NavigatorService              ---->  Repository<Gedung|TitikNavigasi|Ruang>, Koneksi, PrologBridge
   Main                          ---->  NavigatorService, CampusDataSeeder, InputValidator
```

### Struktur Direktori

```text
smart-campus-navigator/
├── .devcontainer/devcontainer.json   # Jalankan langsung di browser via GitHub Codespaces
├── .github/workflows/ci.yml          # GitHub Actions CI (compile + 11 test Java + 8 test Prolog)
├── prolog/
│   ├── kb.pl                         # Knowledge base fakta & rule SWI-Prolog
│   └── test_queries.pl               # Suite pengujian query Prolog otomatis (Q1-Q8)
├── src/
│   ├── main/java/com/campusnav/
│   │   ├── Main.java                 # Entry point aplikasi CLI
│   │   ├── exception/                # DataTidakValidException, LokasiTidakDitemukanException
│   │   ├── model/                    # Lokasi, Gedung, TitikNavigasi, Ruang, Fasilitasable, Koneksi
│   │   ├── repository/               # Repository<T extends Lokasi>
│   │   ├── service/                  # NavigatorService, PrologBridge, CampusDataSeeder
│   │   └── util/                     # InputValidator, RouteResult
│   └── test/java/com/campusnav/
│       └── NavigatorTestRunner.java  # 11 pengujian otomatis Java & integrasi Prolog
├── Dockerfile                        # Opsi container lokal
├── run.bat / run.sh                  # Kompilasi & jalankan aplikasi sekali klik (tanpa Maven/Gradle)
├── test.bat / test.sh                # Jalankan seluruh test Java & SWI-Prolog
└── README.md
```

---

## Konvensi Sinkronisasi Data Java <-> SWI-Prolog

Java dan SWI-Prolog menggunakan format atom huruf kecil konsisten (`^[a-z][a-z0-9_]*$`):

| Entitas | Representasi Java | Fakta Prolog | Aturan Sinkronisasi |
|---|---|---|---|
| Gedung | `Gedung(id, nama, jumlahLantai)` | `gedung(Id, Nama).` | ID identik lowercase |
| Titik Navigasi | `TitikNavigasi(id, nama, jenis, aksesibel)` | `titik_navigasi(Id, Nama, Jenis).` | Setiap lobi/koridor menjadi 1 fakta |
| Ruang | `Ruang(id, nama, gedungId, lantai, fasilitas, aksesibel)` | `ruang(Id, Nama, GedungId, Lantai).` | Setiap ruang menjadi 1 fakta |
| Fasilitas | `Set<String> fasilitas` | `fasilitas(RuangId, NamaFasilitas).` | 1 elemen set = 1 fakta |
| Aksesibilitas | `boolean aksesibel` | `aksesibel(LokasiId).` | `true` menulis fakta; `false` tidak ditulis |
| Koneksi | `Koneksi(asal, tujuan, menit)` | `terhubung(Asal, Tujuan, Menit).` | Disediakan untuk traversal dua arah `jalan/3` |

---

## Cara Menjalankan Aplikasi

Program dibangun dengan **Pure Java 17** (tanpa dependensi eksternal Maven/Gradle). Pilih salah satu dari 3 cara paling praktis berikut:

### Opsi 1: Langsung di Laptop (Paling Cepat — 1 Perintah)

Prasyarat: **JDK 17+** (dan **SWI-Prolog** untuk eksekusi rute otomatis; jika belum ada `swipl`, aplikasi tetap berjalan normal dengan fallback query siap salin).

- **Windows (Command Prompt / PowerShell):**
  ```bat
  run.bat
  ```
- **Linux / macOS:**
  ```sh
  chmod +x run.sh test.sh
  ./run.sh
  ```

### Opsi 2: Tanpa Install Apa Pun di Laptop (GitHub Codespaces di Browser)

1. Buka halaman repositori GitHub ini.
2. Klik **Code** -> tab **Codespaces** -> **Create codespace on main**.
3. Di terminal Codespaces (JDK 17 dan SWI-Prolog otomatis terpasang), jalankan:
   ```sh
   ./run.sh
   ```

### Opsi 3: Menguji SWI-Prolog Secara Langsung

```sh
swipl -s prolog/kb.pl
```

Contoh query interaktif di konsol SWI-Prolog:
```prolog
?- ruang_ramah(R).
?- bisa_dicapai(lobby_a, r_c301).
?- rute(lobby_a, r_c301, Jalur, Menit).
?- rute_aksesibel(lobby_a, r_c301, Jalur, Menit).
?- rute_aksesibel(lobby_a, r_lab1, Jalur, Menit).
```

### Opsi 4: Docker (Opsional)

```sh
docker build -t smart-campus-navigator .
docker run -it --rm smart-campus-navigator
```

---

## Dokumentasi & Hasil Pengujian

Seluruh pengujian dapat dijalankan otomatis menggunakan `test.bat` (Windows) atau `./test.sh` (Linux/macOS):

### 1. Pengujian Java (`NavigatorTestRunner` — 11/11 Lulus)

| No | Nama Pengujian | Fokus & Hasil |
|---|---|---|
| 1 | `01_tambah_ruang_sukses` | J1 tambah ruang valid -> **PASS** |
| 2 | `02_tolak_id_duplikat` | Business Rule 1 (`DataTidakValidException`) -> **PASS** |
| 3 | `03_tolak_nama_kosong_dan_injeksi_atom` | Validasi nama kosong & tolak atom berbahaya -> **PASS** |
| 4 | `04_ubah_dan_hapus_ruang` | J1 update/hapus & `LokasiTidakDitemukanException` -> **PASS** |
| 5 | `05_cari_filter_ruang_skenario_stage3` | J2 filter `"Lab"` + `komputer` + aksesibel -> `r_lab1` -> **PASS** |
| 6 | `06_cari_ruang_tidak_ditemukan` | J2 hasil kosong aman tanpa crash -> **PASS** |
| 7 | `07_rekomendasi_multi_fasilitas_urut_gedung_lantai` | J4 rekomendasi (`proyektor` + `ac`), urut `gd_a` -> `gd_b` -> `gd_c` -> **PASS** |
| 8 | `08_validasi_rute_menolak_id_tidak_terdaftar` | Business Rule 2 (`LokasiTidakDitemukanException`) -> **PASS** |
| 9 | `09_polimorfisme_daftar_lokasi` | `List<Lokasi>` memanggil `deskripsi()` spesifik tiap subclass -> **PASS** |
| 10 | `10_integrasi_prolog_rute_dan_aksesibilitas` | Verifikasi rute via `PrologBridge` (13 vs 14 mnt, `r_lab1` 9 mnt, `r_lab2` kosong) -> **PASS** |
| 11 | `11_ekspor_sinkronisasi_kb_prolog` | Sinkronisasi fakta ruang baru ke file `.pl` -> **PASS** |

### 2. Pengujian SWI-Prolog (`prolog/test_queries.pl` — 8/8 Lulus)

| No | Query / Test | Hasil yang Diharapkan & Aktual |
|---|---|---|
| Q1 | `ruang(r_lab1, 'Lab Komputasi 1', gd_b, 1).` | `true` -> **PASS** |
| Q2 | `findall(R, ruang_ramah(R), List)` | `[r_a101, r_b201, r_c301]` (`r_lab1` & `r_lab2` gugur) -> **PASS** |
| Q3 | `\+ ruang(r_x999, _, _, _)` | `false` untuk `ruang/4` (assert `\+` lulus) -> **PASS** |
| Q4 | `rute(lobby_a, r_c301, Jalur, Menit)` | Backtracking menghasilkan rute 14 mnt (`koridor_ab`) dan 13 mnt (`koridor_ac`) -> **PASS** |
| Q5 | `bisa_dicapai(lobby_a, r_c301)` & `\+ bisa_dicapai(lobby_a, r_x999)` | `true` dan `false` -> **PASS** |
| Q6 | `rute_aksesibel(lobby_a, r_c301, Jalur, Menit)` | Hanya `[lobby_a, koridor_ab, lobby_c, r_c301]` (14 mnt); `koridor_ac` gugur -> **PASS** |
| Q7 | `rute_aksesibel(lobby_a, r_lab1, Jalur, Menit)` | `[lobby_a, koridor_ab, lobby_b, r_lab1]`, 9 menit -> **PASS** |
| Q8 | `rute_aksesibel(r_lab1, lobby_a, Jalur, Menit)` | Rute balik dua arah `[r_lab1, lobby_b, koridor_ab, lobby_a]`, 9 menit -> **PASS** |
