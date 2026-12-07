package exception;

/**
 * Exception yang dilempar ketika mencoba memakai ruang yang saat ini sedang digunakan.
 */
public class RoomOccupiedException extends IllegalStateException {
    public RoomOccupiedException(String message) {
        super(message);
    }
}
