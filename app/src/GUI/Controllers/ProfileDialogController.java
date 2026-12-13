package GUI.Controllers;

import AccountManagement.Profile;
import AccountManagement.User;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/** ProfileDialog.fxml: UC-03 View own profile and UC-04 Update own profile, for every role. */
public class ProfileDialogController {
    @FXML private Label lblUsername;
    @FXML private Label lblRole;
    @FXML private Label lblUserId;
    @FXML private TextField txtFullName;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPhone;
    @FXML private PasswordField txtNewPassword;
    @FXML private PasswordField txtConfirmPassword;
    @FXML private Label lblMessage;
    @FXML private Button btnClose;
    @FXML private Button btnSave;

    private Profile profile;

    @FXML
    private void initialize() {
        try {
            showProfile(SessionManager.getCurrentUser().getProfile());
        } catch (RuntimeException e) {
            ViewHelper.showError(lblMessage, e.getMessage());
            btnSave.setDisable(true);
        }
    }

    /** Sends only the fields that changed. The backend checks each one and refuses invalid values. */
    @FXML
    private void handleSave() {
        User user = SessionManager.getCurrentUser();
        if (!txtNewPassword.getText().equals(txtConfirmPassword.getText())) {
            ViewHelper.showError(lblMessage, "The two new passwords do not match.");
            return;
        }
        try {
            if (!txtFullName.getText().equals(profile.getFullName())) user.updateProfile("fullName", txtFullName.getText());
            if (!txtEmail.getText().equals(profile.getEmail())) user.updateProfile("email", txtEmail.getText());
            if (!txtPhone.getText().equals(profile.getPhone())) user.updateProfile("phone", txtPhone.getText());
            if (!txtNewPassword.getText().isEmpty()) user.updateProfile("password", txtNewPassword.getText());
            showProfile(user.getProfile());
            txtNewPassword.clear();
            txtConfirmPassword.clear();
            ViewHelper.showSuccess(lblMessage, "Your profile has been saved.");
        } catch (RuntimeException e) {
            ViewHelper.showError(lblMessage, e.getMessage());
        }
    }

    @FXML
    private void handleClose() {
        ((Stage) btnClose.getScene().getWindow()).close();
    }

    private void showProfile(Profile profile) {
        this.profile = profile;
        lblUsername.setText(profile.getUsername());
        lblRole.setText(profile.getRole().toString());
        lblUserId.setText(profile.getUserId());
        txtFullName.setText(profile.getFullName());
        txtEmail.setText(profile.getEmail());
        txtPhone.setText(profile.getPhone());
    }
}
