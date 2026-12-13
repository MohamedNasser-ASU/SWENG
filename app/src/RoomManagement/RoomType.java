package RoomManagement;

import exceptions.InvalidDetailsException;

/** A room category, such as Single or Double, with a capacity and base price. */
public class RoomType {
    private String name;
    private int capacity;
    private double basePrice;

    public RoomType(String name, int capacity, double basePrice) {
        setName(name);
        setCapacity(capacity);
        setBasePrice(basePrice);
    }

    public String getName() { return name; }
    public int getCapacity() { return capacity; }
    public double getBasePrice() { return basePrice; }

    public void setName(String name) {
        if (name == null || name.isBlank()) throw new InvalidDetailsException("Room type name is required.");
        this.name = name.trim();
    }

    public void setCapacity(int capacity) {
        if (capacity <= 0) throw new InvalidDetailsException("Capacity must be at least 1 guest.");
        this.capacity = capacity;
    }

    public void setBasePrice(double basePrice) {
        if (basePrice <= 0) throw new InvalidDetailsException("Base price must be greater than zero.");
        this.basePrice = basePrice;
    }

    @Override
    public String toString() {
        return name + " (up to " + capacity + " guests, from " + String.format("%.2f", basePrice) + ")";
    }
}
