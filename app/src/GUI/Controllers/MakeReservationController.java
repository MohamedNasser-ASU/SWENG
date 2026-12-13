package GUI.Controllers;

import Application.HotelApplication;
import GuestServices.Guest;
import ReservationManagement.BookingRequest;
import ReservationManagement.Extra;
import ReservationManagement.Reservation;
import RoomManagement.Room;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.VBox;

import java.time.temporal.ChronoUnit;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** MakeReservation.fxml: UC-10 Make reservation. The price shown comes from the backend. */
public class MakeReservationController {
    @FXML private GuestSidebarController sidebarController;
    @FXML private Label lblRoom;
    @FXML private Label lblAmenities;
    @FXML private DatePicker dpCheckIn;
    @FXML private DatePicker dpCheckOut;
    @FXML private Spinner<Integer> spGuests;
    @FXML private VBox boxExtras;
    @FXML private Label lblNightlyRate;
    @FXML private Label lblNights;
    @FXML private Label lblRoomCharges;
    @FXML private Label lblExtrasTotal;
    @FXML private Label lblTotal;
    @FXML private Label lblError;
    @FXML private Button btnConfirmBooking;
    @FXML private Button btnBack;

    private Room room;

    @FXML
    private void initialize() {
        spGuests.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1));
        sidebarController.setActive(GuestSidebarController.Page.SEARCH_ROOMS);
        for (Extra extra : HotelApplication.getReservationManager().getExtraOptions()) {
            CheckBox box = new CheckBox(extra.getName() + "  (" + ViewHelper.money(extra.getPrice()) + ")");
            box.setUserData(extra);
            box.selectedProperty().addListener((obs, old, now) -> updatePrice());
            boxExtras.getChildren().add(box);
        }
        dpCheckIn.valueProperty().addListener((obs, old, now) -> updatePrice());
        dpCheckOut.valueProperty().addListener((obs, old, now) -> updatePrice());
        spGuests.valueProperty().addListener((obs, old, now) -> updatePrice());
    }

    /** Called by the search page with the chosen room and the searched dates. */
    public void setStay(Room room, LocalDate checkIn, LocalDate checkOut, int guests) {
        this.room = room;
        lblRoom.setText("Room " + room.getNumber() + "  ·  " + room.getType().getName() + ", sleeps " + room.getCapacity());
        lblAmenities.setText(GuestDashboardController.amenityNames(room));
        lblNightlyRate.setText(ViewHelper.money(room.getRate()));
        dpCheckIn.setValue(checkIn);
        dpCheckOut.setValue(checkOut);
        spGuests.getValueFactory().setValue(guests);
        updatePrice();
    }

    /** Asks the backend for the total of the current choices. */
    private void updatePrice() {
        if (room == null) return;
        ViewHelper.clear(lblError);
        try {
            BookingRequest request = buildRequest();
            double total = SessionManager.getGuest().getTotal(request);
            double roomCharges = Reservation.priceFor(room.getRate(), request.getCheckIn(), request.getCheckOut(), null);
            lblNights.setText(String.valueOf(ChronoUnit.DAYS.between(request.getCheckIn(), request.getCheckOut())));
            lblRoomCharges.setText(ViewHelper.money(roomCharges));
            lblExtrasTotal.setText(ViewHelper.money(total - roomCharges));
            lblTotal.setText(ViewHelper.money(total));
            btnConfirmBooking.setDisable(false);
        } catch (RuntimeException e) {
            lblNights.setText("-");
            lblRoomCharges.setText("-");
            lblExtrasTotal.setText("-");
            lblTotal.setText("-");
            btnConfirmBooking.setDisable(true);
            ViewHelper.showError(lblError, e.getMessage());
        }
    }

    @FXML
    private void handleConfirmBooking() {
        try {
            Reservation reservation = SessionManager.getGuest().makeReservation(buildRequest());
            ScreenManager.showInfo("Your booking is confirmed. Your reference is " + reservation.getRef() + ".");
            MyBookingsController bookings = ScreenManager.switchTo("MyBookings.fxml");
            bookings.selectBooking(reservation.getRef());
        } catch (RuntimeException e) {
            ViewHelper.showError(lblError, e.getMessage());
        }
    }

    @FXML
    private void handleBack() {
        GuestDashboardController search = ScreenManager.switchTo("GuestDashboard.fxml");
        search.restoreSearch(dpCheckIn.getValue(), dpCheckOut.getValue(), spGuests.getValue());
    }

    private BookingRequest buildRequest() {
        List<Extra> extras = new ArrayList<>();
        for (Node node : boxExtras.getChildren()) {
            CheckBox box = (CheckBox) node;
            if (box.isSelected()) extras.add((Extra) box.getUserData());
        }
        return new BookingRequest(room.getNumber(), dpCheckIn.getValue(), dpCheckOut.getValue(), spGuests.getValue(), extras);
    }
}
