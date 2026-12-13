package GUI.Controllers;

import Application.HotelApplication;
import RoomManagement.Room;
import RoomManagement.RoomType;
import RoomManagement.RoomTypeDetails;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** ManageRoomTypes.fxml: UC-22 Manage room types. */
public class ManageRoomTypesController {
    @FXML private StaffSidebarController sidebarController;
    @FXML private TableView<RoomType> tblRoomTypes;
    @FXML private TableColumn<RoomType, String> colName;
    @FXML private TableColumn<RoomType, String> colCapacity;
    @FXML private TableColumn<RoomType, String> colBasePrice;
    @FXML private TableColumn<RoomType, String> colRoomCount;
    @FXML private Label lblFormTitle;
    @FXML private TextField txtName;
    @FXML private TextField txtCapacity;
    @FXML private TextField txtBasePrice;
    @FXML private Label lblMessage;
    @FXML private Button btnAddType;
    @FXML private Button btnSaveType;
    @FXML private Button btnClear;

    /** The room type being edited, or null when the form is for a new type. */
    private RoomType editing = null;

    @FXML
    private void initialize() {
        sidebarController.setActive(StaffSidebarController.Page.ROOM_TYPES);
        ViewHelper.bind(colName, RoomType::getName);
        ViewHelper.bind(colCapacity, type -> String.valueOf(type.getCapacity()));
        ViewHelper.bind(colBasePrice, type -> ViewHelper.money(type.getBasePrice()));
        ViewHelper.bind(colRoomCount, ManageRoomTypesController::roomCount);
        tblRoomTypes.getSelectionModel().selectedItemProperty().addListener((obs, old, type) -> { if (type != null) edit(type); });
        refresh(null);
        handleClear();
    }

    @FXML
    private void handleAddType() {
        try {
            RoomType type = SessionManager.getAdmin().createRoomType(readForm());
            refresh(type);
            ViewHelper.showSuccess(lblMessage, "Room type " + type.getName() + " was added.");
        } catch (RuntimeException e) {
            ViewHelper.showError(lblMessage, e.getMessage());
        }
    }

    @FXML
    private void handleSaveType() {
        if (editing == null) return;
        try {
            RoomType type = SessionManager.getAdmin().updateRoomType(editing.getName(), readForm());
            refresh(type);
            ViewHelper.showSuccess(lblMessage, "Room type " + type.getName() + " was saved.");
        } catch (RuntimeException e) {
            ViewHelper.showError(lblMessage, e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        editing = null;
        tblRoomTypes.getSelectionModel().clearSelection();
        lblFormTitle.setText("New room type");
        txtName.clear();
        txtCapacity.clear();
        txtBasePrice.clear();
        ViewHelper.clear(lblMessage);
        btnAddType.setDisable(false);
        btnSaveType.setDisable(true);
    }

    private void edit(RoomType type) {
        editing = type;
        lblFormTitle.setText("Edit " + type.getName());
        txtName.setText(type.getName());
        txtCapacity.setText(String.valueOf(type.getCapacity()));
        txtBasePrice.setText(String.valueOf(type.getBasePrice()));
        ViewHelper.clear(lblMessage);
        btnAddType.setDisable(true);
        btnSaveType.setDisable(false);
    }

    private RoomTypeDetails readForm() {
        return new RoomTypeDetails(txtName.getText(),
                ViewHelper.readInt(txtCapacity.getText(), "Sleeps"),
                ViewHelper.readAmount(txtBasePrice.getText(), "Base price"));
    }

    private void refresh(RoomType select) {
        tblRoomTypes.getItems().setAll(HotelApplication.getRoomManager().getRoomTypes());
        tblRoomTypes.refresh();
        if (select != null) tblRoomTypes.getSelectionModel().select(select);
    }

    /** How many rooms use this type, for the table. */
    private static String roomCount(RoomType type) {
        int count = 0;
        for (Room room : SessionManager.getAdmin().listRooms()) if (room.getType() == type) count++;
        return String.valueOf(count);
    }
}
