# Smart Campus Navigator

Aplikasi CLI berbasis **Java 17** dan **SWI-Prolog** untuk mencari ruang kampus, memfilter fasilitas, merekomendasikan ruang yang sesuai kebutuhan, serta menemukan rute jalan kaki antar gedung—termasuk jalur khusus yang ramah pengguna kursi roda (*wheelchair-accessible*).

> Tugas Besar Mata Kuliah **Pemrograman Lanjut** — S1 Teknik Informatika, Universitas Negeri Malang (Offering A, Gasal 2026/2027).

---

## Anggota Kelompok 8

| Nama | NIM |
|---|---|
| Dalvin Widya Purnama | 250535625510 |
| Archie Daffa Athallah Putra Pambudi | 250535630189 |
| Chiesa Reggy Shaffa Donya | 250535625181 |
| Fadhlan Nashrullah Shiddiq | 250535625447 |

---

## Mengapa Aplikasi Ini Dibuat & Apa Fungsinya?

Di area kampus yang memiliki banyak gedung dan koridor bercabang, mahasiswa baru, dosen tamu, dan staf sering kesulitan mengetahui:
1. Ruang mana yang memiliki fasilitas lengkap sesuai kebutuhan kegiatan (misalnya ada `proyektor` sekaligus `ac`, atau `komputer` + `wifi`).
2. Bagaimana rute menuju suatu ruang dari lobi tertentu, berapa estimasi waktu tempuhnya, dan **jalur mana yang aman dilewati pengguna kursi roda** (menghindari koridor bertangga).

### Pembagian Peran Java & SWI-Prolog

| Bagian | Tugas Utama |
|---|---|
| **Java 17** | Mengelola data gedung, titik navigasi (lobi/koridor), dan ruang; menyediakan menu interaktif; memvalidasi input & aturan bisnis; memfilter serta merekomendasikan ruang dengan Stream API; lalu menyinkronkan data ke file Prolog. |
| **SWI-Prolog** | Menyimpan fakta peta kampus dan menjalankan penalaran graf secara rekursif + *backtracking* untuk menemukan seluruh alternatif rute (beserta total menit) dan menggugurkan rute yang melewati titik tidak aksesibel. |

### Ringkasan Fitur Utama

1. **Kelola Data Ruang (Menu 1):** Lihat daftar ruang, tambah ruang baru, ubah ruang, dan hapus ruang. Menolak ID duplikat, nama kosong, gedung tidak terdaftar, atau lantai melebihi kapasitas gedung. Setiap perubahan otomatis menyinkronkan `prolog/kb.pl`.
2. **Cari & Filter Ruang (Menu 2):** Mencari ruang berdasarkan kata kunci nama/ID, fasilitas tertentu, dan opsi khusus kursi roda (diurutkan berdasarkan nama).
3. **Cari Rute Antar Lokasi (Menu 3):** Memvalidasi ID lokasi asal dan tujuan di Java, lalu memanggil SWI-Prolog untuk menghitung seluruh alternatif rute dan durasinya (mendukung mode **semua rute** maupun **khusus aksesibel kursi roda**).
4. **Rekomendasi Ruang Berdasarkan Fasilitas (Menu 4):** Menampilkan ruang yang memenuhi **seluruh** fasilitas yang diminta sekaligus, diurutkan berdasarkan gedung lalu nomor lantai.
5. **Lihat Semua Lokasi & Sinkronkan Data Peta (Menu 5):** Menampilkan daftar lengkap gedung, titik navigasi, dan ruang sekaligus menyinkronkan ulang `prolog/kb.pl`.

---

## Data Kampus Bawaan (Cheat Sheet ID untuk Pengujian Reviewer)

Saat pertama kali dijalankan, aplikasi langsung memuat dataset kampus berikut agar siap diuji tanpa perlu input manual dari nol:

### 1. Gedung & Titik Navigasi (Lobi / Koridor)

