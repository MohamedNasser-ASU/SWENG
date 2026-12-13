package RoomManagement;

/** Room type fields the admin enters. */
public class RoomTypeDetails {
    private final String name;
    private final int capacity;
    private final double basePrice;

    public RoomTypeDetails(String name, int capacity, double basePrice) {
        this.name = name;
        this.capacity = capacity;
        this.basePrice = basePrice;
    }

    public String getName() { return name; }
    public int getCapacity() { return capacity; }
    public double getBasePrice() { return basePrice; }
}
