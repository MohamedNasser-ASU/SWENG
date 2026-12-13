package AccountManagement;

import Application.HotelApplication;
import BillingManagement.Bill;
import ReservationManagement.Reservation;
import exceptions.InvalidDetailsException;

/**
 * Base class of every account. Guest and Staff inherit these actions;
 * Receptionist and HotelAdmin inherit them through Staff.
 */
public abstract class User {
    private final String userId;
    private String username;
    private String password;
    private final Role role;
    private String fullName;
    private String email;
    private String phone;

    protected User(String userId, String username, String password, Role role,
                   String fullName, String email, String phone) {
        this.userId = userId;
        this.role = role;
        setUsername(username);
        setPassword(password);
        setFullName(fullName);
        setEmail(email);
        setPhone(phone);
    }

    // ===== Shared actions (class diagram) =====

    /** UC-01. Returns the logged-in Guest, Receptionist or HotelAdmin. */
    public static User login(String username, String password) {
        return HotelApplication.getAccountManager().authenticate(username, password);
    }

    /** UC-02. */
    public void logout() {
        HotelApplication.getAccountManager().endSession(userId);
    }

    /** UC-03. */
    public Profile getProfile() {
        return HotelApplication.getAccountManager().getProfile(userId);
    }

    /** UC-04. Field is one of: fullName, email, phone, password. The role cannot be changed. */
    public Profile updateProfile(String field, String value) {
        return HotelApplication.getAccountManager().updateProfile(userId, field, value);
    }

    /** UC-06. Staff may open any reservation; Guest overrides this to allow only its own. */
    public Reservation getReservation(String ref) {
        return HotelApplication.getReservationManager().findByRef(ref);
    }

    /** UC-05. Staff may open any bill; Guest overrides this to allow only its own. */
    public Bill getBill(String billId) {
        return HotelApplication.getBillManager().getBill(billId);
    }

    // ===== Validation rules (used by the setters and by AccountManager) =====

    static void checkUsername(String username) {
        if (username == null || username.isBlank())
            throw new InvalidDetailsException("Username is required.");
        if (!username.matches("[A-Za-z0-9._]{3,20}"))
            throw new InvalidDetailsException("Username must be 3 to 20 characters: letters, digits, dots or underscores.");
    }

    static void checkPassword(String password) {
        if (password == null || password.isBlank())
            throw new InvalidDetailsException("Password is required.");
        if (password.length() < 6)
            throw new InvalidDetailsException("Password must be at least 6 characters.");
    }

    static void checkFullName(String fullName) {
        if (fullName == null || fullName.isBlank())
            throw new InvalidDetailsException("Full name is required.");
        if (fullName.trim().length() > 50)
            throw new InvalidDetailsException("Full name must be 50 characters or fewer.");
    }

    static void checkEmail(String email) {
        if (email == null || email.isBlank())
            throw new InvalidDetailsException("Email is required.");
        if (!email.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
            throw new InvalidDetailsException("Email address is not valid.");
    }

    static void checkPhone(String phone) {
        if (phone == null || phone.isBlank())
            throw new InvalidDetailsException("Phone number is required.");
        if (!phone.trim().matches("\\+?[0-9]{8,15}"))
            throw new InvalidDetailsException("Phone number must be 8 to 15 digits.");
    }

    // ===== Getters and setters =====

    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public Role getRole() { return role; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    /** Only checks the format. Uniqueness is checked by AccountManager before an account changes. */
    public void setUsername(String username) {
        checkUsername(username);
        this.username = username;
    }

    public void setPassword(String password) {
        checkPassword(password);
        this.password = password;
    }

    public void setFullName(String fullName) {
        checkFullName(fullName);
        this.fullName = fullName.trim();
    }

    public void setEmail(String email) {
        checkEmail(email);
        this.email = email.trim();
    }

    public void setPhone(String phone) {
        checkPhone(phone);
        this.phone = phone.trim();
    }

    boolean passwordMatches(String attempt) {
        return password.equals(attempt);
    }

    @Override
    public String toString() {
        return fullName + " (" + username + ")";
    }
}
