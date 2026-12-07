package model;

/**
 * Subclass LectureRoom merepresentasikan ruang kelas teori reguler.
 */
public class LectureRoom extends Room {

    public LectureRoom(String id, int floor, int capacity) {
        super(id, floor, capacity);
    }

    @Override
    public String getType() {
        return "Ruang Kelas";
    }
}
