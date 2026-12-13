package RoomManagement;

import ReservationManagement.Reservation;
import exceptions.InvalidDetailsException;

import java.util.ArrayList;
import java.util.List;

/** One hotel room. Its service status is separate from whether it is booked. */
public class Room {
    private int number;
    private double rate;
    private boolean inService;
    private RoomType type;
    private final ArrayList<Amenity> amenities = new ArrayList<>();
    private final ArrayList<Reservation> reservations = new ArrayList<>();

    public Room(int number, RoomType type, double rate, boolean inService) {
        setNumber(number);
        setType(type);
        setRate(rate);
        setInService(inService);
    }

    /** UC-23. Links an amenity to this room (RoomManager checks it exists first). */
    public void addAmenity(Amenity amenity) {
        if (amenity == null) throw new InvalidDetailsException("Amenity is missing.");
        if (!amenities.contains(amenity)) amenities.add(amenity);
    }

    public void removeAmenity(Amenity amenity) {
        amenities.remove(amenity);
    }

    public boolean hasAmenity(String amenityName) {
        if (amenityName == null) return false;
        for (Amenity amenity : amenities) {
            if (amenity.getName().equalsIgnoreCase(amenityName.trim())) return true;
        }
        return false;
    }

    /** UC-09 / UC-15. */
    public RoomDetails getDetails() {
        return new RoomDetails(number, type.getName(), rate, inService);
    }

    /** Called by ReservationManager when a booking for this room is saved. */
    public void addReservation(Reservation reservation) {
        if (reservation != null && !reservations.contains(reservation)) reservations.add(reservation);
    }

    public int getNumber() { return number; }
    public double getRate() { return rate; }
    public boolean isInService() { return inService; }
    public RoomType getType() { return type; }
    public int getCapacity() { return type.getCapacity(); }
    public List<Amenity> getAmenities() { return new ArrayList<>(amenities); }
    public List<Reservation> getReservations() { return new ArrayList<>(reservations); }

    public void setNumber(int number) {
        if (number <= 0) throw new InvalidDetailsException("Room number must be a positive number.");
        this.number = number;
    }

    public void setRate(double rate) {
        if (rate <= 0) throw new InvalidDetailsException("Nightly rate must be greater than zero.");
        this.rate = rate;
    }

    public void setInService(boolean inService) {
        this.inService = inService;
    }

    public void setType(RoomType type) {
        if (type == null) throw new InvalidDetailsException("Room type is required.");
        this.type = type;
    }

    @Override
    public String toString() {
        return "Room " + number + " | " + type.getName() + " | up to " + getCapacity() + " guests | "
                + String.format("%.2f", rate) + " per night" + (inService ? "" : " | OUT OF SERVICE");
    }
}
