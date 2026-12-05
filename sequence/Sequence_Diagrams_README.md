# Hotel System: Sequence Diagrams Summary (for the class diagram)

## Layers (every diagram follows this chain)
Actor -> **Screen** (JavaFX) -> **Controller** (mediator) -> **Manager** (back end, ArrayLists) -> **Entity**

| Layer | Classes |
|---|---|
| Actors | Guest, Receptionist, HotelAdmin (all are Users; Receptionist and HotelAdmin are Staff) |
| Screens | GuestScreen, ReceptionScreen, AdminScreen (scenarios 3 and 7 use one shared AppScreen) |
| Controllers | GuestController, ReceptionController, AdminController (3 and 7: AppController) |
| Managers | AccountManager, RoomManager, ReservationManager, BillManager, CancellationPolicy |
| Entities | User/Guest/Staff, Profile, Room, RoomType, Amenity, Extra, Reservation, Bill, Session |

Screens call controller methods only. Controllers call managers only. Screens never touch managers.

## Manager operations (name(args): return)
**AccountManager**
- validateDetails(details): boolean
- isUsernameTaken(username): boolean
- addGuest(details): Guest
- addStaff(details, role): Staff
- authenticate(username, password): User, which creates a Session
- findGuest(name): Guest
- findStaff(username): Staff
- getProfile(userId): Profile
- updateProfile(userId, field, value): Profile
- endSession(userId)

**RoomManager** (owns Rooms, RoomTypes, Amenities)
- findAvailableRooms(criteria): List\<Room\>
- getRoom(roomNo): Room
- isAvailable(roomNo, guests, checkIn, checkOut[, ignoreRef]): boolean. It checks service status, capacity and no overlapping stay.
- addRoomType(details): RoomType, which creates a RoomType
- isRoomNumberFree(number): boolean
- findRoomType(name): RoomType
- addRoom(details): Room, which creates a Room
- assignAmenity(roomNo, amenity): boolean

**Room**
- addAmenity(amenity)
- getDetails(): RoomDetails

**ReservationManager**
- calculateTotal(request): double
- saveReservation(request): Reservation. It asks RoomManager.isAvailable first.
- findByGuest(guestId): List\<Reservation\>
- findByRef(ref[, guestId]): Reservation
- canModify(ref): boolean
- checkChange(ref, newCheckIn, newCheckOut): ChangePreview. It asks RoomManager.isAvailable and ignores the booking being edited.
- updateDates(ref, newCheckIn, newCheckOut): Reservation
- cancelReservation(ref, fee), which marks it cancelled and frees the dates
- findArrivals(date) and findDepartures(date): List\<Reservation\>
- countCheckedIn(): int
- canCheckIn(ref, today): boolean
- markCheckedIn(ref): Reservation
- canCheckOut(ref, staffId): boolean
- markCheckedOut(ref): Reservation

**BillManager**
- prepareFinalBill(ref): Bill
- isBalanceDue(ref, amount): boolean
- recordPayment(ref, amount): Bill
- getBalance(ref): double
- getAllBills(): List\<Bill\>
- getBill(billId): Bill

**CancellationPolicy**
- setRules(rules): boolean
- checkCancellation(ref): CancellationResult (allowed or not, plus the fee)

## Data/parameter classes seen in messages
RegistrationDetails, StaffDetails, Role, SearchCriteria (dates, guests, Filter), BookingRequest (room, dates, guests, extras), ChangePreview, CancellationResult, PolicyRules (deadlineDays, fee), RoomTypeDetails (name, capacity, basePrice), RoomDetails (number, typeName, rate, inService).

## Relationships implied
- Reservation links one Guest to one Room. It has dates, guests, extras, total, fee and status (Booked, CheckedIn, CheckedOut, Cancelled).
- Room has one RoomType, many Amenities, a nightly rate and an inService flag.
- Bill is linked to one Reservation. It holds charges, extras, fees, payments and balance.
- Session is created by AccountManager.authenticate (scenario 1 only).
- Managers hold the ArrayLists.

## Scenario to classes quick map
1. New guest registers, logs in, searches, books: GuestScreen/Controller, AccountManager, RoomManager, ReservationManager, Session
2. Guest changes dates: ReservationManager, RoomManager (alt: room available or unavailable)
3. Policy saved by admin, then guest cancels: CancellationPolicy, ReservationManager (alt: allowed or prevented)
4. Receptionist check-in: ReservationManager, AccountManager, RoomManager
5. Checkout and payment: ReservationManager, BillManager (alt: balance due or zero, then alt: balance = 0 or remains)
6. Admin adds room: RoomManager, RoomType, Room (both created with `<<create>>`)
7. Receptionist account and profile: AccountManager
8. Admin summary and bill review: ReservationManager, BillManager

## Notes
- Diagrams 3 and 7 were simplified, so they use shared AppScreen/AppController and omit the Session, validation and policy-lookup calls shown in the other diagrams. The list above reflects those simplified versions, except that validateDetails and isUsernameTaken come from scenario 1.
- Access rules (guests see only their own records) are enforced through the guestId/staffId parameters.
