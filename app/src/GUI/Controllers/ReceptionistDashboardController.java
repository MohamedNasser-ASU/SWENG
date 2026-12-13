package GUI.Controllers;

import BillingManagement.Bill;
import FrontDeskServices.Receptionist;
import ReservationManagement.Reservation;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * ReceptionistDashboard.fxml: UC-17 View daily arrivals and departures,
 * UC-18 Check in guest, UC-19 Check out guest (opens CheckoutDialog).
 */
public class ReceptionistDashboardController {
    @FXML private StaffSidebarController sidebarController;
    @FXML private DatePicker dpDate;
    @FXML private Button btnToday;
    @FXML private Label lblArrivalCount;
    @FXML private TableView<Reservation> tblArrivals;
    @FXML private TableColumn<Reservation, String> colArrRef;
    @FXML private TableColumn<Reservation, String> colArrGuest;
    @FXML private TableColumn<Reservation, String> colArrRoom;
    @FXML private TableColumn<Reservation, String> colArrNights;
    @FXML private TableColumn<Reservation, String> colArrGuests;
    @FXML private Label lblArrivalMessage;
    @FXML private Button btnCheckIn;
    @FXML private Label lblDepartureCount;
    @FXML private TableView<Reservation> tblDepartures;
    @FXML private TableColumn<Reservation, String> colDepRef;
    @FXML private TableColumn<Reservation, String> colDepGuest;
    @FXML private TableColumn<Reservation, String> colDepRoom;
    @FXML private TableColumn<Reservation, String> colDepArrived;
    @FXML private TableColumn<Reservation, String> colDepTotal;
    @FXML private Label lblDepartureMessage;
    @FXML private Button btnCheckOut;
    @FXML private Label lblError;

    @FXML
    private void initialize() {
        sidebarController.setActive(StaffSidebarController.Page.ARRIVALS_DEPARTURES);

        ViewHelper.bind(colArrRef, Reservation::getRef);
        ViewHelper.bind(colArrGuest, r -> r.getGuest().getFullName());
        ViewHelper.bind(colArrRoom, r -> String.valueOf(r.getRoom().getNumber()));
        ViewHelper.bind(colArrNights, r -> String.valueOf(r.getNights()));
        ViewHelper.bind(colArrGuests, r -> String.valueOf(r.getGuests()));
        ViewHelper.bind(colDepRef, Reservation::getRef);
        ViewHelper.bind(colDepGuest, r -> r.getGuest().getFullName());
        ViewHelper.bind(colDepRoom, r -> String.valueOf(r.getRoom().getNumber()));
        ViewHelper.bind(colDepArrived, r -> ViewHelper.date(r.getCheckIn()));
        ViewHelper.bind(colDepTotal, r -> ViewHelper.money(r.getTotal()));

        tblArrivals.getSelectionModel().selectedItemProperty().addListener((obs, old, r) -> btnCheckIn.setDisable(r == null));
        tblDepartures.getSelectionModel().selectedItemProperty().addListener((obs, old, r) -> btnCheckOut.setDisable(r == null));
        dpDate.valueProperty().addListener((obs, old, now) -> refresh());
        dpDate.setValue(LocalDate.now());
    }

    /** UC-17. */
    private void refresh() {
        ViewHelper.clear(lblError);
        LocalDate date = dpDate.getValue() == null ? LocalDate.now() : dpDate.getValue();
        Map<String, List<Reservation>> daily = SessionManager.getReceptionist().getDailyList(date);
        List<Reservation> arrivals = daily.get(Receptionist.ARRIVALS);
        List<Reservation> departures = daily.get(Receptionist.DEPARTURES);
        tblArrivals.getItems().setAll(arrivals);
        tblDepartures.getItems().setAll(departures);
        lblArrivalCount.setText(arrivals.size() + " expected");
        lblDepartureCount.setText(departures.size() + " due");
        btnCheckIn.setDisable(true);
        btnCheckOut.setDisable(true);
    }

    @FXML
    private void handleToday() {
        dpDate.setValue(LocalDate.now());
    }

    /** UC-18. The backend checks the date and status before anything changes. */
    @FXML
    private void handleCheckIn() {
        Reservation r = tblArrivals.getSelectionModel().getSelectedItem();
        if (r == null) return;
        ViewHelper.clear(lblArrivalMessage);
        try {
            SessionManager.getReceptionist().startCheckIn(r.getRef());
            if (!ScreenManager.confirm("Check in " + r.getGuest().getFullName() + " to room " + r.getRoom().getNumber() + "?"))
                return;
            SessionManager.getReceptionist().checkInGuest(r.getRef());
            refresh();
            ViewHelper.showSuccess(lblArrivalMessage, r.getGuest().getFullName() + " is checked in to room " + r.getRoom().getNumber() + ".");
        } catch (RuntimeException e) {
            ViewHelper.showError(lblArrivalMessage, e.getMessage());
        }
    }

    /** UC-19 / UC-20. */
    @FXML
    private void handleCheckOut() {
        Reservation r = tblDepartures.getSelectionModel().getSelectedItem();
        if (r == null) return;
        ViewHelper.clear(lblDepartureMessage);
        try {
            Bill bill = SessionManager.getReceptionist().startCheckOut(r.getRef());
            CheckoutDialogController dialog = ScreenManager.openDialog("CheckoutDialog.fxml", "Check out",
                    (CheckoutDialogController c) -> c.setData(r, bill));
            refresh();
            if (dialog.isCompleted())
                ViewHelper.showSuccess(lblDepartureMessage, r.getGuest().getFullName() + " has checked out.");
        } catch (RuntimeException e) {
            ViewHelper.showError(lblDepartureMessage, e.getMessage());
        }
    }
}
