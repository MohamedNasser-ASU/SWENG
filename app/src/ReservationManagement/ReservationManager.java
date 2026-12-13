package ReservationManagement;

import RoomManagement.Room;
import RoomManagement.RoomManager;
import exceptions.AccessDeniedException;
import exceptions.InvalidReservationException;
import exceptions.RecordNotFoundException;
import exceptions.RoomNotAvailableException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Holds every reservation and applies the booking, change, check-in and checkout rules. */
public class ReservationManager {
    private final ArrayList<Reservation> reservations = new ArrayList<>();
    private final ArrayList<Extra> extraOptions = new ArrayList<>();
    private final RoomManager roomManager;

    public ReservationManager(RoomManager roomManager) {
        this.roomManager = roomManager;
    }

    /** UC-10. Price of the request before it is confirmed. */
    public double calculateTotal(BookingRequest request) {
        checkRequest(request);
        Room room = roomManager.getRoom(request.getRoomNo());
        if (room.getCapacity() < request.getGuests())
            throw new InvalidReservationException("Room " + room.getNumber() + " holds up to " + room.getCapacity() + " guests.");
        return Reservation.priceFor(room.getRate(), request.getCheckIn(), request.getCheckOut(), request.getExtras());
    }

    /**
     * UC-10. Rechecks availability and saves in one step (synchronized),
     * so two competing requests for the same nights cannot both succeed.
     */
    public synchronized Reservation saveReservation(BookingRequest request) {
        checkRequest(request);
        if (request.getGuest() == null) throw new InvalidReservationException("The booking has no guest.");
        Room room = roomManager.getRoom(request.getRoomNo());
        if (room.getCapacity() < request.getGuests())
            throw new InvalidReservationException("Room " + room.getNumber() + " holds up to " + room.getCapacity() + " guests.");
        if (!room.isInService())
            throw new RoomNotAvailableException("Room " + room.getNumber() + " is out of service. Please choose another room.");
        if (!roomManager.isAvailable(room.getNumber(), request.getGuests(), request.getCheckIn(), request.getCheckOut()))
            throw new RoomNotAvailableException("Room " + room.getNumber()
                    + " is no longer available for these dates. Please search again.");
        Reservation reservation = new Reservation(nextRef(), request.getGuest(), room, request.getCheckIn(),
                request.getCheckOut(), request.getGuests(), request.getExtras(), room.getRate(), ReservationStatus.BOOKED);
        addReservation(reservation);
        return reservation;
    }

