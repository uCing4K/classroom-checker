# Panduan UAS (Versi Sinkron Kode Final): Classroom Checker Gedung B12

**Disusun 100% sinkron dengan kode final multi-file di repositori `classroom-checker` (Kelompok 5 / TI-A).**

---

## 1. Peta Kisi-Kisi UAS

UAS berbentuk **esai individual** yang menguji pemahaman terhadap kode final kelompok (Java OOP + Prolog + Code Review & Refactoring):

| Kisi-Kisi | Bagian di Panduan Ini |
|---|---|
| Struktur, alur, dan logika kode | Bagian 2, 3 |
| OOP, abstract class, interface, exception handling | Bagian 4 |
| Collections, generics, lambda, Stream API | Bagian 5 |
| Prolog: facts, rules, queries, recursion, backtracking | Bagian 6 |
| Keterkaitan Java dan Prolog | Bagian 7 |
| Kelemahan, kesalahan, dan perbaikan kode | Bagian 8 |
| Perubahan/refactoring & alasan teknis | Bagian 8 dan 9 |

---

## 2. Gambaran Besar & Cara Menjalankan

Aplikasi **Classroom Checker Gedung B12** mengecek status ruang kelas dan lab komputer di Gedung B12 saat ini: **kosong** atau **dipakai**. Java mengelola data, validasi, dan menu CLI; Prolog melakukan penalaran kelayakan dan rantai ruang pengganti dari data hasil ekspor Java.

**Alur:** Java mengubah status ruang (Menu 2 `use` atau Menu 5 `release`) $\rightarrow$ Menu 7 (`exportProlog`) menulis `prolog/data.pl` $\rightarrow$ `prolog/rules.pl` memuatnya lewat `:- consult('data.pl').` $\rightarrow$ Query Prolog dijalankan di `swipl`.

```bash
# Kompilasi seluruh package Java (JDK 17+)
javac -d bin -sourcepath src src/Main.java src/test/RoomManagerTest.java

# Menjalankan 6 Automated Unit Tests Java
java -cp bin test.RoomManagerTest

# Menjalankan aplikasi CLI interaktif
java -cp bin Main

# Menjalankan modul Prolog
cd prolog
swipl rules.pl
```

* **Kenapa wajib JDK 17+?** Karena kode memakai `Stream.toList()` (Java 16+), `Files.readString()` (Java 11+), dan *switch expression* dengan panah `->` (Java 14+).

---

## 3. Anatomi Kode Java (9 Tipe + 1 Kelas Test dalam 4 Package)

Kode final tidak lagi menumpuk dalam satu file, melainkan dipecah menjadi arsitektur **4 package**:

| Tipe | Package | Jenis | Tugas Utama |
|---|---|---|---|
| `Bookable` | `service` | Interface | Kontrak transaksi ruang: `use(String roomId, String course)` dan `release(String roomId)` |
| `Room` | `model` | Abstract class | Field `private final` (`id`, `floor`, `capacity`) + `usedBy`; validasi `id` kosong, `floor < 1`, `capacity <= 0`; abstract `getType()`; `isFree()` (`usedBy == null`) |
| `LectureRoom` | `model` | Subclass `Room` | `getType()` mengembalikan `"Ruang Kelas"` |
| `LabRoom` | `model` | Subclass `Room` | Atribut tambahan `private final int computers`; validasi `computers >= 0`; `getType()` mengembalikan `"Lab (" + computers + " komputer)"` |
| `DuplicateRoomException` | `exception` | Custom Exception (`extends IllegalStateException`) | Dilempar saat menambah ruang dengan ID yang sudah terdaftar |
| `RoomNotFoundException` | `exception` | Custom Exception (`extends IllegalArgumentException`) | Dilempar saat mencari/memakai/melepas ID ruang yang tidak ditemukan atau kosong |
| `RoomOccupiedException` | `exception` | Custom Exception (`extends IllegalStateException`) | Dilempar saat mencoba memakai ruang yang masih digunakan mata kuliah lain |
| `RoomManager` | `service` | Class (`implements Bookable`) | Menyimpan `Map<String, Room>` (`LinkedHashMap`), logika `addRoom`/`find`/`use`/`release`, 2 Stream API (`listFree()`, `summary()`), dan `exportProlog()` |
| `Main` | *(default)* | Entry point CLI | Menu interaktif (0–7), `seed()` 10 ruangan Gedung B12 (`B12-102` dipakai `"Algoritma"`), dan `try-catch` penanganan error |
| `RoomManagerTest` | `test` | Standalone Test Runner | 6 *automated unit tests* tanpa library eksternal |

