package GUI.Controllers;

import AccountManagement.Staff;
import AccountManagement.StaffDetails;
import FrontDeskServices.Receptionist;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** ManageStaff.fxml: UC-25 Manage receptionist accounts and UC-26 View staff records (sequence diagram 6.7). */
public class ManageStaffController {
    @FXML private StaffSidebarController sidebarController;
    @FXML private TableView<Staff> tblStaff;
    @FXML private TableColumn<Staff, String> colStaffId;
    @FXML private TableColumn<Staff, String> colName;
    @FXML private TableColumn<Staff, String> colUsername;
    @FXML private TableColumn<Staff, String> colRole;
    @FXML private TableColumn<Staff, String> colEmail;
    @FXML private TableColumn<Staff, String> colPhone;
    @FXML private Label lblFormTitle;
    @FXML private TextField txtFullName;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPhone;
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblMessage;
    @FXML private Button btnAddReceptionist;
    @FXML private Button btnSaveReceptionist;
    @FXML private Button btnClear;

    /** Username of the receptionist being edited, or null when the form is for a new account. */
    private String editingUsername = null;

    @FXML
    private void initialize() {
        sidebarController.setActive(StaffSidebarController.Page.STAFF);
        ViewHelper.bind(colStaffId, Staff::getStaffId);
        ViewHelper.bind(colName, Staff::getFullName);
        ViewHelper.bind(colUsername, Staff::getUsername);
        ViewHelper.bind(colRole, s -> s.getRole().toString());
        ViewHelper.bind(colEmail, Staff::getEmail);
        ViewHelper.bind(colPhone, Staff::getPhone);
        tblStaff.getSelectionModel().selectedItemProperty().addListener((obs, old, s) -> { if (s != null) select(s); });
        refresh(null);
        handleClear();
    }

    @FXML
    private void handleAddReceptionist() {
        try {
            Staff staff = SessionManager.getAdmin().addReceptionist(readForm());
            refresh(staff);
            ViewHelper.showSuccess(lblMessage, staff.getFullName() + " can now sign in as " + staff.getUsername() + ".");
        } catch (RuntimeException e) {
            ViewHelper.showError(lblMessage, e.getMessage());
        }
    }

    @FXML
    private void handleSaveReceptionist() {
        if (editingUsername == null) return;
        try {
            Staff staff = SessionManager.getAdmin().updateReceptionist(editingUsername, readForm());
            refresh(staff);
            ViewHelper.showSuccess(lblMessage, staff.getFullName() + "'s account was saved.");
        } catch (RuntimeException e) {
            ViewHelper.showError(lblMessage, e.getMessage());
        }
    }

    @FXML
    private void handleClear() {
        tblStaff.getSelectionModel().clearSelection();
        resetForm();
    }

    private void resetForm() {
        editingUsername = null;
        lblFormTitle.setText("New receptionist");
        txtFullName.clear();
        txtEmail.clear();
        txtPhone.clear();
        txtUsername.clear();
        txtPassword.clear();
        ViewHelper.clear(lblMessage);
        btnAddReceptionist.setDisable(false);
        btnSaveReceptionist.setDisable(true);
    }

    /** UC-26 shows any staff record; only receptionist accounts can be edited (UC-25). */
    private void select(Staff staff) {
        if (!(staff instanceof Receptionist)) {
            resetForm();
            ViewHelper.showError(lblMessage, staff.getFullName() + " is a " + staff.getRole()
                    + ". Only receptionist accounts can be changed here.");
            return;
        }
        editingUsername = staff.getUsername();
        lblFormTitle.setText("Edit " + staff.getFullName());
        txtFullName.setText(staff.getFullName());
        txtEmail.setText(staff.getEmail());
        txtPhone.setText(staff.getPhone());
        txtUsername.setText(staff.getUsername());
        txtPassword.clear();
        ViewHelper.clear(lblMessage);
        btnAddReceptionist.setDisable(true);
        btnSaveReceptionist.setDisable(false);
    }

    private StaffDetails readForm() {
        return new StaffDetails(txtFullName.getText(), txtEmail.getText(), txtPhone.getText(),
                txtUsername.getText(), txtPassword.getText());
    }

    private void refresh(Staff select) {
        tblStaff.getItems().setAll(SessionManager.getAdmin().listStaff());
        tblStaff.refresh();
        if (select != null) tblStaff.getSelectionModel().select(select);
    }
}
