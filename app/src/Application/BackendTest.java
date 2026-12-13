package Application;

import AccountManagement.Profile;
import AccountManagement.RegistrationDetails;
import AccountManagement.Staff;
import AccountManagement.StaffDetails;
import AccountManagement.User;
import AdminServices.HotelAdmin;
import BillingManagement.Bill;
import FrontDeskServices.Receptionist;
import GuestServices.Guest;
import PolicyManagement.CancellationResult;
import PolicyManagement.PolicyRules;
import ReservationManagement.BookingRequest;
import ReservationManagement.ChangePreview;
import ReservationManagement.Extra;
import ReservationManagement.Reservation;
import ReservationManagement.ReservationStatus;
import RoomManagement.Filter;
import RoomManagement.Room;
import RoomManagement.RoomDetails;
import RoomManagement.RoomType;
import RoomManagement.RoomTypeDetails;
import RoomManagement.SearchCriteria;
import exceptions.AccessDeniedException;
import exceptions.AuthenticationException;
import exceptions.InvalidDetailsException;
import exceptions.InvalidPaymentException;
import exceptions.InvalidReservationException;
import exceptions.RoomNotAvailableException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Console test of the backend (stage 1). Runs every use case and the eight sequence-diagram
 * scenarios, including the failure branches, and prints PASS or FAIL for each check.
 * Run it from IntelliJ: right-click this file > Run 'BackendTest.main()'.
 */
