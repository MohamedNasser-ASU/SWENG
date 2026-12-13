package GUI.Controllers;

import PolicyManagement.PolicyRules;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** CancellationPolicySettings.fxml: UC-24 Manage cancellation policy (sequence diagram 6.3). */
public class CancellationPolicySettingsController {
    @FXML private StaffSidebarController sidebarController;
    @FXML private Label lblCurrentPolicy;
    @FXML private TextField txtDeadlineDays;
    @FXML private TextField txtFee;
    @FXML private Label lblMessage;
    @FXML private Button btnSavePolicy;

    @FXML
    private void initialize() {
        sidebarController.setActive(StaffSidebarController.Page.POLICY);
        PolicyRules rules = SessionManager.getAdmin().getPolicyRules();
        showPolicy(rules);
        txtDeadlineDays.setText(String.valueOf(rules.getDeadlineDays()));
        txtFee.setText(String.valueOf(rules.getFee()));
    }

    @FXML
    private void handleSavePolicy() {
        try {
            PolicyRules rules = new PolicyRules(
                    ViewHelper.readInt(txtDeadlineDays.getText(), "Days before arrival"),
                    ViewHelper.readAmount(txtFee.getText(), "Fee"));
            SessionManager.getAdmin().updatePolicy(rules);
            showPolicy(SessionManager.getAdmin().getPolicyRules());
            ViewHelper.showSuccess(lblMessage, "The new policy is saved. It applies to cancellations from now on.");
        } catch (RuntimeException e) {
            ViewHelper.showError(lblMessage, e.getMessage() + " The current policy was kept.");
        }
    }

    private void showPolicy(PolicyRules rules) {
        lblCurrentPolicy.setText(rules.toString());
    }
}
