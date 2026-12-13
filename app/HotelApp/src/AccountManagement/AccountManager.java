package AccountManagement;

import AdminServices.HotelAdmin;
import FrontDeskServices.Receptionist;
import GuestServices.Guest;
import exceptions.AuthenticationException;
import exceptions.InvalidDetailsException;
import exceptions.RecordNotFoundException;

import java.util.ArrayList;

/** Holds every account and handles registration, login, sessions and profiles. */
public class AccountManager {
    private final ArrayList<User> accounts = new ArrayList<>();
    private final ArrayList<Session> sessions = new ArrayList<>();
    private int nextUserNo = 1;
    private int nextGuestNo = 1;
    private int nextStaffNo = 1;

    /**
     * UC-07. Returns true when every field is present and valid.
     * An invalid field throws InvalidDetailsException with the reason, so the screen can show it.
     */
    public boolean validateDetails(RegistrationDetails details) {
        if (details == null) throw new InvalidDetailsException("Registration details are missing.");
        User.checkFullName(details.getFullName());
        User.checkEmail(details.getEmail());
        User.checkPhone(details.getPhone());
        User.checkUsername(details.getUsername());
        User.checkPassword(details.getPassword());
        return true;
    }

    /** Usernames are unique across guests and staff, ignoring letter case. */
    public boolean isUsernameTaken(String username) {
        if (username == null) return false;
        for (User user : accounts) {
            if (user.getUsername().equalsIgnoreCase(username.trim())) return true;
        }
        return false;
    }

    /** UC-07. Creates the guest account. */
    public Guest addGuest(RegistrationDetails details) {
        validateDetails(details);
        if (isUsernameTaken(details.getUsername()))
            throw new InvalidDetailsException("The username '" + details.getUsername() + "' is already taken.");
        Guest guest = new Guest(nextUserId(), String.format("G%03d", nextGuestNo++),
                details.getUsername(), details.getPassword(),
                details.getFullName(), details.getEmail(), details.getPhone());
        accounts.add(guest);
        return guest;
    }

    /** UC-01. Checks the credentials and starts a session for the account. */
    public User authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty())
            throw new AuthenticationException("Please enter both your username and password.");
        for (User user : accounts) {
            if (user.getUsername().equalsIgnoreCase(username.trim()) && user.passwordMatches(password)) {
                endSession(user.getUserId());
                sessions.add(new Session(user));
                return user;
            }
        }
        throw new AuthenticationException("Incorrect username or password. Please try again.");
    }

    /** UC-14 / UC-18. Finds a guest by username or full name, ignoring letter case. */
    public Guest findGuest(String name) {
        if (name != null) {
            for (User user : accounts) {
                if (user instanceof Guest && (user.getUsername().equalsIgnoreCase(name.trim())
                        || user.getFullName().equalsIgnoreCase(name.trim()))) {
                    return (Guest) user;
                }
            }
        }
        throw new RecordNotFoundException("No guest found with the name '" + name + "'.");
    }

    /** UC-25. Creates a Receptionist or HotelAdmin account. */
    public Staff addStaff(StaffDetails details, Role role) {
        validateStaffDetails(details);
        User.checkPassword(details.getPassword());
        if (isUsernameTaken(details.getUsername()))
            throw new InvalidDetailsException("The username '" + details.getUsername() + "' is already taken.");
        String staffId = String.format("S%03d", nextStaffNo++);
        Staff staff;
        if (role == Role.RECEPTIONIST) {
            staff = new Receptionist(nextUserId(), staffId, details.getUsername(), details.getPassword(),
                    details.getFullName(), details.getEmail(), details.getPhone());
        } else if (role == Role.HOTEL_ADMIN) {
            staff = new HotelAdmin(nextUserId(), staffId, details.getUsername(), details.getPassword(),
                    details.getFullName(), details.getEmail(), details.getPhone());
        } else {
            nextStaffNo--;
            throw new InvalidDetailsException("A staff account must be a Receptionist or a Hotel Admin.");
        }
        accounts.add(staff);
        return staff;
    }

    /** UC-25 / UC-26. */
    public Staff findStaff(String username) {
        if (username != null) {
            for (User user : accounts) {
                if (user instanceof Staff && user.getUsername().equalsIgnoreCase(username.trim())) {
                    return (Staff) user;
                }
            }
        }
        throw new RecordNotFoundException("No staff member found with the username '" + username + "'.");
    }

    /** UC-03. */
    public Profile getProfile(String userId) {
        User user = findUserById(userId);
        return new Profile(user.getUserId(), user.getUsername(), user.getRole(),
                user.getFullName(), user.getEmail(), user.getPhone());
    }

    /** UC-04. Editable fields: fullName, email, phone, password. Invalid values leave the profile unchanged. */
    public Profile updateProfile(String userId, String field, String value) {
        User user = findUserById(userId);
        if (field == null) throw new InvalidDetailsException("Choose which detail to change.");
        switch (field.trim().toLowerCase()) {
            case "fullname": case "full name": case "name":
                user.setFullName(value);
                break;
            case "email":
                user.setEmail(value);
                break;
            case "phone":
                user.setPhone(value);
                break;
            case "password":
                user.setPassword(value);
                break;
            default:
                throw new InvalidDetailsException("'" + field + "' cannot be changed from the profile.");
        }
        return getProfile(userId);
    }

    /** UC-02. */
    public void endSession(String userId) {
        sessions.removeIf(session -> session.getUser().getUserId().equals(userId));
    }

    // ===== Helpers that are not on the class diagram =====

    /**
     * UC-25. Checks staff details before an account is created or updated.
     * The password is not checked here, so an update can leave it empty to keep the current one.
     */
    public boolean validateStaffDetails(StaffDetails details) {
        if (details == null) throw new InvalidDetailsException("Staff details are missing.");
        User.checkFullName(details.getFullName());
        User.checkEmail(details.getEmail());
        User.checkPhone(details.getPhone());
        User.checkUsername(details.getUsername());
        return true;
    }

    /** Returns the active session for a user, or null when they are logged out. */
    public Session getSession(String userId) {
        for (Session session : sessions) {
            if (session.getUser().getUserId().equals(userId)) return session;
        }
        return null;
    }

    public ArrayList<User> getAccounts() {
        return new ArrayList<>(accounts);
    }

    private User findUserById(String userId) {
        for (User user : accounts) {
            if (user.getUserId().equals(userId)) return user;
        }
        throw new RecordNotFoundException("No account found for this user.");
    }

    private String nextUserId() {
        return String.format("U%03d", nextUserNo++);
    }
}
