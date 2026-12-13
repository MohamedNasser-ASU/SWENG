package GUI.Controllers;

import BillingManagement.Bill;
import GuestServices.Guest;
import PolicyManagement.CancellationResult;
import ReservationManagement.Extra;
import ReservationManagement.Reservation;
import ReservationManagement.ReservationStatus;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.ArrayList;
import java.util.List;

/**
 * MyBookings.fxml: UC-11 View booking history and UC-06 View reservation details.
 * The buttons open UC-12 (change dates), UC-13 (cancel), UC-19/20 (check out) and UC-05 (bill).
 */
public class MyBookingsController {
    private static final String ALL = "All bookings";
    private static final String UPCOMING = "Upcoming and current";
    private static final String PAST = "Past stays";
    private static final String CANCELLED = "Cancelled";

    @FXML private GuestSidebarController sidebarController;
    @FXML private ComboBox<String> cbShow;
    @FXML private TableView<Reservation> tblBookings;
    @FXML private TableColumn<Reservation, String> colRef;
    @FXML private TableColumn<Reservation, String> colRoom;
    @FXML private TableColumn<Reservation, String> colCheckIn;
    @FXML private TableColumn<Reservation, String> colCheckOut;
    @FXML private TableColumn<Reservation, String> colTotal;
    @FXML private TableColumn<Reservation, String> colStatus;
    @FXML private Label lblNoSelection;
    @FXML private Label lblRef;
    @FXML private Label lblRoom;
    @FXML private Label lblCheckIn;
    @FXML private Label lblCheckOut;
    @FXML private Label lblNights;
    @FXML private Label lblGuests;
    @FXML private Label lblExtras;
    @FXML private Label lblTotal;
    @FXML private Label lblFee;
    @FXML private Label lblStatus;
    @FXML private Label lblMessage;
    @FXML private Button btnChangeDates;
    @FXML private Button btnCancelBooking;
    @FXML private Button btnViewBill;
    @FXML private Button btnCheckOut;

    @FXML
    private void initialize() {
        sidebarController.setActive(GuestSidebarController.Page.MY_BOOKINGS);
        cbShow.getItems().setAll(ALL, UPCOMING, PAST, CANCELLED);
        cbShow.setValue(ALL);
        cbShow.valueProperty().addListener((obs, old, now) -> refresh(null));

        ViewHelper.bind(colRef, Reservation::getRef);
        ViewHelper.bind(colRoom, r -> String.valueOf(r.getRoom().getNumber()));
        ViewHelper.bind(colCheckIn, r -> ViewHelper.date(r.getCheckIn()));
        ViewHelper.bind(colCheckOut, r -> ViewHelper.date(r.getCheckOut()));
        ViewHelper.bind(colTotal, r -> ViewHelper.money(r.getTotal()));
        ViewHelper.bind(colStatus, r -> r.getStatus().toString());

        tblBookings.getSelectionModel().selectedItemProperty().addListener((obs, old, r) -> showDetails(r));
        refresh(null);
    }

    /** Opens the page with one booking selected (used right after booking). */
    public void selectBooking(String ref) {
        refresh(ref);
        ViewHelper.showSuccess(lblMessage, "Booking " + ref + " confirmed.");
    }

    /** Reloads the guest's bookings from the backend, keeping or choosing a selection. */
    private void refresh(String selectRef) {
        Reservation current = tblBookings.getSelectionModel().getSelectedItem();
        String keep = selectRef != null ? selectRef : (current == null ? null : current.getRef());
        List<Reservation> shown = new ArrayList<>();
        for (Reservation r : SessionManager.getGuest().getBookingHistory()) {
            if (matchesShowFilter(r)) shown.add(r);
        }
        tblBookings.getItems().setAll(shown);
        Reservation toSelect = null;
        for (Reservation r : shown) if (r.getRef().equals(keep)) toSelect = r;
        if (toSelect != null) tblBookings.getSelectionModel().select(toSelect);
        showDetails(toSelect);
    }

    /** Only decides which rows to list; it changes nothing. */
    private boolean matchesShowFilter(Reservation r) {
        String show = cbShow.getValue();
        if (UPCOMING.equals(show)) return r.getStatus() == ReservationStatus.BOOKED || r.getStatus() == ReservationStatus.CHECKED_IN;
        if (PAST.equals(show)) return r.getStatus() == ReservationStatus.CHECKED_OUT;
        if (CANCELLED.equals(show)) return r.getStatus() == ReservationStatus.CANCELLED;
        return true;
    }

