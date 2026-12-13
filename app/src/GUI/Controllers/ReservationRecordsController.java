package GUI.Controllers;

import BillingManagement.Bill;
import ReservationManagement.Reservation;
import ReservationManagement.ReservationStatus;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** ReservationRecords.fxml: UC-16 View reservation records (Receptionist and Hotel Admin). */
public class ReservationRecordsController {
    private static final String ANY_STATUS = "Any status";

    @FXML private StaffSidebarController sidebarController;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbStatus;
    @FXML private DatePicker dpStayingOn;
    @FXML private Button btnClearFilters;
    @FXML private TableView<Reservation> tblReservations;
    @FXML private TableColumn<Reservation, String> colRef;
    @FXML private TableColumn<Reservation, String> colGuest;
    @FXML private TableColumn<Reservation, String> colRoom;
    @FXML private TableColumn<Reservation, String> colCheckIn;
    @FXML private TableColumn<Reservation, String> colCheckOut;
    @FXML private TableColumn<Reservation, String> colStatus;
    @FXML private Label lblNoSelection;
    @FXML private Label lblRef;
    @FXML private Label lblGuest;
    @FXML private Label lblRoom;
    @FXML private Label lblCheckIn;
    @FXML private Label lblCheckOut;
    @FXML private Label lblNights;
    @FXML private Label lblGuests;
    @FXML private Label lblExtras;
    @FXML private Label lblTotal;
    @FXML private Label lblFee;
    @FXML private Label lblStatus;
    @FXML private Button btnViewBill;

    @FXML
    private void initialize() {
        sidebarController.setActive(StaffSidebarController.Page.RESERVATION_RECORDS);
        cbStatus.getItems().add(ANY_STATUS);
        for (ReservationStatus status : ReservationStatus.values()) cbStatus.getItems().add(status.toString());
        cbStatus.setValue(ANY_STATUS);

        ViewHelper.bind(colRef, Reservation::getRef);
        ViewHelper.bind(colGuest, r -> r.getGuest().getFullName());
        ViewHelper.bind(colRoom, r -> String.valueOf(r.getRoom().getNumber()));
        ViewHelper.bind(colCheckIn, r -> ViewHelper.date(r.getCheckIn()));
        ViewHelper.bind(colCheckOut, r -> ViewHelper.date(r.getCheckOut()));
        ViewHelper.bind(colStatus, r -> r.getStatus().toString());

        txtSearch.textProperty().addListener((obs, old, now) -> refresh());
        cbStatus.valueProperty().addListener((obs, old, now) -> refresh());
        dpStayingOn.valueProperty().addListener((obs, old, now) -> refresh());
        tblReservations.getSelectionModel().selectedItemProperty().addListener((obs, old, r) -> showDetails(r));
        refresh();
    }

    /** Opens the page filtered to one reference and selects it (used by other pages). */
    public void showReservation(String ref) {
        txtSearch.setText(ref);
        if (!tblReservations.getItems().isEmpty()) tblReservations.getSelectionModel().select(0);
    }

    /** Lists the reservations matching the filters. It only chooses rows; it changes nothing. */
    private void refresh() {
        String text = txtSearch.getText().trim().toLowerCase();
        LocalDate stayingOn = dpStayingOn.getValue();
        List<Reservation> shown = new ArrayList<>();
        for (Reservation r : SessionManager.getStaff().listReservations()) {
            boolean textOk = text.isEmpty() || r.getRef().toLowerCase().contains(text)
                    || r.getGuest().getFullName().toLowerCase().contains(text)
                    || String.valueOf(r.getRoom().getNumber()).equals(text);
            boolean statusOk = ANY_STATUS.equals(cbStatus.getValue()) || r.getStatus().toString().equals(cbStatus.getValue());
            boolean dateOk = stayingOn == null || r.overlaps(stayingOn, stayingOn.plusDays(1));
            if (textOk && statusOk && dateOk) shown.add(r);
        }
        tblReservations.getItems().setAll(shown);
        showDetails(null);
    }

    @FXML
    private void handleClearFilters() {
        txtSearch.clear();
        cbStatus.setValue(ANY_STATUS);
        dpStayingOn.setValue(null);
    }

    private void showDetails(Reservation r) {
        lblNoSelection.setText(r == null ? "Select a reservation to see its details." : "");
        lblRef.setText(r == null ? "" : r.getRef());
        lblGuest.setText(r == null ? "" : r.getGuest().getFullName());
        lblRoom.setText(r == null ? "" : r.getRoom().getNumber() + "  ·  " + r.getRoom().getType().getName());
        lblCheckIn.setText(r == null ? "" : ViewHelper.longDate(r.getCheckIn()));
        lblCheckOut.setText(r == null ? "" : ViewHelper.longDate(r.getCheckOut()));
        lblNights.setText(r == null ? "" : String.valueOf(r.getNights()));
        lblGuests.setText(r == null ? "" : String.valueOf(r.getGuests()));
        lblExtras.setText(r == null ? "" : MyBookingsController.extraNames(r));
        lblTotal.setText(r == null ? "" : ViewHelper.money(r.getTotal()));
        lblFee.setText(r == null ? "" : (r.getFee() > 0 ? ViewHelper.money(r.getFee()) : "-"));
        lblStatus.setText(r == null ? "" : r.getStatus().toString());
        btnViewBill.setDisable(r == null);
    }

    /** UC-05. */
    @FXML
    private void handleViewBill() {
        Reservation r = tblReservations.getSelectionModel().getSelectedItem();
        if (r == null) return;
        if (r.getBill() == null) {
            ScreenManager.showInfo("There is no bill for " + r.getRef() + " yet. A bill is prepared at checkout, "
                    + "or when a cancellation fee is charged.");
            return;
        }
        try {
            Bill bill = SessionManager.getStaff().getBill(r.getBill().getBillId());
            ScreenManager.openDialog("BillDialog.fxml", "Bill", (BillDialogController c) -> c.setBill(bill));
        } catch (RuntimeException e) {
            ScreenManager.showError(e.getMessage());
        }
    }
}
