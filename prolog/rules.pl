% ==============================================================================
% rules.pl - Knowledge Base & Aturan Penalaran Classroom Checker Gedung B12
% Jalankan di SWI-Prolog: swipl rules.pl
% ==============================================================================

% Fakta room/1, capacity/2, floor/2, used/2 dimuat dari data.pl (hasil ekspor Java)
:- consult('data.pl').
:- discontiguous used/2.
:- dynamic used/2.

% ------------------------------------------------------------------------------
% 1. FAKTA STATIS DOMAIN
% ------------------------------------------------------------------------------

% Jumlah mahasiswa per mata kuliah
students(algoritma, 35).
students(basis_data, 25).
students(jaringan, 40).

% Rantai ruang pengganti jika ruang utama sedang penuh / dipakai
alternative(b12_102, b12_201).
alternative(b12_201, b12_202).
alternative(b12_202, b12_207).

% ------------------------------------------------------------------------------
% 2. ATURAN PENALARAN (RULES)
% ------------------------------------------------------------------------------

% R1: Mengecek apakah ruang R sedang kosong (tidak ada fakta used(R, _))
free(R) :-
    room(R),
    \+ used(R, _).

% R2 (Multi-kondisi): Ruang R cocok untuk mata kuliah C jika ruang kosong
% dan kapasitas ruangan cukup untuk menampung jumlah mahasiswa mata kuliah C.
suitable(R, C) :-
    free(R),
    capacity(R, K),
    students(C, N),
    K >= N.

% R3 (Rekursif + Base Case): Menelusuri rantai ruang pengganti secara transitif.
% Base case: ruang pengganti langsung.
fallback(R, A) :-
    alternative(R, A).

% Recursive case: R punya pengganti langsung Y, lalu telusuri pengganti Y ke Z.
fallback(R, Z) :-
    alternative(R, Y),
    fallback(Y, Z).
