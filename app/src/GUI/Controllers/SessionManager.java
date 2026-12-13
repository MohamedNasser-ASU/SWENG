package GUI.Controllers;

import AccountManagement.Staff;
import AccountManagement.User;
import AdminServices.HotelAdmin;
import FrontDeskServices.Receptionist;
import GuestServices.Guest;

/** Remembers who is signed in, so every screen can reach the right role object. */
public class SessionManager {
    private static User currentUser = null;

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static Guest getGuest() {
        return (Guest) currentUser;
    }

    public static Staff getStaff() {
        return (Staff) currentUser;
    }

    public static Receptionist getReceptionist() {
        return (Receptionist) currentUser;
    }

    public static HotelAdmin getAdmin() {
        return (HotelAdmin) currentUser;
    }

    /** UC-02. Ends the session in the backend and returns to the login screen. */
    public static void logout() {
        if (currentUser != null) currentUser.logout();
        currentUser = null;
        ScreenManager.switchTo("LoginScreen.fxml");
    }
}
