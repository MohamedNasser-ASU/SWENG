package GUI.Controllers;

import AdminServices.HotelAdmin;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/**
 * Menu on every staff page (StaffSidebar.fxml). Shows Front desk to receptionists
 * and Administration to the hotel admin. Records and My profile are for both.
 */
public class StaffSidebarController {
    public enum Page {
        ARRIVALS_DEPARTURES, OVERVIEW, MANAGE_ROOMS, ROOM_TYPES, AMENITIES, POLICY, STAFF, BILLS,
        GUEST_RECORDS, ROOM_RECORDS, RESERVATION_RECORDS
    }

    @FXML private Label lblUserName;
    @FXML private Label lblUserRole;
    @FXML private VBox boxFrontDesk;
    @FXML private VBox boxAdmin;
    @FXML private Button btnArrivalsDepartures;
    @FXML private Button btnOverview;
    @FXML private Button btnManageRooms;
    @FXML private Button btnManageRoomTypes;
    @FXML private Button btnManageAmenities;
    @FXML private Button btnPolicy;
    @FXML private Button btnManageStaff;
    @FXML private Button btnBillRecords;
    @FXML private Button btnGuestRecords;
    @FXML private Button btnRoomRecords;
    @FXML private Button btnReservationRecords;
    @FXML private Button btnMyProfile;
    @FXML private Button btnLogout;

    @FXML
    private void initialize() {
        boolean isAdmin = SessionManager.getCurrentUser() instanceof HotelAdmin;
        ViewHelper.show(boxAdmin, isAdmin);
        ViewHelper.show(boxFrontDesk, !isAdmin);
        refreshName();
    }

    /** Highlights the menu button of the open page. */
    public void setActive(Page page) {
        Button button;
        switch (page) {
            case ARRIVALS_DEPARTURES: button = btnArrivalsDepartures; break;
            case OVERVIEW: button = btnOverview; break;
            case MANAGE_ROOMS: button = btnManageRooms; break;
            case ROOM_TYPES: button = btnManageRoomTypes; break;
            case AMENITIES: button = btnManageAmenities; break;
            case POLICY: button = btnPolicy; break;
            case STAFF: button = btnManageStaff; break;
            case BILLS: button = btnBillRecords; break;
            case GUEST_RECORDS: button = btnGuestRecords; break;
            case ROOM_RECORDS: button = btnRoomRecords; break;
            default: button = btnReservationRecords; break;
        }
        button.getStyleClass().add("nav-button-active");
    }

    private void refreshName() {
        if (SessionManager.getCurrentUser() != null) {
            lblUserName.setText(SessionManager.getCurrentUser().getFullName());
            lblUserRole.setText(SessionManager.getCurrentUser().getRole().toString());
        }
    }

    @FXML private void handleArrivalsDepartures() { ScreenManager.switchTo("ReceptionistDashboard.fxml"); }
    @FXML private void handleOverview() { ScreenManager.switchTo("AdminDashboard.fxml"); }
    @FXML private void handleManageRooms() { ScreenManager.switchTo("ManageRooms.fxml"); }
    @FXML private void handleManageRoomTypes() { ScreenManager.switchTo("ManageRoomTypes.fxml"); }
    @FXML private void handleManageAmenities() { ScreenManager.switchTo("ManageAmenities.fxml"); }
    @FXML private void handlePolicy() { ScreenManager.switchTo("CancellationPolicySettings.fxml"); }
    @FXML private void handleManageStaff() { ScreenManager.switchTo("ManageStaff.fxml"); }
    @FXML private void handleBillRecords() { ScreenManager.switchTo("BillRecords.fxml"); }
    @FXML private void handleGuestRecords() { ScreenManager.switchTo("GuestRecords.fxml"); }
    @FXML private void handleRoomRecords() { ScreenManager.switchTo("RoomRecords.fxml"); }
    @FXML private void handleReservationRecords() { ScreenManager.switchTo("ReservationRecords.fxml"); }

    /** UC-03 / UC-04. */
    @FXML
    private void handleMyProfile() {
        ScreenManager.openDialog("ProfileDialog.fxml", "My profile", null);
        refreshName();
    }

    /** UC-02. */
    @FXML
    private void handleLogout() {
        SessionManager.logout();
    }
}
