package RoomManagement;

import Application.HotelApplication;
import exceptions.InvalidDetailsException;

/** A room feature, such as Wi-Fi or a balcony. Assigning one to a room adds no charge. */
public class Amenity {
    private String name;

    public Amenity(String name) {
        setName(name);
    }

    public String getName() { return name; }

    /** Rejects an empty name, or a name another amenity already uses. */
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new InvalidDetailsException("Amenity name is required.");
        if (HotelApplication.isStarted()) {
            for (Amenity other : HotelApplication.getRoomManager().getAmenities()) {
                if (other != this && other.getName().equalsIgnoreCase(name.trim()))
                    throw new InvalidDetailsException("An amenity named '" + name.trim() + "' already exists.");
            }
        }
        this.name = name.trim();
    }

    @Override
    public String toString() {
        return name;
    }
}
