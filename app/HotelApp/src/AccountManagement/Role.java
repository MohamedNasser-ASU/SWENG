package AccountManagement;

/** The three login roles. User and Staff are not login roles of their own. */
public enum Role {
    GUEST("Guest"),
    RECEPTIONIST("Receptionist"),
    HOTEL_ADMIN("Hotel Admin");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
