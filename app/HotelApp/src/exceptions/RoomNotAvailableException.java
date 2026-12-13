package exceptions;

/** Thrown when a room cannot be booked for the requested stay. */
public class RoomNotAvailableException extends RuntimeException {
    public RoomNotAvailableException(String message) {
        super(message);
    }
}
