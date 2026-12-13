package exceptions;

/** Thrown when entered details (registration, profile, room, staff, policy) are missing or invalid. */
public class InvalidDetailsException extends RuntimeException {
    public InvalidDetailsException(String message) {
        super(message);
    }
}
