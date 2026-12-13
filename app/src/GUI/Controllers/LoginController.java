package GUI.Controllers;

import AccountManagement.User;
import AdminServices.HotelAdmin;
import FrontDeskServices.Receptionist;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** LoginScreen.fxml: UC-01 Log in. */
public class LoginController {
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;
    @FXML private Button btnSignIn;
    @FXML private Hyperlink lnkRegister;

    /** Fills in the username, e.g. right after registering. */
    public void prefillUsername(String username) {
        txtUsername.setText(username);
        txtPassword.requestFocus();
    }

    @FXML
    private void handleSignIn() {
        try {
            User user = User.login(txtUsername.getText(), txtPassword.getText());
            SessionManager.setCurrentUser(user);
            if (user instanceof HotelAdmin) {
                ScreenManager.switchTo("AdminDashboard.fxml");
            } else if (user instanceof Receptionist) {
                ScreenManager.switchTo("ReceptionistDashboard.fxml");
            } else {
                ScreenManager.switchTo("GuestDashboard.fxml");
            }
        } catch (RuntimeException e) {
            ViewHelper.showError(lblError, e.getMessage());
            txtPassword.clear();
        }
    }

    @FXML
    private void handleRegister() {
        ScreenManager.switchTo("RegisterScreen.fxml");
    }
}
