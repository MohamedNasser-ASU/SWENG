package GUI.Controllers;

import Application.HotelApplication;
import RoomManagement.Room;
import RoomManagement.RoomDetails;
import RoomManagement.RoomType;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** ManageRooms.fxml: UC-21 Manage rooms (sequence diagram 6.6). */
public class ManageRoomsController {
    @FXML private StaffSidebarController sidebarController;
    @FXML private TableView<Room> tblRooms;
    @FXML private TableColumn<Room, String> colRoomNo;
    @FXML private TableColumn<Room, String> colType;
    @FXML private TableColumn<Room, String> colCapacity;
    @FXML private TableColumn<Room, String> colRate;
    @FXML private TableColumn<Room, String> colService;
    @FXML private Label lblFormTitle;
    @FXML private TextField txtRoomNumber;
    @FXML private ComboBox<String> cbRoomType;
    @FXML private TextField txtRate;
    @FXML private CheckBox chkInService;
    @FXML private Label lblMessage;
    @FXML private Button btnAddRoom;
    @FXML private Button btnSaveRoom;
    @FXML private Button btnClear;

    /** The room being edited, or null when the form is for a new room. */
    private Room editing = null;

    @FXML
    private void initialize() {
        sidebarController.setActive(StaffSidebarController.Page.MANAGE_ROOMS);
        for (RoomType type : HotelApplication.getRoomManager().getRoomTypes()) cbRoomType.getItems().add(type.getName());
        ViewHelper.bind(colRoomNo, room -> String.valueOf(room.getNumber()));
        ViewHelper.bind(colType, room -> room.getType().getName());
        ViewHelper.bind(colCapacity, room -> String.valueOf(room.getCapacity()));
        ViewHelper.bind(colRate, room -> ViewHelper.money(room.getRate()));
        ViewHelper.bind(colService, room -> room.isInService() ? "In service" : "Out of service");
        tblRooms.getSelectionModel().selectedItemProperty().addListener((obs, old, room) -> { if (room != null) edit(room); });
        refresh(null);
        handleClear();
    }

    @FXML
    private void handleAddRoom() {
        try {
            Room room = SessionManager.getAdmin().createRoom(readForm());
            refresh(room);
            ViewHelper.showSuccess(lblMessage, "Room " + room.getNumber() + " was added.");
        } catch (RuntimeException e) {
            ViewHelper.showError(lblMessage, e.getMessage());
        }
    }

    @FXML
    private void handleSaveRoom() {
        if (editing == null) return;
        try {
            Room room = SessionManager.getAdmin().updateRoom(editing.getNumber(), readForm());
            refresh(room);
            ViewHelper.showSuccess(lblMessage, "Room " + room.getNumber() + " was saved.");
        } catch (RuntimeException e) {
            ViewHelper.showError(lblMessage, e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        editing = null;
        tblRooms.getSelectionModel().clearSelection();
        lblFormTitle.setText("New room");
        txtRoomNumber.clear();
        cbRoomType.setValue(null);
        txtRate.clear();
        chkInService.setSelected(true);
        ViewHelper.clear(lblMessage);
        btnAddRoom.setDisable(false);
        btnSaveRoom.setDisable(true);
    }

    private void edit(Room room) {
        editing = room;
        lblFormTitle.setText("Edit room " + room.getNumber());
        txtRoomNumber.setText(String.valueOf(room.getNumber()));
        cbRoomType.setValue(room.getType().getName());
        txtRate.setText(String.valueOf(room.getRate()));
        chkInService.setSelected(room.isInService());
        ViewHelper.clear(lblMessage);
        btnAddRoom.setDisable(true);
        btnSaveRoom.setDisable(false);
    }

    private RoomDetails readForm() {
        int number = ViewHelper.readInt(txtRoomNumber.getText(), "Room number");
        if (cbRoomType.getValue() == null) throw new IllegalArgumentException("Choose a room type.");
        double rate = ViewHelper.readAmount(txtRate.getText(), "Price per night");
        return new RoomDetails(number, cbRoomType.getValue(), rate, chkInService.isSelected());
    }

    private void refresh(Room select) {
        tblRooms.getItems().setAll(SessionManager.getAdmin().listRooms());
        if (select != null) tblRooms.getSelectionModel().select(select);
    }
}
