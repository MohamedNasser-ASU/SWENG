package GuestServices;

import AccountManagement.AccountManager;
import AccountManagement.RegistrationDetails;
import AccountManagement.Role;
import AccountManagement.User;
import Application.HotelApplication;
import BillingManagement.Bill;
import PolicyManagement.CancellationResult;
import ReservationManagement.BookingRequest;
import ReservationManagement.ChangePreview;
import ReservationManagement.Reservation;
import RoomManagement.Room;
import RoomManagement.SearchCriteria;
import exceptions.AccessDeniedException;
import exceptions.InvalidDetailsException;
import exceptions.InvalidPaymentException;
import exceptions.InvalidReservationException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** A hotel guest. Every action on a reservation first checks that the reservation belongs to this guest. */
public class Guest extends User {
    private final String guestId;
    private final ArrayList<Reservation> reservations = new ArrayList<>();

    public Guest(String userId, String guestId, String username, String password,
                 String fullName, String email, String phone) {
        super(userId, username, password, Role.GUEST, fullName, email, phone);
        this.guestId = guestId;
    }

    /** UC-07. Available before login. */
    public static Guest registerGuest(RegistrationDetails details) {
        AccountManager accounts = HotelApplication.getAccountManager();
        accounts.validateDetails(details);
        if (accounts.isUsernameTaken(details.getUsername()))
            throw new InvalidDetailsException("The username '" + details.getUsername() + "' is already taken.");
        return accounts.addGuest(details);
    }

    /** UC-08. */
    public List<Room> searchRooms(SearchCriteria criteria) {
        return HotelApplication.getRoomManager().findAvailableRooms(criteria);
    }

    /** UC-09. */
    public Room getRoomDetails(int roomNo) {
        return HotelApplication.getRoomManager().getRoom(roomNo);
    }

    /** UC-10. The total shown before the guest confirms. */
    public double getTotal(BookingRequest request) {
        return HotelApplication.getReservationManager().calculateTotal(request);
    }

    /** UC-10. */
    public Reservation makeReservation(BookingRequest request) {
        if (request == null) throw new InvalidReservationException("Booking details are missing.");
        request.setGuest(this);
        return HotelApplication.getReservationManager().saveReservation(request);
    }

    /** UC-11. */
    public List<Reservation> getBookingHistory() {
        return HotelApplication.getReservationManager().findByGuest(guestId);
    }

    /** UC-06. A guest can only open their own reservations. */
    @Override
    public Reservation getReservation(String ref) {
        return HotelApplication.getReservationManager().findByRef(ref, guestId);
    }

    /** UC-05. A guest can only open their own bills. */
    @Override
    public Bill getBill(String billId) {
        Bill bill = super.getBill(billId);
        if (!bill.getReservation().getGuest().getGuestId().equals(guestId))
            throw new AccessDeniedException("You can only view your own bills.");
        return bill;
    }

    /** UC-12. True when the booking can be changed; otherwise throws with the reason. */
    public boolean startModification(String ref) {
        getReservation(ref);
        return HotelApplication.getReservationManager().canModify(ref);
    }

    /** UC-12. */
    public ChangePreview previewChange(String ref, LocalDate newCheckIn, LocalDate newCheckOut) {
        getReservation(ref);
        return HotelApplication.getReservationManager().checkChange(ref, newCheckIn, newCheckOut);
    }

    /** UC-12. */
    public Reservation changeDates(String ref, LocalDate newCheckIn, LocalDate newCheckOut) {
        getReservation(ref);
        return HotelApplication.getReservationManager().updateDates(ref, newCheckIn, newCheckOut);
    }

    /** UC-13. Shows whether cancelling is allowed and the fee, without changing anything. */
    public CancellationResult requestCancellation(String ref) {
        getReservation(ref);
        return HotelApplication.getCancellationPolicy().checkCancellation(ref);
    }

    /** UC-13. Cancels and, if a fee applies, puts it on a bill. */
    public void confirmCancellation(String ref) {
        getReservation(ref);
        CancellationResult result = HotelApplication.getCancellationPolicy().checkCancellation(ref);
        if (!result.isAllowed()) throw new InvalidReservationException(result.getReason());
        HotelApplication.getReservationManager().cancelReservation(ref, result.getFee());
        if (result.getFee() > 0) HotelApplication.getBillManager().prepareFinalBill(ref);
    }

    /** UC-19. Prepares the final bill for the guest's own checked-in stay. */
    public Bill startCheckOut(String ref) {
        getReservation(ref);
        HotelApplication.getReservationManager().canCheckOut(ref, guestId);
        return HotelApplication.getBillManager().prepareFinalBill(ref);
    }

    /** UC-20. */
    public Bill recordPayment(String ref, double amount) {
        getReservation(ref);
        return HotelApplication.getBillManager().recordPayment(ref, amount);
    }

    /** UC-19. Closes the stay once the balance is zero. */
    public Reservation finishCheckOut(String ref) {
        getReservation(ref);
        HotelApplication.getReservationManager().canCheckOut(ref, guestId);
        double balance = HotelApplication.getBillManager().getBalance(ref);
        if (balance > 0)
            throw new InvalidPaymentException("A balance of " + String.format("%.2f", balance)
                    + " is still due. The stay stays open until it is paid.");
        return HotelApplication.getReservationManager().markCheckedOut(ref);
    }

    // ===== Getters =====

    /** Identifies the guest's bookings. */
    public String getGuestId() {
        return guestId;
    }

    public List<Reservation> getReservations() {
        return new ArrayList<>(reservations);
    }

    /** Called by ReservationManager when a booking for this guest is saved. */
    public void addReservation(Reservation reservation) {
        if (reservation != null && !reservations.contains(reservation)) reservations.add(reservation);
    }
}