### Menu dan Method yang Dipanggil di `Main.java`

| Menu | Fungsi | Method yang Dipanggil | Catatan Penting |
|---|---|---|---|
| `1` | Tambah ruang | `mgr.addRoom(Room)` | Bisa memilih **1 (`LectureRoom`)** atau **2 (`LabRoom` + input jumlah komputer)** |
| `2` | Pakai ruang | `mgr.use(id, course)` | Melempar `RoomNotFoundException` jika ID tidak ada, `RoomOccupiedException` jika terpakai, `IllegalArgumentException` jika `course` kosong |
| `3` | Ruang kosong | `mgr.listFree()` | Stream 1: `filter` + `sorted` kapasitas terbesar |
| `4` | Rekap ruang | `mgr.summary()` | Stream 2: `partitioningBy(Room::isFree, Collectors.counting())` |
| `5` | Lepas ruang | `mgr.release(id)` | Mengubah `usedBy` menjadi `null` |
| `6` | Semua ruang | `mgr.all().forEach(System.out::println)` | Polymorphism lewat `toString()` yang memanggil `getType()` |
| `7` | Ekspor Prolog | `mgr.exportProlog("prolog/data.pl")` | Menulis langsung ke `prolog/data.pl` |

---

## 4. Konsep Java, OOP, dan Exception Handling

| Konsep | Bukti di Kode Final | Alasan Teknis |
|---|---|---|
| **Abstraction** | `public abstract class Room` dengan `public abstract String getType();` | Tidak ada "ruangan umum" tanpa jenis spesifik; mencegah instansiasi `new Room(...)` langsung |
| **Inheritance** | `LectureRoom extends Room`, `LabRoom extends Room` memanggil `super(id, floor, capacity)` | Atribut bersama (`id`, `floor`, `capacity`, `usedBy`) tidak ditulis ulang; subclass menambah ciri khas masing-masing (`computers` di `LabRoom`) |
| **Polymorphism** | `Room.toString()` memanggil `getType()`; `mgr.all().forEach(System.out::println)` | Satu pemanggilan `getType()` pada referensi `Room` menghasilkan `"Ruang Kelas"` atau `"Lab (N komputer)"` secara dinamis sesuai tipe objek aslinya |
| **Interface** | `public interface Bookable` diimplementasi `public class RoomManager implements Bookable` | Memisahkan **kontrak perilaku** (`use`, `release`) dari **implementasinya**; berbeda dengan `abstract class Room` yang menyimpan *state*/atribut bersama |
| **Encapsulation** | Field di `Room` & `LabRoom` `private`; `rooms` di `RoomManager` `private final`; `all()` membungkus dengan `Collections.unmodifiableCollection(rooms.values())` | Mencegah pengubahan langsung struktur `Map` dari luar `RoomManager` dan menjaga validasi kapasitas/lantai di konstruktor |
| **Exception Handling** | Multi-level `try-catch` di `Main` + **3 Custom Exception** (`DuplicateRoomException`, `RoomNotFoundException`, `RoomOccupiedException`) | Membedakan penyebab error secara spesifik (duplikat vs tidak ditemukan vs sedang dipakai) dengan tetap kompatibel ke hierarki `RuntimeException` |
| **try-with-resources** | `try (PrintWriter w = new PrintWriter(new FileWriter(target)))` di `exportProlog()` & `try (Scanner in = new Scanner(System.in))` di `Main` | Menutup file dan stream input otomatis meskipun terjadi exception |

