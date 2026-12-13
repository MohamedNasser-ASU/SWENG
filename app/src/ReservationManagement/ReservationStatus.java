package ReservationManagement;

/** Reservation status: Booked, CheckedIn, CheckedOut or Cancelled. */
public enum ReservationStatus {
    BOOKED("Booked"),
    CHECKED_IN("Checked in"),
    CHECKED_OUT("Checked out"),
    CANCELLED("Cancelled");

    private final String label;

    ReservationStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
