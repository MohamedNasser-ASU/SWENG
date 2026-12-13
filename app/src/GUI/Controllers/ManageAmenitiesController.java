package GUI.Controllers;

import Application.HotelApplication;
import RoomManagement.Amenity;
import RoomManagement.Room;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

/** ManageAmenities.fxml: UC-23 Manage amenities. */
public class ManageAmenitiesController {
    @FXML private StaffSidebarController sidebarController;
    @FXML private ListView<Amenity> lstAmenities;
    @FXML private TextField txtAmenityName;
    @FXML private Label lblAmenityMessage;
    @FXML private Button btnAddAmenity;
    @FXML private Button btnRenameAmenity;
    @FXML private ComboBox<Integer> cbRoom;
    @FXML private ListView<String> lstRoomAmenities;
    @FXML private ComboBox<String> cbAmenity;
    @FXML private Label lblAssignMessage;
    @FXML private Button btnAssign;

    @FXML
    private void initialize() {
        sidebarController.setActive(StaffSidebarController.Page.AMENITIES);
        for (Room room : SessionManager.getAdmin().listRooms()) cbRoom.getItems().add(room.getNumber());
        cbRoom.valueProperty().addListener((obs, old, roomNo) -> showRoomAmenities());
        lstAmenities.getSelectionModel().selectedItemProperty().addListener((obs, old, a) -> {
            btnRenameAmenity.setDisable(a == null);
            if (a != null) txtAmenityName.setText(a.getName());
        });
        btnRenameAmenity.setDisable(true);
        refreshAmenities();
    }

    @FXML
    private void handleAddAmenity() {
        try {
            Amenity amenity = SessionManager.getAdmin().createAmenity(txtAmenityName.getText());
            refreshAmenities();
            txtAmenityName.clear();
            ViewHelper.showSuccess(lblAmenityMessage, amenity.getName() + " was added.");
        } catch (RuntimeException e) {
            ViewHelper.showError(lblAmenityMessage, e.getMessage());
        }
    }

    /** Renames the selected amenity. Rooms that have it keep it under the new name. */
    @FXML
    private void handleRenameAmenity() {
        Amenity amenity = lstAmenities.getSelectionModel().getSelectedItem();
        if (amenity == null) return;
        try {
            amenity.setName(txtAmenityName.getText());
            SessionManager.getAdmin().updateAmenity(amenity);
            refreshAmenities();
            showRoomAmenities();
            ViewHelper.showSuccess(lblAmenityMessage, "Renamed to " + amenity.getName() + ".");
        } catch (RuntimeException e) {
            ViewHelper.showError(lblAmenityMessage, e.getMessage());
        }
    }

    @FXML
    private void handleAssign() {
        try {
            if (cbRoom.getValue() == null) throw new IllegalArgumentException("Choose a room.");
            if (cbAmenity.getValue() == null) throw new IllegalArgumentException("Choose an amenity.");
            boolean added = SessionManager.getAdmin().assignAmenity(cbRoom.getValue(), cbAmenity.getValue());
            showRoomAmenities();
            if (added) ViewHelper.showSuccess(lblAssignMessage, cbAmenity.getValue() + " added to room " + cbRoom.getValue() + ".");
            else ViewHelper.showError(lblAssignMessage, "Room " + cbRoom.getValue() + " already has " + cbAmenity.getValue() + ".");
        } catch (RuntimeException e) {
            ViewHelper.showError(lblAssignMessage, e.getMessage());
        }
    }

    private void refreshAmenities() {
        lstAmenities.getItems().setAll(HotelApplication.getRoomManager().getAmenities());
        lstAmenities.refresh();
        String chosen = cbAmenity.getValue();
        cbAmenity.getItems().clear();
        for (Amenity amenity : HotelApplication.getRoomManager().getAmenities()) cbAmenity.getItems().add(amenity.getName());
        if (chosen != null && cbAmenity.getItems().contains(chosen)) cbAmenity.setValue(chosen);
    }

    private void showRoomAmenities() {
        lstRoomAmenities.getItems().clear();
        if (cbRoom.getValue() == null) return;
        Room room = SessionManager.getAdmin().getRoom(cbRoom.getValue());
        for (Amenity amenity : room.getAmenities()) lstRoomAmenities.getItems().add(amenity.getName());
        if (room.getAmenities().isEmpty()) lstRoomAmenities.getItems().add("No amenities yet");
    }
}
