# Dokumentasi & Hasil Pengujian — Classroom Checker Gedung B12

**Kelompok 5 — Pemrograman Lanjut (TI-A)**  
**Versi:** Project v1.0 (Pertemuan 13)

---

## 1. Pengujian Modul Java (`src/test/RoomManagerTest.java`)

Pengujian dilakukan menggunakan JDK 17 (`javac 17.0.15` & `java 17.0.15`) secara terotomasi melalui kelas `test.RoomManagerTest`.

### Daftar Skenario Uji (6 Kasus Uji)

| No | Nama Test | Skenario & Input | Hasil Diharapkan | Status |
|:---:|:---|:---|:---|:---:|
| **T1** | `testAddRoomAndRejectDuplicate` | Menambah `B12-104` dan `B12-111`, lalu menambah ulang `b12-104` | Ruang tersimpan (size = 2); penambahan ID duplikat melempar `DuplicateRoomException` | **PASS** |
| **T2** | `testUseRoomAndRejectOccupied` | Memakai `B12-102` untuk `"Algoritma"`, lalu memakainya lagi untuk `"Basis Data"` | Pemakaian pertama berhasil (`isFree() == false`); pemakaian kedua melempar `RoomOccupiedException` | **PASS** |
| **T3** | `testNotFoundAndReleaseRoom` | Memakai `B12-201` lalu memanggil `release("b12-201")`, serta memakai ID fiktif `B12-999` | `release()` mengembalikan status `KOSONG`; ID `B12-999` melempar `RoomNotFoundException` | **PASS** |
| **T4** | `testStreamListFreeSortedByCapacityDesc` | 4 ruang (`kap. 30, 45, 40, 25`), `B12-102 (40)` dipakai, panggil `listFree()` | Mengembalikan 3 ruang kosong berurutan: `B12-207 (45)`, `B12-104 (30)`, `B12-111 (25)` | **PASS** |
| **T5** | `testStreamSummaryPartitioningBy` | 3 ruang total, 1 ruang (`B12-102`) dipakai, panggil `summary()` | `summary().get(true) == 2` (kosong) dan `summary().get(false) == 1` (terpakai) | **PASS** |
| **T6** | `testExportPrologGeneratesValidFacts` | Mengekspor `B12-102` (dipakai `"Algoritma"`) dan `B12-111` (kosong) via `exportProlog()` | File `.pl` berisi `room(b12_102).`, `capacity(b12_102, 40).`, `floor(b12_102, 1).`, `used(b12_102, algoritma).`, `room(b12_111).` | **PASS** |

### Output Aktual Eksekusi Terminal Java

```text
> javac -d bin -sourcepath src src/Main.java src/test/RoomManagerTest.java
> java -cp bin test.RoomManagerTest

==============================================================
   AUTOMATED UNIT TESTS: CLASSROOM CHECKER GEDUNG B12
==============================================================
[PASS] Test 1: Tambah ruang berhasil & ID duplikat ditolak (DuplicateRoomException)
[PASS] Test 2: Pakai ruang kosong berhasil & ruang terpakai ditolak (RoomOccupiedException)
[PASS] Test 3: ID ruang tidak valid ditolak (RoomNotFoundException) & release() mengosongkan ruang
[PASS] Test 4: Stream API listFree() menyaring ruang kosong & urut kapasitas terbesar
[PASS] Test 5: Stream API summary() menghitung ruang kosong vs terpakai (partitioningBy)
[PASS] Test 6: exportProlog() menghasilkan fakta room/1, capacity/2, floor/2, used/2
==============================================================
   HASIL PENGUJIAN JAVA: 6 LULUS, 0 GAGAL (Total: 6)
==============================================================
```

### Output Simulasi CLI Interaktif (`Main.java` -> Ekspor `prolog/data.pl`)

```text
--- DAFTAR RUANG KOSONG (URUT KAPASITAS TERBESAR) ---
B12-207  lt.2  kap.45  Ruang Kelas            KOSONG
B12-201  lt.2  kap.40  Ruang Kelas            KOSONG
B12-202  lt.2  kap.40  Ruang Kelas            KOSONG
B12-211  lt.2  kap.40  Lab (35 komputer)      KOSONG
B12-113  lt.1  kap.35  Lab (30 komputer)      KOSONG
B12-104  lt.1  kap.30  Ruang Kelas            KOSONG
B12-105  lt.1  kap.30  Ruang Kelas            KOSONG
B12-111  lt.1  kap.25  Lab (25 komputer)      KOSONG
B12-212  lt.2  kap.25  Lab (20 komputer)      KOSONG

Rekap Gedung B12 -> Kosong: 9 | Terpakai: 1
Berhasil: fakta Prolog diekspor ke prolog/data.pl
```

---

## 2. Rancangan & Pengujian Query SWI-Prolog (`prolog/rules.pl`, `prolog/data.pl`, `prolog/queries.pl`)

Berdasarkan fakta hasil ekspor `prolog/data.pl` (`b12_102` sedang dipakai `algoritma`, 9 ruang lainnya kosong) dan aturan di `prolog/rules.pl`:

| No | Query Prolog | Hasil yang Diharapkan | Penjelasan Pembuktian Logika |
|:---:|:---|:---|:---|
| **Q1** | `free(b12_104).` | `true.` | `room(b12_104)` ada di `data.pl` dan tidak ada fakta `used(b12_104, _)`. |
| **Q2** | `free(b12_102).` | `false.` | `used(b12_102, algoritma)` ada di `data.pl` sehingga `\+ used(b12_102, _)` gagal. |
| **Q3** | `suitable(b12_111, algoritma).` | `false.` | Walaupun `b12_111` kosong, kapasitasnya `25` lebih kecil dari jumlah mahasiswa `algoritma` (`35`). |
| **Q4** | `suitable(R, basis_data).` | `R = b12_104 ; R = b12_105 ; R = b12_111 ; R = b12_113 ; R = b12_201 ; R = b12_202 ; R = b12_207 ; R = b12_211 ; R = b12_212.` | `students(basis_data, 25)`; semua 9 ruang yang kosong memiliki kapasitas `>= 25` dan dihasilkan bertahap melalui *backtracking* saat menekan `;`. |
| **Q5** | `fallback(b12_102, X).` | `X = b12_201 ; X = b12_202 ; X = b12_207.` | Rule rekursif `fallback/2` (dengan `Visited` anti-siklus) menelusuri rantai `alternative(b12_102, b12_201)` $\rightarrow$ `alternative(b12_201, b12_202)` $\rightarrow$ `alternative(b12_202, b12_207)`. |
| **Q6** | `fallback_free(b12_102, X).` | `X = b12_201 ; X = b12_202 ; X = b12_207.` | Menyaring hasil `fallback/2` yang sedang kosong (`free(X)`). |

> **Catatan Lingkungan Uji:** Pada mesin build Windows saat ini, compiler/runtime JDK 17 tersedia dan seluruh 6 uji Java dijalankan langsung hingga lulus. Interpreter `swipl` tidak terpasang di mesin build ini, sehingga eksekusi interaktif `swipl rules.pl` dan `[queries].` dilakukan di perangkat lokal yang sudah terpasang SWI-Prolog (file `prolog/data.pl`, `prolog/rules.pl`, dan `prolog/queries.pl` sudah siap langsung dijalankan).
