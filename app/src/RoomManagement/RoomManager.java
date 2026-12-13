package RoomManagement;

import ReservationManagement.Reservation;
import exceptions.InvalidDetailsException;
import exceptions.InvalidReservationException;
import exceptions.RecordNotFoundException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Holds the rooms, room types and amenities, and answers availability questions. */
public class RoomManager {
    private final ArrayList<Room> rooms = new ArrayList<>();
    private final ArrayList<RoomType> roomTypes = new ArrayList<>();
    private final ArrayList<Amenity> amenities = new ArrayList<>();

    /** UC-08. Rooms that are in service, big enough, match the filters and are free for every night. */
    public List<Room> findAvailableRooms(SearchCriteria criteria) {
        if (criteria == null) throw new InvalidReservationException("Search details are missing.");
        Reservation.validateStay(criteria.getCheckIn(), criteria.getCheckOut(), criteria.getGuests());
        List<Room> results = new ArrayList<>();
        for (Room room : rooms) {
            if (isAvailable(room.getNumber(), criteria.getGuests(), criteria.getCheckIn(), criteria.getCheckOut())
                    && criteria.getFilters().matches(room)) {
                results.add(room);
            }
        }
        return results;
    }

    /** UC-09 / UC-15. */
    public Room getRoom(int roomNo) {
        Room room = lookupRoom(roomNo);
        if (room == null) throw new RecordNotFoundException("Room " + roomNo + " does not exist.");
        return room;
    }

    public boolean isAvailable(int roomNo, int guests, LocalDate checkIn, LocalDate checkOut) {
        return isAvailable(roomNo, guests, checkIn, checkOut, null);
    }

    /**
     * Checks service status, capacity and that no active booking overlaps the stay.
     * ignoreRef skips the booking being changed. A stay ending on the 12th does not block an arrival on the 12th.
     */
    public boolean isAvailable(int roomNo, int guests, LocalDate newCheckIn, LocalDate newCheckOut, String ignoreRef) {
        Room room = lookupRoom(roomNo);
        if (room == null || !room.isInService() || guests < 1 || room.getCapacity() < guests) return false;
        if (newCheckIn == null || newCheckOut == null || !newCheckOut.isAfter(newCheckIn)) return false;
        for (Reservation reservation : room.getReservations()) {
            if (ignoreRef != null && reservation.getRef().equals(ignoreRef)) continue;
            if (reservation.isActive() && reservation.overlaps(newCheckIn, newCheckOut)) return false;
        }
        return true;
    }

    /** UC-22. */
    public RoomType addRoomType(RoomTypeDetails details) {
        if (details == null) throw new InvalidDetailsException("Room type details are missing.");
        RoomType type = new RoomType(details.getName(), details.getCapacity(), details.getBasePrice());
        if (lookupRoomType(type.getName()) != null)
            throw new InvalidDetailsException("A room type named '" + type.getName() + "' already exists.");
        roomTypes.add(type);
        return type;
    }

    public boolean isRoomNumberFree(int number) {
        return lookupRoom(number) == null;
    }

    public RoomType findRoomType(String name) {
        RoomType type = lookupRoomType(name);
        if (type == null) throw new RecordNotFoundException("Room type '" + name + "' does not exist.");
        return type;
    }

    /** UC-21. */
    public Room addRoom(RoomDetails details) {
        if (details == null) throw new InvalidDetailsException("Room details are missing.");
        if (details.getNumber() <= 0) throw new InvalidDetailsException("Room number must be a positive number.");
        if (!isRoomNumberFree(details.getNumber()))
            throw new InvalidDetailsException("Room number " + details.getNumber() + " is already in use.");
        RoomType type = findRoomType(details.getTypeName());
        Room room = new Room(details.getNumber(), type, details.getRate(), details.isInService());
        rooms.add(room);
        sortRooms();
        return room;
    }

    /** UC-23. Returns false if the room already has this amenity. */
    public boolean assignAmenity(int roomNo, String amenity) {
        Room room = getRoom(roomNo);
        Amenity found = findAmenity(amenity);
        if (room.hasAmenity(found.getName())) return false;
        room.addAmenity(found);
        return true;
    }

    // ===== Helpers that are not on the class diagram =====

    /** UC-23. Adds an amenity to the hotel's list. */
    public Amenity addAmenity(String name) {
        Amenity amenity = new Amenity(name);
        amenities.add(amenity);
        return amenity;
    }

    public Amenity findAmenity(String name) {
        if (name != null) {
            for (Amenity amenity : amenities) {
                if (amenity.getName().equalsIgnoreCase(name.trim())) return amenity;
            }
        }
        throw new RecordNotFoundException("Amenity '" + name + "' does not exist.");
    }

    /** Keeps the list ordered after an admin changes a room number. */
    public void sortRooms() {
        rooms.sort(Comparator.comparingInt(Room::getNumber));
    }

    public List<Room> getRooms() { return new ArrayList<>(rooms); }
    public List<RoomType> getRoomTypes() { return new ArrayList<>(roomTypes); }
    public List<Amenity> getAmenities() { return new ArrayList<>(amenities); }

    private Room lookupRoom(int roomNo) {
        for (Room room : rooms) {
            if (room.getNumber() == roomNo) return room;
        }
        return null;
    }

    private RoomType lookupRoomType(String name) {
        if (name == null) return null;
        for (RoomType type : roomTypes) {
            if (type.getName().equalsIgnoreCase(name.trim())) return type;
        }
        return null;
    }
}