### Tabel Exception Lengkap (Versi Multi-File)

| Kondisi Error | Exception yang Dilempar | Superclass | Sumber |
|---|---|---|---|
| ID ruang sudah ada | `DuplicateRoomException` | `IllegalStateException` | `RoomManager.addRoom()` |
| Ruang sedang dipakai | `RoomOccupiedException` | `IllegalStateException` | `RoomManager.use()` |
| ID ruang tidak ditemukan / kosong | `RoomNotFoundException` | `IllegalArgumentException` | `RoomManager.find()` |
| `course` kosong, atau `floor < 1` / `capacity <= 0` / `computers < 0` | `IllegalArgumentException` | `RuntimeException` | `RoomManager.use()`, konstruktor `Room`/`LabRoom` |
| Input menu / angka bukan integer | `NumberFormatException` | `IllegalArgumentException` | `Integer.parseInt(...)` di `Main` |
| Gagal menulis file `data.pl` | `IOException` *(checked)* | `Exception` | `RoomManager.exportProlog()` |

**Dua jebakan klasik di esai:**
1. **Urutan `catch`:** Karena `NumberFormatException` adalah subclass `IllegalArgumentException` (dan `RoomNotFoundException` juga subclass `IllegalArgumentException`), maka di `Main.java` blok `catch (NumberFormatException e)` dan `catch (DuplicateRoomException | RoomNotFoundException | RoomOccupiedException e)` **wajib ditulis di atas** `catch (IllegalArgumentException | IllegalStateException e)`! Jika dibalik, kompilasi gagal (*already been caught*).
2. **Checked Exception:** `IOException` adalah *checked exception*, sehingga `exportProlog()` wajib mendeklarasikan `throws IOException` dan `Main` wajib menangkapnya dengan `catch (IOException e)`.

---

## 5. Collections, Generics, Lambda, dan Stream API

```java
// Stream 1 (listFree): ruang kosong, urut kapasitas terbesar ke terkecil
return rooms.values().stream()
        .filter(Room::isFree)
        .sorted(Comparator.comparingInt(Room::getCapacity).reversed())
        .toList();

// Stream 2 (summary): rekap jumlah ruang kosong (true) vs terpakai (false)
return rooms.values().stream()
        .collect(Collectors.partitioningBy(Room::isFree, Collectors.counting()));
```

* **Pipeline Stream:** sumber (`stream()`) $\rightarrow$ operasi *intermediate* yang malas/lazy (`filter`, `sorted`) $\rightarrow$ operasi *terminal* (`toList`, `collect`).
* **Sifat `Stream.toList()` (Java 16+):** menghasilkan `List` bertipe **unmodifiable** (tidak bisa ditambah/hapus elemennya).
* **Sifat `sorted()` yang stabil:** ruangan berkapasitas sama mempertahankan urutan penyisipan di `LinkedHashMap` (pada data `seed()`, keluar: `B12-207 (45)`, `B12-201 (40)`, `B12-202 (40)`, `B12-211 (40)`, `B12-113 (35)`, `B12-104 (30)`, `B12-105 (30)`, `B12-111 (25)`, `B12-212 (25)`).
* **`partitioningBy`:** selalu menghasilkan 2 key (`true` dan `false`), sehingga `s.get(true)` atau `s.get(false)` bernilai `0` (tidak pernah `null`) walau salah satu kelompok kosong.
* **`LinkedHashMap` vs `HashMap`:** `LinkedHashMap` dipilih karena mempertahankan urutan penambahan ruang *plus* pencarian ID $O(1)$, sedangkan `HashMap` tidak menjamin urutan.
* **Method Reference & Lambda:** `Room::isFree` ekuivalen dengan `r -> r.isFree()`. Panah `->` pada `case 1 -> ...` adalah sintaks *switch expression*, bukan lambda.

