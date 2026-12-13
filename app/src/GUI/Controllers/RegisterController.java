package GUI.Controllers;

import AccountManagement.RegistrationDetails;
import GuestServices.Guest;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** RegisterScreen.fxml: UC-07 Register guest account. */
public class RegisterController {
    @FXML private TextField txtFullName;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPhone;
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private PasswordField txtConfirmPassword;
    @FXML private Label lblError;
    @FXML private Button btnCreateAccount;
    @FXML private Hyperlink lnkSignIn;

    @FXML
    private void handleCreateAccount() {
        if (!txtPassword.getText().equals(txtConfirmPassword.getText())) {
            ViewHelper.showError(lblError, "The two passwords do not match.");
            return;
        }
        try {
            Guest guest = Guest.registerGuest(new RegistrationDetails(txtFullName.getText(), txtEmail.getText(),
                    txtPhone.getText(), txtUsername.getText(), txtPassword.getText()));
            ScreenManager.showInfo("Your account has been created. You can sign in now.");
            LoginController login = ScreenManager.switchTo("LoginScreen.fxml");
            login.prefillUsername(guest.getUsername());
        } catch (RuntimeException e) {
            ViewHelper.showError(lblError, e.getMessage());
        }
    }

    @FXML
    private void handleSignIn() {
        ScreenManager.switchTo("LoginScreen.fxml");
    }
}
