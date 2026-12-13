package FrontDeskServices;

import AccountManagement.Role;
import AccountManagement.Staff;
import Application.HotelApplication;
import BillingManagement.Bill;
import ReservationManagement.Reservation;
import exceptions.InvalidPaymentException;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Front-desk staff: daily list, check-in, checkout and payments. */
public class Receptionist extends Staff {
    /** Keys of the map returned by getDailyList. */
    public static final String ARRIVALS = "arrivals";
    public static final String DEPARTURES = "departures";

    public Receptionist(String userId, String staffId, String username, String password,
                        String fullName, String email, String phone) {
        super(userId, staffId, username, password, Role.RECEPTIONIST, fullName, email, phone);
    }

    /** UC-17. Returns two lists: get(ARRIVALS) and get(DEPARTURES). */
    public Map<String, List<Reservation>> getDailyList(LocalDate date) {
        Map<String, List<Reservation>> list = new LinkedHashMap<>();
        list.put(ARRIVALS, HotelApplication.getReservationManager().findArrivals(date));
        list.put(DEPARTURES, HotelApplication.getReservationManager().findDepartures(date));
        return list;
    }

    /** UC-18. True when the booking can be checked in today; otherwise throws with the reason. */
    public boolean startCheckIn(String ref) {
        return HotelApplication.getReservationManager().canCheckIn(ref, LocalDate.now());
    }

    /** UC-18. */
    public Reservation checkInGuest(String ref) {
        return HotelApplication.getReservationManager().markCheckedIn(ref);
    }

    /** UC-19. Prepares the final bill on the guest's behalf. */
    public Bill startCheckOut(String ref) {
        HotelApplication.getReservationManager().canCheckOut(ref, getStaffId());
        return HotelApplication.getBillManager().prepareFinalBill(ref);
    }

    /** UC-20. Records the payment on the guest's behalf. */
    public Bill recordPayment(String ref, double amount) {
        return HotelApplication.getBillManager().recordPayment(ref, amount);
    }

    /** UC-19. Closes the stay once the balance is zero. */
    public Reservation finishCheckOut(String ref) {
        HotelApplication.getReservationManager().canCheckOut(ref, getStaffId());
        double balance = HotelApplication.getBillManager().getBalance(ref);
        if (balance > 0)
            throw new InvalidPaymentException("A balance of " + String.format("%.2f", balance)
                    + " is still due. The stay stays open until it is paid.");
        return HotelApplication.getReservationManager().markCheckedOut(ref);
    }
}
