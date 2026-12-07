package com.campusnav.service;

import com.campusnav.model.Gedung;
import com.campusnav.model.Koneksi;
import com.campusnav.model.Lokasi;
import com.campusnav.model.Ruang;
import com.campusnav.model.TitikNavigasi;
import com.campusnav.util.RouteResult;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Jembatan komunikasi antara modul Java dan knowledge base SWI-Prolog ({@code kb.pl}).
 * Menjamin sinkronisasi fakta serta keamanan eksekusi proses tanpa shell injection.
 */
public class PrologBridge {

    private static final long TIMEOUT_SECONDS = 5L;

    private final Path kbPath;
    private final String swiplExecutable;

    public PrologBridge(Path kbPath) {
        this(kbPath, deteksiSwipl());
    }

    public PrologBridge(Path kbPath, String swiplExecutable) {
        this.kbPath = kbPath;
        this.swiplExecutable = swiplExecutable;
    }

    public Path getKbPath() {
        return kbPath;
    }

    /**
     * Mendeteksi lokasi executable SWI-Prolog secara otomatis melalui env var,
     * PATH sistem, atau direktori instalasi standar Windows.
     */
    private static String deteksiSwipl() {
        String envPath = System.getenv("SWIPL_PATH");
        if (envPath != null && !envPath.isBlank() && Files.isRegularFile(Path.of(envPath))) {
            return envPath;
        }
        String[] candidates = {
            "swipl",
            "C:\\Program Files\\swipl\\bin\\swipl.exe",
            "/usr/bin/swipl",
            "/opt/homebrew/bin/swipl"
        };
        for (String candidate : candidates) {
            if (bisaDijalankan(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean bisaDijalankan(String command) {
        try {
            Process p = new ProcessBuilder(command, "--version")
                    .redirectErrorStream(true)
                    .start();
            boolean selesai = p.waitFor(3, TimeUnit.SECONDS);
            if (!selesai) {
                p.destroyForcibly();
                return false;
            }
            return p.exitValue() == 0;
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return false;
        }
    }

    public boolean isSwiplAvailable() {
        return swiplExecutable != null;
    }

    /**
     * Menghasilkan query manual siap salin-tempel apabila SWI-Prolog belum terpasang
     * di lingkungan pengguna.
     */
    public String buatManualQuery(String asal, String tujuan, boolean hanyaAksesibel) {
        String safeAsal = Lokasi.validasiAtomId(asal, "ID asal");
        String safeTujuan = Lokasi.validasiAtomId(tujuan, "ID tujuan");
        String predikat = hanyaAksesibel ? "rute_aksesibel" : "rute";
        return String.format("%s(%s, %s, Jalur, Menit).", predikat, safeAsal, safeTujuan);
    }

    /**
     * Menjalankan pencarian rute menggunakan SWI-Prolog melalui {@link ProcessBuilder}
     * dengan argumen terpisah (tanpa shell) serta validasi atom ketat.
     *
     * @param asal           ID lokasi asal
     * @param tujuan         ID lokasi tujuan
     * @param hanyaAksesibel {@code true} untuk memfilter jalur ramah kursi roda
     * @return daftar rute terurut dari waktu tercepat (kosong jika tidak ada jalur)
     */
    public Optional<List<RouteResult>> cariRute(String asal, String tujuan, boolean hanyaAksesibel) {
        String safeAsal = Lokasi.validasiAtomId(asal, "ID asal");
        String safeTujuan = Lokasi.validasiAtomId(tujuan, "ID tujuan");

        if (!isSwiplAvailable() || !Files.exists(kbPath)) {
            return Optional.empty();
        }

        String mode = hanyaAksesibel ? "aksesibel" : "semua";
        String goal = String.format("cetak_rute(%s,%s,%s)", safeAsal, safeTujuan, mode);

        ProcessBuilder pb = new ProcessBuilder(
                swiplExecutable,
                "-q",
                "-s", kbPath.toAbsolutePath().toString(),
                "-g", goal,
                "-t", "halt");
        pb.redirectErrorStream(true);

        List<RouteResult> hasil = new ArrayList<>();
        try {
            Process process = pb.start();
            List<String> lines = new ArrayList<>();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line.trim());
                }
            }

            boolean selesai = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
            if (!selesai) {
                process.destroyForcibly();
                throw new IllegalStateException("Eksekusi query SWI-Prolog melebihi batas waktu.");
            }
            if (process.exitValue() != 0) {
                throw new IllegalStateException("SWI-Prolog gagal memproses query: " + String.join(" | ", lines));
            }

            for (String line : lines) {
                if (line.startsWith("ROUTE|")) {
                    String[] parts = line.split("\\|");
                    if (parts.length == 3) {
                        List<String> nodes = Arrays.asList(parts[1].split(","));
                        int menit = Integer.parseInt(parts[2]);
                        hasil.add(new RouteResult(nodes, menit));
                    }
                }
            }
            hasil.sort(Comparator.comparingInt(RouteResult::totalMenit));
            return Optional.of(hasil);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal menjalankan SWI-Prolog: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Proses SWI-Prolog terinterupsi.", e);
        }
    }

    /**
     * Mengekspor seluruh fakta dari repositori Java ke file {@code kb.pl}
     * beserta seluruh rule penalaran agar data Java dan Prolog selalu sinkron.
     */
    public void eksporFakta(
            List<Gedung> daftarGedung,
            List<TitikNavigasi> daftarTitik,
            List<Ruang> daftarRuang,
            List<Koneksi> daftarKoneksi) {
        StringBuilder sb = new StringBuilder();
        sb.append("% ============================================================================\n");
        sb.append("% Smart Campus Navigator — SWI-Prolog Knowledge Base (kb.pl)\n");
        sb.append("% Disinkronkan otomatis oleh modul Java PrologBridge\n");
        sb.append("% ============================================================================\n\n");
        sb.append(":- dynamic gedung/2.\n");
        sb.append(":- dynamic titik_navigasi/3.\n");
        sb.append(":- dynamic ruang/4.\n");
        sb.append(":- dynamic fasilitas/2.\n");
        sb.append(":- dynamic aksesibel/1.\n");
        sb.append(":- dynamic terhubung/3.\n\n");

        sb.append("% 1. FAKTA GEDUNG\n");
        for (Gedung g : daftarGedung) {
            sb.append(String.format("gedung(%s, '%s').%n", g.getId(), escapePrologAtom(g.getNama())));
        }

        sb.append("\n% 2. FAKTA TITIK NAVIGASI\n");
        for (TitikNavigasi t : daftarTitik) {
            sb.append(String.format(
                    "titik_navigasi(%s, '%s', %s).%n",
                    t.getId(), escapePrologAtom(t.getNama()), t.getJenis()));
        }

        sb.append("\n% 3. FAKTA RUANG\n");
        for (Ruang r : daftarRuang) {
            sb.append(String.format(
                    "ruang(%s, '%s', %s, %d).%n",
                    r.getId(), escapePrologAtom(r.getNama()), r.getGedungId(), r.getLantai()));
        }

        sb.append("\n% 4. FAKTA FASILITAS\n");
        for (Ruang r : daftarRuang) {
            for (String f : r.getFasilitas()) {
                sb.append(String.format("fasilitas(%s, %s).%n", r.getId(), f));
            }
        }

        sb.append("\n% 5. FAKTA AKSESIBILITAS KURSI RODA\n");
        for (TitikNavigasi t : daftarTitik) {
            if (t.isAksesibel()) {
                sb.append(String.format("aksesibel(%s).%n", t.getId()));
            }
        }
        for (Ruang r : daftarRuang) {
            if (r.isAksesibel()) {
                sb.append(String.format("aksesibel(%s).%n", r.getId()));
            }
        }

        sb.append("\n% 6. FAKTA KONEKSI JALUR\n");
        for (Koneksi k : daftarKoneksi) {
            sb.append(String.format("terhubung(%s, %s, %d).%n", k.asal(), k.tujuan(), k.menit()));
        }

        sb.append(PROLOG_RULES_SECTION);

        try {
            if (kbPath.getParent() != null) {
                Files.createDirectories(kbPath.getParent());
            }
            Files.writeString(kbPath, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal menulis file knowledge base Prolog: " + kbPath, e);
        }
    }

    private static String escapePrologAtom(String teks) {
        return teks.replace("\\", "\\\\").replace("'", "\\'");
    }

    private static final String PROLOG_RULES_SECTION = """

            % 7. RULES PENALARAN RUANG & KONEKSI
            jalan(A, B, Menit) :-
                terhubung(A, B, Menit).
            jalan(A, B, Menit) :-
                terhubung(B, A, Menit).

            ruang_dengan_fasilitas(Ruang, Fasilitas) :-
                ruang(Ruang, _, _, _),
                fasilitas(Ruang, Fasilitas).

            ruang_ramah(Ruang) :-
                ruang(Ruang, _, _, _),
                aksesibel(Ruang),
                fasilitas(Ruang, proyektor).

            semua_fasilitas_ada(_, []).
            semua_fasilitas_ada(Ruang, [F | Sisa]) :-
                fasilitas(Ruang, F),
                semua_fasilitas_ada(Ruang, Sisa).

            rekomendasi_ruang(DaftarFasilitas, true, Ruang) :-
                ruang(Ruang, _, _, _),
                aksesibel(Ruang),
                semua_fasilitas_ada(Ruang, DaftarFasilitas).
            rekomendasi_ruang(DaftarFasilitas, false, Ruang) :-
                ruang(Ruang, _, _, _),
                semua_fasilitas_ada(Ruang, DaftarFasilitas).

            % 8. RULES REKURSIF & BACKTRACKING PENELUSURAN RUTE
            bisa_dicapai(Asal, Tujuan) :-
                once(telusur(Asal, Tujuan, [Asal], _, _)).

            rute(Asal, Tujuan, Jalur, TotalMenit) :-
                telusur(Asal, Tujuan, [Asal], Jalur, TotalMenit).

            rute(Asal, Tujuan, Jalur) :-
                rute(Asal, Tujuan, Jalur, _).

            telusur(Tujuan, Tujuan, _, [Tujuan], 0).
            telusur(Sekarang, Tujuan, Visited, [Sekarang | SisaJalur], TotalMenit) :-
                jalan(Sekarang, Berikutnya, Menit),
                \\+ member(Berikutnya, Visited),
                telusur(Berikutnya, Tujuan, [Berikutnya | Visited], SisaJalur, SisaMenit),
                TotalMenit is Menit + SisaMenit.

            rute_aksesibel(Asal, Tujuan, Jalur, TotalMenit) :-
                aksesibel(Asal),
                telusur_aksesibel(Asal, Tujuan, [Asal], Jalur, TotalMenit).

            rute_aksesibel(Asal, Tujuan) :-
                once(rute_aksesibel(Asal, Tujuan, _, _)).

            telusur_aksesibel(Tujuan, Tujuan, _, [Tujuan], 0) :-
                aksesibel(Tujuan).
            telusur_aksesibel(Sekarang, Tujuan, Visited, [Sekarang | SisaJalur], TotalMenit) :-
                jalan(Sekarang, Berikutnya, Menit),
                aksesibel(Berikutnya),
                \\+ member(Berikutnya, Visited),
                telusur_aksesibel(Berikutnya, Tujuan, [Berikutnya | Visited], SisaJalur, SisaMenit),
                TotalMenit is Menit + SisaMenit.

            % 9. HELPER OUTPUT TERSTRUKTUR UNTUK INTEGRASI JAVA
            cetak_rute(Asal, Tujuan, aksesibel) :-
                findall(Jalur-Menit, rute_aksesibel(Asal, Tujuan, Jalur, Menit), RuteList),
                cetak_hasil_rute(RuteList).

            cetak_rute(Asal, Tujuan, semua) :-
                findall(Jalur-Menit, rute(Asal, Tujuan, Jalur, Menit), RuteList),
                cetak_hasil_rute(RuteList).

            cetak_hasil_rute([]) :-
                writeln('NO_ROUTE').
            cetak_hasil_rute(RuteList) :-
                RuteList \\= [],
                forall(member(Jalur-Menit, RuteList), (
                    atomic_list_concat(Jalur, ',', JalurStr),
                    format('ROUTE|~w|~w~n', [JalurStr, Menit])
                )).
            """;
}
