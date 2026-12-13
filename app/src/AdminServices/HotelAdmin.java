package AdminServices;

import AccountManagement.AccountManager;
import AccountManagement.Role;
import AccountManagement.Staff;
import AccountManagement.StaffDetails;
import AccountManagement.User;
import Application.HotelApplication;
import BillingManagement.Bill;
import FrontDeskServices.Receptionist;
import PolicyManagement.PolicyRules;
import ReservationManagement.ReservationManager;
import RoomManagement.Amenity;
import RoomManagement.Room;
import RoomManagement.RoomDetails;
import RoomManagement.RoomManager;
import RoomManagement.RoomType;
import RoomManagement.RoomTypeDetails;
import exceptions.InvalidDetailsException;
import exceptions.RecordNotFoundException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Maintains rooms, room types, amenities, the cancellation policy and receptionist accounts. */
public class HotelAdmin extends Staff {
    /** Keys of the map returned by getSummary. */
    public static final String OCCUPIED_ROOMS = "Occupied rooms";
    public static final String EXPECTED_ARRIVALS = "Expected arrivals";
    public static final String DUE_DEPARTURES = "Due departures";
    public static final String ROOMS_IN_SERVICE = "Rooms in service";
    public static final String TOTAL_ROOMS = "Total rooms";

    public HotelAdmin(String userId, String staffId, String username, String password,
                      String fullName, String email, String phone) {
        super(userId, staffId, username, password, Role.HOTEL_ADMIN, fullName, email, phone);
    }

    // ===== UC-22 Manage room types =====

    public RoomType createRoomType(RoomTypeDetails details) {
        return HotelApplication.getRoomManager().addRoomType(details);
    }

    /** Checks every new value first, so a rejected update changes nothing. */
    public RoomType updateRoomType(String name, RoomTypeDetails details) {
        RoomManager rooms = HotelApplication.getRoomManager();
        RoomType type = rooms.findRoomType(name);
        if (details == null) throw new InvalidDetailsException("Room type details are missing.");
        new RoomType(details.getName(), details.getCapacity(), details.getBasePrice());
        if (!type.getName().equalsIgnoreCase(details.getName().trim())) {
            for (RoomType other : rooms.getRoomTypes()) {
                if (other.getName().equalsIgnoreCase(details.getName().trim()))
                    throw new InvalidDetailsException("A room type named '" + details.getName().trim() + "' already exists.");
            }
        }
        type.setName(details.getName());
        type.setCapacity(details.getCapacity());
        type.setBasePrice(details.getBasePrice());
        return type;
    }

    // ===== UC-21 Manage rooms =====

    public Room createRoom(RoomDetails details) {
        return HotelApplication.getRoomManager().addRoom(details);
    }

    /** Checks every new value first, so a rejected update changes nothing. */
    public Room updateRoom(int roomNo, RoomDetails details) {
        RoomManager rooms = HotelApplication.getRoomManager();
        Room room = rooms.getRoom(roomNo);
        if (details == null) throw new InvalidDetailsException("Room details are missing.");
        if (details.getNumber() <= 0) throw new InvalidDetailsException("Room number must be a positive number.");
        if (details.getNumber() != roomNo && !rooms.isRoomNumberFree(details.getNumber()))
            throw new InvalidDetailsException("Room number " + details.getNumber() + " is already in use.");
        RoomType type = rooms.findRoomType(details.getTypeName());
        if (details.getRate() <= 0) throw new InvalidDetailsException("Nightly rate must be greater than zero.");
        room.setNumber(details.getNumber());
        room.setType(type);
        room.setRate(details.getRate());
        room.setInService(details.isInService());
        rooms.sortRooms();
        return room;
    }

    // ===== UC-23 Manage amenities =====

    public Amenity createAmenity(String name) {
        return HotelApplication.getRoomManager().addAmenity(name);
    }

    /**
     * Confirms an edited amenity. The screen renames it with amenity.setName(newName),
     * which already rejects an empty or duplicate name, then calls this.
     */
    public void updateAmenity(Amenity amenity) {
        if (amenity == null) throw new InvalidDetailsException("Choose an amenity to update.");
        if (!HotelApplication.getRoomManager().getAmenities().contains(amenity))
            throw new RecordNotFoundException("Amenity '" + amenity.getName() + "' is not in the hotel's list.");
        amenity.setName(amenity.getName());
    }

    public boolean assignAmenity(int roomNo, String amenity) {
        return HotelApplication.getRoomManager().assignAmenity(roomNo, amenity);
    }

    // ===== UC-24 Manage cancellation policy =====

    public PolicyRules getPolicyRules() {
        return HotelApplication.getCancellationPolicy().getRules();
    }

    public boolean updatePolicy(PolicyRules rules) {
        return HotelApplication.getCancellationPolicy().setRules(rules);
    }

    // ===== UC-25 / UC-26 Receptionist accounts and staff records =====

    public Staff addReceptionist(StaffDetails details) {
        return HotelApplication.getAccountManager().addStaff(details, Role.RECEPTIONIST);
    }

    /** An empty password in the details keeps the current password. */
    public Staff updateReceptionist(String username, StaffDetails details) {
        AccountManager accounts = HotelApplication.getAccountManager();
        Staff staff = accounts.findStaff(username);
        if (!(staff instanceof Receptionist))
            throw new InvalidDetailsException(username + " is not a receptionist account.");
        accounts.validateStaffDetails(details);
        boolean changePassword = details.getPassword() != null && !details.getPassword().isEmpty();
        if (changePassword && details.getPassword().length() < 6)
            throw new InvalidDetailsException("Password must be at least 6 characters.");
        if (!staff.getUsername().equalsIgnoreCase(details.getUsername()) && accounts.isUsernameTaken(details.getUsername()))
            throw new InvalidDetailsException("The username '" + details.getUsername() + "' is already taken.");
        staff.setFullName(details.getFullName());
        staff.setEmail(details.getEmail());
        staff.setPhone(details.getPhone());
        staff.setUsername(details.getUsername());
        if (changePassword) staff.setPassword(details.getPassword());
        return staff;
    }

    public Staff getStaffMember(String username) {
        return HotelApplication.getAccountManager().findStaff(username);
    }

    public List<Staff> listStaff() {
        List<Staff> staff = new ArrayList<>();
        for (User user : HotelApplication.getAccountManager().getAccounts()) {
            if (user instanceof Staff) staff.add((Staff) user);
        }
        return staff;
    }

    // ===== UC-27 / UC-28 Bills and summary =====

    public List<Bill> getBills() {
        return HotelApplication.getBillManager().getAllBills();
    }

    /** Returns counts keyed by OCCUPIED_ROOMS, EXPECTED_ARRIVALS, DUE_DEPARTURES, ROOMS_IN_SERVICE, TOTAL_ROOMS. */
    public Map<String, Integer> getSummary(LocalDate today) {
        ReservationManager reservations = HotelApplication.getReservationManager();
        List<Room> rooms = HotelApplication.getRoomManager().getRooms();
        int inService = 0;
        for (Room room : rooms) {
            if (room.isInService()) inService++;
        }
        Map<String, Integer> summary = new LinkedHashMap<>();
        summary.put(OCCUPIED_ROOMS, reservations.countCheckedIn());
        summary.put(EXPECTED_ARRIVALS, reservations.findArrivals(today).size());
        summary.put(DUE_DEPARTURES, reservations.findDepartures(today).size());
        summary.put(ROOMS_IN_SERVICE, inService);
        summary.put(TOTAL_ROOMS, rooms.size());
        return summary;
    }
}