| ID Lokasi | Nama Lokasi | Jenis / Keterangan | Aksesibel Kursi Roda? |
|---|---|---|---|
| `gd_a`, `gd_b`, `gd_c` | Gedung A (3 lt), Gedung B (3 lt), Gedung C (4 lt) | Gedung | - |
| `lobby_a` | Lobi Gedung A | Lobi | Ya |
| `lobby_b` | Lobi Gedung B | Lobi | Ya |
| `lobby_c` | Lobi Gedung C | Lobi | Ya |
| `koridor_ab` | Koridor Penghubung A-B-C (Ramp) | Koridor | Ya |
| `koridor_ac` | Koridor Pintas A-C (Tangga) | Koridor | **Tidak** (Tangga) |

### 2. Daftar Ruang Bawaan

| ID Ruang | Nama Ruang | Gedung & Lantai | Fasilitas | Aksesibel Kursi Roda? |
|---|---|---|---|---|
| `r_a101` | Ruang A101 | `gd_a` Lantai 1 | `proyektor`, `ac`, `papan_tulis` | Ya |
| `r_b201` | Ruang B201 | `gd_b` Lantai 2 | `proyektor`, `ac`, `wifi` | Ya |
| `r_c301` | Ruang C301 | `gd_c` Lantai 3 | `proyektor`, `ac`, `sound_system` | Ya |
| `r_lab1` | Lab Komputasi 1 | `gd_b` Lantai 1 | `komputer`, `ac`, `wifi` | Ya |
| `r_lab2` | Lab Jaringan 2 | `gd_c` Lantai 2 | `komputer`, `proyektor`, `wifi` | **Tidak** |

### 3. Peta Koneksi & Waktu Tempuh (Dua Arah)

```text
lobby_a <--(2 mnt)--> r_a101
lobby_a <--(4 mnt)--> koridor_ab <--(3 mnt)--> lobby_b <--(2 mnt)--> r_lab1
                                                    └--(3 mnt)--> r_b201
                      koridor_ab <--(6 mnt)--> lobby_c <--(4 mnt)--> r_c301
                                                    └--(3 mnt)--> r_lab2 (non-aksesibel)
lobby_a <--(5 mnt)--> koridor_ac (tangga) <--(4 mnt)--> lobby_c
```

---

## Cara Menjalankan Aplikasi

Aplikasi ini dibuat menggunakan **Pure Java 17** (tanpa perlu Maven atau Gradle). Pilih salah satu cara di bawah ini sesuai kenyamanan Anda:

### Opsi 1: Langsung di Windows (Paling Mudah)

Prasyarat: **JDK 17+** dan **SWI-Prolog** sudah terpasang. *(Jika SWI-Prolog belum terpasang, aplikasi tetap bisa dijalankan dan menu rute akan mencetak query Prolog yang siap disalin.)*

1. Buka folder proyek di terminal (Command Prompt / PowerShell / Terminal VS Code), atau klik 2x file `run.bat`.
2. Jalankan aplikasi utama:
   ```bat
   .\run.bat
   ```
3. Jalankan seluruh pengujian otomatis (Java + SWI-Prolog):
   ```bat
   .\test.bat
   ```

> **Catatan untuk Pengguna VS Code / IDE:** Jangan menekan tombol *Start Debugging (`F5`)* sebelum memasang ekstensi Java Debugger, karena ekstensi bahasa lain (misalnya Go) bisa terpanggil secara keliru. Gunakan terminal dan ketik `.\run.bat`.

### Opsi 2: Langsung di Linux / macOS

```sh
chmod +x run.sh test.sh
./run.sh
```

Untuk menjalankan seluruh pengujian otomatis:
```sh
./test.sh
```

### Opsi 3: Tanpa Install Apa Pun di Laptop (GitHub Codespaces via Browser)

1. Buka halaman repositori GitHub ini.
2. Klik tombol **Code** -> tab **Codespaces** -> **Create codespace on main**.
3. Tunggu beberapa saat (JDK 17 dan SWI-Prolog otomatis disiapkan), lalu jalankan di terminal browser:
   ```sh
   ./run.sh
   ```

### Opsi 4: Menguji SWI-Prolog Secara Langsung

