package AccountManagement;

/** A read-only snapshot of the details held for one account. */
public class Profile {
    private final String userId;
    private final String username;
    private final Role role;
    private final String fullName;
    private final String email;
    private final String phone;

    public Profile(String userId, String username, Role role, String fullName, String email, String phone) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
    }

    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public Role getRole() { return role; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    @Override
    public String toString() {
        return fullName + " (" + username + ", " + role + ") | " + email + " | " + phone;
    }
}
