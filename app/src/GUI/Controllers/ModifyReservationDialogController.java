package GUI.Controllers;

import ReservationManagement.ChangePreview;
import ReservationManagement.Reservation;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** ModifyReservationDialog.fxml: UC-12 Modify reservation (guest). */
public class ModifyReservationDialogController {
    @FXML private Label lblBooking;
    @FXML private Label lblCurrentCheckIn;
    @FXML private Label lblCurrentCheckOut;
    @FXML private Label lblCurrentTotal;
    @FXML private DatePicker dpNewCheckIn;
    @FXML private DatePicker dpNewCheckOut;
    @FXML private Button btnCheck;
    @FXML private VBox boxPreview;
    @FXML private Label lblAvailability;
    @FXML private Label lblNewTotal;
    @FXML private Label lblError;
    @FXML private Button btnClose;
    @FXML private Button btnConfirm;

    private Reservation reservation;
    private boolean changed = false;

    @FXML
    private void initialize() {
        // Any change to the dates means they must be checked again before confirming.
        dpNewCheckIn.valueProperty().addListener((obs, old, now) -> resetPreview());
        dpNewCheckOut.valueProperty().addListener((obs, old, now) -> resetPreview());
    }

    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
        lblBooking.setText(reservation.getRef() + "  ·  Room " + reservation.getRoom().getNumber() + ", "
                + reservation.getRoom().getType().getName());
        lblCurrentCheckIn.setText(ViewHelper.longDate(reservation.getCheckIn()));
        lblCurrentCheckOut.setText(ViewHelper.longDate(reservation.getCheckOut()));
        lblCurrentTotal.setText(ViewHelper.money(reservation.getTotal()));
        dpNewCheckIn.setValue(reservation.getCheckIn());
        dpNewCheckOut.setValue(reservation.getCheckOut());
        resetPreview();
    }

    /** True when the new dates were saved. */
    public boolean isChanged() {
        return changed;
    }

    @FXML
    private void handleCheck() {
        ViewHelper.clear(lblError);
        try {
            ChangePreview preview = SessionManager.getGuest().previewChange(reservation.getRef(),
                    dpNewCheckIn.getValue(), dpNewCheckOut.getValue());
            if (preview.isAvailable()) {
                ViewHelper.showSuccess(lblAvailability, "The room is free for these dates.");
                lblNewTotal.setText(ViewHelper.money(preview.getRevisedTotal()));
                btnConfirm.setDisable(false);
            } else {
                ViewHelper.showError(lblAvailability, "The room is not free for these dates. Try other dates.");
                lblNewTotal.setText("-");
            }
        } catch (RuntimeException e) {
            ViewHelper.showError(lblError, e.getMessage());
        }
    }

    @FXML
    private void handleConfirm() {
        try {
            SessionManager.getGuest().changeDates(reservation.getRef(), dpNewCheckIn.getValue(), dpNewCheckOut.getValue());
            changed = true;
            close();
        } catch (RuntimeException e) {
            ViewHelper.showError(lblError, e.getMessage());
            resetPreview();
        }
    }

    @FXML
    private void handleClose() {
        close();
    }

    private void resetPreview() {
        lblAvailability.getStyleClass().removeAll("success-label", "error-label");
        lblAvailability.setText("Choose new dates and press Check.");
        lblNewTotal.setText("-");
        btnConfirm.setDisable(true);
    }

    private void close() {
        ((Stage) btnClose.getScene().getWindow()).close();
    }
}
