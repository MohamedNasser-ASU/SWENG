package GUI.Controllers;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;
import java.util.function.Consumer;

/** Loads screens into the main window, opens pop-up windows, and shows message boxes. */
public class ScreenManager {
    private static final String FXML_FOLDER = "/GUI/FXML/";
    private static Stage mainStage;

    public static void init(Stage stage) {
        mainStage = stage;
    }

    /** Replaces the main window's content with a screen and returns that screen's controller. */
    public static <C> C switchTo(String fxmlFile) {
        FXMLLoader loader = loader(fxmlFile);
        Parent root = load(loader, fxmlFile);
        if (mainStage.getScene() == null) {
            mainStage.setScene(new Scene(root, 1280, 720));
        } else {
            mainStage.getScene().setRoot(root);
        }
        return loader.getController();
    }

    /**
     * Opens a pop-up window and waits until it is closed.
     * setup receives the pop-up's controller before it is shown, so the caller can pass it data.
     * Returns the controller, so the caller can read what happened (for example, whether it was saved).
     */
    public static <C> C openDialog(String fxmlFile, String title, Consumer<C> setup) {
        FXMLLoader loader = loader(fxmlFile);
        Parent root = load(loader, fxmlFile);
        C controller = loader.getController();
        if (setup != null) setup.accept(controller);
        Stage dialog = new Stage();
        dialog.initOwner(mainStage);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(title);
        dialog.setResizable(false);
        dialog.setScene(new Scene(root));
        dialog.showAndWait();
        return controller;
    }

    // ===== Message boxes =====

    public static void showInfo(String message) {
        alert(Alert.AlertType.INFORMATION, "Done", message).showAndWait();
    }

    public static void showError(String message) {
        alert(Alert.AlertType.ERROR, "Something went wrong", message).showAndWait();
    }

    /** Returns true when the user presses OK. */
    public static boolean confirm(String message) {
        Optional<ButtonType> answer = alert(Alert.AlertType.CONFIRMATION, "Please confirm", message).showAndWait();
        return answer.isPresent() && answer.get() == ButtonType.OK;
    }

    private static Alert alert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, type == Alert.AlertType.CONFIRMATION
                ? new ButtonType[]{ButtonType.OK, ButtonType.CANCEL} : new ButtonType[]{ButtonType.OK});
        alert.setTitle(title);
        alert.setHeaderText(null);
        if (mainStage != null) alert.initOwner(mainStage);
        return alert;
    }

    // ===== Loading =====

    private static FXMLLoader loader(String fxmlFile) {
        URL url = ScreenManager.class.getResource(FXML_FOLDER + fxmlFile);
        if (url == null) throw new IllegalStateException("Screen not found: " + FXML_FOLDER + fxmlFile);
        return new FXMLLoader(url);
    }

    private static Parent load(FXMLLoader loader, String fxmlFile) {
        try {
            return loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Could not open " + fxmlFile + ": " + e.getMessage(), e);
        }
    }
}
