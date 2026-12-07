package model;

/**
 * Subclass LabRoom merepresentasikan ruang laboratorium komputer.
 * Memiliki atribut tambahan jumlah komputer sebagai pembeda struktural dari LectureRoom.
 */
public class LabRoom extends Room {
    private final int computers;

    public LabRoom(String id, int floor, int capacity, int computers) {
        super(id, floor, capacity);
        if (computers < 0) {
            throw new IllegalArgumentException("Jumlah komputer tidak boleh negatif.");
        }
        this.computers = computers;
    }

    public int getComputers() {
        return computers;
    }

    @Override
    public String getType() {
        return "Lab (" + computers + " komputer)";
    }
}
