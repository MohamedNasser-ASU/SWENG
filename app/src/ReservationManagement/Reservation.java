package ReservationManagement;

import BillingManagement.Bill;
import GuestServices.Guest;
import RoomManagement.Room;
import exceptions.InvalidReservationException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** One booking: links one guest to one room for one stay. */
public class Reservation {
    private final String ref;
    private final Guest guest;
    private final Room room;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private final int guests;
    private final ArrayList<Extra> extras;
    private final double nightlyRate;
    private double total;
    private double fee;
    private ReservationStatus status;
    private Bill bill;

    /**
     * Normally created by ReservationManager.saveReservation.
     * SampleData also uses it to load past and current stays, so it does not reject past dates.
     */
    public Reservation(String ref, Guest guest, Room room, LocalDate checkIn, LocalDate checkOut,
                       int guests, List<Extra> extras, double nightlyRate, ReservationStatus status) {
        if (ref == null || ref.isBlank()) throw new InvalidReservationException("Reservation reference is missing.");
        if (guest == null) throw new InvalidReservationException("The reservation has no guest.");
        if (room == null) throw new InvalidReservationException("The reservation has no room.");
        if (checkIn == null || checkOut == null) throw new InvalidReservationException("Arrival and departure dates are required.");
        if (!checkOut.isAfter(checkIn)) throw new InvalidReservationException("Departure date must be after the arrival date.");
        if (guests < 1) throw new InvalidReservationException("A reservation needs at least 1 guest.");
        if (nightlyRate <= 0) throw new InvalidReservationException("Nightly rate must be greater than zero.");
        this.ref = ref;
        this.guest = guest;
        this.room = room;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.guests = guests;
        this.extras = extras == null ? new ArrayList<>() : new ArrayList<>(extras);
        this.nightlyRate = nightlyRate;
        this.status = status == null ? ReservationStatus.BOOKED : status;
        this.total = priceFor(nightlyRate, checkIn, checkOut, this.extras);
    }

    // ===== Booking rules =====

    /** Checks a new stay: both dates given, arrival not in the past, departure after arrival, at least 1 guest. */
    public static void validateStay(LocalDate checkIn, LocalDate checkOut, int guests) {
        if (checkIn == null || checkOut == null)
            throw new InvalidReservationException("Please choose arrival and departure dates.");
        if (checkIn.isBefore(LocalDate.now()))
            throw new InvalidReservationException("Arrival date cannot be in the past.");
        if (!checkOut.isAfter(checkIn))
            throw new InvalidReservationException("Departure date must be after the arrival date.");
        if (guests < 1)
            throw new InvalidReservationException("Number of guests must be at least 1.");
    }

    /** Nightly rate x number of nights + the price of each extra. */
    public static double priceFor(double nightlyRate, LocalDate checkIn, LocalDate checkOut, List<Extra> extras) {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double sum = nightlyRate * nights;
        if (extras != null) {
            for (Extra extra : extras) sum += extra.getPrice();
        }
        return Math.round(sum * 100) / 100.0;
    }

    /** Booked and checked-in stays hold the room. Cancelled and finished ones do not. */
    public boolean isActive() {
        return status == ReservationStatus.BOOKED || status == ReservationStatus.CHECKED_IN;
    }

    /** True when this stay shares at least one night with the given dates. */
    public boolean overlaps(LocalDate otherCheckIn, LocalDate otherCheckOut) {
        return checkIn.isBefore(otherCheckOut) && otherCheckIn.isBefore(checkOut);
    }

    public long getNights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public double getRoomCharges() {
        return Math.round(nightlyRate * getNights() * 100) / 100.0;
    }

    public double getExtrasTotal() {
        double sum = 0;
        for (Extra extra : extras) sum += extra.getPrice();
        return Math.round(sum * 100) / 100.0;
    }

    // ===== Changed only by ReservationManager =====

    void setDates(LocalDate newCheckIn, LocalDate newCheckOut) {
        this.checkIn = newCheckIn;
        this.checkOut = newCheckOut;
        this.total = priceFor(nightlyRate, newCheckIn, newCheckOut, extras);
    }

    void setStatus(ReservationStatus status) {
        this.status = status;
    }

    void setFee(double fee) {
        this.fee = fee;
    }

    /** Set by BillManager when the bill is first prepared. */
    public void setBill(Bill bill) {
        this.bill = bill;
    }

    // ===== Getters =====

    public String getRef() { return ref; }
    public Guest getGuest() { return guest; }
    public Room getRoom() { return room; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public int getGuests() { return guests; }
    public List<Extra> getExtras() { return new ArrayList<>(extras); }
    public double getNightlyRate() { return nightlyRate; }
    public double getTotal() { return total; }
    public double getFee() { return fee; }
    public ReservationStatus getStatus() { return status; }
    public Bill getBill() { return bill; }

    @Override
    public String toString() {
        return ref + " | " + guest.getFullName() + " | Room " + room.getNumber() + " | "
                + checkIn + " to " + checkOut + " | " + guests + " guest(s) | "
                + String.format("%.2f", total) + " | " + status;
    }
}