---

## 6. Prolog (`prolog/data.pl`, `prolog/rules.pl`, `prolog/queries.pl`)

* **Fakta dinamis (`data.pl` hasil ekspor Java, sudah dikelompokkan per predikat agar bebas warning `discontiguous`):**
  `room/1`, `capacity/2`, `floor/2`, dan `used/2` (`used(b12_102, algoritma).` untuk ruang terpakai; ruang kosong tidak punya fakta `used/2`).
* **Fakta statis (`rules.pl`):**
  `students(algoritma, 35).`, `students(basis_data, 25).`, `students(jaringan, 40).` dan rantai alternatif `alternative(b12_102, b12_201).`, `alternative(b12_201, b12_202).`, `alternative(b12_202, b12_207).`.
* **Deklarasi di awal `rules.pl`:** `:- dynamic used/2.` ditulis **sebelum** `:- consult('data.pl').` agar predikat `used/2` tetap dikenal meski semua ruangan sedang kosong.

```prolog
% R1: Ruang kosong (NAF - Negation as Failure)
free(R) :-
    room(R),
    \+ used(R, _).

% R2: Multi-kondisi (kosong DAN kapasitas >= jumlah mahasiswa)
suitable(R, C) :-
    free(R),
    capacity(R, K),
    students(C, N),
    K >= N.

% R3: Rekursif dengan Base Case & Cycle Guard (Visited list)
fallback(R, X) :-
    fallback_walk(R, X, [R]).

fallback_walk(R, A, Visited) :-
    alternative(R, A),
    \+ memberchk(A, Visited).
fallback_walk(R, Z, Visited) :-
    alternative(R, Y),
    \+ memberchk(Y, Visited),
    fallback_walk(Y, Z, [Y|Visited]).

% R4: Ruang pengganti yang juga sedang kosong
fallback_free(R, X) :-
    fallback(R, X),
    free(X).
```

* **`room(R)` sebelum `\+ used(R, _)`:** memastikan variabel `R` terikat (*ground*) dulu sebelum negasi dievaluasi (menghindari masalah *unsafe negation*).
* **NAF (`\+`):** berarti *"tidak dapat dibuktikan dari fakta yang ada"* (*closed-world assumption*).

### Tabel Query Uji & Jejak `fallback(b12_102, X)`

| Query | Hasil | Alasan Logika |
|---|---|---|
| `free(b12_104).` | `true` | `room(b12_104)` ada dan tidak ada fakta `used(b12_104, _)` |
| `free(b12_102).` | `false` | Terdapat `used(b12_102, algoritma)` di `data.pl` |
| `suitable(b12_111, algoritma).` | `false` | `free(b12_111)` benar, tetapi `25 >= 35` gagal |
| `suitable(R, basis_data).` | `b12_104 ; b12_105 ; b12_111 ; b12_113 ; b12_201 ; b12_202 ; b12_207 ; b12_211 ; b12_212` | `b12_102` gugur di `free/1`; 9 ruang lain kapasitas $\ge 25$ ditemukan satu per satu lewat *backtracking* (`;`) |
| `fallback(b12_102, X).` | `b12_201 ; b12_202 ; b12_207 ; false` | Penelusuran rekursif berantai lewat `alternative/2` dengan proteksi `Visited` |

