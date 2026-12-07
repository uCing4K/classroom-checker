package exception;

/**
 * Exception yang dilempar ketika ID ruang yang ditambahkan sudah terdaftar di sistem.
 */
public class DuplicateRoomException extends IllegalStateException {
    public DuplicateRoomException(String message) {
        super(message);
    }
}
