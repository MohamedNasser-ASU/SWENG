package ReservationManagement;

import java.time.LocalDate;

/** The answer to a proposed date change: is the room free, and what would the new total be. */
public class ChangePreview {
    private final boolean availability;
    private final double revisedTotal;
    private final LocalDate newCheckIn;
    private final LocalDate newCheckOut;

    public ChangePreview(boolean availability, double revisedTotal, LocalDate newCheckIn, LocalDate newCheckOut) {
        this.availability = availability;
        this.revisedTotal = revisedTotal;
        this.newCheckIn = newCheckIn;
        this.newCheckOut = newCheckOut;
    }

    public boolean isAvailable() { return availability; }
    public double getRevisedTotal() { return revisedTotal; }
    public LocalDate getNewCheckIn() { return newCheckIn; }
    public LocalDate getNewCheckOut() { return newCheckOut; }

    @Override
    public String toString() {
        return availability
                ? "Available from " + newCheckIn + " to " + newCheckOut + ". New total: " + String.format("%.2f", revisedTotal)
                : "The room is not available from " + newCheckIn + " to " + newCheckOut + ".";
    }
}
