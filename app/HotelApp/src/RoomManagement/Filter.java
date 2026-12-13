package RoomManagement;

import java.util.ArrayList;
import java.util.List;

/** Optional search filters: maximum nightly price, room type and required amenities. */
public class Filter {
    private final double price;
    private final String roomType;
    private final List<String> amenities;

    /** No filtering. */
    public Filter() {
        this(0, null, null);
    }

    /**
     * @param price     maximum nightly rate; 0 or less means any price
     * @param roomType  room type name; null or empty means any type
     * @param amenities amenities the room must have; null or empty means none required
     */
    public Filter(double price, String roomType, List<String> amenities) {
        this.price = price;
        this.roomType = roomType;
        this.amenities = amenities == null ? new ArrayList<>() : new ArrayList<>(amenities);
    }

    public double getPrice() { return price; }
    public String getRoomType() { return roomType; }
    public List<String> getAmenities() { return new ArrayList<>(amenities); }

    /** True when the room passes every filter that is set. */
    public boolean matches(Room room) {
        if (price > 0 && room.getRate() > price) return false;
        if (roomType != null && !roomType.isBlank() && !room.getType().getName().equalsIgnoreCase(roomType.trim()))
            return false;
        for (String amenity : amenities) {
            if (!room.hasAmenity(amenity)) return false;
        }
        return true;
    }
}
