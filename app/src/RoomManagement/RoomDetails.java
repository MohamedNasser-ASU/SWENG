package RoomManagement;

/** Room fields the admin enters, and the details a room reports. */
public class RoomDetails {
    private final int number;
    private final String typeName;
    private final double rate;
    private final boolean inService;

    public RoomDetails(int number, String typeName, double rate, boolean inService) {
        this.number = number;
        this.typeName = typeName;
        this.rate = rate;
        this.inService = inService;
    }

    public int getNumber() { return number; }
    public String getTypeName() { return typeName; }
    public double getRate() { return rate; }
    public boolean isInService() { return inService; }
}
