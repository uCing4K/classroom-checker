import exception.DuplicateRoomException;
import exception.RoomNotFoundException;
import exception.RoomOccupiedException;
import model.LabRoom;
import model.LectureRoom;
import model.Room;
import service.RoomManager;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Entry point CLI interaktif untuk aplikasi Classroom Checker Gedung B12.
 * Tugas Besar Pemrograman Lanjut — TI-A Kelompok 5.
 */
public class Main {
    private static final String DEFAULT_PROLOG_DATA_PATH = "prolog/data.pl";

    public static void main(String[] args) {
        RoomManager mgr = new RoomManager();
        seed(mgr);

        try (Scanner in = new Scanner(System.in)) {
            while (true) {
                printMenu();
                int choice;
                try {
                    choice = Integer.parseInt(in.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Peringatan: masukkan angka menu (0-7)!");
                    continue;
                }

                try {
                    switch (choice) {
                        case 1 -> handleAddRoom(mgr, in);
                        case 2 -> handleUseRoom(mgr, in);
                        case 3 -> handleListFree(mgr);
                        case 4 -> handleSummary(mgr);
                        case 5 -> handleReleaseRoom(mgr, in);
                        case 6 -> handleListAll(mgr);
                        case 7 -> handleExportProlog(mgr);
                        case 0 -> {
                            System.out.println("Selesai. Terima kasih telah menggunakan Classroom Checker B12.");
                            return;
                        }
                        default -> System.out.println("Menu tidak tersedia. Pilih angka 0 sampai 7.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Peringatan: input angka tidak valid!");
                } catch (DuplicateRoomException | RoomNotFoundException | RoomOccupiedException e) {
                    System.out.println("Gagal: " + e.getMessage());
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println("Gagal: " + e.getMessage());
                } catch (IOException e) {
                    System.out.println("Gagal menulis file Prolog: " + e.getMessage());
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== CLASSROOM CHECKER GEDUNG B12 ===");
        System.out.println("1. Tambah ruang");
        System.out.println("2. Pakai ruang");
        System.out.println("3. Lihat ruang kosong (urut kapasitas terbesar)");
        System.out.println("4. Rekap ruang kosong vs terpakai");
        System.out.println("5. Lepas ruang");
        System.out.println("6. Tampilkan semua ruang");
        System.out.println("7. Ekspor fakta ke Prolog (" + DEFAULT_PROLOG_DATA_PATH + ")");
        System.out.println("0. Keluar");
        System.out.print("Pilih: ");
    }

    private static void handleAddRoom(RoomManager mgr, Scanner in) {
        System.out.print("Jenis ruang (1 = Ruang Kelas, 2 = Lab Komputer): ");
        int type = Integer.parseInt(in.nextLine().trim());

        System.out.print("ID ruang (mis. B12-114): ");
        String id = in.nextLine().trim().toUpperCase();

        System.out.print("Lantai: ");
        int floor = Integer.parseInt(in.nextLine().trim());

        System.out.print("Kapasitas: ");
        int cap = Integer.parseInt(in.nextLine().trim());

        if (type == 2) {
            System.out.print("Jumlah komputer: ");
            int computers = Integer.parseInt(in.nextLine().trim());
            mgr.addRoom(new LabRoom(id, floor, cap, computers));
        } else if (type == 1) {
            mgr.addRoom(new LectureRoom(id, floor, cap));
        } else {
            throw new IllegalArgumentException("Jenis ruang tidak dikenal (pilih 1 atau 2).");
        }
        System.out.println("Berhasil: ruang " + id + " ditambahkan.");
    }

    private static void handleUseRoom(RoomManager mgr, Scanner in) {
        System.out.print("ID ruang (mis. B12-104): ");
        String id = in.nextLine().trim();
        System.out.print("Nama mata kuliah: ");
        String course = in.nextLine().trim();
        mgr.use(id, course);
        System.out.println("Berhasil: ruang " + id.toUpperCase() + " dipakai oleh " + course + ".");
    }

    private static void handleListFree(RoomManager mgr) {
        List<Room> freeRooms = mgr.listFree();
        if (freeRooms.isEmpty()) {
            System.out.println("Tidak ada ruang yang kosong saat ini.");
            return;
        }
        System.out.println("\n--- DAFTAR RUANG KOSONG (URUT KAPASITAS TERBESAR) ---");
        freeRooms.forEach(System.out::println);
    }

    private static void handleSummary(RoomManager mgr) {
        Map<Boolean, Long> s = mgr.summary();
        System.out.println("Rekap Gedung B12 -> Kosong: " + s.get(true) + " | Terpakai: " + s.get(false));
    }

    private static void handleReleaseRoom(RoomManager mgr, Scanner in) {
        System.out.print("ID ruang yang dilepas: ");
        String id = in.nextLine().trim();
        mgr.release(id);
        System.out.println("Berhasil: ruang " + id.toUpperCase() + " sekarang KOSONG.");
    }

    private static void handleListAll(RoomManager mgr) {
        System.out.println("\n--- SEMUA RUANG GEDUNG B12 ---");
        mgr.all().forEach(System.out::println); // Polymorphism: memanggil getType() via toString()
    }

    private static void handleExportProlog(RoomManager mgr) throws IOException {
        mgr.exportProlog(DEFAULT_PROLOG_DATA_PATH);
        System.out.println("Berhasil: fakta Prolog diekspor ke " + DEFAULT_PROLOG_DATA_PATH);
    }

    /**
     * Mengisi data awal 10 ruangan Gedung B12 (data contoh dari denah B12).
     */
    public static void seed(RoomManager m) {
        m.addRoom(new LectureRoom("B12-102", 1, 40));
        m.addRoom(new LectureRoom("B12-104", 1, 30));
        m.addRoom(new LectureRoom("B12-105", 1, 30));
        m.addRoom(new LabRoom("B12-111", 1, 25, 25));
        m.addRoom(new LabRoom("B12-113", 1, 35, 30));
        m.addRoom(new LectureRoom("B12-201", 2, 40));
        m.addRoom(new LectureRoom("B12-202", 2, 40));
        m.addRoom(new LectureRoom("B12-207", 2, 45));
        m.addRoom(new LabRoom("B12-211", 2, 40, 35));
        m.addRoom(new LabRoom("B12-212", 2, 25, 20));
        m.use("B12-102", "Algoritma");
    }
}
