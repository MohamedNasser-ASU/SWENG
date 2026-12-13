package GUI.Controllers;

import BillingManagement.Bill;
import GuestServices.Guest;
import ReservationManagement.Reservation;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * CheckoutDialog.fxml: UC-19 Check out guest and UC-20 Record payment.
 * Works for the guest (own stay) and the receptionist (on the guest's behalf):
 * it calls the Guest or Receptionist methods depending on who is signed in.
 */
public class CheckoutDialogController {
    @FXML private Label lblStay;
    @FXML private Label lblCharges;
    @FXML private Label lblExtras;
    @FXML private Label lblFees;
    @FXML private Label lblTotal;
    @FXML private Label lblPaid;
    @FXML private Label lblBalance;
    @FXML private VBox boxPayment;
    @FXML private TextField txtAmount;
    @FXML private Button btnRecordPayment;
    @FXML private Label lblMessage;
    @FXML private Button btnClose;
    @FXML private Button btnCompleteCheckout;

    private Reservation reservation;
    private boolean completed = false;

    /** bill is the final bill returned by startCheckOut. */
    public void setData(Reservation reservation, Bill bill) {
        this.reservation = reservation;
        lblStay.setText(reservation.getGuest().getFullName() + "  ·  Room " + reservation.getRoom().getNumber()
                + "  ·  " + ViewHelper.date(reservation.getCheckIn()) + " to " + ViewHelper.date(reservation.getCheckOut()));
        showBill(bill);
    }

    /** True when checkout was completed. */
    public boolean isCompleted() {
        return completed;
    }

    /** UC-20. */
    @FXML
    private void handleRecordPayment() {
        try {
            double amount = ViewHelper.readAmount(txtAmount.getText(), "Amount");
            Bill bill = isGuest()
                    ? SessionManager.getGuest().recordPayment(reservation.getRef(), amount)
                    : SessionManager.getReceptionist().recordPayment(reservation.getRef(), amount);
            showBill(bill);
            ViewHelper.showSuccess(lblMessage, "Payment of " + ViewHelper.money(amount) + " recorded.");
        } catch (RuntimeException e) {
            ViewHelper.showError(lblMessage, e.getMessage());
        }
    }

    /** UC-19. The backend refuses while a balance is still due. */
    @FXML
    private void handleCompleteCheckout() {
        try {
            if (isGuest()) SessionManager.getGuest().finishCheckOut(reservation.getRef());
            else SessionManager.getReceptionist().finishCheckOut(reservation.getRef());
            completed = true;
            ScreenManager.showInfo(reservation.getGuest().getFullName() + " has checked out of room "
                    + reservation.getRoom().getNumber() + ".");
            close();
        } catch (RuntimeException e) {
            ViewHelper.showError(lblMessage, e.getMessage());
        }
    }

    @FXML
    private void handleClose() {
        close();
    }

    private void showBill(Bill bill) {
        lblCharges.setText(ViewHelper.money(bill.getCharges()));
        lblExtras.setText(ViewHelper.money(bill.getExtras()));
        lblFees.setText(ViewHelper.money(bill.getFees()));
        lblTotal.setText(ViewHelper.money(bill.getTotal()));
        lblPaid.setText(ViewHelper.money(bill.getPaid()));
        lblBalance.setText(ViewHelper.money(bill.getBalance()));
        ViewHelper.show(boxPayment, !bill.isSettled());
        txtAmount.setText(bill.isSettled() ? "" : String.valueOf(bill.getBalance()));
        if (boxPayment.getScene() != null && boxPayment.getScene().getWindow() != null)
            ((Stage) boxPayment.getScene().getWindow()).sizeToScene();
    }

    private boolean isGuest() {
        return SessionManager.getCurrentUser() instanceof Guest;
    }

    private void close() {
        ((Stage) btnClose.getScene().getWindow()).close();
    }
}
