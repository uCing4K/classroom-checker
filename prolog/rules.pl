% ==============================================================================
% rules.pl - Knowledge Base & Aturan Penalaran Classroom Checker Gedung B12
% Jalankan di SWI-Prolog: swipl rules.pl
% ==============================================================================

% Deklarasi dynamic sebelum consult agar predikat used/2 tetap dikenal
% meskipun seluruh ruangan kosong (tidak ada fakta used/2 di data.pl).
:- dynamic used/2.
:- consult('data.pl').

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

% R3 (Rekursif + Base Case + Cycle Guard):
% Menelusuri rantai ruang pengganti secara transitif dan aman dari siklus.
fallback(R, X) :-
    fallback_walk(R, X, [R]).

% Base case: ruang pengganti langsung yang belum pernah dikunjungi.
fallback_walk(R, A, Visited) :-
    alternative(R, A),
    \+ memberchk(A, Visited).

% Recursive case: R punya pengganti langsung Y, lalu telusuri dari Y ke Z.
fallback_walk(R, Z, Visited) :-
    alternative(R, Y),
    \+ memberchk(Y, Visited),
    fallback_walk(Y, Z, [Y|Visited]).

% R4 (Tambahan hasil review): Mencari ruang pengganti yang benar-benar sedang kosong.
fallback_free(R, X) :-
    fallback(R, X),
    free(X).