    /** UC-06. Shows the selected booking. Buttons are enabled by status; the backend still checks every action. */
    private void showDetails(Reservation r) {
        lblNoSelection.setText(r == null ? "Select a booking to see its details." : "");
        lblRef.setText(r == null ? "" : r.getRef());
        lblRoom.setText(r == null ? "" : r.getRoom().getNumber() + "  ·  " + r.getRoom().getType().getName());
        lblCheckIn.setText(r == null ? "" : ViewHelper.longDate(r.getCheckIn()));
        lblCheckOut.setText(r == null ? "" : ViewHelper.longDate(r.getCheckOut()));
        lblNights.setText(r == null ? "" : String.valueOf(r.getNights()));
        lblGuests.setText(r == null ? "" : String.valueOf(r.getGuests()));
        lblExtras.setText(r == null ? "" : extraNames(r));
        lblTotal.setText(r == null ? "" : ViewHelper.money(r.getTotal()));
        lblFee.setText(r == null ? "" : (r.getFee() > 0 ? ViewHelper.money(r.getFee()) : "-"));
        lblStatus.setText(r == null ? "" : r.getStatus().toString());
        btnChangeDates.setDisable(r == null || r.getStatus() != ReservationStatus.BOOKED);
        btnCancelBooking.setDisable(r == null || r.getStatus() != ReservationStatus.BOOKED);
        btnCheckOut.setDisable(r == null || r.getStatus() != ReservationStatus.CHECKED_IN);
        btnViewBill.setDisable(r == null || r.getBill() == null);
    }

    /** UC-12. */
    @FXML
    private void handleChangeDates() {
        Reservation r = tblBookings.getSelectionModel().getSelectedItem();
        if (r == null) return;
        ViewHelper.clear(lblMessage);
        try {
            SessionManager.getGuest().startModification(r.getRef());
            ModifyReservationDialogController dialog = ScreenManager.openDialog("ModifyReservationDialog.fxml", "Change dates",
                    (ModifyReservationDialogController c) -> c.setReservation(r));
            if (dialog.isChanged()) {
                refresh(r.getRef());
                ViewHelper.showSuccess(lblMessage, "The dates of " + r.getRef() + " were changed.");
            }
        } catch (RuntimeException e) {
            ViewHelper.showError(lblMessage, e.getMessage());
        }
    }

    /** UC-13. */
    @FXML
    private void handleCancelBooking() {
        Reservation r = tblBookings.getSelectionModel().getSelectedItem();
        if (r == null) return;
        ViewHelper.clear(lblMessage);
        try {
            CancellationResult result = SessionManager.getGuest().requestCancellation(r.getRef());
            CancelReservationDialogController dialog = ScreenManager.openDialog("CancelReservationDialog.fxml", "Cancel booking",
                    (CancelReservationDialogController c) -> c.setData(r, result));
            if (dialog.isCancelled()) {
                refresh(r.getRef());
                ViewHelper.showSuccess(lblMessage, "Booking " + r.getRef() + " was cancelled.");
            }
        } catch (RuntimeException e) {
            ViewHelper.showError(lblMessage, e.getMessage());
        }
    }

    /** UC-19 / UC-20. */
    @FXML
    private void handleCheckOut() {
        Reservation r = tblBookings.getSelectionModel().getSelectedItem();
        if (r == null) return;
        ViewHelper.clear(lblMessage);
        try {
            Bill bill = SessionManager.getGuest().startCheckOut(r.getRef());
            CheckoutDialogController dialog = ScreenManager.openDialog("CheckoutDialog.fxml", "Check out",
                    (CheckoutDialogController c) -> c.setData(r, bill));
            refresh(r.getRef());
            if (dialog.isCompleted()) ViewHelper.showSuccess(lblMessage, "You have checked out. Thank you for staying with us.");
        } catch (RuntimeException e) {
            ViewHelper.showError(lblMessage, e.getMessage());
        }
    }

    /** UC-05. */
    @FXML
    private void handleViewBill() {
        Reservation r = tblBookings.getSelectionModel().getSelectedItem();
        if (r == null || r.getBill() == null) return;
        try {
            Bill bill = SessionManager.getGuest().getBill(r.getBill().getBillId());
            ScreenManager.openDialog("BillDialog.fxml", "Bill", (BillDialogController c) -> c.setBill(bill));
        } catch (RuntimeException e) {
            ViewHelper.showError(lblMessage, e.getMessage());
        }
    }

    static String extraNames(Reservation r) {
        List<String> names = new ArrayList<>();
        for (Extra extra : r.getExtras()) names.add(extra.getName());
        return names.isEmpty() ? "None" : String.join(", ", names);
    }
}
