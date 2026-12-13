package exceptions;

/** Thrown when a payment or checkout breaks a billing rule. */
public class InvalidPaymentException extends RuntimeException {
    public InvalidPaymentException(String message) {
        super(message);
    }
}
