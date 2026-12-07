package test;

import exception.DuplicateRoomException;
import exception.RoomNotFoundException;
import exception.RoomOccupiedException;
import model.LabRoom;
import model.LectureRoom;
import model.Room;
import service.RoomManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Automated Unit Tests (Standalone Runner) untuk memverifikasi fitur Classroom Checker.
 * Memenuhi syarat minimal 5 pengujian Java pada pengumpulan Pertemuan 13.
 */
public class RoomManagerTest {

    public static void main(String[] args) {
        System.out.println("==============================================================");
        System.out.println("   AUTOMATED UNIT TESTS: CLASSROOM CHECKER GEDUNG B12");
        System.out.println("==============================================================");

        int passed = 0;
        int failed = 0;

        try {
            testAddRoomAndRejectDuplicate();
            System.out.println("[PASS] Test 1: Tambah ruang berhasil & ID duplikat ditolak (DuplicateRoomException)");
            passed++;
        } catch (Throwable t) {
            System.out.println("[FAIL] Test 1: " + t.getMessage());
            failed++;
        }

        try {
            testUseRoomAndRejectOccupied();
            System.out.println("[PASS] Test 2: Pakai ruang kosong berhasil & ruang terpakai ditolak (RoomOccupiedException)");
            passed++;
        } catch (Throwable t) {
            System.out.println("[FAIL] Test 2: " + t.getMessage());
            failed++;
        }

        try {
            testNotFoundAndReleaseRoom();
            System.out.println("[PASS] Test 3: ID ruang tidak valid ditolak (RoomNotFoundException) & release() mengosongkan ruang");
            passed++;
        } catch (Throwable t) {
            System.out.println("[FAIL] Test 3: " + t.getMessage());
            failed++;
        }

        try {
            testStreamListFreeSortedByCapacityDesc();
            System.out.println("[PASS] Test 4: Stream API listFree() menyaring ruang kosong & urut kapasitas terbesar");
            passed++;
        } catch (Throwable t) {
            System.out.println("[FAIL] Test 4: " + t.getMessage());
            failed++;
        }

        try {
            testStreamSummaryPartitioningBy();
            System.out.println("[PASS] Test 5: Stream API summary() menghitung ruang kosong vs terpakai (partitioningBy)");
            passed++;
        } catch (Throwable t) {
            System.out.println("[FAIL] Test 5: " + t.getMessage());
            failed++;
        }

        try {
            testExportPrologGeneratesValidFacts();
            System.out.println("[PASS] Test 6: exportProlog() menghasilkan fakta room/1, capacity/2, floor/2, used/2");
            passed++;
        } catch (Throwable t) {
            System.out.println("[FAIL] Test 6: " + t.getMessage());
            failed++;
        }

        System.out.println("==============================================================");
        System.out.printf("   HASIL PENGUJIAN JAVA: %d LULUS, %d GAGAL (Total: %d)%n", passed, failed, passed + failed);
        System.out.println("==============================================================");

        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testAddRoomAndRejectDuplicate() {
        RoomManager mgr = new RoomManager();
        mgr.addRoom(new LectureRoom("B12-104", 1, 30));
        mgr.addRoom(new LabRoom("B12-111", 1, 25, 25));

        if (mgr.all().size() != 2) {
            throw new AssertionError("Jumlah ruang seharusnya 2, aktual: " + mgr.all().size());
        }

        try {
            mgr.addRoom(new LectureRoom("b12-104", 1, 40));
            throw new AssertionError("Seharusnya melempar DuplicateRoomException untuk ID duplikat.");
        } catch (DuplicateRoomException expected) {
            // Lolos
        }
    }

    private static void testUseRoomAndRejectOccupied() {
        RoomManager mgr = new RoomManager();
        mgr.addRoom(new LectureRoom("B12-102", 1, 40));

        mgr.use("B12-102", "Algoritma");
        Room room = mgr.find("B12-102");
        if (room.isFree() || !"Algoritma".equals(room.getUsedBy())) {
            throw new AssertionError("Status ruang B12-102 seharusnya terpakai oleh Algoritma.");
        }

        try {
            mgr.use("B12-102", "Basis Data");
            throw new AssertionError("Seharusnya melempar RoomOccupiedException saat ruang sedang dipakai.");
        } catch (RoomOccupiedException expected) {
            // Lolos
        }

        try {
            mgr.use("B12-102", "   ");
            throw new AssertionError("Seharusnya menolak nama mata kuliah kosong dengan IllegalArgumentException.");
        } catch (IllegalArgumentException expected) {
            // Lolos
        }
    }

    private static void testNotFoundAndReleaseRoom() {
        RoomManager mgr = new RoomManager();
        mgr.addRoom(new LectureRoom("B12-201", 2, 40));
        mgr.use("B12-201", "Jaringan");

        mgr.release("b12-201");
        if (!mgr.find("B12-201").isFree()) {
            throw new AssertionError("Ruang B12-201 seharusnya kosong setelah release().");
        }

        try {
            mgr.use("B12-999", "Algoritma");
            throw new AssertionError("Seharusnya melempar RoomNotFoundException untuk ID B12-999.");
        } catch (RoomNotFoundException expected) {
            // Lolos
        }
    }

    private static void testStreamListFreeSortedByCapacityDesc() {
        RoomManager mgr = new RoomManager();
        mgr.addRoom(new LectureRoom("B12-104", 1, 30));
        mgr.addRoom(new LectureRoom("B12-207", 2, 45));
        mgr.addRoom(new LectureRoom("B12-102", 1, 40));
        mgr.addRoom(new LabRoom("B12-111", 1, 25, 25));

        // B12-102 dipakai sehingga tidak boleh muncul di listFree()
        mgr.use("B12-102", "Algoritma");

        List<Room> free = mgr.listFree();
        if (free.size() != 3) {
            throw new AssertionError("Jumlah ruang kosong seharusnya 3, aktual: " + free.size());
        }
        if (!"B12-207".equals(free.get(0).getId())
                || !"B12-104".equals(free.get(1).getId())
                || !"B12-111".equals(free.get(2).getId())) {
            throw new AssertionError("Urutan kapasitas terbesar tidak sesuai: " + free);
        }
    }

    private static void testStreamSummaryPartitioningBy() {
        RoomManager mgr = new RoomManager();
        mgr.addRoom(new LectureRoom("B12-102", 1, 40));
        mgr.addRoom(new LectureRoom("B12-104", 1, 30));
        mgr.addRoom(new LabRoom("B12-111", 1, 25, 25));
        mgr.use("B12-102", "Algoritma");

        Map<Boolean, Long> sum = mgr.summary();
        if (sum.get(true) != 2L || sum.get(false) != 1L) {
            throw new AssertionError("Rekap salah: kosong=" + sum.get(true) + ", terpakai=" + sum.get(false));
        }
    }

    private static void testExportPrologGeneratesValidFacts() throws IOException {
        RoomManager mgr = new RoomManager();
        mgr.addRoom(new LectureRoom("B12-102", 1, 40));
        mgr.addRoom(new LabRoom("B12-111", 1, 25, 25));
        mgr.use("B12-102", "Algoritma");

        Path tempFile = Files.createTempFile("classroom_data_", ".pl");
        try {
            mgr.exportProlog(tempFile.toString());
            String content = Files.readString(tempFile);
            if (!content.contains("room(b12_102).")
                    || !content.contains("capacity(b12_102, 40).")
                    || !content.contains("floor(b12_102, 1).")
                    || !content.contains("used(b12_102, algoritma).")
                    || !content.contains("room(b12_111).")) {
                throw new AssertionError("Konten ekspor Prolog tidak sesuai:\n" + content);
            }
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }
}