```sh
swipl -s prolog/kb.pl
```

Setelah muncul prompt `?-`, coba jalankan query berikut (tekan `;` untuk melihat solusi berikutnya, tekan `.` atau `Enter` untuk berhenti, dan ketik `halt.` untuk keluar):

```prolog
?- ruang_ramah(R).
?- bisa_dicapai(lobby_a, r_c301).
?- rute(lobby_a, r_c301, Jalur, Menit).
?- rute_aksesibel(lobby_a, r_c301, Jalur, Menit).
?- rute_aksesibel(lobby_a, r_lab1, Jalur, Menit).
```

### Opsi 5: Menggunakan Docker (Opsional)

```sh
docker build -t smart-campus-navigator .
docker run -it --rm smart-campus-navigator
```

---

## Panduan Penggunaan & Contoh Use Case

Berikut skenario nyata yang bisa langsung Anda coba untuk menguji seluruh fungsi aplikasi:

### Use Case 1: Mencari Laboratorium Komputer yang Ramah Kursi Roda

- **Menu yang dipilih:** `2` (*Cari & Filter Ruang*)
- **Input:**
  - Kata kunci nama/ID: `Lab`
  - Filter fasilitas: `komputer`
  - Hanya ruang aksesibel kursi roda? `y`
- **Output yang muncul:**
  ```text
  Ditemukan 1 ruang:
   - r_lab1 | Lab Komputasi 1 | Gedung gd_b | Lantai 1 | Aksesibel | Fasilitas: [komputer, ac, wifi]
  ```
  *(Catatan: `r_lab2` otomatis tersaring keluar karena tidak aksesibel untuk kursi roda.)*

### Use Case 2: Membandingkan Rute Biasa vs Rute Kursi Roda (`lobby_a` -> `r_c301`)

- **Menu yang dipilih:** `3` (*Cari Rute Antar Lokasi*)
- **Skenario A (Semua Rute):**
  - ID Lokasi Asal: `lobby_a`
  - ID Lokasi Tujuan: `r_c301`
  - Hanya gunakan jalur aksesibel kursi roda? `n`
  - **Output:** Menampilkan **2 alternatif rute** via *backtracking* Prolog:
    1. `Lobi Gedung A (lobby_a) -> Koridor Pintas A-C (Tangga) (koridor_ac) -> Lobi Gedung C (lobby_c) -> Ruang C301 (r_c301) [13 menit]`
    2. `Lobi Gedung A (lobby_a) -> Koridor Penghubung A-B-C (Ramp) (koridor_ab) -> Lobi Gedung C (lobby_c) -> Ruang C301 (r_c301) [14 menit]`
- **Skenario B (Khusus Kursi Roda):**
  - ID Lokasi Asal: `lobby_a`
  - ID Lokasi Tujuan: `r_c301`
  - Hanya gunakan jalur aksesibel kursi roda? `y`
  - **Output:** Hanya menampilkan **1 rute** `[14 menit]` via `koridor_ab`, karena `koridor_ac` bertangga otomatis gugur.

### Use Case 3: Rekomendasi Ruang dengan Beberapa Fasilitas Sekaligus

- **Menu yang dipilih:** `4` (*Rekomendasi Ruang Berdasarkan Fasilitas*)
- **Input:**
  - Fasilitas dibutuhkan: `proyektor,ac`
  - Hanya ruang aksesibel kursi roda? `y`
- **Output:** Menampilkan `r_a101` (`gd_a` lt 1), `r_b201` (`gd_b` lt 2), dan `r_c301` (`gd_c` lt 3) secara berurutan menurut gedung dan lantai.

### Use Case 4: Menambah Ruang Baru (Admin) & Uji Ketahanan Input

