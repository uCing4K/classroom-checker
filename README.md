# Classroom Checker Gedung B12 🏫🔍

[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![Prolog](https://img.shields.io/badge/SWI--Prolog-9%2B-red?style=for-the-badge&logo=prolog&logoColor=white)](https://www.swi-prolog.org/)

> **Tugas Besar Pemrograman Lanjut — S1 Teknik Informatika (Offering TI-A)**  
> **Kelompok 5 — Project v1.0 (Pertemuan 13)**

---

## 👥 Identitas Tim Pengembang (Kelompok 5)

| No | Nama Lengkap | NIM |
|:---:|:---|:---:|
| 1 | **Aditya Widyatamaka Tri Utomo** | 250535623587 |
| 2 | **Chasbiah Azzahra** | 250535621731 |
| 3 | **Dzauq Bachrul ‘Ulum** | 250535621835 |
| 4 | **Elshifa Viorissa** | 250535621859 |

---

## 📌 Deskripsi Singkat Proyek

**Classroom Checker Gedung B12** adalah aplikasi pengelolaan dan pengecekan status ketersediaan ruang kelas serta laboratorium komputer di **Gedung B12** secara *real-time* (status saat ini: kosong atau terpakai), yang memadukan dua paradigma pemrograman:

1. **Java (OOP, Collections, Stream API, Custom Exception Handling):**
   Mengelola master data ruangan (ruang kelas reguler dan lab komputer), mencatat pemakaian dan pelepasan ruang, menyaring ruang kosong yang diurutkan berdasarkan kapasitas terbesar, merekap jumlah ruang kosong vs terpakai, serta mengekspor fakta ruangan terkini ke file Prolog.
2. **SWI-Prolog (Knowledge Base, Multi-Condition Rule, Recursion, Backtracking):**
   Menalar kelayakan ruangan berdasarkan status kosong dan kesesuaian kapasitas terhadap jumlah mahasiswa mata kuliah, serta menelusuri rantai ruang pengganti (*fallback*) secara rekursif jika ruang utama sedang dipakai.

### Batasan Ruang Lingkup
* Fokus pada **satu gedung (Gedung B12)** dengan 10 ruangan awal pada data contoh.
* Mengecek status **saat ini** (tidak menggunakan sistem jadwal hari/jam, database server, GUI/Web, maupun login).

---

## 🏛️ Arsitektur & UML Class Diagram

```mermaid
classDiagram
    direction TB

    class Bookable {
        <<interface>>
        +use(String roomId, String course) void
        +release(String roomId) void
    }

    class Room {
        <<abstract>>
        -String id
        -int floor
        -int capacity
        -String usedBy
        +getType()* String
        +getId() String
        +getFloor() int
        +getCapacity() int
        +getUsedBy() String
        +isFree() boolean
        +setUsedBy(String course) void
    }

    class LectureRoom {
        +getType() String
    }

    class LabRoom {
        -int computers
        +getComputers() int
        +getType() String
    }

    class RoomManager {
        -Map~String, Room~ rooms
        +addRoom(Room room) void
        +find(String roomId) Room
        +use(String roomId, String course) void
        +release(String roomId) void
        +listFree() List~Room~
        +summary() Map~Boolean, Long~
        +all() Collection~Room~
        +exportProlog(String path) void
    }

    class DuplicateRoomException
    class RoomNotFoundException
    class RoomOccupiedException

    Room <|-- LectureRoom : extends
    Room <|-- LabRoom : extends
    Bookable <|.. RoomManager : implements
    RoomManager o-- Room : manages Map
    RoomManager ..> DuplicateRoomException : throws
    RoomManager ..> RoomNotFoundException : throws
    RoomManager ..> RoomOccupiedException : throws
```

---

## ✨ Fitur Aplikasi

### Modul Java (`src/`)
1. **Tambah Ruang (Menu 1):** Menambahkan `LectureRoom` (Ruang Kelas) atau `LabRoom` (Lab Komputer dengan atribut jumlah komputer); otomatis menolak ID duplikat (`DuplicateRoomException`).
2. **Pakai Ruang (Menu 2):** Menandai ruang dipakai oleh mata kuliah tertentu; menolak jika ID tidak ditemukan (`RoomNotFoundException`) atau ruang sudah terpakai (`RoomOccupiedException`).
3. **Daftar Ruang Kosong Urut Kapasitas Terbesar (Menu 3 — Stream API 1):** Menggunakan `stream().filter(Room::isFree).sorted(...)` untuk menampilkan ruang kosong dari kapasitas terbesar ke terkecil.
4. **Rekap Ruang Kosong vs Terpakai (Menu 4 — Stream API 2):** Menggunakan `Collectors.partitioningBy(Room::isFree, Collectors.counting())` untuk menghitung jumlah ruang kosong dan terpakai.
5. **Lepas Ruang (Menu 5):** Mengembalikan status ruang menjadi `KOSONG`.
6. **Tampilkan Semua Ruang (Menu 6 — Polymorphism):** Menampilkan seluruh ruangan dengan tipe dinamis melalui `getType()`.
7. **Ekspor Fakta ke Prolog (Menu 7 — Sinkronisasi Stage 5):** Menulis state ruangan terbaru ke `prolog/data.pl` dengan format atom `b12_102`, `used(b12_102, algoritma)`, dll.

### Modul Prolog (`prolog/`)
* **Fakta Dinamis (`prolog/data.pl`):** `room/1`, `capacity/2`, `floor/2`, `used/2` (dihasilkan oleh Java).
* **Fakta Statis (`prolog/rules.pl`):** `students/2` (jumlah mahasiswa per mata kuliah) dan `alternative/2` (relasi ruang pengganti).
* **Rules:**
  * `free(R)` — mengecek ruangan `R` belum terpakai (`\+ used(R, _)`).
  * `suitable(R, C)` *(multi-kondisi)* — ruangan `R` kosong dan kapasitasnya `K >= N` mahasiswa mata kuliah `C`.
  * `fallback(R, X)` *(rekursif + anti-siklus)* — menelusuri rantai ruang pengganti secara transitif dengan daftar `Visited` (`b12_102 -> b12_201 -> b12_202 -> b12_207`).
  * `fallback_free(R, X)` — menyaring ruang pengganti dari `fallback(R, X)` yang juga berstatus `free(X)`.

---

## 🚀 Langkah Menjalankan Program

### Prasyarat
* **Java Development Kit (JDK) 17+**
* **SWI-Prolog** (`swipl`)

### 1. Menjalankan Program & Pengujian Java
Dari direktori *root* proyek:

```bash
# Kompilasi seluruh source code Java ke folder bin/
javac -d bin -sourcepath src src/Main.java src/test/RoomManagerTest.java

# Menjalankan 6 Automated Unit Tests Java
java -cp bin test.RoomManagerTest

# Menjalankan Aplikasi CLI Interaktif
java -cp bin Main
```

### 2. Menjalankan Knowledge Base & Query Prolog
```bash
# Masuk ke folder prolog
cd prolog

# Jalankan SWI-Prolog dengan rules.pl (otomatis memuat data.pl)
swipl rules.pl

# Di dalam konsol SWI-Prolog, muat file queries.pl lalu jalankan:
?- [queries].
?- run_all_queries.

# Atau jalankan query satu per satu secara interaktif:
?- free(b12_104).
?- free(b12_102).
?- suitable(b12_111, algoritma).
?- suitable(R, basis_data).    % tekan ';' untuk melihat semua solusi (backtracking)
?- fallback(b12_102, X).       % tekan ';' untuk menelusuri rantai pengganti (rekursi)
?- halt.
```

---

## 🧪 Ringkasan Pengujian

Lihat dokumentasi detail dan hasil eksekusi pada [`docs/HASIL_PENGUJIAN.md`](docs/HASIL_PENGUJIAN.md):
* **6 Pengujian Java (`src/test/RoomManagerTest.java`):** Seluruhnya **LULUS (6/6 PASS)**.
* **5 Query Prolog (`prolog/queries.pl`):** Mencakup pembuktian `true`, pembuktian `false`, pengecekan kapasitas multi-kondisi, *backtracking* multi-solusi (`suitable/2`), dan penelusuran rekursif (`fallback/2`).

---

## 📂 Struktur Direktori

```text
classroom-checker/
├── .gitignore
├── README.md
├── docs/
│   ├── HASIL_PENGUJIAN.md
│   └── PANDUAN_UAS_SINKRON.md
├── prolog/
│   ├── data.pl                    # Fakta hasil ekspor Java
│   ├── rules.pl                   # Aturan penalaran free, suitable, fallback
│   └── queries.pl                 # 5 skenario query uji + run_all_queries/0
└── src/
    ├── Main.java                  # Entry point CLI interaktif & data seed B12
    ├── exception/
    │   ├── DuplicateRoomException.java
    │   ├── RoomNotFoundException.java
    │   └── RoomOccupiedException.java
    ├── model/
    │   ├── Room.java              # Abstract class
    │   ├── LectureRoom.java       # Subclass ruang kelas
    │   └── LabRoom.java           # Subclass ruang lab komputer
    ├── service/
    │   ├── Bookable.java          # Interface kontrak ruang
    │   └── RoomManager.java       # Logika manajemen, Stream API, & ekspor Prolog
    └── test/
        └── RoomManagerTest.java   # 6 automated unit tests
```
