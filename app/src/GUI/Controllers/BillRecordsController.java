package GUI.Controllers;

import BillingManagement.Bill;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.ArrayList;
import java.util.List;

/** BillRecords.fxml: UC-27 View bill records (sequence diagram 6.8). */
public class BillRecordsController {
    private static final String ALL = "All bills";
    private static final String UNPAID = "Unpaid";
    private static final String PAID = "Paid";

    @FXML private StaffSidebarController sidebarController;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbShow;
    @FXML private Label lblOutstanding;
    @FXML private TableView<Bill> tblBills;
    @FXML private TableColumn<Bill, String> colBillId;
    @FXML private TableColumn<Bill, String> colRef;
    @FXML private TableColumn<Bill, String> colGuest;
    @FXML private TableColumn<Bill, String> colReservationStatus;
    @FXML private TableColumn<Bill, String> colTotal;
    @FXML private TableColumn<Bill, String> colPaid;
    @FXML private TableColumn<Bill, String> colBalance;
    @FXML private TableColumn<Bill, String> colPaymentStatus;
    @FXML private Label lblCount;
    @FXML private Button btnOpenReservation;
    @FXML private Button btnOpenBill;

    @FXML
    private void initialize() {
        sidebarController.setActive(StaffSidebarController.Page.BILLS);
        cbShow.getItems().setAll(ALL, UNPAID, PAID);
        cbShow.setValue(ALL);
        ViewHelper.bind(colBillId, Bill::getBillId);
        ViewHelper.bind(colRef, b -> b.getReservation().getRef());
        ViewHelper.bind(colGuest, b -> b.getReservation().getGuest().getFullName());
        ViewHelper.bind(colReservationStatus, b -> b.getReservation().getStatus().toString());
        ViewHelper.bind(colTotal, b -> ViewHelper.money(b.getTotal()));
        ViewHelper.bind(colPaid, b -> ViewHelper.money(b.getPaid()));
        ViewHelper.bind(colBalance, b -> ViewHelper.money(b.getBalance()));
        ViewHelper.bind(colPaymentStatus, b -> b.isSettled() ? PAID : UNPAID);
        txtSearch.textProperty().addListener((obs, old, now) -> refresh());
        cbShow.valueProperty().addListener((obs, old, now) -> refresh());
        tblBills.getSelectionModel().selectedItemProperty().addListener((obs, old, b) -> {
            btnOpenBill.setDisable(b == null);
            btnOpenReservation.setDisable(b == null);
        });
        refresh();
    }

    /** Lists the bills matching the filters, and the total still owed on all bills. */
    private void refresh() {
        String text = txtSearch.getText().trim().toLowerCase();
        List<Bill> all = SessionManager.getAdmin().getBills();
        List<Bill> shown = new ArrayList<>();
        double outstanding = 0;
        for (Bill bill : all) {
            outstanding += bill.getBalance();
            boolean textOk = text.isEmpty() || bill.getBillId().toLowerCase().contains(text)
                    || bill.getReservation().getRef().toLowerCase().contains(text)
                    || bill.getReservation().getGuest().getFullName().toLowerCase().contains(text);
            boolean showOk = ALL.equals(cbShow.getValue()) || (PAID.equals(cbShow.getValue()) == bill.isSettled());
            if (textOk && showOk) shown.add(bill);
        }
        tblBills.getItems().setAll(shown);
        lblOutstanding.setText(ViewHelper.money(outstanding));
        lblCount.setText(shown.size() == 1 ? "1 bill" : shown.size() + " bills");
        btnOpenBill.setDisable(true);
        btnOpenReservation.setDisable(true);
    }

    /** UC-05 / UC-27. */
    @FXML
    private void handleOpenBill() {
        Bill selected = tblBills.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        try {
            Bill bill = SessionManager.getAdmin().getBill(selected.getBillId());
            ScreenManager.openDialog("BillDialog.fxml", "Bill", (BillDialogController c) -> c.setBill(bill));
        } catch (RuntimeException e) {
            ScreenManager.showError(e.getMessage());
        }
    }

    @FXML
    private void handleOpenReservation() {
        Bill selected = tblBills.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        ReservationRecordsController records = ScreenManager.switchTo("ReservationRecords.fxml");
        records.showReservation(selected.getReservation().getRef());
    }
}
