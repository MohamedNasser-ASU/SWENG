package exceptions;

/** Thrown when a user tries to open a record outside their permitted scope. */
public class AccessDeniedException extends RuntimeException {
    public AccessDeniedException(String message) {
        super(message);
    }
}