**Jejak `fallback(b12_102, X)` (tulis atom lengkap `b12_...` saat ujian):**
1. Masuk `fallback_walk(b12_102, X, [b12_102])`.
2. Klausa 1 (*base case*): `alternative(b12_102, X)` $\rightarrow$ `X = b12_201`, lolos `\+ memberchk(b12_201, [b12_102])`. Solusi 1: **`X = b12_201`**.
3. User tekan `;` $\rightarrow$ masuk klausa 2 (*recursive case*): `Y = b12_201`, memanggil `fallback_walk(b12_201, Z, [b12_201, b12_102])`. Lewat klausa 1, `alternative(b12_201, b12_202)` $\rightarrow$ Solusi 2: **`X = b12_202`**.
4. User tekan `;` $\rightarrow$ di dalam `fallback_walk(b12_201, ...)` masuk klausa 2: `Y2 = b12_202`, memanggil `fallback_walk(b12_202, Z, [b12_202, b12_201, b12_102])`. Lewat klausa 1, `alternative(b12_202, b12_207)` $\rightarrow$ Solusi 3: **`X = b12_207`**.
5. User tekan `;` $\rightarrow$ `b12_207` tidak punya fakta `alternative(b12_207, _)` $\rightarrow$ **`false`**.

---

## 7. Keterkaitan Java dan Prolog

| Data di Java | Fakta di `prolog/data.pl` |
|---|---|
| `id = "B12-102"` | `room(b12_102).` |
| `getCapacity() = 40` | `capacity(b12_102, 40).` |
| `getFloor() = 1` | `floor(b12_102, 1).` |
| `usedBy = "Algoritma"` | `used(b12_102, algoritma).` |
| `usedBy = null` | *(tidak ditulis fakta `used/2`)* |

* Method `RoomManager.atom(s)` menormalisasi huruf kecil serta mengganti `-` dan spasi menjadi `_`, karena atom Prolog standar tidak diawali huruf kapital dan tidak boleh mengandung `-` atau spasi.
* Sinkronisasi bersifat **satu arah (Java $\rightarrow$ Prolog)** dan mengandalkan *closed-world assumption*: jika data di Java berubah tetapi Menu 7 belum dijalankan ulang, jawaban Prolog ikut usang.

---

## 8. Evolusi Kode (Perbaikan yang Sudah Diterapkan vs Kelemahan yang Masih Ada)

### A. Perbaikan yang Sudah Diterapkan pada Kode Final (Bahan Jawaban Refactoring / Changelog)
1. **Modularisasi ke 4 package (`model`, `service`, `exception`, `test`)** dari sebelumnya 1 file `Main.java` $\rightarrow$ meningkatkan *maintainability* dan keterbacaan tanpa mengubah kontrak Menu 1–7.
2. **Penambahan 3 Custom Exception** (`DuplicateRoomException`, `RoomNotFoundException`, `RoomOccupiedException`) menggantikan `IllegalStateException`/`IllegalArgumentException` mentah agar tipe kegagalan spesifik mudah dibedakan.
3. **Validasi input menyeluruh:** `RoomManager.use()` menolak `course` kosong (mencegah `used(b12_102, ).` di Prolog); konstruktor `Room`/`LabRoom` menolak `floor < 1`, `capacity <= 0`, dan `computers < 0`; `addRoom()` menormalisasi ID ke `.toUpperCase()` sehingga konsisten dengan `find()`.
4. **Menu 1 mendukung `LabRoom`:** user dapat memilih Ruang Kelas atau Lab Komputer + jumlah komputer.
5. **Sinkronisasi Prolog bebas warning & aman siklus:** `exportProlog("prolog/data.pl")` mengelompokkan fakta per predikat (bebas warning `discontiguous`), `:- dynamic used/2.` dipindah ke atas `:- consult('data.pl').`, `fallback/2` dilengkapi `Visited` list anti-siklus, dan ditambah rule `fallback_free/2`.
6. **Penambahan `RoomManagerTest.java` (6 automated unit tests)** untuk memastikan tidak ada regresi saat kode diubah.

