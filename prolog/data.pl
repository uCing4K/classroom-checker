% data.pl - dihasilkan otomatis oleh Java RoomManager
% Sinkronisasi state ruangan Gedung B12 untuk SWI-Prolog

% Fakta daftar ruangan
room(b12_102).
room(b12_104).
room(b12_105).
room(b12_111).
room(b12_113).
room(b12_201).
room(b12_202).
room(b12_207).
room(b12_211).
room(b12_212).

% Fakta kapasitas ruangan
capacity(b12_102, 40).
capacity(b12_104, 30).
capacity(b12_105, 30).
capacity(b12_111, 25).
capacity(b12_113, 35).
capacity(b12_201, 40).
capacity(b12_202, 40).
capacity(b12_207, 45).
capacity(b12_211, 40).
capacity(b12_212, 25).

% Fakta lantai ruangan
floor(b12_102, 1).
floor(b12_104, 1).
floor(b12_105, 1).
floor(b12_111, 1).
floor(b12_113, 1).
floor(b12_201, 2).
floor(b12_202, 2).
floor(b12_207, 2).
floor(b12_211, 2).
floor(b12_212, 2).

% Fakta ruangan yang sedang digunakan
used(b12_102, algoritma).
