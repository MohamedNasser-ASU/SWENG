package GUI.Controllers;

import PolicyManagement.CancellationResult;
import ReservationManagement.Reservation;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

/** CancelReservationDialog.fxml: UC-13 Cancel reservation (guest). */
public class CancelReservationDialogController {
    @FXML private Label lblBooking;
    @FXML private Label lblCheckIn;
    @FXML private Label lblCheckOut;
    @FXML private Label lblTotal;
    @FXML private Label lblPolicyResult;
    @FXML private Label lblFee;
    @FXML private Label lblError;
    @FXML private Button btnKeep;
    @FXML private Button btnConfirmCancel;

    private Reservation reservation;
    private boolean cancelled = false;

    /** result is what CancellationPolicy said about this booking (Guest.requestCancellation). */
    public void setData(Reservation reservation, CancellationResult result) {
        this.reservation = reservation;
        lblBooking.setText(reservation.getRef() + "  ·  Room " + reservation.getRoom().getNumber() + ", "
                + reservation.getRoom().getType().getName());
        lblCheckIn.setText(ViewHelper.longDate(reservation.getCheckIn()));
        lblCheckOut.setText(ViewHelper.longDate(reservation.getCheckOut()));
        lblTotal.setText(ViewHelper.money(reservation.getTotal()));
        lblPolicyResult.setText(result.getReason());
        lblFee.setText(result.isAllowed() ? ViewHelper.money(result.getFee()) : "-");
        btnConfirmCancel.setDisable(!result.isAllowed());
    }

    /** True when the booking was cancelled. */
    public boolean isCancelled() {
        return cancelled;
    }

    @FXML
    private void handleConfirmCancel() {
        try {
            SessionManager.getGuest().confirmCancellation(reservation.getRef());
            cancelled = true;
            close();
        } catch (RuntimeException e) {
            ViewHelper.showError(lblError, e.getMessage());
        }
    }

    @FXML
    private void handleKeep() {
        close();
    }

    private void close() {
        ((Stage) btnKeep.getScene().getWindow()).close();
    }
}
