package Application;

import AccountManagement.AccountManager;
import AccountManagement.RegistrationDetails;
import AccountManagement.Role;
import AccountManagement.StaffDetails;
import BillingManagement.BillManager;
import GuestServices.Guest;
import PolicyManagement.PolicyRules;
import ReservationManagement.Extra;
import ReservationManagement.Reservation;
import ReservationManagement.ReservationManager;
import ReservationManagement.ReservationStatus;
import RoomManagement.Room;
import RoomManagement.RoomDetails;
import RoomManagement.RoomManager;
import RoomManagement.RoomTypeDetails;

import java.time.LocalDate;
import java.util.List;

/**
 * The hotel's starting records. There is no database: these are loaded into the managers'
 * ArrayLists every time the app starts, and changes are lost when it closes.
 * Reservation dates are relative to today, so the daily list always has something to show.
 *
 * Logins (username / password):
 *   Hotel Admin:   admin / admin123
 *   Receptionists: sara.desk / desk1234, omar.desk / desk1234
 *   Guests:        ahmed, mona, youssef, laila / guest123
 */
public class SampleData {

    public static void load() {
        RoomManager rooms = HotelApplication.getRoomManager();
        ReservationManager reservations = HotelApplication.getReservationManager();
        AccountManager accounts = HotelApplication.getAccountManager();
        BillManager bills = HotelApplication.getBillManager();

        // ----- Room types -----
        rooms.addRoomType(new RoomTypeDetails("Single", 1, 900));
        rooms.addRoomType(new RoomTypeDetails("Double", 2, 1400));
        rooms.addRoomType(new RoomTypeDetails("Triple", 3, 1900));
        rooms.addRoomType(new RoomTypeDetails("Family Suite", 4, 3000));

        // ----- Amenities -----
        String[] amenityNames = {"Wi-Fi", "Air Conditioning", "Balcony", "Nile View", "Mini Bar", "Bathtub"};
        for (String name : amenityNames) rooms.addAmenity(name);

        // ----- Rooms -----
        addRoom(rooms, 101, "Single", 900, true, "Wi-Fi", "Air Conditioning");
        addRoom(rooms, 102, "Single", 950, true, "Wi-Fi", "Air Conditioning", "Balcony");
        addRoom(rooms, 103, "Double", 1400, false, "Wi-Fi");
        addRoom(rooms, 201, "Double", 1400, true, "Wi-Fi", "Air Conditioning", "Balcony");
        addRoom(rooms, 202, "Double", 1500, true, "Wi-Fi", "Air Conditioning", "Nile View");
        addRoom(rooms, 203, "Triple", 1900, true, "Wi-Fi", "Air Conditioning", "Mini Bar");
        addRoom(rooms, 301, "Family Suite", 3000, true, amenityNames);
        addRoom(rooms, 302, "Family Suite", 3200, true, "Wi-Fi", "Air Conditioning", "Nile View", "Bathtub", "Balcony");

        // ----- Extras a guest can add to a booking (charged once per stay) -----
        Extra breakfast = new Extra("Breakfast", 300);
        Extra airportPickup = new Extra("Airport pickup", 400);
        Extra parking = new Extra("Parking", 150);
        Extra lateCheckout = new Extra("Late checkout", 250);
        reservations.addExtraOption(breakfast);
        reservations.addExtraOption(airportPickup);
        reservations.addExtraOption(parking);
        reservations.addExtraOption(lateCheckout);

        // ----- Cancellation policy: free until 3 days before arrival, then 500 -----
        HotelApplication.getCancellationPolicy().setRules(new PolicyRules(3, 500));

        // ----- Staff -----
        accounts.addStaff(new StaffDetails("Nour Hassan", "nour.hassan@nileatelier.com", "01012345678",
                "admin", "admin123"), Role.HOTEL_ADMIN);
        accounts.addStaff(new StaffDetails("Sara Adel", "sara.adel@nileatelier.com", "01098765432",
                "sara.desk", "desk1234"), Role.RECEPTIONIST);
        accounts.addStaff(new StaffDetails("Omar Khaled", "omar.khaled@nileatelier.com", "01122334455",
                "omar.desk", "desk1234"), Role.RECEPTIONIST);

        // ----- Guests -----
        Guest ahmed = accounts.addGuest(new RegistrationDetails("Ahmed Mostafa", "ahmed.mostafa@mail.com",
                "01055566677", "ahmed", "guest123"));
        Guest mona = accounts.addGuest(new RegistrationDetails("Mona Samir", "mona.samir@mail.com",
                "01233344455", "mona", "guest123"));
        Guest youssef = accounts.addGuest(new RegistrationDetails("Youssef Ali", "youssef.ali@mail.com",
                "01511122233", "youssef", "guest123"));
        Guest laila = accounts.addGuest(new RegistrationDetails("Laila Fathy", "laila.fathy@mail.com",
                "01277788899", "laila", "guest123"));

        // ----- Reservations (refs R1001 to R1007, in this order) -----
        LocalDate today = LocalDate.now();
        // R1001: arrives today, ready for check-in
        addReservation(reservations, "R1001", ahmed, rooms.getRoom(201), today, today.plusDays(3), 2,
                List.of(breakfast), ReservationStatus.BOOKED);
        // R1002: checked in, leaves today, bill not paid yet (checkout demo)
        addReservation(reservations, "R1002", mona, rooms.getRoom(101), today.minusDays(2), today, 1,
                List.of(parking), ReservationStatus.CHECKED_IN);
        // R1003: future stay, far enough ahead for a free change or cancellation
        addReservation(reservations, "R1003", ahmed, rooms.getRoom(302), today.plusDays(10), today.plusDays(14), 3,
                List.of(breakfast, airportPickup), ReservationStatus.BOOKED);
        // R1004: arrives in 2 days, so cancelling costs the policy fee
        addReservation(reservations, "R1004", youssef, rooms.getRoom(202), today.plusDays(2), today.plusDays(4), 2,
                List.of(), ReservationStatus.BOOKED);
        // R1005: past stay, checked out and fully paid
        addReservation(reservations, "R1005", mona, rooms.getRoom(203), today.minusDays(12), today.minusDays(9), 3,
                List.of(breakfast, lateCheckout), ReservationStatus.CHECKED_OUT);
        // R1006: cancelled free of charge
        addReservation(reservations, "R1006", laila, rooms.getRoom(102), today.plusDays(5), today.plusDays(7), 1,
                List.of(), ReservationStatus.CANCELLED);
        // R1007: checked in, still staying
        addReservation(reservations, "R1007", youssef, rooms.getRoom(301), today.minusDays(1), today.plusDays(2), 4,
                List.of(parking), ReservationStatus.CHECKED_IN);

        // ----- Bills -----
        bills.prepareFinalBill("R1005");
        bills.recordPayment("R1005", bills.getBalance("R1005"));
    }

    private static void addRoom(RoomManager rooms, int number, String type, double rate, boolean inService,
                                String... amenities) {
        rooms.addRoom(new RoomDetails(number, type, rate, inService));
        for (String amenity : amenities) rooms.assignAmenity(number, amenity);
    }

    private static void addReservation(ReservationManager reservations, String ref, Guest guest, Room room,
                                       LocalDate checkIn, LocalDate checkOut, int guests, List<Extra> extras,
                                       ReservationStatus status) {
        reservations.addReservation(new Reservation(ref, guest, room, checkIn, checkOut, guests, extras,
                room.getRate(), status));
    }
}
