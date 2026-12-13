package RoomManagement;

import java.time.LocalDate;

/** What the guest searches for: stay dates, party size and optional filters. */
public class SearchCriteria {
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final int guests;
    private final Filter filters;

    public SearchCriteria(LocalDate checkIn, LocalDate checkOut, int guests, Filter filters) {
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.guests = guests;
        this.filters = filters == null ? new Filter() : filters;
    }

    public SearchCriteria(LocalDate checkIn, LocalDate checkOut, int guests) {
        this(checkIn, checkOut, guests, null);
    }

    public LocalDate getCheckIn() { return checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public int getGuests() { return guests; }
    public Filter getFilters() { return filters; }
}