### B. Kelemahan yang Masih Tersisa (Untuk Pertanyaan Kelemahan Lanjutan)
1. **`RoomManager` masih memegang manajemen koleksi, Stream, sekaligus ekspor Prolog:** ke depannya `exportProlog()` & `atom()` bisa diekstrak ke kelas terpisah `PrologExporter` (*Single Responsibility Principle*).
2. **`Room.setUsedBy(String)` masih `public`:** secara *encapsulation*, mutasi status pemakaian lebih aman dikemas menjadi method domain seperti `occupy(course)` / `vacate()` atau dibatasi aksesnya agar tidak bisa di-bypass langsung di luar `RoomManager`.
3. **Atribut `type/2` atau `computers/2` belum diekspor ke Prolog:** Prolog belum bisa memfilter khusus ruangan bertipe `LabRoom` atau jumlah komputer.
4. **Fakta `students/2` dan `alternative/2` masih statis di `rules.pl`:** ruangan baru yang ditambah lewat Menu 1 Java belum punya daftar ruang pengganti otomatis.
5. **Penyimpanan masih in-memory:** data hilang saat program Java ditutup (belum ada persistensi file/database).

---

## 9. Contoh Jawaban Esai yang Sudah Sinkron Kode Final

* **Soal 1 (Alur Menu 2 saat ruang terpakai / tidak ditemukan):**  
  `Main.handleUseRoom()` memanggil `mgr.use(id, course)`. Method `use()` memanggil `find(id)` yang menormalisasi ID ke `.toUpperCase()`. Jika tidak ditemukan, `find()` melempar `RoomNotFoundException`. Jika ditemukan tetapi `room.isFree()` bernilai `false`, `use()` melempar `RoomOccupiedException("B12-102 sedang dipakai oleh Algoritma.")`. Keduanya ditangkap oleh `catch (DuplicateRoomException | RoomNotFoundException | RoomOccupiedException e)` di `Main`, lalu dicetak `"Gagal: ..."` dan loop menu terus berjalan.
* **Soal 2 (Polymorphism):**  
  Menu 6 memanggil `mgr.all().forEach(System.out::println)`. `println` memanggil `Room.toString()`, yang di dalamnya memanggil method abstrak `getType()`. Pada runtime, objek `LectureRoom` mengembalikan `"Ruang Kelas"` dan `LabRoom` mengembalikan `"Lab (N komputer)"` melalui satu referensi bertipe `Room`.
* **Soal 3 (Refactoring):**  
  Contoh kuat: pemecahan 1 file menjadi 4 package + penerapan 3 *custom exception* (`DuplicateRoomException extends IllegalStateException`, dll.) + perbaikan `addRoom()` uppercase + `fallback/2` memakai `fallback_walk/3` dengan daftar `Visited`. Tekankan bahwa perilaku eksternal fitur lama (Menu 1–7 dan kontrak `fallback(R, X)`) tetap sama dan terverifikasi lewat **6/6 PASS** di `RoomManagerTest`.

---

## 10. Checklist Sebelum Tidur

* Hafal **9 tipe dalam 4 package** (`Bookable`, `Room`, `LectureRoom`, `LabRoom`, `RoomManager`, `Main`, `DuplicateRoomException`, `RoomNotFoundException`, `RoomOccupiedException`) + `RoomManagerTest` (6 unit test).
* Bisa menjelaskan urutan `catch` (`NumberFormatException` dan 3 custom exception **harus di atas** `IllegalArgumentException | IllegalStateException`).
* Bisa menulis ulang `free/1`, `suitable/2`, `fallback/2` (dengan `Visited`), dan `fallback_free/2` dari ingatan.
* Bisa menelusuri `fallback(b12_102, X)` lengkap dengan atom `b12_201`, `b12_202`, `b12_207` sampai `false`.
* Bisa menjelaskan `filter().sorted().toList()`, `partitioningBy`, dan alasan memilih `LinkedHashMap`.
* Hafal **3 perbaikan yang sudah diterapkan** dari baseline (multi-file + custom exception + validasi `use`/`Room`/`addRoom` + `fallback` anti-siklus) dan **3 kelemahan tersisa** (`PrologExporter`, `setUsedBy`, `students/2` & `alternative/2` statis / data in-memory).
