# Hotel Management System

Java backend built from the SWENG class diagram, with a JavaFX front end.

- **Backend** (stage 1): all the hotel rules. See the sections below.
- **Screens and controllers** (stages 2 and 3): `src/GUI`. See `src/GUI/README.md` for the screen list and how to run the app.

To start the app, run `src/GUI/CODE/Launcher.java` after adding the JavaFX SDK as a library.

## Open it in IntelliJ (backend only)

1. Create a new **Java** project (JDK 17 or newer).
2. Copy everything inside this `src` folder into the project's `src` folder.
3. To test it, right-click `Application/BackendTest.java` and choose **Run 'BackendTest.main()'**.
   It runs all 28 use cases and the 8 sequence-diagram scenarios and should end with `94 passed, 0 failed`.

## Packages (one per component in the component diagram)

| Package | Classes |
|---|---|
| `AccountManagement` | AccountManager, User, Staff, Profile, Session, Role, RegistrationDetails, StaffDetails |
| `RoomManagement` | RoomManager, Room, RoomType, Amenity, RoomDetails, RoomTypeDetails, SearchCriteria, Filter |
| `ReservationManagement` | ReservationManager, Reservation, ReservationStatus, Extra, BookingRequest, ChangePreview |
| `BillingManagement` | BillManager, Bill |
| `PolicyManagement` | CancellationPolicy, PolicyRules, CancellationResult |
| `GuestServices` | Guest |
| `FrontDeskServices` | Receptionist |
| `AdminServices` | HotelAdmin |
| `exceptions` | One exception per kind of error, as in the Hotel_oop repo |
| `Application` | HotelApplication (main object), SampleData (all starting records), BackendTest |

## How it fits together

- `HotelApplication.start()` creates the five managers, as in the client-object diagram, and loads `SampleData`. Every class reaches the managers through `HotelApplication.getXxxManager()`. This works like the static `HotelDatabase` in Hotel_oop.
- There is no database. All records live in the managers' ArrayLists and start from `SampleData.java` every time the app runs.
- The role classes (Guest, Receptionist, HotelAdmin) only call managers, following the sequence diagrams.
- **Errors:** when a rule is broken (bad input, wrong status, access denied, unpaid balance), the method throws an exception from `exceptions` with a message written for the user. The screens will catch it and show `e.getMessage()`. Check methods such as `validateDetails`, `canModify`, `canCheckIn`, `canCheckOut` and `startModification` return `true`, or throw with the reason. Pure availability questions (`isAvailable`, `isUsernameTaken`, `isRoomNumberFree`) only return true or false.
- `Date` in the diagram is `java.time.LocalDate`.

## Sample logins

| Role | Username | Password |
|---|---|---|
| Hotel Admin | `admin` | `admin123` |
| Receptionist | `sara.desk`, `omar.desk` | `desk1234` |
| Guest | `ahmed`, `mona`, `youssef`, `laila` | `guest123` |

The sample reservations use dates relative to today, so every demo has an arrival today (R1001), a departure today with an unpaid bill (R1002), future bookings to change or cancel (R1003 free, R1004 with the fee), a past paid stay (R1005), a cancelled booking (R1006) and a guest still staying (R1007).

## Business rules

- A stay that ends on the 12th does not block an arrival on the 12th. Cancelled and checked-out stays no longer hold the room.
- Saving a booking or a date change rechecks availability in the same `synchronized` method.
- Changes are allowed only for Booked stays before the arrival date. A refused change keeps the original dates.
- Cancellation policy: free up to `deadlineDays` before arrival, after that the fee applies, and no cancellation on or after the arrival day. A fee goes on a bill.
- Check-in: Booked stays, on the arrival date only. Checkout: CheckedIn stays only, once the balance is 0, and never twice.
- Payments: more than 0, not more than the balance, refused once the bill is settled. No money is transferred.
- Extras are charged once per stay. Amenities cost nothing.

## Small additions to the class diagram

Everything on the diagram is implemented with the same names and parameters. These were added because the diagram needs them to work. Mention them in the report's class diagram section if you don't update the diagram.

- **Private fields:** User stores `password`, `fullName`, `email`, `phone`. Room keeps its `type`, `amenities` and `reservations`. Reservation keeps its `guest`, `room`, `extras`, agreed `nightlyRate` and `bill`. AccountManager keeps a list of `Session`s.
- **Links between managers:** BillManager and CancellationPolicy each receive the ReservationManager, because they look up reservations by `ref`.
- **`Room.addAmenity(Amenity)`** takes the Amenity object instead of a String. RoomManager.assignAmenity still takes the name.
- **Return types the diagram left blank:** `getDailyList` returns a `Map` with `ARRIVALS` and `DEPARTURES` lists. `getSummary` returns a `Map` of counts.
- **Helper methods:** `RoomManager.addAmenity/findAmenity/getRooms/getRoomTypes/getAmenities/sortRooms`, `ReservationManager.addReservation/getReservations/getExtraOptions/addExtraOption`, `AccountManager.validateStaffDetails/getSession/getAccounts`, `Reservation.validateStay/priceFor/isActive/overlaps`, `Bill.refresh`.
- `BookingRequest` carries the `guest`, which `Guest.makeReservation` sets. `CancellationResult` carries a `reason` to show the guest.
