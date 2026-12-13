package GUI.Controllers;

import Application.HotelApplication;
import GuestServices.Guest;
import RoomManagement.Amenity;
import RoomManagement.Filter;
import RoomManagement.Room;
import RoomManagement.RoomType;
import RoomManagement.SearchCriteria;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** GuestDashboard.fxml: UC-08 Search available rooms, UC-09 View room details (dialog). */
public class GuestDashboardController {
    private static final String ANY_TYPE = "Any type";

    @FXML private GuestSidebarController sidebarController;
    @FXML private Label lblToday;
    @FXML private DatePicker dpCheckIn;
    @FXML private DatePicker dpCheckOut;
    @FXML private Spinner<Integer> spGuests;
    @FXML private ComboBox<String> cbRoomType;
    @FXML private TextField txtMaxPrice;
    @FXML private Button btnSearch;
    @FXML private FlowPane fpAmenities;
    @FXML private Label lblError;
    @FXML private Label lblResultCount;
    @FXML private TableView<Room> tblRooms;
    @FXML private TableColumn<Room, String> colRoomNo;
    @FXML private TableColumn<Room, String> colType;
    @FXML private TableColumn<Room, String> colCapacity;
    @FXML private TableColumn<Room, String> colRate;
    @FXML private TableColumn<Room, String> colAmenities;
    @FXML private Label lblSelection;
    @FXML private Button btnRoomDetails;
    @FXML private Button btnBookRoom;

    @FXML
    private void initialize() {
        spGuests.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 2));
        sidebarController.setActive(GuestSidebarController.Page.SEARCH_ROOMS);
        lblToday.setText(ViewHelper.today());
        dpCheckIn.setValue(LocalDate.now());
        dpCheckOut.setValue(LocalDate.now().plusDays(1));

        cbRoomType.getItems().add(ANY_TYPE);
        for (RoomType type : HotelApplication.getRoomManager().getRoomTypes()) cbRoomType.getItems().add(type.getName());
        cbRoomType.setValue(ANY_TYPE);

        for (Amenity amenity : HotelApplication.getRoomManager().getAmenities())
            fpAmenities.getChildren().add(new CheckBox(amenity.getName()));

        ViewHelper.bind(colRoomNo, room -> String.valueOf(room.getNumber()));
        ViewHelper.bind(colType, room -> room.getType().getName());
        ViewHelper.bind(colCapacity, room -> String.valueOf(room.getCapacity()));
        ViewHelper.bind(colRate, room -> ViewHelper.money(room.getRate()));
        ViewHelper.bind(colAmenities, GuestDashboardController::amenityNames);

        tblRooms.getSelectionModel().selectedItemProperty().addListener((obs, old, room) -> showSelection(room));
        showSelection(null);
    }

    /** Puts back the search the guest made before opening the booking page, and runs it again. */
    public void restoreSearch(LocalDate checkIn, LocalDate checkOut, int guests) {
        dpCheckIn.setValue(checkIn);
        dpCheckOut.setValue(checkOut);
        spGuests.getValueFactory().setValue(guests);
        handleSearch();
    }

    @FXML
    private void handleSearch() {
        ViewHelper.show(lblError, false);
        try {
            double maxPrice = txtMaxPrice.getText().isBlank() ? 0 : ViewHelper.readAmount(txtMaxPrice.getText(), "Max price");
            String type = ANY_TYPE.equals(cbRoomType.getValue()) ? null : cbRoomType.getValue();
            Filter filter = new Filter(maxPrice, type, selectedAmenities());
            SearchCriteria criteria = new SearchCriteria(dpCheckIn.getValue(), dpCheckOut.getValue(), spGuests.getValue(), filter);
            List<Room> rooms = SessionManager.getGuest().searchRooms(criteria);
            tblRooms.getItems().setAll(rooms);
            lblResultCount.setText(rooms.size() == 1 ? "1 room found" : rooms.size() + " rooms found");
            if (rooms.isEmpty()) lblSelection.setText("No room matches. Try other dates or fewer filters.");
        } catch (RuntimeException e) {
            tblRooms.getItems().clear();
            lblResultCount.setText("");
            ViewHelper.showError(lblError, e.getMessage());
            ViewHelper.show(lblError, true);
        }
    }

    /** UC-09. */
    @FXML
    private void handleRoomDetails() {
        Room selected = tblRooms.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        try {
            Room room = SessionManager.getGuest().getRoomDetails(selected.getNumber());
            RoomDetailsDialogController dialog = ScreenManager.openDialog("RoomDetailsDialog.fxml", "Room details",
                    (RoomDetailsDialogController c) -> c.setRoom(room));
            if (dialog.isBookRequested()) openBooking(room);
        } catch (RuntimeException e) {
            ScreenManager.showError(e.getMessage());
        }
    }

    /** UC-10 starts here. */
    @FXML
    private void handleBookRoom() {
        Room selected = tblRooms.getSelectionModel().getSelectedItem();
        if (selected != null) openBooking(selected);
    }

    private void openBooking(Room room) {
        MakeReservationController booking = ScreenManager.switchTo("MakeReservation.fxml");
        booking.setStay(room, dpCheckIn.getValue(), dpCheckOut.getValue(), spGuests.getValue());
    }

    private void showSelection(Room room) {
        btnRoomDetails.setDisable(room == null);
        btnBookRoom.setDisable(room == null);
        lblSelection.setText(room == null ? "Select a room to see its details or book it." : "Room " + room.getNumber() + " selected.");
    }

    private List<String> selectedAmenities() {
        List<String> names = new ArrayList<>();
        for (Node node : fpAmenities.getChildren()) {
            CheckBox box = (CheckBox) node;
            if (box.isSelected()) names.add(box.getText());
        }
        return names;
    }

    static String amenityNames(Room room) {
        List<String> names = new ArrayList<>();
        for (Amenity amenity : room.getAmenities()) names.add(amenity.getName());
        return String.join(", ", names);
    }
}
