package exception;

/**
 * Exception yang dilempar ketika ID ruang tidak ditemukan dalam daftar ruangan Gedung B12.
 */
public class RoomNotFoundException extends IllegalArgumentException {
    public RoomNotFoundException(String message) {
        super(message);
    }
}
