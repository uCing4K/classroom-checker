package model;

/**
 * Abstract class Room merepresentasikan kerangka dasar entitas ruangan di Gedung B12.
 * Menerapkan Abstraction, Encapsulation, dan dasar Polymorphism via getType().
 */
public abstract class Room {
    private final String id;
    private final int floor;
    private final int capacity;
    private String usedBy; // null berarti ruang kosong

    protected Room(String id, int floor, int capacity) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID ruang tidak boleh kosong.");
        }
        if (floor < 1) {
            throw new IllegalArgumentException("Nomor lantai minimal 1.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Kapasitas ruang harus lebih dari 0.");
        }
        this.id = id.trim().toUpperCase();
        this.floor = floor;
        this.capacity = capacity;
        this.usedBy = null;
    }

    /**
     * Mengembalikan tipe/deskripsi spesifik ruang (di-override oleh subclass).
     */
    public abstract String getType();

    public String getId() {
        return id;
    }

    public int getFloor() {
        return floor;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getUsedBy() {
        return usedBy;
    }

    public boolean isFree() {
        return usedBy == null;
    }

    public void setUsedBy(String course) {
        this.usedBy = course;
    }

    @Override
    public String toString() {
        return String.format("%-8s lt.%d  kap.%-3d %-22s %s",
                id, floor, capacity, getType(),
                isFree() ? "KOSONG" : "dipakai: " + usedBy);
    }
}
