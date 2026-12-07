package service;

import exception.DuplicateRoomException;
import exception.RoomNotFoundException;
import exception.RoomOccupiedException;
import model.Room;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * RoomManager mengelola koleksi ruangan di Gedung B12, validasi penggunaan ruang,
 * pengolahan data berbasis Stream API, dan sinkronisasi fakta ke Prolog (data.pl).
 */
public class RoomManager implements Bookable {
    private final Map<String, Room> rooms = new LinkedHashMap<>();

    /**
     * Fitur 1: Menambahkan ruangan baru ke sistem.
     * Menolak jika objek null atau ID ruangan sudah terdaftar (DuplicateRoomException).
     */
    public void addRoom(Room room) {
        if (room == null) {
            throw new IllegalArgumentException("Data ruangan tidak boleh null.");
        }
        String key = room.getId().toUpperCase();
        if (rooms.containsKey(key)) {
            throw new DuplicateRoomException("ID ruang " + key + " sudah ada.");
        }
        rooms.put(key, room);
    }

    /**
     * Mencari ruangan berdasarkan ID (case-insensitive).
     * Melempar RoomNotFoundException jika ID tidak ditemukan.
     */
    public Room find(String roomId) {
        if (roomId == null || roomId.trim().isEmpty()) {
            throw new RoomNotFoundException("ID ruang tidak boleh kosong.");
        }
        String key = roomId.trim().toUpperCase();
        Room room = rooms.get(key);
        if (room == null) {
            throw new RoomNotFoundException("ID ruang tidak ditemukan: " + roomId);
        }
        return room;
    }

    /**
     * Fitur 2: Menggunakan ruang kosong untuk mata kuliah tertentu.
     * Menolak jika ruangan tidak ditemukan atau sedang dipakai (RoomOccupiedException).
     */
    @Override
    public void use(String roomId, String course) {
        if (course == null || course.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama mata kuliah tidak boleh kosong.");
        }
        Room room = find(roomId);
        if (!room.isFree()) {
            throw new RoomOccupiedException(room.getId() + " sedang dipakai oleh " + room.getUsedBy() + ".");
        }
        room.setUsedBy(course.trim());
    }

    /**
     * Melepaskan/mengosongkan ruangan yang sedang dipakai.
     */
    @Override
    public void release(String roomId) {
        Room room = find(roomId);
        room.setUsedBy(null);
    }

    /**
     * Fitur 3 (Stream API 1):
     * Menyaring daftar ruang yang sedang kosong dan mengurutkan dari kapasitas terbesar.
     */
    public List<Room> listFree() {
        return rooms.values().stream()
                .filter(Room::isFree)
                .sorted(Comparator.comparingInt(Room::getCapacity).reversed())
                .toList();
    }

    /**
     * Fitur 4 (Stream API 2):
     * Merekap jumlah ruang kosong (key=true) dan ruang terpakai (key=false).
     */
    public Map<Boolean, Long> summary() {
        return rooms.values().stream()
                .collect(Collectors.partitioningBy(Room::isFree, Collectors.counting()));
    }

    public Collection<Room> all() {
        return Collections.unmodifiableCollection(rooms.values());
    }

    /**
     * Mengonversi ID atau nama mata kuliah menjadi atom Prolog yang valid (snake_case).
     * Contoh: "B12-102" -> "b12_102", "Basis Data" -> "basis_data".
     */
    public static String atom(String value) {
        return value.trim().toLowerCase().replace('-', '_').replace(' ', '_');
    }

    /**
     * Mengekspor state ruangan saat ini menjadi fakta SWI-Prolog (room/1, capacity/2, floor/2, used/2).
     */
    public void exportProlog(String path) throws IOException {
        File target = new File(path);
        File parent = target.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (PrintWriter w = new PrintWriter(new FileWriter(target))) {
            w.println("% data.pl - dihasilkan otomatis oleh Java RoomManager");
            w.println("% Sinkronisasi state ruangan Gedung B12 untuk SWI-Prolog");
            w.println();

            w.println("% Fakta daftar ruangan");
            for (Room r : rooms.values()) {
                w.printf("room(%s).%n", atom(r.getId()));
            }
            w.println();

            w.println("% Fakta kapasitas ruangan");
            for (Room r : rooms.values()) {
                w.printf("capacity(%s, %d).%n", atom(r.getId()), r.getCapacity());
            }
            w.println();

            w.println("% Fakta lantai ruangan");
            for (Room r : rooms.values()) {
                w.printf("floor(%s, %d).%n", atom(r.getId()), r.getFloor());
            }
            w.println();

            w.println("% Fakta ruangan yang sedang digunakan");
            for (Room r : rooms.values()) {
                if (!r.isFree()) {
                    w.printf("used(%s, %s).%n", atom(r.getId()), atom(r.getUsedBy()));
                }
            }
        }
    }
}