    /** UC-11. Every booking of one guest: upcoming, past and cancelled. */
    public List<Reservation> findByGuest(String guestId) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation reservation : reservations) {
            if (reservation.getGuest().getGuestId().equals(guestId)) result.add(reservation);
        }
        return result;
    }

    /** UC-06 for a guest: only their own reservation. */
    public Reservation findByRef(String ref, String guestId) {
        Reservation reservation = findByRef(ref);
        if (!reservation.getGuest().getGuestId().equals(guestId))
            throw new AccessDeniedException("You can only open your own reservations.");
        return reservation;
    }

    /** UC-06 / UC-16 for staff. */
    public Reservation findByRef(String ref) {
        if (ref != null) {
            for (Reservation reservation : reservations) {
                if (reservation.getRef().equalsIgnoreCase(ref.trim())) return reservation;
            }
        }
        throw new RecordNotFoundException("No reservation found with reference '" + ref + "'.");
    }

    /** UC-12. Only a booked stay can change, and only before its arrival date. Otherwise throws with the reason. */
    public boolean canModify(String ref) {
        Reservation reservation = findByRef(ref);
        if (reservation.getStatus() != ReservationStatus.BOOKED)
            throw new InvalidReservationException("Only a booked reservation can be changed. This one is "
                    + reservation.getStatus() + ".");
        if (!LocalDate.now().isBefore(reservation.getCheckIn()))
            throw new InvalidReservationException("Dates can only be changed before the arrival date.");
        return true;
    }

    /** UC-12. Checks the new dates (ignoring this booking itself) and quotes the revised total. */
    public ChangePreview checkChange(String ref, LocalDate newCheckIn, LocalDate newCheckOut) {
        canModify(ref);
        Reservation reservation = findByRef(ref);
        Reservation.validateStay(newCheckIn, newCheckOut, reservation.getGuests());
        boolean available = roomManager.isAvailable(reservation.getRoom().getNumber(), reservation.getGuests(),
                newCheckIn, newCheckOut, reservation.getRef());
        double revisedTotal = Reservation.priceFor(reservation.getNightlyRate(), newCheckIn, newCheckOut,
                reservation.getExtras());
        return new ChangePreview(available, revisedTotal, newCheckIn, newCheckOut);
    }

    /** UC-12. Rechecks and saves together. If the room was taken, the original dates stay. */
    public synchronized Reservation updateDates(String ref, LocalDate newCheckIn, LocalDate newCheckOut) {
        canModify(ref);
        Reservation reservation = findByRef(ref);
        Reservation.validateStay(newCheckIn, newCheckOut, reservation.getGuests());
        if (!roomManager.isAvailable(reservation.getRoom().getNumber(), reservation.getGuests(),
                newCheckIn, newCheckOut, reservation.getRef()))
            throw new RoomNotAvailableException("Room " + reservation.getRoom().getNumber()
                    + " is not available for the new dates. Your original booking is unchanged.");
        reservation.setDates(newCheckIn, newCheckOut);
        return reservation;
    }

    /** UC-13. Marks it cancelled and records the fee. The dates are released because it is no longer active. */
    public void cancelReservation(String ref, double fee) {
        Reservation reservation = findByRef(ref);
        if (reservation.getStatus() != ReservationStatus.BOOKED)
            throw new InvalidReservationException("Only a booked reservation can be cancelled. This one is "
                    + reservation.getStatus() + ".");
        if (fee < 0) throw new InvalidReservationException("Cancellation fee cannot be negative.");
        reservation.setFee(fee);
        reservation.setStatus(ReservationStatus.CANCELLED);
    }

    /** UC-17. Booked stays arriving on the date. */
    public List<Reservation> findArrivals(LocalDate date) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation reservation : reservations) {
            if (reservation.getStatus() == ReservationStatus.BOOKED && reservation.getCheckIn().equals(date))
                result.add(reservation);
        }
        return result;
    }

    /** UC-17. Checked-in stays due to leave on the date. */
    public List<Reservation> findDepartures(LocalDate date) {
        List<Reservation> result = new ArrayList<>();
        for (Reservation reservation : reservations) {
            if (reservation.getStatus() == ReservationStatus.CHECKED_IN && reservation.getCheckOut().equals(date))
                result.add(reservation);
        }
        return result;
    }

    /** UC-18. Only a booked stay, on its arrival date. Otherwise throws with the reason. */
    public boolean canCheckIn(String ref, LocalDate today) {
        Reservation reservation = findByRef(ref);
        if (reservation.getStatus() != ReservationStatus.BOOKED)
            throw new InvalidReservationException("Only a booked reservation can be checked in. This one is "
                    + reservation.getStatus() + ".");
        if (!reservation.getCheckIn().equals(today))
            throw new InvalidReservationException("This reservation arrives on " + reservation.getCheckIn()
                    + ", not today (" + today + ").");
        return true;
    }

    /** UC-18. */
    public Reservation markCheckedIn(String ref) {
        canCheckIn(ref, LocalDate.now());
        Reservation reservation = findByRef(ref);
        reservation.setStatus(ReservationStatus.CHECKED_IN);
        return reservation;
    }

    /**
     * UC-19. Only a checked-in stay can be checked out. staffId is the staff member handling it,
     * or the guest's own id when the guest checks out (ownership is checked by Guest first).
     */
    public boolean canCheckOut(String ref, String staffId) {
        if (staffId == null || staffId.isBlank())
            throw new AccessDeniedException("Checkout must be started by the guest or a staff member.");
        Reservation reservation = findByRef(ref);
        if (reservation.getStatus() != ReservationStatus.CHECKED_IN)
            throw new InvalidReservationException("Only a checked-in stay can be checked out. This one is "
                    + reservation.getStatus() + ".");
        return true;
    }

    /** UC-19. Can never happen twice, because the status is no longer CheckedIn afterwards. */
    public Reservation markCheckedOut(String ref) {
        Reservation reservation = findByRef(ref);
        if (reservation.getStatus() != ReservationStatus.CHECKED_IN)
            throw new InvalidReservationException("Only a checked-in stay can be checked out. This one is "
                    + reservation.getStatus() + ".");
        reservation.setStatus(ReservationStatus.CHECKED_OUT);
        return reservation;
    }

    /** UC-28. Rooms currently occupied. */
    public int countCheckedIn() {
        int count = 0;
        for (Reservation reservation : reservations) {
            if (reservation.getStatus() == ReservationStatus.CHECKED_IN) count++;
        }
        return count;
    }

    // ===== Helpers that are not on the class diagram =====

    /** Adds a reservation to the list and links it to its room and guest. Used by saveReservation and SampleData. */
    public void addReservation(Reservation reservation) {
        reservations.add(reservation);
        reservation.getRoom().addReservation(reservation);
        reservation.getGuest().addReservation(reservation);
    }

    /** The extras a guest can choose when booking (breakfast, parking and so on). */
    public List<Extra> getExtraOptions() {
        return new ArrayList<>(extraOptions);
    }

    public void addExtraOption(Extra extra) {
        if (extra != null) extraOptions.add(extra);
    }

    public List<Reservation> getReservations() {
        return new ArrayList<>(reservations);
    }

    private void checkRequest(BookingRequest request) {
        if (request == null) throw new InvalidReservationException("Booking details are missing.");
        Reservation.validateStay(request.getCheckIn(), request.getCheckOut(), request.getGuests());
    }

    private String nextRef() {
        return "R" + (1001 + reservations.size());
    }
}
