package GUI.Controllers;

import RoomManagement.Amenity;
import RoomManagement.Room;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.stage.Stage;

/** RoomDetailsDialog.fxml: UC-09 View room details. */
public class RoomDetailsDialogController {
    @FXML private Label lblTitle;
    @FXML private Label lblSubtitle;
    @FXML private Label lblType;
    @FXML private Label lblCapacity;
    @FXML private Label lblRate;
    @FXML private Label lblBasePrice;
    @FXML private FlowPane fpAmenities;
    @FXML private Button btnClose;
    @FXML private Button btnBook;

    private boolean bookRequested = false;

    public void setRoom(Room room) {
        lblTitle.setText("Room " + room.getNumber());
        lblSubtitle.setText(room.getType().getName() + (room.isInService() ? "" : "  ·  out of service"));
        lblType.setText(room.getType().getName());
        lblCapacity.setText(room.getCapacity() == 1 ? "1 guest" : room.getCapacity() + " guests");
        lblRate.setText(ViewHelper.money(room.getRate()));
        lblBasePrice.setText(ViewHelper.money(room.getType().getBasePrice()));
        fpAmenities.getChildren().clear();
        for (Amenity amenity : room.getAmenities()) {
            Label chip = new Label(amenity.getName());
            chip.getStyleClass().add("detail-value");
            fpAmenities.getChildren().add(chip);
        }
        if (room.getAmenities().isEmpty()) fpAmenities.getChildren().add(new Label("None"));
    }

    /** True when the guest pressed "Book this room". */
    public boolean isBookRequested() {
        return bookRequested;
    }

    @FXML
    private void handleBook() {
        bookRequested = true;
        close();
    }

    @FXML
    private void handleClose() {
        close();
    }

    private void close() {
        ((Stage) btnClose.getScene().getWindow()).close();
    }
}
