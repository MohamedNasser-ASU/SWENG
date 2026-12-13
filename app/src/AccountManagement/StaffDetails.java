package AccountManagement;

/** Staff details and credentials, entered by the Hotel Admin. */
public class StaffDetails {
    private final String fullName;
    private final String email;
    private final String phone;
    private final String username;
    private final String password;

    public StaffDetails(String fullName, String email, String phone, String username, String password) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.username = username;
        this.password = password;
    }

    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getUsername() { return username; }
    /** May be empty when updating an account, which keeps the current password. */
    public String getPassword() { return password; }
}
