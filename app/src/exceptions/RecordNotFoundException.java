package exceptions;

/** Thrown when a requested record (room, reservation, bill, account) does not exist. */
public class RecordNotFoundException extends RuntimeException {
    public RecordNotFoundException(String message) {
        super(message);
    }
}
