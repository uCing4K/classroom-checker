% ==============================================================================
% queries.pl - 5 Query Uji SWI-Prolog untuk Classroom Checker Gedung B12
% Cara menjalankan di SWI-Prolog:
%   1. cd prolog
%   2. swipl rules.pl
%   3. ?- [queries].
%   4. ?- run_all_queries.   (atau jalankan Q1 s.d Q5 satu per satu)
% ==============================================================================

% Q1 - Cek ruang kosong (True)
% ?- free(b12_104).
% Ekspektasi: true.

% Q2 - Cek ruang yang sedang dipakai (False)
% ?- free(b12_102).
% Ekspektasi: false.  (karena used(b12_102, algoritma) ada di data.pl)

% Q3 - Cek kesesuaian kapasitas (False)
% ?- suitable(b12_111, algoritma).
% Ekspektasi: false.  (kapasitas b12_111 = 25, sedangkan mahasiswa algoritma = 35)

% Q4 - Backtracking multi-solusi ruang yang cocok
% ?- suitable(R, basis_data).
% Ekspektasi: R = b12_104 ; b12_105 ; b12_111 ; b12_113 ; b12_201 ; b12_202 ; b12_207 ; b12_211 ; b12_212.

% Q5 - Penelusuran rekursif rantai ruang pengganti
% ?- fallback(b12_102, X).
% Ekspektasi: X = b12_201 ; X = b12_202 ; X = b12_207.

run_all_queries :-
    writeln('=== MENJALANKAN 5 QUERY UJI CLASSROOM CHECKER B12 ==='),
    (free(b12_104) -> writeln('Q1 free(b12_104): true') ; writeln('Q1 free(b12_104): false')),
    (free(b12_102) -> writeln('Q2 free(b12_102): true') ; writeln('Q2 free(b12_102): false')),
    (suitable(b12_111, algoritma) -> writeln('Q3 suitable(b12_111, algoritma): true') ; writeln('Q3 suitable(b12_111, algoritma): false')),
    findall(R, suitable(R, basis_data), SuitableList),
    format('Q4 suitable(R, basis_data): ~w~n', [SuitableList]),
    findall(X, fallback(b12_102, X), FallbackList),
    format('Q5 fallback(b12_102, X): ~w~n', [FallbackList]).
