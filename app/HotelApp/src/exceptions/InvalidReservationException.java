package exceptions;

/** Thrown when a reservation action breaks a booking rule (dates, status, party size). */
public class InvalidReservationException extends RuntimeException {
    public InvalidReservationException(String message) {
        super(message);
    }
}
