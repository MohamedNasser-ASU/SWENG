package AccountManagement;

import Application.HotelApplication;
import GuestServices.Guest;
import ReservationManagement.Reservation;
import RoomManagement.Room;

import java.util.ArrayList;
import java.util.List;

/** Record lookups shared by the Receptionist and the Hotel Admin (UC-14, UC-15, UC-16). */
public abstract class Staff extends User {
    private final String staffId;

    protected Staff(String userId, String staffId, String username, String password, Role role,
                    String fullName, String email, String phone) {
        super(userId, username, password, role, fullName, email, phone);
        this.staffId = staffId;
    }

    /** Identifies the staff member who handles a checkout. */
    public String getStaffId() {
        return staffId;
    }

    /** UC-14. Finds a guest by username or full name. */
    public Guest getGuest(String name) {
        return HotelApplication.getAccountManager().findGuest(name);
    }

    /** UC-15. */
    public Room getRoom(int roomNo) {
        return HotelApplication.getRoomManager().getRoom(roomNo);
    }

    /** UC-14. */
    public List<Guest> listGuests() {
        List<Guest> guests = new ArrayList<>();
        for (User user : HotelApplication.getAccountManager().getAccounts()) {
            if (user instanceof Guest) {
                guests.add((Guest) user);
            }
        }
        return guests;
    }

    /** UC-15. */
    public List<Room> listRooms() {
        return HotelApplication.getRoomManager().getRooms();
    }

    /** UC-16. */
    public List<Reservation> listReservations() {
        return HotelApplication.getReservationManager().getReservations();
    }
}
