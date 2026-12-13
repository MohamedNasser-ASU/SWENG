package GUI.Controllers;

import AdminServices.HotelAdmin;
import Application.HotelApplication;
import ReservationManagement.Reservation;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.LocalDate;
import java.util.Map;

/** AdminDashboard.fxml: UC-28 View hotel summary (sequence diagram 6.8). */
public class AdminDashboardController {
    @FXML private StaffSidebarController sidebarController;
    @FXML private Label lblOccupied;
    @FXML private Label lblArrivals;
    @FXML private Label lblDepartures;
    @FXML private Label lblInService;
    @FXML private Label lblTotalRooms;
    @FXML private TableView<Reservation> tblArrivals;
    @FXML private TableColumn<Reservation, String> colArrRef;
    @FXML private TableColumn<Reservation, String> colArrGuest;
    @FXML private TableColumn<Reservation, String> colArrRoom;
    @FXML private TableColumn<Reservation, String> colArrNights;
    @FXML private TableView<Reservation> tblDepartures;
    @FXML private TableColumn<Reservation, String> colDepRef;
    @FXML private TableColumn<Reservation, String> colDepGuest;
    @FXML private TableColumn<Reservation, String> colDepRoom;
    @FXML private TableColumn<Reservation, String> colDepTotal;

    @FXML
    private void initialize() {
        sidebarController.setActive(StaffSidebarController.Page.OVERVIEW);
        LocalDate today = LocalDate.now();

        Map<String, Integer> summary = SessionManager.getAdmin().getSummary(today);
        lblOccupied.setText(String.valueOf(summary.get(HotelAdmin.OCCUPIED_ROOMS)));
        lblArrivals.setText(String.valueOf(summary.get(HotelAdmin.EXPECTED_ARRIVALS)));
        lblDepartures.setText(String.valueOf(summary.get(HotelAdmin.DUE_DEPARTURES)));
        lblInService.setText(String.valueOf(summary.get(HotelAdmin.ROOMS_IN_SERVICE)));
        lblTotalRooms.setText(String.valueOf(summary.get(HotelAdmin.TOTAL_ROOMS)));

        ViewHelper.bind(colArrRef, Reservation::getRef);
        ViewHelper.bind(colArrGuest, r -> r.getGuest().getFullName());
        ViewHelper.bind(colArrRoom, r -> String.valueOf(r.getRoom().getNumber()));
        ViewHelper.bind(colArrNights, r -> String.valueOf(r.getNights()));
        ViewHelper.bind(colDepRef, Reservation::getRef);
        ViewHelper.bind(colDepGuest, r -> r.getGuest().getFullName());
        ViewHelper.bind(colDepRoom, r -> String.valueOf(r.getRoom().getNumber()));
        ViewHelper.bind(colDepTotal, r -> ViewHelper.money(r.getTotal()));
        tblArrivals.getItems().setAll(HotelApplication.getReservationManager().findArrivals(today));
        tblDepartures.getItems().setAll(HotelApplication.getReservationManager().findDepartures(today));
    }
}
