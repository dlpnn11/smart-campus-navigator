% ============================================================================
% Smart Campus Navigator — Automated SWI-Prolog Query Tests
% Menjalankan seluruh query uji M12-M13 (Q1-Q8) secara otomatis.
% ============================================================================

:- prolog_load_context(directory, Dir),
   atomic_list_concat([Dir, '/kb.pl'], KbPath),
   consult(KbPath).

:- dynamic test_failed/0.

assert_true(Name, Goal) :-
    ( call(Goal) ->
        format('[PASS] ~w~n', [Name])
    ;
        format('[FAIL] ~w (expected true, got false)~n', [Name]),
        assertz(test_failed)
    ).

run_tests :-
    retractall(test_failed),
    writeln('=== Memulai Pengujian SWI-Prolog (Smart Campus Navigator) ==='),

    % Q1: Fakta dasar ruang/4
    assert_true('Q1_fakta_ruang_lab1',
        ruang(r_lab1, 'Lab Komputasi 1', gd_b, 1)),

    % Q2: Rule multi-kondisi ruang_ramah/1 (r_lab1 & r_lab2 harus gugur)
    assert_true('Q2_rule_ruang_ramah_multi_kondisi',
        ( findall(R, ruang_ramah(R), List),
          sort(List, Sorted),
          Sorted == [r_a101, r_b201, r_c301] )),

    % Q3: Query gagal (false) untuk ID tidak terdaftar
    assert_true('Q3_query_gagal_id_tidak_ada',
        \+ ruang(r_x999, _, _, _)),

    % Q4: Rekursi + backtracking multi-solusi pada graf bersiklus
    assert_true('Q4_backtracking_multi_solusi_lobby_a_ke_r_c301',
        ( findall(J-M, rute(lobby_a, r_c301, J, M), Routes),
          member([lobby_a, koridor_ab, lobby_c, r_c301]-14, Routes),
          member([lobby_a, koridor_ac, lobby_c, r_c301]-13, Routes),
          length(Routes, Count),
          Count >= 2 )),

    % Q5: Rule rekursif bisa_dicapai/2 (positif & negatif)
    assert_true('Q5_rekursif_bisa_dicapai_positif_dan_negatif',
        ( bisa_dicapai(lobby_a, r_c301),
          \+ bisa_dicapai(lobby_a, r_x999) )),

    % Q6: Filter rute aksesibel — koridor_ac (13 mnt) harus gugur
    assert_true('Q6_rute_aksesibel_filter_node_tangga',
        ( findall(J-M, rute_aksesibel(lobby_a, r_c301, J, M), AccRoutes),
          AccRoutes == [[lobby_a, koridor_ab, lobby_c, r_c301]-14] )),

    % Q7: Skenario Stage 5 LKM M12 (lobby_a -> r_lab1 = 9 menit)
    assert_true('Q7_skenario_stage5_lobby_a_ke_r_lab1',
        rute_aksesibel(lobby_a, r_lab1, [lobby_a, koridor_ab, lobby_b, r_lab1], 9)),

    % Q8: Rute dua arah (pulang dari r_lab1 ke lobby_a)
    assert_true('Q8_rute_dua_arah_r_lab1_ke_lobby_a',
        rute_aksesibel(r_lab1, lobby_a, [r_lab1, lobby_b, koridor_ab, lobby_a], 9)),

    ( test_failed ->
        writeln('=== HASIL PROLOG: ADA PENGUJIAN YANG GAGAL ==='),
        halt(1)
    ;
        writeln('=== HASIL PROLOG: 8/8 PENGUJIAN LULUS ===')
    ).
