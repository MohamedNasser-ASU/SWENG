package GUI.Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

/** Menu on every guest page (GuestSidebar.fxml). */
public class GuestSidebarController {
    public enum Page { SEARCH_ROOMS, MY_BOOKINGS }

    @FXML private Label lblUserName;
    @FXML private Button btnSearchRooms;
    @FXML private Button btnMyBookings;
    @FXML private Button btnMyProfile;
    @FXML private Button btnLogout;

    @FXML
    private void initialize() {
        refreshName();
    }

    /** Highlights the menu button of the open page. */
    public void setActive(Page page) {
        Button button = page == Page.SEARCH_ROOMS ? btnSearchRooms : btnMyBookings;
        button.getStyleClass().add("nav-button-active");
    }

    private void refreshName() {
        if (SessionManager.getCurrentUser() != null)
            lblUserName.setText(SessionManager.getCurrentUser().getFullName());
    }

    @FXML
    private void handleSearchRooms() {
        ScreenManager.switchTo("GuestDashboard.fxml");
    }

    @FXML
    private void handleMyBookings() {
        ScreenManager.switchTo("MyBookings.fxml");
    }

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
