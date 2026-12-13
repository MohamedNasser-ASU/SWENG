package Application;

import AccountManagement.AccountManager;
import BillingManagement.BillManager;
import PolicyManagement.CancellationPolicy;
import ReservationManagement.ReservationManager;
import RoomManagement.RoomManager;

/**
 * The main application object (client-object relation diagram).
 * It creates the five managers once and loads the sample data. Every other class reaches the
 * managers through the getters below, so all screens share the same in-memory records.
 */
public class HotelApplication {
    private static RoomManager roomManager;
    private static ReservationManager reservationManager;
    private static AccountManager accountManager;
    private static BillManager billManager;
    private static CancellationPolicy cancellationPolicy;

    /** Call once when the program starts (the JavaFX main will call this too). */
    public static void start() {
        roomManager = new RoomManager();
        reservationManager = new ReservationManager(roomManager);
        accountManager = new AccountManager();
        billManager = new BillManager(reservationManager);
        cancellationPolicy = new CancellationPolicy(reservationManager);
        SampleData.load();
    }

    public static boolean isStarted() {
        return roomManager != null;
    }

    public static RoomManager getRoomManager() {
        checkStarted();
        return roomManager;
    }

    public static ReservationManager getReservationManager() {
        checkStarted();
        return reservationManager;
    }

    public static AccountManager getAccountManager() {
        checkStarted();
        return accountManager;
    }

    public static BillManager getBillManager() {
        checkStarted();
        return billManager;
    }

    public static CancellationPolicy getCancellationPolicy() {
        checkStarted();
        return cancellationPolicy;
    }

    private static void checkStarted() {
        if (roomManager == null)
            throw new IllegalStateException("Call HotelApplication.start() before using the system.");
    }
}