- **Tambah ruang (Menu `1` -> `2`):** Masukkan ID `r_d101`, nama `Ruang Seminar D101`, gedung `gd_a`, lantai `2`, fasilitas `proyektor,ac`, aksesibel `y`. Aplikasi otomatis menyinkronkan `prolog/kb.pl` sehingga rute menuju `r_d101` bisa langsung dicari.
- **Uji tolak duplikat:** Coba tambah ruang dengan ID `r_lab1` -> ditolak dengan pesan `[DITOLAK] ID 'r_lab1' sudah digunakan oleh entitas lain.`
- **Uji salah ketik menu:** Ketik `abc` saat diminta memilih menu `[1-6]` -> program **tidak crash**, mencetak `Input harus berupa angka. Silakan coba lagi.` lalu kembali ke menu.

---

## Arsitektur & Struktur Proyek

### Diagram Kelas (UML)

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
├── .devcontainer/devcontainer.json   # Konfigurasi GitHub Codespaces
├── .github/workflows/ci.yml          # GitHub Actions CI (compile + 11 test Java + 8 test Prolog)
├── prolog/
│   ├── kb.pl                         # Knowledge base fakta & rule SWI-Prolog
│   └── test_queries.pl               # 8 pengujian query Prolog otomatis
├── src/
│   ├── main/java/com/campusnav/
│   │   ├── Main.java                 # Antarmuka CLI utama
│   │   ├── exception/                # DataTidakValidException, LokasiTidakDitemukanException
│   │   ├── model/                    # Lokasi, Gedung, TitikNavigasi, Ruang, Fasilitasable, Koneksi
│   │   ├── repository/               # Repository<T extends Lokasi>
│   │   ├── service/                  # NavigatorService, PrologBridge, CampusDataSeeder
│   │   └── util/                     # InputValidator, RouteResult
│   └── test/java/com/campusnav/
│       └── NavigatorTestRunner.java  # 11 pengujian otomatis Java & integrasi Prolog
├── Dockerfile                        # Opsi container lokal
├── run.bat / run.sh                  # Jalankan aplikasi sekali klik
├── test.bat / test.sh                # Jalankan seluruh test Java & SWI-Prolog
└── README.md
```

### Konvensi Sinkronisasi Data Java <-> SWI-Prolog

Seluruh ID menggunakan format atom huruf kecil konsisten (`^[a-z][a-z0-9_]*$`):

| Entitas | Representasi Java | Fakta Prolog | Aturan Sinkronisasi |
|---|---|---|---|
| Gedung | `Gedung(id, nama, jumlahLantai)` | `gedung(Id, Nama).` | ID identik lowercase |
| Titik Navigasi | `TitikNavigasi(id, nama, jenis, aksesibel)` | `titik_navigasi(Id, Nama, Jenis).` | Setiap lobi/koridor menjadi 1 fakta |
| Ruang | `Ruang(id, nama, gedungId, lantai, fasilitas, aksesibel)` | `ruang(Id, Nama, GedungId, Lantai).` | Setiap ruang menjadi 1 fakta |
| Fasilitas | `Set<String> fasilitas` | `fasilitas(RuangId, NamaFasilitas).` | 1 elemen set = 1 fakta |
| Aksesibilitas | `boolean aksesibel` | `aksesibel(LokasiId).` | `true` menulis fakta; `false` tidak ditulis |
| Koneksi | `Koneksi(asal, tujuan, menit)` | `terhubung(Asal, Tujuan, Menit).` | Dipakai untuk traversal dua arah `jalan/3` |

### Penyempurnaan Teknis dari Rancangan M12

1. **Penambahan `TitikNavigasi extends Lokasi`:** Lobi dan koridor (`lobby_a`, `koridor_ab`, `koridor_ac`, dll.) kini terdaftar resmi di Java agar validasi asal/tujuan rute tidak menolak node non-ruang.
2. **Perbaikan `rute_aksesibel/4`:** Pengecekan `aksesibel/1` dilakukan pada **seluruh titik sepanjang jalur**, bukan hanya titik awal dan tujuan.
3. **Jalur dua arah (`jalan/3`) & proteksi siklus (`Visited`):** Pencarian rute bekerja bolak-balik tanpa *infinite loop*.
4. **Keamanan `PrologBridge`:** Validasi regex atom ketat dan pemanggilan `swipl` via `ProcessBuilder` argumen terpisah (tanpa shell) dengan batas waktu eksekusi 5 detik.

---

## Dokumentasi & Hasil Pengujian

Semua pengujian diverifikasi menggunakan `.\test.bat` (Windows) atau `./test.sh` (Linux/macOS):

### 1. Pengujian Java (`NavigatorTestRunner` — 11/11 Lulus)

| No | Nama Pengujian | Skenario & Hasil |
|---|---|---|
| 1 | `01_tambah_ruang_sukses` | Tambah ruang baru valid -> **PASS** |
| 2 | `02_tolak_id_duplikat` | ID ganda ditolak (`DataTidakValidException`) -> **PASS** |
| 3 | `03_tolak_nama_kosong_dan_injeksi_atom` | Nama kosong & format atom berbahaya ditolak -> **PASS** |
| 4 | `04_ubah_dan_hapus_ruang` | Update/hapus ruang & tolak ID hilang (`LokasiTidakDitemukanException`) -> **PASS** |
| 5 | `05_cari_filter_ruang_skenario_stage3` | Filter `"Lab"` + `komputer` + aksesibel -> `r_lab1` -> **PASS** |
| 6 | `06_cari_ruang_tidak_ditemukan` | Kata kunci tidak ada mengembalikan daftar kosong aman -> **PASS** |
| 7 | `07_rekomendasi_multi_fasilitas_urut_gedung_lantai` | Rekomendasi (`proyektor` + `ac`) urut `gd_a` -> `gd_b` -> `gd_c` -> **PASS** |
| 8 | `08_validasi_rute_menolak_id_tidak_terdaftar` | Rute ke ID asing ditolak (`LokasiTidakDitemukanException`) -> **PASS** |
| 9 | `09_polimorfisme_daftar_lokasi` | `List<Lokasi>` memanggil `deskripsi()` tiap jenis objek -> **PASS** |
| 10 | `10_integrasi_prolog_rute_dan_aksesibilitas` | Verifikasi rute via `PrologBridge` (13 vs 14 mnt, `r_lab1` 9 mnt, `r_lab2` kosong) -> **PASS** |
| 11 | `11_ekspor_sinkronisasi_kb_prolog` | Sinkronisasi fakta baru ke file `.pl` -> **PASS** |

### 2. Pengujian SWI-Prolog (`prolog/test_queries.pl` — 8/8 Lulus)

| No | Query / Test | Hasil yang Diharapkan & Aktual |
|---|---|---|
| Q1 | `ruang(r_lab1, 'Lab Komputasi 1', gd_b, 1).` | `true` -> **PASS** |
| Q2 | `findall(R, ruang_ramah(R), List)` | `[r_a101, r_b201, r_c301]` (`r_lab1` & `r_lab2` gugur) -> **PASS** |
| Q3 | `\+ ruang(r_x999, _, _, _)` | `false` untuk ID `r_x999` -> **PASS** |
| Q4 | `rute(lobby_a, r_c301, Jalur, Menit)` | Backtracking menemukan jalur 14 mnt (`koridor_ab`) dan 13 mnt (`koridor_ac`) -> **PASS** |
| Q5 | `bisa_dicapai(lobby_a, r_c301)` & `\+ bisa_dicapai(lobby_a, r_x999)` | `true` dan `false` -> **PASS** |
| Q6 | `rute_aksesibel(lobby_a, r_c301, Jalur, Menit)` | Hanya `[lobby_a, koridor_ab, lobby_c, r_c301]` (14 mnt) -> **PASS** |
| Q7 | `rute_aksesibel(lobby_a, r_lab1, Jalur, Menit)` | `[lobby_a, koridor_ab, lobby_b, r_lab1]`, 9 menit -> **PASS** |
| Q8 | `rute_aksesibel(r_lab1, lobby_a, Jalur, Menit)` | Rute balik dua arah `[r_lab1, lobby_b, koridor_ab, lobby_a]`, 9 menit -> **PASS** |

---

© 2026 Dalvin Widya Purnama
