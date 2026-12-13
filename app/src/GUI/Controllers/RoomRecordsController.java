package GUI.Controllers;

import Application.HotelApplication;
import RoomManagement.Room;
import RoomManagement.RoomType;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** RoomRecords.fxml: UC-15 View room records (Receptionist and Hotel Admin). Read only. */
public class RoomRecordsController {
    private static final String ALL_TYPES = "All types";
    private static final String ANY_STATUS = "Any status";
    private static final String IN_SERVICE = "In service";
    private static final String OUT_OF_SERVICE = "Out of service";

    @FXML private StaffSidebarController sidebarController;
    @FXML private ComboBox<String> cbType;
    @FXML private ComboBox<String> cbStatus;
    @FXML private TableView<Room> tblRooms;
    @FXML private TableColumn<Room, String> colRoomNo;
    @FXML private TableColumn<Room, String> colType;
    @FXML private TableColumn<Room, String> colCapacity;
    @FXML private TableColumn<Room, String> colRate;
    @FXML private TableColumn<Room, String> colService;
    @FXML private TableColumn<Room, String> colOccupancy;
    @FXML private TableColumn<Room, String> colAmenities;
    @FXML private Label lblCount;

    @FXML
    private void initialize() {
        sidebarController.setActive(StaffSidebarController.Page.ROOM_RECORDS);
        cbType.getItems().add(ALL_TYPES);
        for (RoomType type : HotelApplication.getRoomManager().getRoomTypes()) cbType.getItems().add(type.getName());
        cbType.setValue(ALL_TYPES);
        cbStatus.getItems().setAll(ANY_STATUS, IN_SERVICE, OUT_OF_SERVICE);
        cbStatus.setValue(ANY_STATUS);
        cbType.valueProperty().addListener((obs, old, now) -> refresh());
        cbStatus.valueProperty().addListener((obs, old, now) -> refresh());

        ViewHelper.bind(colRoomNo, room -> String.valueOf(room.getNumber()));
        ViewHelper.bind(colType, room -> room.getType().getName());
        ViewHelper.bind(colCapacity, room -> String.valueOf(room.getCapacity()));
        ViewHelper.bind(colRate, room -> ViewHelper.money(room.getRate()));
        ViewHelper.bind(colService, room -> room.isInService() ? IN_SERVICE : OUT_OF_SERVICE);
        ViewHelper.bind(colOccupancy, RoomRecordsController::tonight);
        ViewHelper.bind(colAmenities, GuestDashboardController::amenityNames);
        refresh();
    }

    private void refresh() {
        List<Room> shown = new ArrayList<>();
        for (Room room : SessionManager.getStaff().listRooms()) {
            boolean typeOk = ALL_TYPES.equals(cbType.getValue()) || room.getType().getName().equals(cbType.getValue());
            boolean statusOk = ANY_STATUS.equals(cbStatus.getValue())
                    || (IN_SERVICE.equals(cbStatus.getValue()) == room.isInService());
            if (typeOk && statusOk) shown.add(room);
        }
        tblRooms.getItems().setAll(shown);
        lblCount.setText(shown.size() == 1 ? "1 room" : shown.size() + " rooms");
    }

    /** Asks the backend whether the room is free for tonight. */
    private static String tonight(Room room) {
        if (!room.isInService()) return "-";
        LocalDate today = LocalDate.now();
        boolean free = HotelApplication.getRoomManager().isAvailable(room.getNumber(), 1, today, today.plusDays(1));
        return free ? "Free tonight" : "Taken tonight";
    }
}
