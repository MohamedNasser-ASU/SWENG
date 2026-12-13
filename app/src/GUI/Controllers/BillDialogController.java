package GUI.Controllers;

import BillingManagement.Bill;
import ReservationManagement.Reservation;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.util.List;

/** BillDialog.fxml: UC-05 View bill. The caller gets the bill through User.getBill, which checks access. */
public class BillDialogController {
    @FXML private Label lblTitle;
    @FXML private Label lblPaymentStatus;
    @FXML private Label lblRef;
    @FXML private Label lblGuest;
    @FXML private Label lblRoom;
    @FXML private Label lblStay;
    @FXML private Label lblStatus;
    @FXML private Label lblCharges;
    @FXML private Label lblExtras;
    @FXML private Label lblFees;
    @FXML private Label lblTotal;
    @FXML private Label lblPaid;
    @FXML private Label lblBalance;
    @FXML private ListView<String> lstPayments;
    @FXML private Button btnClose;

    public void setBill(Bill bill) {
        Reservation r = bill.getReservation();
        lblTitle.setText("Bill " + bill.getBillId());
        if (bill.isSettled()) ViewHelper.showSuccess(lblPaymentStatus, "Paid");
        else ViewHelper.showError(lblPaymentStatus, "Balance due");
        lblRef.setText(r.getRef());
        lblGuest.setText(r.getGuest().getFullName());
        lblRoom.setText(r.getRoom().getNumber() + "  ·  " + r.getRoom().getType().getName());
        lblStay.setText(ViewHelper.date(r.getCheckIn()) + " to " + ViewHelper.date(r.getCheckOut())
                + " (" + r.getNights() + (r.getNights() == 1 ? " night)" : " nights)"));
        lblStatus.setText(r.getStatus().toString());
        lblCharges.setText(ViewHelper.money(bill.getCharges()));
        lblExtras.setText(ViewHelper.money(bill.getExtras()));
        lblFees.setText(ViewHelper.money(bill.getFees()));
        lblTotal.setText(ViewHelper.money(bill.getTotal()));
        lblPaid.setText(ViewHelper.money(bill.getPaid()));
        lblBalance.setText(ViewHelper.money(bill.getBalance()));
        List<Double> payments = bill.getPayments();
        lstPayments.getItems().clear();
        for (int i = 0; i < payments.size(); i++)
            lstPayments.getItems().add("Payment " + (i + 1) + "  ·  " + ViewHelper.money(payments.get(i)));
        if (payments.isEmpty()) lstPayments.getItems().add("No payments yet");
    }

    @FXML
    private void handleClose() {
        ((Stage) btnClose.getScene().getWindow()).close();
    }
}
