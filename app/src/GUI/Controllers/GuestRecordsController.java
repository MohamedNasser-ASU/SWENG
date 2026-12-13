package GUI.Controllers;

import GuestServices.Guest;
import ReservationManagement.Reservation;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.List;

/** GuestRecords.fxml: UC-14 View guest records (Receptionist and Hotel Admin). Read only. */
public class GuestRecordsController {
    @FXML private StaffSidebarController sidebarController;
    @FXML private TextField txtSearch;
    @FXML private Button btnSearch;
    @FXML private TableView<Guest> tblGuests;
    @FXML private TableColumn<Guest, String> colGuestId;
    @FXML private TableColumn<Guest, String> colName;
    @FXML private TableColumn<Guest, String> colUsername;
    @FXML private TableColumn<Guest, String> colEmail;
    @FXML private TableColumn<Guest, String> colPhone;
    @FXML private Label lblNoSelection;
    @FXML private Label lblName;
    @FXML private Label lblUsername;
    @FXML private Label lblGuestId;
    @FXML private Label lblEmail;
    @FXML private Label lblPhone;
    @FXML private ListView<String> lstGuestBookings;
    @FXML private Button btnOpenReservation;

    /** The bookings listed for the selected guest, in the same order as lstGuestBookings. */
    private List<Reservation> shownBookings = new ArrayList<>();

    @FXML
    private void initialize() {
        sidebarController.setActive(StaffSidebarController.Page.GUEST_RECORDS);
        ViewHelper.bind(colGuestId, Guest::getGuestId);
        ViewHelper.bind(colName, Guest::getFullName);
        ViewHelper.bind(colUsername, Guest::getUsername);
        ViewHelper.bind(colEmail, Guest::getEmail);
        ViewHelper.bind(colPhone, Guest::getPhone);
        tblGuests.getSelectionModel().selectedItemProperty().addListener((obs, old, g) -> showDetails(g));
        lstGuestBookings.getSelectionModel().selectedIndexProperty().addListener(
                (obs, old, index) -> btnOpenReservation.setDisable(index == null || index.intValue() < 0 || shownBookings.isEmpty()));
        handleSearch();
    }

    /** Lists every guest whose name or username contains the typed text (all guests when empty). */
    @FXML
    private void handleSearch() {
        String text = txtSearch.getText().trim().toLowerCase();
        List<Guest> shown = new ArrayList<>();
        for (Guest guest : SessionManager.getStaff().listGuests()) {
            if (text.isEmpty() || guest.getFullName().toLowerCase().contains(text)
                    || guest.getUsername().toLowerCase().contains(text)) shown.add(guest);
        }
        tblGuests.getItems().setAll(shown);
        showDetails(null);
    }

    private void showDetails(Guest guest) {
        lblNoSelection.setText(guest == null ? "Select a guest to see their details." : "");
        lblName.setText(guest == null ? "" : guest.getFullName());
        lblUsername.setText(guest == null ? "" : guest.getUsername());
        lblGuestId.setText(guest == null ? "" : guest.getGuestId());
        lblEmail.setText(guest == null ? "" : guest.getEmail());
        lblPhone.setText(guest == null ? "" : guest.getPhone());
        shownBookings = guest == null ? new ArrayList<>() : guest.getReservations();
        lstGuestBookings.getItems().clear();
        for (Reservation r : shownBookings) {
            lstGuestBookings.getItems().add(r.getRef() + "  ·  Room " + r.getRoom().getNumber() + "  ·  "
                    + ViewHelper.date(r.getCheckIn()) + " to " + ViewHelper.date(r.getCheckOut()) + "  ·  " + r.getStatus());
        }
        if (guest != null && shownBookings.isEmpty()) lstGuestBookings.getItems().add("No bookings");
        btnOpenReservation.setDisable(true);
    }

    @FXML
    private void handleOpenReservation() {
        int index = lstGuestBookings.getSelectionModel().getSelectedIndex();
        if (index < 0 || index >= shownBookings.size()) return;
        ReservationRecordsController records = ScreenManager.switchTo("ReservationRecords.fxml");
        records.showReservation(shownBookings.get(index).getRef());
    }
}
