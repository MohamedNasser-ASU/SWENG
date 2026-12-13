package ReservationManagement;

import GuestServices.Guest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** The room, stay dates, party size and extras the guest wants to book. */
public class BookingRequest {
    private final int roomNo;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final int guests;
    private final List<Extra> extras;
    private Guest guest;

    public BookingRequest(int roomNo, LocalDate checkIn, LocalDate checkOut, int guests, List<Extra> extras) {
        this.roomNo = roomNo;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.guests = guests;
        this.extras = extras == null ? new ArrayList<>() : new ArrayList<>(extras);
    }

    public int getRoomNo() { return roomNo; }
    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public int getGuests() { return guests; }
    public List<Extra> getExtras() { return new ArrayList<>(extras); }

    /** The guest making the booking. Set by Guest.makeReservation. */
    public Guest getGuest() { return guest; }
    public void setGuest(Guest guest) { this.guest = guest; }
}