public class BackendTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        HotelApplication.start();
        LocalDate today = LocalDate.now();

        section("Sample data");
        check("8 rooms loaded", HotelApplication.getRoomManager().getRooms().size() == 8);
        check("7 accounts loaded", HotelApplication.getAccountManager().getAccounts().size() == 7);
        check("7 reservations loaded", HotelApplication.getReservationManager().getReservations().size() == 7);

        section("Scenario 1: new guest registers, logs in, searches and books (UC-07, 01, 08, 09, 10)");
        expect("missing full name is rejected", InvalidDetailsException.class,
                () -> Guest.registerGuest(new RegistrationDetails("", "a@b.com", "01000000000", "newguest", "pass123")));
        expect("bad email is rejected", InvalidDetailsException.class,
                () -> Guest.registerGuest(new RegistrationDetails("Hana Nabil", "hana.com", "01000000000", "hana", "pass123")));
        expect("duplicate username is rejected", InvalidDetailsException.class,
                () -> Guest.registerGuest(new RegistrationDetails("Other Ahmed", "x@y.com", "01000000000", "AHMED", "pass123")));
        Guest hana = Guest.registerGuest(new RegistrationDetails("Hana Nabil", "hana@mail.com", "01011112222", "hana", "pass123"));
        check("guest registered with id " + hana.getGuestId(), hana.getGuestId().startsWith("G"));
        expect("wrong password is rejected", AuthenticationException.class, () -> User.login("hana", "wrong"));
        User loggedIn = User.login("hana", "pass123");
        check("login returns a Guest", loggedIn instanceof Guest);
        check("session started", HotelApplication.getAccountManager().getSession(hana.getUserId()) != null);

        expect("search with departure before arrival is rejected", InvalidReservationException.class,
                () -> hana.searchRooms(new SearchCriteria(today.plusDays(5), today.plusDays(3), 2)));
        expect("search in the past is rejected", InvalidReservationException.class,
                () -> hana.searchRooms(new SearchCriteria(today.minusDays(1), today.plusDays(1), 1)));
        List<Room> found = hana.searchRooms(new SearchCriteria(today, today.plusDays(2), 2));
        check("today, 2 guests: 201 is taken by R1001, 103 is out of service",
                !containsRoom(found, 201) && !containsRoom(found, 103) && containsRoom(found, 202));
        check("today, 2 guests: single rooms are too small", !containsRoom(found, 101) && !containsRoom(found, 102));
        List<Room> filtered = hana.searchRooms(new SearchCriteria(today.plusDays(20), today.plusDays(22), 2,
                new Filter(1500, "Double", List.of("Nile View"))));
        check("filters: Double, max 1500, Nile View -> only 202", filtered.size() == 1 && containsRoom(filtered, 202));
        List<Room> back2back = hana.searchRooms(new SearchCriteria(today.plusDays(3), today.plusDays(5), 2,
                new Filter(0, "Double", null)));
        check("201 is free from the day R1001 leaves (back-to-back stays allowed)", containsRoom(back2back, 201));

        Room room = hana.getRoomDetails(202);
        check("room details: 202 is a Double with Nile View", room.getType().getName().equals("Double") && room.hasAmenity("Nile View"));
        Extra breakfast = HotelApplication.getReservationManager().getExtraOptions().get(0);
        BookingRequest request = new BookingRequest(202, today.plusDays(20), today.plusDays(23), 2, List.of(breakfast));
        double total = hana.getTotal(request);
        check("total = 3 nights x 1500 + breakfast 300 = 4800", total == 4800);
        Reservation booking = hana.makeReservation(request);
        check("booking saved as " + booking.getRef() + " with status Booked", booking.getStatus() == ReservationStatus.BOOKED);
        expect("the same room and nights cannot be booked twice", RoomNotAvailableException.class,
                () -> Guest.registerGuest(new RegistrationDetails("Karim Adel", "karim@mail.com", "01033334444", "karim", "pass123"))
                        .makeReservation(new BookingRequest(202, today.plusDays(21), today.plusDays(22), 1, null)));
        expect("too many guests for the room is rejected", InvalidReservationException.class,
                () -> hana.makeReservation(new BookingRequest(101, today.plusDays(30), today.plusDays(31), 2, null)));
        expect("an out-of-service room cannot be booked", RoomNotAvailableException.class,
                () -> hana.makeReservation(new BookingRequest(103, today.plusDays(30), today.plusDays(31), 1, null)));

        section("Scenario 2: guest changes dates (UC-11, 06, 12)");
        Guest ahmed = (Guest) User.login("ahmed", "guest123");
        check("Ahmed's history has R1001 and R1003", ahmed.getBookingHistory().size() == 2);
        expect("a guest cannot open another guest's booking", AccessDeniedException.class, () -> ahmed.getReservation("R1002"));
        check("Ahmed can open R1003", ahmed.getReservation("R1003").getRoom().getNumber() == 302);
        check("R1003 can be modified", ahmed.startModification("R1003"));
        expect("R1001 (arrives today) cannot be modified", InvalidReservationException.class, () -> ahmed.startModification("R1001"));
        ChangePreview preview = ahmed.previewChange("R1003", today.plusDays(11), today.plusDays(13));
        check("preview: room free, 2 nights x 3200 + 700 extras = 7100", preview.isAvailable() && preview.getRevisedTotal() == 7100);
        Reservation changed = ahmed.changeDates("R1003", today.plusDays(11), today.plusDays(13));
        check("dates changed and total updated", changed.getCheckIn().equals(today.plusDays(11)) && changed.getTotal() == 7100);
        Guest laila = (Guest) User.login("laila", "guest123");
        Reservation blocker = laila.makeReservation(new BookingRequest(302, today.plusDays(15), today.plusDays(17), 2, null));
        ChangePreview clash = ahmed.previewChange("R1003", today.plusDays(14), today.plusDays(16));
        check("preview shows the room unavailable when it clashes with " + blocker.getRef(), !clash.isAvailable());
        expect("confirming a clashing change is refused", RoomNotAvailableException.class,
                () -> ahmed.changeDates("R1003", today.plusDays(14), today.plusDays(16)));
        check("original booking kept after the refused change", ahmed.getReservation("R1003").getCheckIn().equals(today.plusDays(11)));

        section("Scenario 3: admin sets the policy, guests cancel (UC-24, 13)");
        HotelAdmin admin = (HotelAdmin) User.login("admin", "admin123");
        expect("negative fee is rejected", InvalidDetailsException.class, () -> admin.updatePolicy(new PolicyRules(3, -10)));
        check("policy saved: 3 days, fee 500", admin.updatePolicy(new PolicyRules(3, 500)) && admin.getPolicyRules().getFee() == 500);
        CancellationResult free = ahmed.requestCancellation("R1003");
        check("R1003 (11 days ahead) cancels for free", free.isAllowed() && free.getFee() == 0);
        Guest youssef = (Guest) User.login("youssef", "guest123");
        CancellationResult late = youssef.requestCancellation("R1004");
        check("R1004 (2 days ahead) costs the 500 fee", late.isAllowed() && late.getFee() == 500);
        youssef.confirmCancellation("R1004");
        Reservation cancelled = youssef.getReservation("R1004");
        check("R1004 is cancelled and still in Youssef's history",
                cancelled.getStatus() == ReservationStatus.CANCELLED && youssef.getBookingHistory().contains(cancelled));
        check("the fee went on a bill with balance 500", cancelled.getBill() != null && cancelled.getBill().getBalance() == 500);
        check("R1004's dates are released", HotelApplication.getRoomManager()
                .isAvailable(202, 2, cancelled.getCheckIn(), cancelled.getCheckOut()));
        CancellationResult again = youssef.requestCancellation("R1004");
        check("a cancelled booking cannot be cancelled again", !again.isAllowed());
        expect("confirming a refused cancellation throws", InvalidReservationException.class, () -> ahmed.confirmCancellation("R1001"));

        section("Scenario 4: receptionist daily list and check-in (UC-17, 14, 15, 16, 18)");
        Receptionist sara = (Receptionist) User.login("sara.desk", "desk1234");
        Map<String, List<Reservation>> daily = sara.getDailyList(today);
        check("arrivals today: R1001", refs(daily.get(Receptionist.ARRIVALS)).equals("[R1001]"));
        check("departures today: R1002", refs(daily.get(Receptionist.DEPARTURES)).equals("[R1002]"));
        check("look up guest by full name", sara.getGuest("ahmed mostafa") == ahmed);
        check("look up room 103: out of service", !sara.getRoom(103).isInService());
        check("staff can open any reservation", sara.getReservation("R1002").getGuest().getUsername().equals("mona"));
        check("staff lists: guests, rooms, reservations", sara.listGuests().size() >= 5 && sara.listRooms().size() == 8
                && sara.listReservations().size() >= 8);
        expect("R1003 (future) cannot be checked in today", InvalidReservationException.class, () -> sara.startCheckIn("R1003"));
        check("R1001 can be checked in", sara.startCheckIn("R1001"));
        check("R1001 checked in", sara.checkInGuest("R1001").getStatus() == ReservationStatus.CHECKED_IN);
        check("R1001 left the arrivals list", sara.getDailyList(today).get(Receptionist.ARRIVALS).isEmpty());
        expect("checking in twice is refused", InvalidReservationException.class, () -> sara.checkInGuest("R1001"));

        section("Scenario 5: checkout and payment (UC-19, 20, 05)");
        expect("a booked stay cannot be checked out", InvalidReservationException.class, () -> sara.startCheckOut("R1003"));
        Bill bill = sara.startCheckOut("R1002");
        check("R1002 bill: 2 nights x 900 + parking 150 = 1950", bill.getTotal() == 1950 && bill.getBalance() == 1950);
        expect("checkout with a balance due keeps the stay open", InvalidPaymentException.class, () -> sara.finishCheckOut("R1002"));
        check("stay still checked in", sara.getReservation("R1002").getStatus() == ReservationStatus.CHECKED_IN);
        expect("overpaying is refused", InvalidPaymentException.class, () -> sara.recordPayment("R1002", 5000));
        expect("zero payment is refused", InvalidPaymentException.class, () -> sara.recordPayment("R1002", 0));
        sara.recordPayment("R1002", 1000);
        check("part payment: balance 950", bill.getBalance() == 950);
        sara.recordPayment("R1002", 950);
        check("fully paid: balance 0", bill.getBalance() == 0 && bill.isSettled());
        expect("a duplicate payment is refused", InvalidPaymentException.class, () -> sara.recordPayment("R1002", 10));
        check("checked out", sara.finishCheckOut("R1002").getStatus() == ReservationStatus.CHECKED_OUT);
        expect("checking out twice is refused", InvalidReservationException.class, () -> sara.finishCheckOut("R1002"));
        Guest mona = (Guest) User.login("mona", "guest123");
        check("Mona can view her own bill", mona.getBill(bill.getBillId()) == bill);
        expect("Ahmed cannot view Mona's bill", AccessDeniedException.class, () -> ahmed.getBill(bill.getBillId()));
        expect("a guest cannot check out someone else's stay", AccessDeniedException.class, () -> ahmed.startCheckOut("R1007"));
        Bill selfBill = youssef.startCheckOut("R1007");
        check("guest self-checkout: bill prepared for R1007", selfBill.getBalance() > 0);
        youssef.recordPayment("R1007", selfBill.getBalance());
        check("guest paid and checked out R1007", youssef.finishCheckOut("R1007").getStatus() == ReservationStatus.CHECKED_OUT);

        section("Scenario 6: admin adds a room type, a room and amenities (UC-22, 21, 23)");
        expect("room type with capacity 0 is rejected", InvalidDetailsException.class,
                () -> admin.createRoomType(new RoomTypeDetails("Penthouse", 0, 5000)));
        RoomType penthouse = admin.createRoomType(new RoomTypeDetails("Penthouse", 6, 5000));
        check("room type created", penthouse.getCapacity() == 6);
        expect("duplicate room type name is rejected", InvalidDetailsException.class,
                () -> admin.createRoomType(new RoomTypeDetails("penthouse", 2, 100)));
        expect("room number in use is rejected", InvalidDetailsException.class,
                () -> admin.createRoom(new RoomDetails(301, "Penthouse", 5200, true)));
        expect("unknown room type is rejected", RuntimeException.class,
                () -> admin.createRoom(new RoomDetails(401, "Castle", 5200, true)));
        Room newRoom = admin.createRoom(new RoomDetails(401, "Penthouse", 5200, true));
        check("room 401 created", newRoom.getDetails().getTypeName().equals("Penthouse"));
        admin.createAmenity("Jacuzzi");
        expect("duplicate amenity is rejected", InvalidDetailsException.class, () -> admin.createAmenity("jacuzzi"));
        check("amenity assigned to 401", admin.assignAmenity(401, "Jacuzzi") && newRoom.hasAmenity("Jacuzzi"));
        check("assigning it again returns false", !admin.assignAmenity(401, "Jacuzzi"));
        HotelApplication.getRoomManager().findAmenity("Jacuzzi").setName("Hot Tub");
        admin.updateAmenity(HotelApplication.getRoomManager().findAmenity("Hot Tub"));
        check("amenity renamed, room keeps it", newRoom.hasAmenity("Hot Tub"));
        admin.updateRoomType("Penthouse", new RoomTypeDetails("Penthouse", 6, 5500));
        check("room type updated", penthouse.getBasePrice() == 5500);
        admin.updateRoom(103, new RoomDetails(103, "Double", 1450, true));
        check("room 103 back in service at 1450", sara.getRoom(103).isInService() && sara.getRoom(103).getRate() == 1450);
        check("guests can now find room 401", !hana.searchRooms(new SearchCriteria(today.plusDays(1), today.plusDays(2), 5)).isEmpty());

        section("Scenario 7: receptionist account and profile (UC-25, 26, 03, 04, 02)");
        Staff hesham = admin.addReceptionist(new StaffDetails("Hesham Said", "hesham@nileatelier.com", "01066677788",
                "hesham.desk", "desk1234"));
        check("receptionist account created with staff id " + hesham.getStaffId(), hesham instanceof Receptionist);
        expect("duplicate staff username is rejected", InvalidDetailsException.class,
                () -> admin.addReceptionist(new StaffDetails("Someone", "s@x.com", "01066677788", "sara.desk", "desk1234")));
        check("admin views the staff record", admin.getStaffMember("hesham.desk") == hesham);
        check("staff directory has 4 people", admin.listStaff().size() == 4);
        admin.updateReceptionist("hesham.desk", new StaffDetails("Hesham Said", "hesham.said@nileatelier.com",
                "01066677788", "hesham.desk", ""));
        check("receptionist updated, password kept", hesham.getEmail().equals("hesham.said@nileatelier.com"));
        User heshamLogin = User.login("hesham.desk", "desk1234");
        Profile profile = heshamLogin.getProfile();
        check("profile shows the Receptionist role", profile.getRole().toString().equals("Receptionist"));
        expect("invalid phone is rejected", InvalidDetailsException.class, () -> heshamLogin.updateProfile("phone", "12"));
        expect("role cannot be edited", InvalidDetailsException.class, () -> heshamLogin.updateProfile("role", "Hotel Admin"));
        check("phone updated", heshamLogin.updateProfile("phone", "01099999999").getPhone().equals("01099999999"));
        heshamLogin.logout();
        check("session ended", HotelApplication.getAccountManager().getSession(heshamLogin.getUserId()) == null);

        section("Scenario 8: admin summary and bill records (UC-28, 27)");
        Map<String, Integer> summary = admin.getSummary(today);
        System.out.println("    summary: " + summary);
        check("occupied rooms = 1 (only R1001 is still checked in)", summary.get(HotelAdmin.OCCUPIED_ROOMS) == 1);
        List<Bill> allBills = admin.getBills();
        check("bills: R1005, R1004 fee, R1002, R1007", allBills.size() == 4);
        Bill first = admin.getBill(allBills.get(0).getBillId());
        check("admin opens a bill and its reservation", admin.getReservation(first.getReservation().getRef()) != null);

        System.out.println();
        System.out.println("==================================================");
        System.out.println("  " + passed + " passed, " + failed + " failed");
        System.out.println("==================================================");
        if (failed > 0) System.exit(1);
    }

    // ===== Small test helpers =====

    private static void section(String title) {
        System.out.println();
        System.out.println("--- " + title);
    }

    private static void check(String name, boolean ok) {
        if (ok) passed++; else failed++;
        System.out.println((ok ? "  PASS  " : "  FAIL  ") + name);
    }

    private static void expect(String name, Class<? extends RuntimeException> type, Runnable action) {
        try {
            action.run();
            check(name + " (no error was raised)", false);
        } catch (RuntimeException e) {
            boolean ok = type.isInstance(e);
            check(name + (ok ? "  ->  \"" + e.getMessage() + "\"" : " (wrong error: " + e + ")"), ok);
        }
    }

    private static boolean containsRoom(List<Room> rooms, int number) {
        for (Room room : rooms) if (room.getNumber() == number) return true;
        return false;
    }

    private static String refs(List<Reservation> reservations) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < reservations.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(reservations.get(i).getRef());
        }
        return sb.append("]").toString();
    }
}
