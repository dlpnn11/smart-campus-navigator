% ============================================================================
% Smart Campus Navigator — SWI-Prolog Knowledge Base (kb.pl)
% Disinkronkan otomatis oleh modul Java PrologBridge
% ============================================================================

:- dynamic gedung/2.
:- dynamic titik_navigasi/3.
:- dynamic ruang/4.
:- dynamic fasilitas/2.
:- dynamic aksesibel/1.
:- dynamic terhubung/3.

% 1. FAKTA GEDUNG
gedung(gd_a, 'Gedung A').
gedung(gd_b, 'Gedung B').
gedung(gd_c, 'Gedung C').

% 2. FAKTA TITIK NAVIGASI
titik_navigasi(lobby_a, 'Lobi Gedung A', lobi).
titik_navigasi(lobby_b, 'Lobi Gedung B', lobi).
titik_navigasi(lobby_c, 'Lobi Gedung C', lobi).
titik_navigasi(koridor_ab, 'Koridor Penghubung A-B-C (Ramp)', koridor).
titik_navigasi(koridor_ac, 'Koridor Pintas A-C (Tangga)', koridor).

% 3. FAKTA RUANG
ruang(r_a101, 'Ruang A101', gd_a, 1).
ruang(r_b201, 'Ruang B201', gd_b, 2).
ruang(r_c301, 'Ruang C301', gd_c, 3).
ruang(r_lab1, 'Lab Komputasi 1', gd_b, 1).
ruang(r_lab2, 'Lab Jaringan 2', gd_c, 2).

% 4. FAKTA FASILITAS
fasilitas(r_a101, proyektor).
fasilitas(r_a101, ac).
fasilitas(r_a101, papan_tulis).
fasilitas(r_b201, proyektor).
fasilitas(r_b201, ac).
fasilitas(r_b201, wifi).
fasilitas(r_c301, proyektor).
fasilitas(r_c301, ac).
fasilitas(r_c301, sound_system).
fasilitas(r_lab1, komputer).
fasilitas(r_lab1, ac).
fasilitas(r_lab1, wifi).
fasilitas(r_lab2, komputer).
fasilitas(r_lab2, proyektor).
fasilitas(r_lab2, wifi).

% 5. FAKTA AKSESIBILITAS KURSI RODA
aksesibel(lobby_a).
aksesibel(lobby_b).
aksesibel(lobby_c).
aksesibel(koridor_ab).
aksesibel(r_a101).
aksesibel(r_b201).
aksesibel(r_c301).
aksesibel(r_lab1).

% 6. FAKTA KONEKSI JALUR
terhubung(lobby_a, r_a101, 2).
terhubung(lobby_a, koridor_ab, 4).
terhubung(koridor_ab, lobby_b, 3).
terhubung(lobby_b, r_lab1, 2).
terhubung(lobby_b, r_b201, 3).
terhubung(koridor_ab, lobby_c, 6).
terhubung(lobby_c, r_c301, 4).
terhubung(lobby_a, koridor_ac, 5).
terhubung(koridor_ac, lobby_c, 4).
terhubung(lobby_c, r_lab2, 3).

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
    \+ member(Berikutnya, Visited),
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
    \+ member(Berikutnya, Visited),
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
    RuteList \= [],
    forall(member(Jalur-Menit, RuteList), (
        atomic_list_concat(Jalur, ',', JalurStr),
        format('ROUTE|~w|~w~n', [JalurStr, Menit])
    )).
