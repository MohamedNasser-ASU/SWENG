# GUI: screens and controllers

24 FXML screens, one stylesheet, and one controller per screen. The controllers only connect the screens to the backend. They read what the user typed, call the backend, and show the result or the backend's error message. All hotel rules live in the backend.

## Folders

```
GUI/
  CODE/MainFX.java        starts the backend and opens the login screen
  CODE/Launcher.java      runs MainFX without needing the JavaFX VM options (see "Running")
  Controllers/            one controller per screen, plus:
     ScreenManager          switches screens, opens pop-ups, shows message boxes
     SessionManager         remembers who is signed in
     ViewHelper             table columns, number/date formatting, reading typed numbers
  CSS/styles.css          the only stylesheet; every screen links to it
  FXML/*.fxml             the screens
```

Keep this layout. Each FXML file finds the stylesheet with `@../CSS/styles.css`.

**Changing the colour:** every colour is defined once at the top of `styles.css` (under `.root`). Change `-primary` and the lines below it to recolour the whole app.

## Screens

| File | What it is | Use cases |
|---|---|---|
| `LoginScreen.fxml` | Sign in for every role | UC-01 |
| `RegisterScreen.fxml` | New guest account | UC-07 |
| **Guest** | | |
| `GuestDashboard.fxml` | Guest home: search rooms | UC-08 |
| `MakeReservation.fxml` | Book the chosen room, add extras, see the price | UC-10 |
| `MyBookings.fxml` | Booking history and details, with change / cancel / check out / bill buttons | UC-11, UC-06 |
| **Receptionist** | | |
| `ReceptionistDashboard.fxml` | Receptionist home: arrivals and departures for a day, check in, check out | UC-17, UC-18, UC-19 |
| **Hotel Admin** | | |
| `AdminDashboard.fxml` | Admin home: overview numbers and today's arrivals and departures | UC-28 |
| `ManageRooms.fxml` | Add and edit rooms | UC-21 |
| `ManageRoomTypes.fxml` | Add and edit room types | UC-22 |
| `ManageAmenities.fxml` | Add and rename amenities, assign them to rooms | UC-23 |
| `CancellationPolicySettings.fxml` | Set the cancellation rule and fee | UC-24 |
| `ManageStaff.fxml` | Staff list, add and update receptionists | UC-25, UC-26 |
| `BillRecords.fxml` | All bills | UC-27 |
| **Both staff roles** | | |
| `GuestRecords.fxml` | Look up guests | UC-14 |
| `RoomRecords.fxml` | Room list with status | UC-15 |
| `ReservationRecords.fxml` | Find any reservation | UC-16 |
| **Pop-up windows (dialogs)** | | |
| `RoomDetailsDialog.fxml` | One room's details | UC-09 |
| `ModifyReservationDialog.fxml` | Check and confirm new dates | UC-12 |
| `CancelReservationDialog.fxml` | Shows the fee, then confirms the cancellation | UC-13 |
| `CheckoutDialog.fxml` | Final bill, record payment, complete checkout (guest or receptionist) | UC-19, UC-20 |
| `BillDialog.fxml` | One bill (any role; guests only see their own) | UC-05 |
| `ProfileDialog.fxml` | View and update own profile (any role) | UC-03, UC-04 |
| **Shared parts** | | |
| `GuestSidebar.fxml` | Menu on every guest page | |
| `StaffSidebar.fxml` | Menu on every staff page | |

UC-02 (log out) is the **Log out** button at the bottom of both sidebars.

## How the controllers work

- **They call the backend only.** Each button calls a role method from the class diagram, following the sequence diagrams: `Guest.searchRooms`, `Receptionist.checkInGuest`, `HotelAdmin.updatePolicy`, and so on. The only direct manager calls are read-only lookups that fill drop-downs (room types, amenities, extras), plus the admin overview's arrivals and departures, which follows sequence diagram 6.8.
- **Errors come from the backend.** When the backend refuses something (a wrong password, a taken room, an unpaid balance), the controller shows that exception's message on the screen. The controllers only check two things themselves:
  - that typed numbers are numbers;
  - that the two password boxes match.
- **Lists and filters only choose what to show.** The status and text filters on the record pages, and the "Show" drop-downs, never change anything.
- **Buttons follow the record's status.** For example, "Check out" is enabled only for a checked-in booking. This is just a hint for the user: the backend still checks every action.
- **Sidebars:** each page includes its sidebar with `fx:include`. The page's controller highlights its own menu button, and the staff sidebar hides the section the signed-in role doesn't use.
- **Passing data:** `ScreenManager.switchTo(...)` and `ScreenManager.openDialog(...)` return the new screen's controller, so the caller can hand it data. For example, the search page passes the chosen room and dates to the booking page.

## Running

1. Add the JavaFX SDK to the IntelliJ project as a library (File > Project Structure > Libraries > + > Java, then choose the SDK's `lib` folder).
2. Run `GUI/CODE/Launcher.java`.
   - Or run `GUI/CODE/MainFX.java` with these VM options: `--module-path "<path to javafx-sdk>/lib" --add-modules javafx.controls,javafx.fxml`.
3. Sign in with one of the sample accounts (listed in the main README): `admin / admin123`, `sara.desk / desk1234`, `ahmed / guest123`.

IntelliJ copies the `.fxml` and `.css` files to the output folder along with the classes, so keep them inside `src/GUI` as they are.

## Viewing a screen in Scene Builder

Open the `.fxml` file and choose **Preview > Show Preview in Window**. Tables are empty there, because the controllers fill them when the app runs.
